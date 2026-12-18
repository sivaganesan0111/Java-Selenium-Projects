package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** OrangeHRM side menu, used after login to move from the Dashboard to other modules. */
public class OrangeHRMDashboardPage extends BasePage {

    private static final By RECRUITMENT_MENU =
            By.xpath("//nav[@aria-label='Sidepanel']//a[contains(@class,'oxd-main-menu-item')][normalize-space()='Recruitment']");

    public OrangeHRMDashboardPage(WebDriver driver) {
        super(driver);
    }

    /** Opens Recruitment from the side menu and waits for its candidate records to load. */
    public OrangeHRMRecruitmentPage openRecruitment() {
        log.info("Open the Recruitment module");
        click(RECRUITMENT_MENU);
        OrangeHRMRecruitmentPage recruitment = new OrangeHRMRecruitmentPage(driver);
        recruitment.waitForLoad();
        return recruitment;
    }
}
