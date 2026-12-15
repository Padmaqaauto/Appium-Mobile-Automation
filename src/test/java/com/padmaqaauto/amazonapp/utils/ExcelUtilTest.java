package com.padmaqaauto.amazonapp.utils;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.OutputStream;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ExcelUtilTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void readsOneBasedExcelCoordinates() throws Exception {
        Path workbookPath = createWorkbook();

        try (ExcelUtil excel = new ExcelUtil(workbookPath)) {
            assertEquals("user@example.test", excel.getData("Data", 1, 1));
            assertEquals(" dummy-password ", excel.getData("Data", 1, 2));
            assertEquals(2, excel.getRowCount("Data"));
        }
    }

    @Test
    public void reportsMissingSheetAndBlankCells() throws Exception {
        Path workbookPath = createWorkbook();

        try (ExcelUtil excel = new ExcelUtil(workbookPath)) {
            IllegalStateException missingSheet = assertThrows(
                    IllegalStateException.class,
                    () -> excel.getData("Missing", 1, 1));
            assertTrue(missingSheet.getMessage().contains("Missing"));

            IllegalStateException blankCell = assertThrows(
                    IllegalStateException.class,
                    () -> excel.getData("Data", 2, 1));
            assertTrue(blankCell.getMessage().contains("blank"));

            IllegalStateException missingRow = assertThrows(
                    IllegalStateException.class,
                    () -> excel.getData("Data", 3, 1));
            assertTrue(missingRow.getMessage().contains("row 3"));
        }
    }

    private Path createWorkbook() throws Exception {
        Path path = temporaryFolder.newFile("test-data.xlsx").toPath();
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream output = java.nio.file.Files.newOutputStream(path)) {
            Row row = workbook.createSheet("Data").createRow(0);
            row.createCell(0).setCellValue("user@example.test");
            row.createCell(1).setCellValue(" dummy-password ");
            workbook.getSheet("Data").createRow(1).createCell(0);
            workbook.write(output);
        }
        return path;
    }
}
