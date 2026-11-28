
package com.Utils.DriverUtils;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

public class BrowserFactory {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(BrowserFactory.class);

    private static final Duration PAGE_LOAD_TIMEOUT =
            Duration.ofSeconds(30);

    private static final Duration SCRIPT_TIMEOUT =
            Duration.ofSeconds(30);

    private BrowserFactory() {
        // Prevent instantiation
    }

    public static WebDriver createDriver(String browserName, boolean headless) {

        BrowserType browserType = BrowserType.browserType(browserName);

        String remoteUrl = System.getenv("SELENIUM_REMOTE_URL");

        LOGGER.info("Initialising {} browser (headless={})",
                browserType, headless);

        WebDriver driver;

        if (remoteUrl != null && !remoteUrl.isBlank()) {

            LOGGER.info("Executing browser using RemoteWebDriver: {}",
                    remoteUrl);

            driver = createRemoteDriver(browserType, headless, remoteUrl);

        } else {

            LOGGER.info("Executing browser using local WebDriver");

            driver = switch (browserType) {
                case EDGE -> new EdgeDriver(getEdgeOptions(headless));
                case CHROME -> new ChromeDriver(getChromeOptions(headless));
                case FIREFOX -> new FirefoxDriver(getFirefoxOptions(headless));
            };
        }

        configureDriver(driver, headless);

        return driver;
    }

    private static WebDriver createRemoteDriver(
            BrowserType browserType,
            boolean headless,
            String remoteUrl) {

        try {
            return switch (browserType) {
                case CHROME -> new RemoteWebDriver(
                        URI.create(remoteUrl).toURL(),
                        getChromeOptions(headless));

                case EDGE -> new RemoteWebDriver(
                        URI.create(remoteUrl).toURL(),
                        getEdgeOptions(headless));

                case FIREFOX -> new RemoteWebDriver(
                        URI.create(remoteUrl).toURL(),
                        getFirefoxOptions(headless));
            };

        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(
                    "Invalid Selenium remote URL: " + remoteUrl, e);
        }
    }

    private static void configureDriver(WebDriver driver, boolean headless) {

        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
        driver.manage().timeouts().scriptTimeout(SCRIPT_TIMEOUT);

        // Keep implicit wait at 0 and use explicit waits in Page Objects
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);

        if (!headless) {
            driver.manage().window().maximize();
        }
    }

    private static ChromeOptions getChromeOptions(boolean headless) {

        ChromeOptions options = new ChromeOptions();

        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-infobars");
        options.addArguments("--remote-allow-origins=*");

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        return options;
    }

    private static FirefoxOptions getFirefoxOptions(boolean headless) {

        FirefoxOptions options = new FirefoxOptions();

        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);

        if (headless) {
            options.addArguments("-headless");
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }

        return options;
    }

    private static EdgeOptions getEdgeOptions(boolean headless) {

        EdgeOptions options = new EdgeOptions();

        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--disable-notifications");

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        return options;
    }
}
