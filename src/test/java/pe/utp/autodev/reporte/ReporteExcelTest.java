package pe.utp.autodev.reporte;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

/** Pruebas del reporte Excel: se crea el archivo y se vuelve a abrir con POI para revisarlo. */
class ReporteExcelTest {

    private static Sheet abrir(byte[] excel) throws IOException {
        XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(excel));
        return libro.getSheetAt(0);
    }

    @Test
    void tieneTituloEncabezadosYUnaFilaPorRegistro() throws IOException {
        byte[] excel = ReporteExcel.crear("Licencias", List.of("RUC", "Fin", "Monto", "Días"), List.of(
                List.of("20512345678", LocalDate.of(2027, 2, 15), new BigDecimal("1200.00"), 76L),
                List.of("10428917355", LocalDate.of(2026, 9, 1), new BigDecimal("700.50"), -91L)));

        Sheet hoja = abrir(excel);

        assertEquals("Licencias", hoja.getRow(0).getCell(0).getStringCellValue());
        assertEquals("RUC", hoja.getRow(3).getCell(0).getStringCellValue());
        assertEquals("Días", hoja.getRow(3).getCell(3).getStringCellValue());
        assertEquals(5, hoja.getLastRowNum());

        Row primera = hoja.getRow(4);
        assertEquals("20512345678", primera.getCell(0).getStringCellValue());
        assertEquals(LocalDate.of(2027, 2, 15), primera.getCell(1).getLocalDateTimeCellValue().toLocalDate());
        assertEquals(1200.0, primera.getCell(2).getNumericCellValue(), 0.001);
        assertEquals(-91, hoja.getRow(5).getCell(3).getNumericCellValue(), 0.001);
    }

    @Test
    void sinRegistrosSoloQuedanTituloYEncabezados() throws IOException {
        Sheet hoja = abrir(ReporteExcel.crear("Vacío", List.of("RUC"), List.of()));
        assertEquals(3, hoja.getLastRowNum());
    }

    @Test
    void unValorNuloQuedaComoCeldaVacia() throws IOException {
        List<List<Object>> filas = List.of(Arrays.asList("20512345678", null));

        Row fila = abrir(ReporteExcel.crear("Clientes", List.of("RUC", "Teléfono"), filas)).getRow(4);

        assertEquals(CellType.BLANK, fila.getCell(1).getCellType());
    }
}
