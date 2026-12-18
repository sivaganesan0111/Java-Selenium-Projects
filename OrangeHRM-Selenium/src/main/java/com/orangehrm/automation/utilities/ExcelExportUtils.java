package com.orangehrm.automation.utilities;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Writes tables to .xlsx files outside the classpath and reads them back for validation.
 * {@link ExcelUtils} remains the reader of classpath test data.
 */
public final class ExcelExportUtils {

    private static final Logger LOG = LogManager.getLogger(ExcelExportUtils.class);
    /** Extra width after auto-sizing, in 1/256 of a character, so text does not touch the border. */
    private static final int COLUMN_PADDING = 2 * 256;
    private static final int MAX_COLUMN_WIDTH = 255 * 256;

    private ExcelExportUtils() {
    }

    /** The current user's Downloads folder, created when it does not exist. */
    public static Path downloadsDirectory() {
        Path downloads = Path.of(System.getProperty("user.home") + File.separator + "Downloads");
        try {
            Files.createDirectories(downloads);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to create the Downloads folder " + downloads, e);
        }
        return downloads;
    }

    /**
     * Writes the table to one sheet: bold, bordered headers in row 1 and the rows below. The workbook is
     * written to a temporary file first and then moved over {@code file}, so an existing file is replaced
     * only by a complete workbook. Fails with a clear message when the existing file is locked, for
     * example because it is open in Excel.
     *
     * @return the absolute path of the written file
     */
    public static Path writeTable(Path file, String sheetName, TableData table) {
        Path target = file.toAbsolutePath();
        Path directory = target.getParent();
        Path temporary = null;
        try {
            Files.createDirectories(directory);
            if (Files.exists(target)) {
                LOG.info("Replacing existing workbook {}", target);
            }
            temporary = Files.createTempFile(directory, "export_", ".xlsx.tmp");
            try (Workbook workbook = new XSSFWorkbook(); OutputStream output = Files.newOutputStream(temporary)) {
                fillSheet(workbook, sheetName, table);
                workbook.write(output);
            }
            moveIntoPlace(temporary, target);
            LOG.info("Wrote {} data rows and {} columns to sheet '{}' of {}",
                    table.rowCount(), table.headers().size(), sheetName, target);
            return target;
        } catch (FileSystemException e) {
            throw new UncheckedIOException("Unable to replace " + target
                    + ". Close the file if it is open in Excel, then run again.", e);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to write workbook " + target, e);
        } finally {
            deleteQuietly(temporary);
        }
    }

    /** Names of all sheets in the workbook, in order. */
    public static List<String> readSheetNames(Path file) {
        try (Workbook workbook = WorkbookFactory.create(file.toFile(), null, true)) {
            List<String> names = new ArrayList<>();
            workbook.forEach(sheet -> names.add(sheet.getSheetName()));
            return names;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to open workbook " + file, e);
        }
    }

    /** Reads a sheet written by {@link #writeTable}: row 1 is the header, every later row is data. */
    public static TableData readTable(Path file, String sheetName) {
        try (Workbook workbook = WorkbookFactory.create(file.toFile(), null, true)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + file);
            }
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' has no header row");
            }
            DataFormatter formatter = new DataFormatter();
            int columnCount = headerRow.getLastCellNum();
            List<String> headers = readRow(headerRow, columnCount, formatter);
            List<List<String>> rows = new ArrayList<>();
            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                rows.add(readRow(sheet.getRow(index), columnCount, formatter));
            }
            return new TableData(headers, rows);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read workbook " + file, e);
        }
    }

    private static void fillSheet(Workbook workbook, String sheetName, TableData table) {
        int columnCount = table.headers().size();
        if (table.rowCount() + 1 > SpreadsheetVersion.EXCEL2007.getMaxRows()) {
            throw new IllegalArgumentException(table.rowCount() + " rows do not fit in one sheet");
        }
        Sheet sheet = workbook.createSheet(sheetName);
        CellStyle headerStyle = headerStyle(workbook);
        CellStyle dataStyle = borderedStyle(workbook);

        writeRow(sheet.createRow(0), table.headers(), columnCount, headerStyle);
        int rowIndex = 1;
        for (List<String> values : table.rows()) {
            writeRow(sheet.createRow(rowIndex++), values, columnCount, dataStyle);
        }
        sheet.createFreezePane(0, 1);
        for (int column = 0; column < columnCount; column++) {
            sheet.autoSizeColumn(column);
            sheet.setColumnWidth(column, Math.min(sheet.getColumnWidth(column) + COLUMN_PADDING, MAX_COLUMN_WIDTH));
        }
    }

    /** Writes exactly {@code columnCount} cells, using an empty string for missing or null values. */
    private static void writeRow(Row row, List<String> values, int columnCount, CellStyle style) {
        for (int column = 0; column < columnCount; column++) {
            String value = column < values.size() ? values.get(column) : null;
            var cell = row.createCell(column);
            cell.setCellValue(value == null ? "" : value);
            cell.setCellStyle(style);
        }
    }

    private static List<String> readRow(Row row, int columnCount, DataFormatter formatter) {
        List<String> values = new ArrayList<>();
        for (int column = 0; column < columnCount; column++) {
            values.add(row == null ? "" : formatter.formatCellValue(row.getCell(column)).trim());
        }
        return values;
    }

    private static CellStyle headerStyle(Workbook workbook) {
        CellStyle style = borderedStyle(workbook);
        Font bold = workbook.createFont();
        bold.setBold(true);
        style.setFont(bold);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle borderedStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static void moveIntoPlace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteQuietly(Path file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            LOG.warn("Unable to delete temporary file {}", file, e);
        }
    }
}
