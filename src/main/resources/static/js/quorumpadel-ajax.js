$(function () {
    const csrfToken = $('meta[name="_csrf"]').attr('content');
    const csrfHeader = $('meta[name="_csrf_header"]').attr('content');

    function mostrarMensaje(esExito, texto) {
        $('#ajax-success-dyn').text('');
        $('#ajax-error-dyn').text('');
        if (!texto) return;

        if (esExito) {
            $('#ajax-success-dyn').text(texto);
        } else {
            $('#ajax-error-dyn').text(texto);
        }
    }

    function rellenarLista($ul, jugadores, textoVacio) {
        $ul.empty();
        if (!jugadores || jugadores.length === 0) {
            $ul.append($('<li>', { class: 'placeholder-vacio' }).append($('<em>').text(textoVacio)));
            return;
        }
        $.each(jugadores, function (_, nombre) {
            $ul.append($('<li>').text(nombre));
        });
    }

    function actualizarTarjeta(dia) {
        if (!dia || !dia.valor) return;

        const $card = $('.dia-card[data-valor="' + dia.valor + '"]');
        if ($card.length === 0) return;

        $card.find('.dia-estado-mensaje').text(dia.estadoMensaje || '');
        $card.find('.dia-total-votos').text(dia.totalVotos != null ? dia.totalVotos : 0);

        rellenarLista($card.find('.dia-pista-1'), dia.pista1, 'Nadie apuntado aún');
        rellenarLista($card.find('.dia-pista-2'), dia.pista2, 'Sin jugadores en ampliación');
        rellenarLista($card.find('.dia-lista-espera'), dia.listaEspera, 'Vacía');

        const $formDesapuntar = $card.find('.form-desapuntar-ajax');
        if (dia.usuarioApuntado) {
            $formDesapuntar.show();
        } else {
            $formDesapuntar.hide();
        }
    }

    function enviarPeticionVoto(url, diaSemana, $boton) {
        if ($boton) {
            $boton.prop('disabled', true);
        }

        $.ajax({
            url: url,
            type: 'POST',
            data: { diaSemana: diaSemana },
            dataType: 'json',
            beforeSend: function (xhr) {
                if (csrfToken && csrfHeader) {
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                }
            },
            success: function (res) {
                if (res && res.dia) {
                    actualizarTarjeta(res.dia);
                }
                mostrarMensaje(true, res && res.mensaje ? res.mensaje : 'Actualizado correctamente.');
            },
            error: function (xhr) {
                let mensajeError = 'No se pudo completar la operación.';
                if (xhr.status === 401) {
                    mensajeError = 'Debes iniciar sesión para realizar esta acción.';
                } else if (xhr.responseJSON) {
                    if (xhr.responseJSON.mensaje) {
                        mensajeError = xhr.responseJSON.mensaje;
                    }
                    if (xhr.responseJSON.dia) {
                        actualizarTarjeta(xhr.responseJSON.dia);
                    }
                }
                mostrarMensaje(false, mensajeError);
            },
            complete: function () {
                if ($boton) {
                    $boton.prop('disabled', false);
                }
            }
        });
    }

    // Apuntarse desde el formulario superior
    $('#form-votar-ajax').on('submit', function (e) {
        e.preventDefault();
        const diaSeleccionado = $('#diaSemana').val();
        const $boton = $(this).find('button[type="submit"]');
        enviarPeticionVoto('/api/votos/votar', diaSeleccionado, $boton);
    });

    // Desapuntarse desde la tarjeta del día
    $(document).on('submit', '.form-desapuntar-ajax', function (e) {
        e.preventDefault();
        const diaSeleccionado = $(this).find('input[name="diaSemana"]').val();
        const $boton = $(this).find('button[type="submit"]');
        enviarPeticionVoto('/api/votos/eliminar', diaSeleccionado, $boton);
    });
});