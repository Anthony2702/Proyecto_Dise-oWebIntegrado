/*
 * Agenda de contactos: usa la API REST con jQuery (metodos GET, POST y PUT).
 *
 *   GET  /api/clientes                        -> llena la tabla de contactos
 *   GET  /api/licencias/vencimientos?dias=30  -> lista de clientes por renovar
 *   POST /api/clientes                        -> registro rapido de un cliente
 *   PUT  /api/clientes/{id}                   -> guarda el correo y el telefono editados
 */
var API = AUTODEV.contexto + '/api';
var clientes = [];

/* Muestra un mensaje verde (ok = true) o rojo arriba de la pagina. */
function mostrarAviso(texto, ok) {
    $('#avisoAgenda')
        .text(texto)
        .removeClass('alert-success alert-danger')
        .addClass(ok ? 'alert-success' : 'alert-danger')
        .show();
}

/* Lee el mensaje de error que devuelve la API ({"mensaje": "..."}). */
function mensajeDeError(respuesta) {
    return respuesta.responseJSON && respuesta.responseJSON.mensaje
        ? respuesta.responseJSON.mensaje
        : 'No se pudo completar la operación.';
}

/* Convierte texto en HTML seguro (evita que un dato con <script> se ejecute: XSS). */
function seguro(texto) {
    return $('<div>').text(texto == null ? '' : texto).html();
}

/* GET: trae todos los clientes y dibuja la tabla. */
function cargarClientes() {
    $.ajax({ url: API + '/clientes', method: 'GET', dataType: 'json' })
        .done(function (lista) {
            clientes = lista;
            dibujarTabla();
        })
        .fail(function (r) { mostrarAviso(mensajeDeError(r), false); });
}

function dibujarTabla() {
    var filas = '';
    $.each(clientes, function (i, c) {
        filas += '<tr data-id="' + c.id + '">'
            + '<td>' + seguro(c.ruc) + '</td>'
            + '<td>' + seguro(c.razonSocial) + '</td>'
            + '<td>' + seguro(c.contacto) + '</td>'
            + '<td class="celda-correo">' + seguro(c.correo) + '</td>'
            + '<td class="celda-telefono">' + seguro(c.telefono) + '</td>'
            + '<td><button type="button" class="btn btn-default btn-xs btn-editar">Editar</button></td>'
            + '</tr>';
    });
    $('#tblAgenda tbody').html(filas);
    $('#totalContactos').text(clientes.length);
}

/* Boton "Editar": cambia el correo y el telefono por cajas de texto. */
$(document).on('click', '.btn-editar', function () {
    var fila = $(this).closest('tr');
    var c = buscarCliente(fila.data('id'));
    fila.find('.celda-correo').html('<input class="form-control input-sm in-correo" value="' + seguro(c.correo) + '"/>');
    fila.find('.celda-telefono').html('<input class="form-control input-sm in-telefono" value="' + seguro(c.telefono) + '"/>');
    $(this).replaceWith('<button type="button" class="btn btn-primary btn-xs btn-guardar">Guardar</button>');
});

/* Boton "Guardar": PUT con el cliente completo en JSON. */
$(document).on('click', '.btn-guardar', function () {
    var fila = $(this).closest('tr');
    var c = $.extend({}, buscarCliente(fila.data('id')));
    c.correo = fila.find('.in-correo').val();
    c.telefono = fila.find('.in-telefono').val();

    $.ajax({
        url: API + '/clientes/' + c.id,
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify(c)
    })
        .done(function (actualizado) {
            mostrarAviso('Contacto de ' + actualizado.razonSocial + ' actualizado.', true);
            cargarClientes();
        })
        .fail(function (r) { mostrarAviso(mensajeDeError(r), false); });
});

function buscarCliente(id) {
    return $.grep(clientes, function (c) { return c.id === id; })[0];
}

/* GET con parametro: licencias que vencen en los proximos 30 dias. */
function cargarRenovaciones() {
    $.ajax({ url: API + '/licencias/vencimientos', method: 'GET', data: { dias: 30 }, dataType: 'json' })
        .done(function (lista) {
            if (lista.length === 0) {
                $('#lstRenovar').html('<li class="list-group-item">No hay renovaciones pendientes.</li>');
                return;
            }
            var items = '';
            $.each(lista, function (i, l) {
                items += '<li class="list-group-item">'
                    + '<strong>' + seguro(l.razonSocial) + '</strong><br/>'
                    + seguro(l.producto) + ' · vence ' + seguro(l.fechaFin)
                    + ' (' + l.diasRestantes + ' días)'
                    + '<br/><small>' + seguro(l.contacto) + '</small></li>';
            });
            $('#lstRenovar').html(items);
        })
        .fail(function (r) { mostrarAviso(mensajeDeError(r), false); });
}

/* POST: registro rapido de un cliente. */
$('#frmRapido').on('submit', function (evento) {
    evento.preventDefault();
    var formulario = this;
    var datos = {
        ruc: $('#rRuc').val(),
        razonSocial: $('#rRazon').val(),
        contacto: $('#rContacto').val(),
        correo: $('#rCorreo').val(),
        telefono: $('#rTelefono').val()
    };
    $.ajax({
        url: API + '/clientes',
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(datos)
    })
        .done(function (creado) {
            mostrarAviso('Cliente ' + creado.razonSocial + ' registrado.', true);
            formulario.reset();
            cargarClientes();
        })
        .fail(function (r) { mostrarAviso(mensajeDeError(r), false); });
});

/* Al abrir la pagina */
$(function () {
    cargarClientes();
    cargarRenovaciones();
});
