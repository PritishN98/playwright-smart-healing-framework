package tests;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import healing.SmartLocator;
import healing.TriageBundleWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SelfHealingLocatorTest {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private List<String> consoleErrors;
    private List<String> failedRequests;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @BeforeMethod
    public void createContext() {
        context = browser.newContext();
        page = context.newPage();
        consoleErrors = new ArrayList<>();
        failedRequests = new ArrayList<>();
        page.onConsoleMessage(msg -> {
            if ("error".equals(msg.type())) {
                consoleErrors.add(msg.text());
            }
        });
        page.onResponse(res -> {
            if (res.status() >= 400) {
                failedRequests.add(res.status() + " " + res.url());
            }
        });
    }

    @Test
    public void healsBrokenPrimarySelectorViaSemanticFallback() throws Exception {
        page.navigate("https://www.saucedemo.com/");
        page.evaluate("() => { document.querySelector('#login-button').id = 'login-btn-v2'; }");

        SmartLocator loginButton = new SmartLocator(
                page,
                "Login Button",
                "#login-button",
                List.of("[data-test='login-button']", "input[type='submit'][value='Login']")
        );

        page.locator("#user-name").fill("standard_user");
        page.locator("#password").fill("secret_sauce");
        loginButton.resolve(1200).click();

        Assert.assertTrue(page.url().contains("inventory.html"));
        Assert.assertEquals(loginButton.getHealingEvents().size(), 1);
        Assert.assertTrue(loginButton.getHealingEvents().get(0).contains("[data-test='login-button']"));

        Path triageFile = TriageBundleWriter.writeDiagnostics(
                "healsBrokenPrimarySelector", page, consoleErrors, failedRequests, loginButton.getHealingEvents());
        Assert.assertTrue(Files.exists(triageFile));
    }

    @AfterMethod
    public void closeContext() {
        if (context != null) {
            context.close();
        }
    }

    @AfterClass
    public void teardown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
