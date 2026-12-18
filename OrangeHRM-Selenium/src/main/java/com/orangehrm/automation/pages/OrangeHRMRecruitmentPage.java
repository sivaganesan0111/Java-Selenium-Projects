package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import com.orangehrm.automation.utilities.TableData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * OrangeHRM Recruitment candidates list. Reads the "Records Found" count and every row of the candidates
 * table across all pages. Columns are taken from the table header at run time, never from fixed positions.
 */
public class OrangeHRMRecruitmentPage extends BasePage {

    private static final String RECRUITMENT_PATH = "/recruitment/viewCandidates";
    private static final By RECRUITMENT_HEADING = By.xpath("//header//h6[normalize-space()='Recruitment']");
    private static final By RECORDS_FOUND_LABEL = By.xpath(
            "//span[contains(normalize-space(),'Records Found') or contains(normalize-space(),'Record Found')]");
    private static final By TABLE_LOADER = By.cssSelector(".oxd-table-loader, .oxd-loading-spinner");
    private static final By HEADER_CELLS = By.cssSelector(".oxd-table-header .oxd-table-th");
    private static final By BODY_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By ROW_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By SELECTED_PAGE =
            By.cssSelector("nav[aria-label='Pagination Navigation'] .oxd-pagination-page-item--page-selected");
    private static final By NEXT_PAGE_BUTTON =
            By.xpath("//nav[@aria-label='Pagination Navigation']//button[.//i[contains(@class,'bi-chevron-right')]]");

    private static final Pattern RECORD_COUNT = Pattern.compile("\\((\\d[\\d,]*)\\)\\s*Records?\\s+Found",
            Pattern.CASE_INSENSITIVE);
    /** Columns holding only controls, such as row checkboxes and action buttons, are not data. */
    private static final Set<String> NON_DATA_COLUMNS = Set.of("", "actions");

    public OrangeHRMRecruitmentPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the Recruitment heading, URL and a fully loaded candidates table. */
    public OrangeHRMRecruitmentPage waitForLoad() {
        waitUntilReady("OrangeHRM Recruitment candidates page", () -> isDisplayed(RECRUITMENT_HEADING)
                && getCurrentUrl().contains(RECRUITMENT_PATH));
        waitForTableToSettle();
        log.info("Recruitment page loaded: {}", getCurrentUrl());
        return this;
    }

    public boolean isRecruitmentHeadingDisplayed() {
        return isDisplayed(RECRUITMENT_HEADING);
    }

    /** Returns the number in "(57) Records Found", or 0 for "No Records Found". */
    public int getRecordsFoundCount() {
        String label = getText(RECORDS_FOUND_LABEL);
        Matcher matcher = RECORD_COUNT.matcher(label);
        int count;
        if (matcher.find()) {
            count = Integer.parseInt(matcher.group(1).replace(",", ""));
        } else if (label.toLowerCase(Locale.ROOT).contains("no records found")) {
            count = 0;
        } else {
            throw new IllegalStateException("Unrecognised records label: '" + label + "'");
        }
        log.info("Records Found label '{}' -> {}", label, count);
        return count;
    }

    /** Returns the data column headers as displayed, excluding the checkbox and Actions columns. */
    public List<String> getColumnHeaders() {
        return waits.until("candidates table headers", d -> {
            List<String> headers = new ArrayList<>();
            for (WebElement cell : d.findElements(HEADER_CELLS)) {
                String header = normalize(cell.getText());
                if (!NON_DATA_COLUMNS.contains(header.toLowerCase(Locale.ROOT))) {
                    headers.add(header);
                }
            }
            return headers.isEmpty() ? null : headers;
        });
    }

    /**
     * Reads every record on every page: page 1 first, then Next until the Next button is no longer shown.
     * A page is never read twice, so pagination cannot add duplicates. Blank rows are skipped.
     */
    public TableData extractAllRecords() {
        waitForTableToSettle();
        List<String> headers = getColumnHeaders();
        log.info("Table columns: {}", headers);

        List<List<String>> allRows = new ArrayList<>();
        Set<Integer> processedPages = new HashSet<>();
        List<List<String>> previousPageRows = List.of();
        int page = getSelectedPageNumber();
        while (true) {
            if (!processedPages.add(page)) {
                throw new IllegalStateException("Pagination returned to page " + page + ", which was already read");
            }
            List<List<String>> pageRows = readCurrentPage(headers);
            if (!previousPageRows.isEmpty() && pageRows.equals(previousPageRows)) {
                throw new IllegalStateException("Page " + page + " shows the same rows as the previous page");
            }
            allRows.addAll(pageRows);
            log.info("Page {}: {} records extracted, {} in total", page, pageRows.size(), allRows.size());

            if (!isDisplayed(NEXT_PAGE_BUTTON)) {
                log.info("Page {} is the last page", page);
                break;
            }
            goToNextPage(page, pageRows);
            previousPageRows = pageRows;
            page++;
        }
        log.info("Extracted {} records from {} page(s)", allRows.size(), processedPages.size());
        return new TableData(headers, allRows);
    }

