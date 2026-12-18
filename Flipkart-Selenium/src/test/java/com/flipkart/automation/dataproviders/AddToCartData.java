package com.flipkart.automation.dataproviders;

import java.util.Map;

/** One row of the AddToCart sheet. */
public record AddToCartData(String testCaseId, String scenario, String searchKeyword, String productKeyword,
        String storage, int quantity, int expectedCartQuantity, boolean execute) {

    static AddToCartData from(Map<String, String> row) {
        return new AddToCartData(
                required(row, "TestCaseID"),
                required(row, "TestScenario"),
                required(row, "SearchKeyword"),
                required(row, "ExpectedProductKeyword"),
                required(row, "Storage"),
                requiredInt(row, "Quantity"),
                requiredInt(row, "ExpectedCartQuantity"),
                isExecutable(row));
    }

    /** TestNG and the Extent report show this text as the test parameter. */
    @Override
    public String toString() {
        return testCaseId + " - " + scenario;
    }

    private static String required(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing column or value '" + column + "' in test data row " + row);
        }
        return value;
    }

    private static boolean isExecutable(Map<String, String> row) {
        String execute = required(row, "Execute");
        if (!execute.equalsIgnoreCase("Y") && !execute.equalsIgnoreCase("N")) {
            throw new IllegalArgumentException("Execute must be Y or N in test data row " + row);
        }
        return execute.equalsIgnoreCase("Y");
    }

    private static int requiredInt(Map<String, String> row, String column) {
        String value = required(row, column);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + column + "' must be a whole number but was: " + value, e);
        }
    }
}
