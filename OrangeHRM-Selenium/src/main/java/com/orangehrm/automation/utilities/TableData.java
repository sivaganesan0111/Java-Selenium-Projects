package com.orangehrm.automation.utilities;

import java.util.List;

/**
 * A table read from the browser or from a workbook: column headers and the rows below them, in order.
 * Each row holds one value per header.
 */
public record TableData(List<String> headers, List<List<String>> rows) {

    public TableData {
        headers = List.copyOf(headers);
        rows = rows.stream().map(List::copyOf).toList();
    }

    public int rowCount() {
        return rows.size();
    }
}
