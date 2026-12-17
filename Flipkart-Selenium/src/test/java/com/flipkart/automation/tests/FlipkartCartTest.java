package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.pages.FlipkartCartPage;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/** Every test uses a new guest session, so each one starts with an empty cart and adds its own product. */
public class FlipkartCartTest extends BaseTest {

    private final String productName = ConfigReader.get("product.name");

    @Test(description = "TC05 - Add a product to cart", groups = {"smoke", "regression"})
    public void verifyAddToCart() {
        FlipkartProductPage productPage = openProduct();
        Assert.assertEquals(productPage.getCartCount(), 0, "Cart should be empty in a new session");

        step("Add the product to the cart");
        productPage.addToCart();

        step("Verify the cart badge shows one item");
        Assert.assertEquals(productPage.getCartCount(), 1, "Unexpected cart badge count");
    }

    @Test(description = "TC06 - Verify the selected product in the cart", groups = "regression")
    public void verifyProductInCart() {
        FlipkartProductPage productPage = openProduct();
        int productPrice = productPage.getProductPrice();

        step("Add the product and open the cart");
        FlipkartCartPage cartPage = productPage.addToCart().goToCart();

        step("Verify product name, quantity and price (Rs. " + productPrice + ")");
        Assert.assertTrue(cartPage.containsProduct(productName), "Product is missing from the cart");
        Assert.assertEquals(cartPage.getQuantity(productName), 1, "Unexpected quantity");
        Assert.assertEquals(cartPage.getProductPrice(productName), productPrice, "Cart price differs");
    }

    @Test(description = "TC07 - Update product quantity where supported", groups = "regression")
    public void verifyQuantityUpdate() {
        int quantity = ConfigReader.getInt("cart.updatedQuantity");
        FlipkartCartPage cartPage = openCartWithProduct();
        int unitPrice = cartPage.getProductPrice(productName);

        step("Change the quantity to " + quantity);
        if (!cartPage.updateQuantity(productName, quantity)) {
            throw new SkipException("Flipkart does not offer quantity " + quantity + " for this product");
        }

        step("Verify the quantity and the recalculated price");
        Assert.assertEquals(cartPage.getQuantity(productName), quantity, "Quantity was not updated");
        Assert.assertEquals(cartPage.getProductPrice(productName), unitPrice * quantity,
                "Line price was not recalculated");
    }

    @Test(description = "TC08 - Remove a product from the cart", groups = "regression")
    public void verifyProductRemoval() {
        FlipkartCartPage cartPage = openCartWithProduct();

        step("Remove the product");
        cartPage.removeProduct(productName);

        step("Verify the cart is empty");
        Assert.assertTrue(cartPage.isEmpty(), "Cart is not empty after removing the product");
    }

    private FlipkartProductPage openProduct() {
        step("Search for and open '" + productName + "'");
        return new FlipkartHomePage(driver()).open()
                .searchFor(ConfigReader.get("product.searchTerm"))
                .selectProductByName(productName);
    }

    private FlipkartCartPage openCartWithProduct() {
        FlipkartProductPage productPage = openProduct();
        step("Add the product and open the cart");
        return productPage.addToCart().goToCart();
    }
}
