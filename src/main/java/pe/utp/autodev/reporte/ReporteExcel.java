package pe.utp.autodev.reporte;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Crea reportes en Excel (.xlsx) con Apache POI (RF17).
 *
 * El archivo tiene: fila 1 el titulo, fila 2 la fecha en que se genero, fila 4 los
 * encabezados (en negrita y con fondo gris) y desde la fila 5 los datos.
 * Las fechas y los montos se guardan como fecha y numero de verdad, para que en Excel
 * se puedan ordenar y sumar.
 */
public final class ReporteExcel {

    private static final int FILA_ENCABEZADOS = 3;

    private ReporteExcel() {
    }

    /**
     * @param titulo titulo del reporte (tambien es el nombre de la hoja)
     * @param columnas nombres de las columnas
     * @param filas datos; cada fila es una lista de valores (texto, fecha, monto o numero)
     * @return el archivo Excel en bytes, listo para descargar
     */
    public static byte[] crear(String titulo, List<String> columnas, List<List<Object>> filas) {
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Reporte");

            // 1. Titulo y fecha de generacion
            hoja.createRow(0).createCell(0).setCellValue(titulo);
            hoja.getRow(0).getCell(0).setCellStyle(estiloTitulo(libro));
            hoja.createRow(1).createCell(0).setCellValue("Generado el "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            // El titulo y la fecha ocupan todo el ancho (asi no agrandan la primera columna)
            if (columnas.size() > 1) {
                hoja.addMergedRegion(new CellRangeAddress(0, 0, 0, columnas.size() - 1));
                hoja.addMergedRegion(new CellRangeAddress(1, 1, 0, columnas.size() - 1));
            }

            // 2. Encabezados
            CellStyle estiloEncabezado = estiloEncabezado(libro);
            Row encabezados = hoja.createRow(FILA_ENCABEZADOS);
            for (int i = 0; i < columnas.size(); i++) {
                Cell celda = encabezados.createCell(i);
                celda.setCellValue(columnas.get(i));
                celda.setCellStyle(estiloEncabezado);
            }

            // 3. Datos
            CellStyle estiloFecha = estiloConFormato(libro, "dd/mm/yyyy");
            CellStyle estiloMonto = estiloConFormato(libro, "\"S/\" #,##0.00");
            int numeroFila = FILA_ENCABEZADOS + 1;
            for (List<Object> valores : filas) {
                Row fila = hoja.createRow(numeroFila++);
                for (int i = 0; i < valores.size(); i++) {
                    escribir(fila.createCell(i), valores.get(i), estiloFecha, estiloMonto);
                }
            }

            // 4. Ancho de columnas segun el contenido y encabezado siempre visible
            for (int i = 0; i < columnas.size(); i++) {
                hoja.autoSizeColumn(i);
            }
            hoja.createFreezePane(0, FILA_ENCABEZADOS + 1);

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo generar el reporte Excel", ex);
        }
    }

    /** Escribe un valor en la celda segun su tipo. Si es null, la celda queda vacia. */
    private static void escribir(Cell celda, Object valor, CellStyle estiloFecha, CellStyle estiloMonto) {
        if (valor instanceof LocalDate fecha) {
            celda.setCellValue(fecha);
            celda.setCellStyle(estiloFecha);
        } else if (valor instanceof BigDecimal monto) {
            celda.setCellValue(monto.doubleValue());
            celda.setCellStyle(estiloMonto);
        } else if (valor instanceof Number numero) {
            celda.setCellValue(numero.doubleValue());
        } else if (valor != null) {
            celda.setCellValue(valor.toString());
        }
    }

    private static CellStyle estiloTitulo(Workbook libro) {
        Font fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 14);
        CellStyle estilo = libro.createCellStyle();
        estilo.setFont(fuente);
        return estilo;
    }

    private static CellStyle estiloEncabezado(Workbook libro) {
        Font fuente = libro.createFont();
        fuente.setBold(true);
        CellStyle estilo = libro.createCellStyle();
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setBorderBottom(BorderStyle.THIN);
        return estilo;
    }

    private static CellStyle estiloConFormato(Workbook libro, String formato) {
        CellStyle estilo = libro.createCellStyle();
        estilo.setDataFormat(libro.createDataFormat().getFormat(formato));
        return estilo;
    }
}
