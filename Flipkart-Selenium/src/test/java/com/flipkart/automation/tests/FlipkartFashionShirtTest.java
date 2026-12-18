package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.pages.FlipkartFashionListingPage;
import com.flipkart.automation.pages.FlipkartFashionPage;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import java.util.Locale;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Navigates Fashion > Shirts & Tees > Men and adds the configured shirt, in the configured size, to the cart. */
public class FlipkartFashionShirtTest extends BaseTest {

    private static final String GENDER = "Men";

    @Test(description = "TC_FLIPKART_FASHION_SHIRT_001 - Add a men's shirt in size XL to the cart from Fashion",
            groups = "regression")
    public void verifyMenShirtAddToCart() {
        String productName = ConfigReader.get("fashion.productName");
        String size = ConfigReader.get("fashion.size");

        step("Open Flipkart and navigate to Fashion");
        FlipkartFashionPage fashionPage = new FlipkartHomePage(driver()).open().openFashion();
        Assert.assertTrue(fashionPage.isShirtsAndTeesDisplayed(), "Fashion store does not show Shirts & Tees");
        attachScreenshot("Fashion_Category");

        step("Select Shirts & Tees");
        FlipkartFashionListingPage listing = fashionPage.openShirtsAndTees();
        Assert.assertTrue(listing.isShirtsAndTeesCategory(), "Shirts & Tees listing is not displayed");

        step("Set the Gender filter to " + GENDER);
        listing.selectGender(GENDER);
        Assert.assertTrue(listing.isFilterApplied(GENDER), "Gender filter '" + GENDER + "' is not applied");
        attachScreenshot("Men_Filter_Applied");

        step("Find the product: " + productName);
        int maxPages = ConfigReader.getInt("search.maxPages");
        int page = 1;
        while (!listing.isProductListed(productName) && page < maxPages && listing.goToNextPage()) {
            page++;
            step("Not listed yet, checking listing page " + page);
        }
        Assert.assertTrue(listing.isProductListed(productName), "Product unavailable: '" + productName
                + "' is not listed in the first " + page + " page(s) of Men's Shirts & Tees");

        step("Open the product details page");
        FlipkartProductPage productPage = listing.selectProduct(productName);
        String heading = productPage.getProductName();
        step("Product opened: " + heading);
        Assert.assertTrue(heading.toLowerCase(Locale.ROOT).contains(productName.toLowerCase(Locale.ROOT)),
                "Wrong product opened: " + heading);
        attachScreenshot("Product_Details");

        step("Select size " + size);
        Assert.assertTrue(productPage.hasSize(size), "Size " + size + " is not offered for '" + heading + "'");
        productPage.selectSize(size);
        Assert.assertEquals(productPage.getSelectedSize(), size, "Unexpected selected size");
        attachScreenshot("Size_" + size + "_Selected");

        step("Add the product to the cart");
        int cartCount = productPage.getCartCount();
        productPage.addSelectedSizeToCart();
        Assert.assertEquals(productPage.getCartCount(), cartCount + 1, "Cart badge did not increase");
        Assert.assertTrue(productPage.isGoToCartDisplayed(), "'Go to cart' is not shown after adding the product");
        step("Added to cart: " + heading + ", size " + size);
        attachScreenshot("Product_Added_To_Cart");
    }
}