    /** Page number shown as selected in the pagination bar; 1 when there is only one page and no bar. */
    private int getSelectedPageNumber() {
        if (!isDisplayed(SELECTED_PAGE)) {
            return 1;
        }
        String text = getText(SELECTED_PAGE);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Unexpected selected page label: '" + text + "'", e);
        }
    }

    /**
     * Clicks Next and waits until the following page is selected, the loader is gone and different rows
     * are shown. Comparing rows guards against reading the previous page's rows before they are replaced.
     */
    private void goToNextPage(int currentPage, List<List<String>> currentRows) {
        int nextPage = currentPage + 1;
        log.info("Go to page {}", nextPage);
        scrollToElement(NEXT_PAGE_BUTTON);
        click(NEXT_PAGE_BUTTON);
        waits.until("page " + nextPage + " of the candidates table to load", d -> {
            if (getSelectedPageNumber() != nextPage || isDisplayed(TABLE_LOADER)
                    || d.findElements(BODY_ROWS).isEmpty()) {
                return false;
            }
            List<List<String>> rows = readRowsOnce(columnIndexes());
            return rows != null && !rows.equals(currentRows);
        });
    }

    /** Reads the rows of the current page, retrying while the table re-renders. */
    private List<List<String>> readCurrentPage(List<String> expectedHeaders) {
        return waits.until("rows of the candidates table", d -> {
            List<Integer> indexes = columnIndexes();
            if (indexes.size() != expectedHeaders.size()) {
                return null;
            }
            return readRowsOnce(indexes);
        });
    }

    /**
     * Reads data cells by the positions of the data columns in the header. Returns null when a row does not
     * yet match the header, and throws StaleElementReferenceException when the table re-renders mid-read;
     * callers run inside {@code waits.until}, which retries in both cases.
     */
    private List<List<String>> readRowsOnce(List<Integer> columnIndexes) {
        List<List<String>> rows = new ArrayList<>();
        int headerCount = driver.findElements(HEADER_CELLS).size();
        for (WebElement row : driver.findElements(BODY_ROWS)) {
            List<WebElement> cells = row.findElements(ROW_CELLS);
            if (cells.size() != headerCount) {
                log.debug("Row has {} cells but the header has {}; table still rendering", cells.size(), headerCount);
                return null;
            }
            List<String> values = new ArrayList<>();
            for (int index : columnIndexes) {
                values.add(normalize(cells.get(index).getText()));
            }
            if (values.stream().allMatch(String::isEmpty)) {
                log.warn("Skipping a blank row");
                continue;
            }
            rows.add(values);
        }
        return rows;
    }

    /** Positions of the data columns among all header cells. */
    private List<Integer> columnIndexes() {
        List<WebElement> cells = driver.findElements(HEADER_CELLS);
        List<Integer> indexes = new ArrayList<>();
        for (int index = 0; index < cells.size(); index++) {
            if (!NON_DATA_COLUMNS.contains(normalize(cells.get(index).getText()).toLowerCase(Locale.ROOT))) {
                indexes.add(index);
            }
        }
        return indexes;
    }

    /** Waits until the table has finished loading: no spinner, count shown, and rows present unless empty. */
    private void waitForTableToSettle() {
        waitUntilReady("candidates table to finish loading", () -> {
            if (isDisplayed(TABLE_LOADER) || !isDisplayed(RECORDS_FOUND_LABEL)) {
                return false;
            }
            boolean hasRows = !driver.findElements(BODY_ROWS).isEmpty();
            boolean emptyTable = getText(RECORDS_FOUND_LABEL).toLowerCase(Locale.ROOT).contains("no records found");
            return hasRows || emptyTable;
        });
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }
}
