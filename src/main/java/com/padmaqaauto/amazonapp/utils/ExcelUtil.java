package com.padmaqaauto.amazonapp.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class ExcelUtil implements AutoCloseable {
    private final Path filePath;
    private final Workbook workbook;
    private final DataFormatter dataFormatter = new DataFormatter();

    public ExcelUtil(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "Excel test data path must not be null")
                .toAbsolutePath()
                .normalize();
        if (!Files.isRegularFile(this.filePath)) {
            throw new IllegalArgumentException("Excel test data file does not exist: " + this.filePath);
        }

        try (InputStream input = Files.newInputStream(this.filePath)) {
            workbook = WorkbookFactory.create(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to open Excel test data file: " + this.filePath, e);
        }
    }

    public String getData(String sheetName, int excelRow, int excelColumn) {
        if (excelRow < 1 || excelColumn < 1) {
            throw new IllegalArgumentException("Excel row and column numbers must be one-based and positive");
        }

        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalStateException("Excel sheet '" + sheetName + "' is missing from " + filePath);
        }

        Row row = sheet.getRow(excelRow - 1);
        if (row == null) {
            throw new IllegalStateException(
                    "Excel row " + excelRow + " is missing from sheet '" + sheetName + "'");
        }

        Cell cell = row.getCell(excelColumn - 1, Row.MissingCellPolicy.RETURN_NULL_AND_BLANK);
        if (cell == null) {
            throw new IllegalStateException(
                    "Excel cell at row " + excelRow + ", column " + excelColumn
                            + " is missing from sheet '" + sheetName + "'");
        }

        String value = dataFormatter.formatCellValue(cell);
        if (value.isBlank()) {
            throw new IllegalStateException(
                    "Excel cell at row " + excelRow + ", column " + excelColumn
                            + " is blank in sheet '" + sheetName + "'");
        }
        return value;
    }

    public int getRowCount(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalStateException("Excel sheet '" + sheetName + "' is missing from " + filePath);
        }
        return sheet.getPhysicalNumberOfRows();
    }

    @Override
    public void close() throws IOException {
        workbook.close();
    }
}
