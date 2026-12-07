

package com.moglix.automation;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MoglixAutomation {

    public static void main(String[] args) throws Exception {

        // Setup ChromeDriver
        WebDriverManager.chromedriver().setup();

        // Mobile device metrics
        Map<String, Object> deviceMetrics = new HashMap<>();
        deviceMetrics.put("width", 390);
        deviceMetrics.put("height", 844);
        deviceMetrics.put("pixelRatio", 3.0);

        // Mobile emulation
        Map<String, Object> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceMetrics", deviceMetrics);

        mobileEmulation.put("userAgent",
                "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) " +
                        "AppleWebKit/605.1.15 (KHTML, like Gecko) " +
                        "Version/17.0 Mobile/15E148 Safari/604.1");

        // Location permission settings
        Map<String, Object> prefs = new HashMap<>();

        // 1 = Allow location
        // 2 = Block location
        prefs.put(
                "profile.default_content_setting_values.geolocation",
                1
        );

        // Chrome options
        ChromeOptions options = new ChromeOptions();

        options.setExperimentalOption("mobileEmulation", mobileEmulation);
        options.setExperimentalOption("prefs", prefs);

        options.addArguments("window-size=390,844");

        // Launch Chrome
        ChromeDriver driver = new ChromeDriver(options);

        // Grant location permission via CDP. The `prefs` geolocation=1
        // setting above wasn't enough by itself to suppress the native
        // popup on this Chrome version, so this is still needed. Only
        // Browser.grantPermissions is used here (not also
        // Emulation.setGeolocationOverride) — using both together was
        // crashing the browser window on this Chrome 158 build; testing
        // whether this one call alone is stable.
        Map<String, Object> permissions = new HashMap<>();
        permissions.put("origin", "https://www.moglix.com");
        permissions.put("permissions", java.util.Arrays.asList("geolocation"));
        driver.executeCdpCommand("Browser.grantPermissions", permissions);

        // Open Moglix
        driver.get("https://www.moglix.com");

        // 25s instead of 10s: each run launches a brand-new Chrome profile
        // with an empty cache, so first-load hydration of this Angular app
        // can take noticeably longer and more variably than on a warm browser.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

        // Popups are optional, so give them a short wait each instead of the
        // full 25s — otherwise every run pays up to 50s just for two popups
        // that may never appear.
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));

        // Close the "Pincode Unlocks Deals & Delivery" popup if it appears,
        // otherwise it sits on top of the page and blocks the login click.
        try {
            shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("i.close-icon")))
                    .click();
        } catch (Exception e) {
            // popup did not show this time — nothing to close
        }

        // Close the "Start Earning Rewards Today" signup nudge if it appears.
        // Scoped to #noNudge since icon-circle-delete is reused by other
        // popups too (e.g. the pincode one above).
        try {
            shortWait.until(ExpectedConditions.elementToBeClickable(
                            By.cssSelector("#noNudge i.icon-circle-delete")))
                    .click();
        } catch (Exception e) {
            // nudge did not show this time — nothing to close
        }

        // Click the "LOGIN" pill button in the header to open the
        // "Login or Sign Up" modal.
        //
        // Note: in the real mobile/PWA layout (390px device width) the
        // header shows a "LOGIN" span, not the "Login Now" <p> used by the
        // desktop layout — confirmed via a debug screenshot + page source
        // dump of this exact run.
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("span.login-txt")));
        try {
            loginButton.click();
        } catch (ElementClickInterceptedException e) {
            // The signup nudge can pop up later than our shortWait above
            // and sit on top of the header as an overlay. If the click gets
            // intercepted, try closing the nudge now and click again.
            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(
                                By.cssSelector("#noNudge i.icon-circle-delete")))
                        .click();
            } catch (Exception ignored) {
                // nothing to close — fall through and retry the click anyway
            }
            loginButton.click();
        }

        // Fill in the mobile number and continue, on whatever page/modal
        // the login click lands on (confirmed to navigate to
        // https://www.moglix.com/login).
        //
        // The field has no placeholder attribute — "Enter Mobile Number" is
        // a separate floating <span class="label">, not part of the input.
        // The real input is: <input type="tel" formcontrolname="phone" ...>
        // — confirmed via a page-source dump of this exact login page.
        WebElement mobileNumberInput = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("input[formcontrolname='phone']")));
        mobileNumberInput.sendKeys("7839328783");

        WebElement continueButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='CONTINUE']")));
        continueButton.click();

        // On the OTP page (moglix.com/otp), click "SIGN-IN WITH PASSWORD"
        // instead of entering the OTP. Note: its class "secondry-full-btn"
        // is reused by other buttons too (e.g. "CONTINUE WITH EMAIL-ID" on
        // the previous page), so match by its visible text instead.
        WebElement signInWithPasswordButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='SIGN-IN WITH PASSWORD']")));
        signInWithPasswordButton.click();
        // Fill in the mobile number and continue, on whatever page/modal
        // the login click lands on (confirmed to navigate to
        // https://www.moglix.com/login).
        //
        // The field has no placeholder attribute — "Enter Mobile Number" is
        // a separate floating <span class="label">, not part of the input.
        // The real input is: <input type="tel" formcontrolname="phone" ...>
        // — confirmed via a page-source dump of this exact login page.
        WebElement passwordInput = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("input[type='password']")));

        passwordInput.sendKeys("1234567890");

         continueButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='CONTINUE']")));

        continueButton.click();
            // risht rahuwawanhshi
        //1234567890

        // Automation steps will go here

    }
}

