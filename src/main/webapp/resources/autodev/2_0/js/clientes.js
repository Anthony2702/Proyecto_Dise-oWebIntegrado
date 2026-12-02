/*
 * Validacion del RUC "en vivo" (Ajax con jQuery + Servlet).
 * Cuando el usuario sale del campo RUC, se pregunta al servidor por GET:
 *     /app/validar-ruc?ruc=20512345678
 * y se muestra la respuesta debajo del formulario, en verde o en rojo.
 */
$(document).on('blur', '[id="input_frmRegistro:ruc"]', function () {
    var ruc = $.trim($(this).val());
    var aviso = $('#avisoRuc');
    if (ruc === '') {
        aviso.text('').removeClass('texto-ok texto-error');
        return;
    }
    $.get(AUTODEV.contexto + '/app/validar-ruc', { ruc: ruc })
        .done(function (respuesta) {
            aviso.text(respuesta.mensaje)
                .toggleClass('texto-ok', respuesta.disponible)
                .toggleClass('texto-error', !respuesta.disponible);
        })
        .fail(function () {
            aviso.text('No se pudo validar el RUC.').addClass('texto-error');
        });
});
