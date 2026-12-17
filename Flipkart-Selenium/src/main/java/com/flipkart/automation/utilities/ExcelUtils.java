package com.flipkart.automation.utilities;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/** Reads tabular test data from an Excel workbook on the classpath. */
public class ExcelUtils {

    private final String resourcePath;

    public ExcelUtils(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    /**
     * Reads a sheet whose first row holds the column names. Each following row becomes a map of column
     * name to displayed cell text. Empty cells become empty strings and completely blank rows are skipped.
     */
    public List<Map<String, String>> readSheet(String sheetName) {
        try (InputStream input = openResource(); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + resourcePath);
            }
            Row header = sheet.getRow(0);
            if (header == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' has no header row");
            }
            DataFormatter formatter = new DataFormatter();
            formatter.setUseCachedValuesForFormulaCells(true);
            List<Map<String, String>> rows = new ArrayList<>();
            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Map<String, String> values = readRow(header, sheet.getRow(index), formatter);
                if (values.values().stream().anyMatch(value -> !value.isEmpty())) {
                    rows.add(values);
                }
            }
            return rows;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read " + resourcePath, e);
        }
    }

    private Map<String, String> readRow(Row header, Row row, DataFormatter formatter) {
        Map<String, String> values = new LinkedHashMap<>();
        for (int column = 0; column < header.getLastCellNum(); column++) {
            String name = formatter.formatCellValue(header.getCell(column)).trim();
            if (!name.isEmpty()) {
                values.put(name, row == null ? "" : formatter.formatCellValue(row.getCell(column)).trim());
            }
        }
        return values;
    }

    private InputStream openResource() throws FileNotFoundException {
        InputStream input = ExcelUtils.class.getClassLoader().getResourceAsStream(resourcePath);
        if (input == null) {
            throw new FileNotFoundException(resourcePath + " was not found on the classpath");
        }
        return input;
    }
}
