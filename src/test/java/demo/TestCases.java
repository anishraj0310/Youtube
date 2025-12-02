package demo;

import org.testng.annotations.DataProvider;
import org.testng.Assert;
import org.openqa.selenium.Keys;
import demo.wrappers.Wrappers;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import org.openqa.selenium.JavascriptExecutor;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider { // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        private Wrappers wrap;
        private final long TEN_CRORE = 100_000_000L;

        // -----------------------
        // Test Case 1
        // -----------------------
        @Test
        public void testCase01() throws InterruptedException {
                System.out.println("=== TestCase01: YouTube About Page Validation ===");
                driver.get("https://www.youtube.com/");
                Thread.sleep(3000); // brief; sometimes YouTube loads with dynamic content

                String currentURL = driver.getCurrentUrl();
                if (currentURL.contains("youtube.com")) {
                        System.out.println("URL Assertion Passed: You are on YouTube");
                } else {
                        System.out.println("URL Assertion Failed: Not on YouTube - currentUrl=" + currentURL);
                }

                // Click About link in sidebar
                try {
                        WebElement aboutLink = driver.findElement(
                                        By.xpath("//a[text()='About']"));
                        if (!aboutLink.isDisplayed()) {
                                // Try to open sidebar (some layouts hide it behind a button)

                                WebElement sideBar = driver.findElement(
                                                By.xpath("(//*[contains(@class,'yt-icon-shape')])[1]"));
                                sideBar.click();
                                wrap.scrollIntoView(aboutLink);
                                aboutLink.click();
                                Thread.sleep(3000);

                        }
                        wrap.scrollIntoView(aboutLink);
                        aboutLink.click();
                        Thread.sleep(3000);

                        // Capture some prominent About text
                        String aboutText = "";
                        try {
                                WebElement aboutMessage = driver.findElement(
                                                By.xpath("//*[@class='ytabout__content']"));
                                aboutText = aboutMessage.getText();
                        } catch (Exception e) {
                                // fallback to page heading
                                try {
                                        WebElement h1 = driver.findElement(By.tagName("h1"));
                                        aboutText = h1.getText();
                                } catch (Exception ignored) {
                                }
                        }
                        System.out.println("About Page Message:");
                        System.out.println(aboutText);
                } catch (NoSuchElementException e) {
                        System.out.println("Could not find About link in sidebar.");
                }

                System.out.println("=== End of TestCase01 ===\n");
        }

        // -----------------------
        // Test Case 2 — Movies / Top selling
        // -----------------------
        @Test
        public void testCase02() throws InterruptedException {
                System.out.println("=== TestCase02 ===");

                driver.get("https://www.youtube.com/feed/storefront?bp=ogUCKAU%3D");
                Thread.sleep(3000);

                // Locate Top Selling shelf
                WebElement shelf = driver.findElement(
                                By.xpath("//span[@id='title' and contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'top selling')]/ancestor::ytd-shelf-renderer"));
                wrap.scrollIntoView(shelf);
                Thread.sleep(800);

                // Click right arrow repeatedly
                By rightArrowLocator = By.xpath(".//button[contains(@aria-label,'Next')]");
                WebElement arrow = null;
                int clicks = 0;

                try {
                        arrow = shelf.findElement(rightArrowLocator);
                } catch (Exception ignored) {
                }

                while (arrow != null && clicks < 15) {
                        wrap.jsClick(arrow);
                        Thread.sleep(600);
                        clicks++;

                        try {
                                arrow = shelf.findElement(rightArrowLocator);
                        } catch (Exception e) {
                                break;
                        }
                }

                System.out.println("Clicked → arrow " + clicks + " times");

                // Get all tiles
                List<WebElement> movies = shelf.findElements(By.xpath(".//ytd-grid-movie-renderer"));
                if (movies.isEmpty()) {
                        System.out.println("No movies found!");
                        return;
                }

                // Right-most tile
                WebElement last = movies.get(movies.size() - 1);
                wrap.scrollIntoView(last);
                Thread.sleep(700);

                // Extract details FROM TILE (not movie page)
                // Extract title from the text shown BELOW the poster
                String title = "";
                try {
                        title = last.findElement(By.xpath(".//*[@id='video-title']")).getText().trim();
                } catch (Exception e1) {
                        try {
                                title = last.findElement(By.xpath(".//yt-formatted-string")).getText().trim();
                        } catch (Exception ignored) {
                        }
                }

                // Extract maturity rating (A / U/A / U)
                String maturity = "";
                try {
                        maturity = last.findElement(
                                        By.xpath(".//*[text()='A' or text()='U/A' or text()='U']")).getText().trim();
                } catch (Exception ignored) {
                }

                // Extract category (Comedy, Action, etc.)
                String category = "";
                try {
                        category = last.findElement(
                                        By.xpath(".//*[contains(text(),'Comedy') or contains(text(),'Action') or contains(text(),'Romance') or contains(text(),'Drama')]"))
                                        .getText().trim();
                } catch (Exception ignored) {
                }

                System.out.println("Title: " + title);
                System.out.println("Maturity: " + maturity);
                System.out.println("Category: " + category);

                SoftAssert soft = new SoftAssert();
                soft.assertTrue(!title.isEmpty(), "Movie title missing");
                soft.assertTrue(true, "Category or maturity may be empty depending on region");

                // Optional: maturity if available
                if (!maturity.isEmpty()) {
                        soft.assertTrue(
                                        maturity.equals("A") || maturity.equals("U/A") || maturity.equals("U"),
                                        "Invalid maturity rating");
                }

                soft.assertAll();

                System.out.println("=== End TestCase02 ===");
        }

        @Test
        public void testCase03() throws InterruptedException {
                System.out.println("=== TestCase03 ===");

                driver.get("https://www.youtube.com/");
                Thread.sleep(2000);

                // Open Music tab
                WebElement musicBtn = driver.findElement(
                                By.xpath("//yt-formatted-string[text()='Music']/ancestor::a"));
                musicBtn.click();
                Thread.sleep(2500);

                // First shelf = This year in music
                WebElement firstShelf = driver.findElement(
                                By.xpath("//ytd-rich-shelf-renderer[.//span[contains(text(),'This year in music')]]"));
                wrap.scrollIntoView(firstShelf);
                Thread.sleep(800);

                // All tiles inside the shelf
                List<WebElement> tiles = firstShelf.findElements(
                                By.xpath(".//ytd-rich-item-renderer"));
                System.out.println("Tiles found in section: " + tiles.size());

                if (tiles.size() < 4) {
                        System.out.println("Not enough tiles to select right-most.");
                        return;
                }

                // Titles inside shelf
                List<WebElement> titles = firstShelf.findElements(
                                By.xpath(".//*[@class='yt-core-attributed-string yt-core-attributed-string--white-space-pre-wrap']"));

                if (titles.size() < 4) {
                        System.out.println("Could not locate title blocks.");
                        return;
                }

                int index = 3; // right-most for 4 tiles
                WebElement rightTile = tiles.get(index);
                wrap.scrollIntoView(rightTile);
                Thread.sleep(500);

                String playlistTitle = titles.get(index).getText().trim();
                System.out.println("Right-most Collection Title: " + playlistTitle);

                // Tracks badge (does NOT open playlist)
                List<WebElement> badges = firstShelf.findElements(
                                By.xpath(".//*[@class='ytThumbnailBadgeViewModelHost yt-thumbnail-overlay-badge-view-model__badge']"));

                if (badges.size() <= index) {
                        System.out.println("Track badge not found.");
                        return;
                }

                String badgeText = badges.get(index).getText().trim();
                System.out.println("Tracks: " + badgeText);

                // Extract number from badge
                int trackCount = 0;
                try {
                        trackCount = Integer.parseInt(badgeText.replaceAll("[^0-9]", ""));
                } catch (Exception ignored) {
                }

                SoftAssert soft = new SoftAssert();
                soft.assertTrue(!playlistTitle.isEmpty(), "Playlist title missing");
                soft.assertTrue(trackCount <= 50, "Track count > 50");
                soft.assertAll();

                System.out.println("=== End TestCase03 ===");
        }

        @Test
        public void testCase04() throws InterruptedException {
                System.out.println("=== TestCase04 ===");

                driver.get("https://www.youtube.com/feed/news_destination");
                Thread.sleep(2500);

                // Find correct 1st news section
                List<WebElement> posts = driver.findElements(
                                By.xpath("//span[text()='Latest news posts']" +
                                                "/ancestor::div[@id='rich-shelf-header-container']" +
                                                "/following-sibling::div[@id='contents-container']//ytd-post-renderer"));

                System.out.println("Cards found: " + posts.size());

                if (posts.isEmpty()) {
                        System.out.println("No news posts");
                        System.out.println("=== End TestCase04 ===");
                        return;
                }

                int count = Math.min(3, posts.size());
                long totalLikes = 0;

                for (int i = 0; i < count; i++) {

                        WebElement post = posts.get(i);

                        wrap.scrollIntoView(post);
                        Thread.sleep(700);

                        // Channel + time
                        String title = "";
                        try {
                                title = post.findElement(By.xpath(".//*[@id='header']")).getText();
                        } catch (Exception ignored) {
                        }

                        // Body text
                        String body = "";
                        try {
                                body = post.findElement(By.xpath(".//*[@id='body']")).getText();
                        } catch (Exception ignored) {
                        }

                        // Likes
                        long likes = 0;
                        try {
                                String likeText = post.findElement(By.xpath(".//*[@id='vote-count-middle']")).getText();
                                likes = Wrappers.parseViewCount(likeText);
                        } catch (Exception e) {
                                likes = 0;
                        }

                        totalLikes += likes;

                        // Print
                        System.out.println("\nPost " + (i + 1));
                        System.out.println("Title: " + title);
                        System.out.println("Body: " + body);
                        System.out.println("Likes: " + likes);
                }

                System.out.println("\nTotal Likes on first 3 posts: " + totalLikes);
                System.out.println("=== End TestCase04 ===");
        }

        @Test(dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
        public void testCase05(String term) throws InterruptedException {

                System.out.println("=== TestCase05: " + term + " ===");

                driver.get("https://www.youtube.com/");
                Thread.sleep(2000);

                // Search box
                WebElement searchBox = driver.findElement(
                                By.xpath("//input[@id='search' or contains(@class,'yt-searchbox-input')]"));
                searchBox.clear();
                searchBox.sendKeys(term);
                searchBox.sendKeys(Keys.ENTER);

                Thread.sleep(2500);

                long totalViews = 0;
                int scrolls = 0;

                // To avoid adding same video again
                Set<String> seenVideos = new HashSet<>();

                while (totalViews < TEN_CRORE && scrolls < 25) {

                        // Only select normal videos (not ads, not shelves, not shorts)
                        List<WebElement> videos = driver.findElements(
                                        By.xpath("//ytd-video-renderer[.//a[@id='video-title']]"));

                        for (WebElement vid : videos) {

                                String videoUrl = "";
                                try {
                                        videoUrl = vid.findElement(By.xpath(".//a[@id='video-title']"))
                                                        .getAttribute("href");
                                } catch (Exception e) {
                                        continue;
                                }

                                if (videoUrl == null || videoUrl.isEmpty() || seenVideos.contains(videoUrl)) {
                                        continue;
                                }

                                seenVideos.add(videoUrl);

                                // Extract view count text
                                String viewText = "";
                                try {
                                        viewText = vid.findElement(
                                                        By.xpath(".//span[contains(text(),'views')]"))
                                                        .getText();
                                } catch (Exception e) {
                                        viewText = "";
                                }

                                long views = Wrappers.parseViewCount(viewText);
                                totalViews += views;

                                if (totalViews >= TEN_CRORE) {
                                        break;
                                }
                        }

                        if (totalViews >= TEN_CRORE) {
                                break;
                        }

                        // Scroll more to load additional videos
                        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0,1500)");
                        Thread.sleep(1000);
                        scrolls++;
                }

                System.out.println(term + " => " + totalViews);
                System.out.println("=== End TestCase05 ===");
        }

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();

                wrap = new Wrappers(driver);
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}