package com.flipkart.automation.dataproviders;

import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.utilities.ExcelUtils;
import org.testng.annotations.DataProvider;

/** Supplies Excel rows to the data-driven tests. */
public class TestDataProvider {

    private static final String WORKBOOK = "testdata/FlipkartTestData.xlsx";

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return rows("SearchTerms", "searchTerm", "expectedKeyword");
    }

    @DataProvider(name = "storageDevices")
    public Object[][] storageDevices() {
        return rows("StorageDevices", "searchTerm", "productName");
    }

    /** Supplies every row. The test itself skips rows marked {@code Execute = N}, so that they are reported. */
    @DataProvider(name = "addToCart")
    public Object[][] addToCart() {
        return new ExcelUtils(ConfigReader.get("testdata.addToCart")).readSheet("AddToCart").stream()
                .map(row -> new Object[] {AddToCartData.from(row)})
                .toArray(Object[][]::new);
    }

    private Object[][] rows(String sheet, String firstColumn, String secondColumn) {
        return new ExcelUtils(WORKBOOK).readSheet(sheet).stream()
                .map(row -> new Object[] {row.get(firstColumn), row.get(secondColumn)})
                .toArray(Object[][]::new);
    }
}
