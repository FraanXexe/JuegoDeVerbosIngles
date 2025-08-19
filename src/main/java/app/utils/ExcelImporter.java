package app.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class ExcelImporter {

    public static void importar(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // Primera hoja

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Saltar encabezado

                String infinitive = getCellValue(row.getCell(0));
                String simplePast = getCellValue(row.getCell(1));
                String pastParticiple = getCellValue(row.getCell(2));
                String spanish = getCellValue(row.getCell(3));
                String pronInf = getCellValue(row.getCell(4));
                String pronPast = getCellValue(row.getCell(5));
                String pronPart = getCellValue(row.getCell(6));

                // Aquí conectas con tu clase de guardado
                System.out.println("Importado: " +
                        infinitive + ", " +
                        simplePast + ", " +
                        pastParticiple + ", " +
                        spanish + ", " +
                        pronInf + ", " +
                        pronPast + ", " +
                        pronPart
                );
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
