package demo.wrappers;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class Wrappers {
    private WebDriver driver;
    private WebDriverWait wait;
    private final Duration DEFAULT_WAIT = Duration.ofSeconds(15);

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_WAIT);
    }

    // Wait until visible and return element
    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void click(By locator) {
        WebElement el = waitForVisible(locator);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    public void jsClick(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        } catch (Exception ignored) {}
    }

    public void sendKeys(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    public String getText(By locator) {
        try {
            return waitForVisible(locator).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public List<WebElement> findElements(By locator) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        return driver.findElements(locator);
    }

    public void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", el);
    }

    public void scrollRightOnCarousel(WebElement carouselContainer) {
        // try to scroll the container to its scrollWidth (extreme right)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollLeft = arguments[0].scrollWidth", carouselContainer);
    }

    public void scrollWindowBy(int x, int y) {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    public void moveToElement(WebElement el) {
        try {
            new Actions(driver).moveToElement(el).perform();
        } catch (Exception ignored) {}
    }

    // Parse common view count strings like "1.2K", "3,456", "1.4M", "1.2 crore", "10 Cr", etc.
    public static long parseViewCount(String raw) {
        if (raw == null) return 0L;
        raw = raw.trim().toLowerCase().replaceAll(",", "").replaceAll("\\s+", " ");

        try {
            // direct numeric
            if (raw.matches("^\\d+$")) {
                return Long.parseLong(raw);
            }

            // patterns
            if (raw.endsWith("k")) {
                double v = Double.parseDouble(raw.replace("k", ""));
                return (long) (v * 1_000);
            }
            if (raw.endsWith("m")) {
                double v = Double.parseDouble(raw.replace("m", ""));
                return (long) (v * 1_000_000);
            }
            if (raw.endsWith("b")) {
                double v = Double.parseDouble(raw.replace("b", ""));
                return (long) (v * 1_000_000_000);
            }
            // common words
            if (raw.contains("lakh") || raw.contains("lacs")) {
                double v = Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                return (long) (v * 100_000);
            }
            if (raw.contains("crore") || raw.contains("cr")) {
                double v = Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                return (long) (v * 10_000_000);
            }

            // fallback: attempt to extract numeric and return it
            String num = raw.replaceAll("[^0-9.]", "");
            if (!num.isEmpty()) {
                double v = Double.parseDouble(num);
                return (long) v;
            }
        } catch (Exception e) {
            // ignore
        }
        return 0L;
    }
}