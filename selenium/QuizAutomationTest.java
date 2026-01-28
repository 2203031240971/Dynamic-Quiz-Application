import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class QuizAutomationTest {
    
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "http://localhost/quiz-app/index.html";
    
    @BeforeClass
    public void setUp() {
        // Set the path to chromedriver
        // System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
        
        // Initialize Chrome driver
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    @Test(priority = 1)
    public void testPageLoad() {
        // Navigate to the quiz application
        driver.get(BASE_URL);
        
        // Verify page title
        String pageTitle = driver.getTitle();
        Assert.assertEquals(pageTitle, "Dynamic Quiz Application", "Page title mismatch");
        
        // Verify main heading is displayed
        WebElement heading = driver.findElement(By.cssSelector(".quiz-header h1"));
        Assert.assertTrue(heading.isDisplayed(), "Quiz heading is not displayed");
        Assert.assertEquals(heading.getText(), "Dynamic Quiz Application");
    }
    
    @Test(priority = 2)
    public void testQuizElements() {
        driver.get(BASE_URL);
        
        // Verify progress bar is present
        WebElement progressBar = driver.findElement(By.id("progress"));
        Assert.assertTrue(progressBar.isDisplayed(), "Progress bar is not displayed");
        
        // Verify question counter
        WebElement currentQuestion = driver.findElement(By.id("current-question"));
        WebElement totalQuestions = driver.findElement(By.id("total-questions"));
        Assert.assertEquals(currentQuestion.getText(), "1", "Current question should be 1");
        Assert.assertEquals(totalQuestions.getText(), "10", "Total questions should be 10");
        
        // Verify question text is displayed
        WebElement questionText = driver.findElement(By.id("question-text"));
        Assert.assertTrue(questionText.isDisplayed(), "Question text is not displayed");
        Assert.assertFalse(questionText.getText().isEmpty(), "Question text is empty");
        
        // Verify options are displayed
        List<WebElement> options = driver.findElements(By.className("option"));
        Assert.assertEquals(options.size(), 4, "Should have 4 options");
    }
    
    @Test(priority = 3)
    public void testOptionSelection() {
        driver.get(BASE_URL);
        
        // Get all options
        List<WebElement> options = driver.findElements(By.className("option"));
        
        // Click first option
        options.get(0).click();
        
        // Verify option is selected
        WebElement selectedOption = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.cssSelector(".option.selected")));
        Assert.assertTrue(selectedOption.isDisplayed(), "Option should be marked as selected");
        
        // Click another option
        options.get(1).click();
        
        // Verify new selection
        List<WebElement> selectedOptions = driver.findElements(By.cssSelector(".option.selected"));
        Assert.assertEquals(selectedOptions.size(), 1, "Only one option should be selected");
    }
    
    @Test(priority = 4)
    public void testNavigation() {
        driver.get(BASE_URL);
        
        // Previous button should be disabled on first question
        WebElement prevBtn = driver.findElement(By.id("prev-btn"));
        Assert.assertFalse(prevBtn.isEnabled(), "Previous button should be disabled on first question");
        
        // Click next button
        WebElement nextBtn = driver.findElement(By.id("next-btn"));
        nextBtn.click();
        
        // Wait for question to update
        wait.until(ExpectedConditions.textToBe(By.id("current-question"), "2"));
        
        // Verify current question number
        WebElement currentQuestion = driver.findElement(By.id("current-question"));
        Assert.assertEquals(currentQuestion.getText(), "2", "Should be on question 2");
        
        // Previous button should now be enabled
        Assert.assertTrue(prevBtn.isEnabled(), "Previous button should be enabled");
        
        // Click previous button
        prevBtn.click();
        
        // Wait for question to update
        wait.until(ExpectedConditions.textToBe(By.id("current-question"), "1"));
        
        // Verify back to question 1
        Assert.assertEquals(currentQuestion.getText(), "1", "Should be back to question 1");
    }
    
    @Test(priority = 5)
    public void testCompleteQuiz() {
        driver.get(BASE_URL);
        
        // Answer all questions
        for (int i = 0; i < 10; i++) {
            // Select first option for each question
            List<WebElement> options = driver.findElements(By.className("option"));
            options.get(0).click();
            
            // Check if it's the last question
            if (i < 9) {
                WebElement nextBtn = driver.findElement(By.id("next-btn"));
                nextBtn.click();
                
                // Wait for question to update
                String expectedQuestion = String.valueOf(i + 2);
                wait.until(ExpectedConditions.textToBe(By.id("current-question"), expectedQuestion));
            }
        }
        
        // Submit quiz
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("submit-btn")));
        Assert.assertTrue(submitBtn.isDisplayed(), "Submit button should be visible on last question");
        submitBtn.click();
        
        // Wait for results to display
        WebElement resultContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.id("result-container")));
        Assert.assertTrue(resultContainer.isDisplayed(), "Result container should be displayed");
        
        // Verify score elements are present
        WebElement scoreElement = driver.findElement(By.id("score"));
        WebElement percentageElement = driver.findElement(By.id("percentage"));
        
        Assert.assertTrue(scoreElement.isDisplayed(), "Score should be displayed");
        Assert.assertTrue(percentageElement.isDisplayed(), "Percentage should be displayed");
        
        // Verify restart button is present
        WebElement restartBtn = driver.findElement(By.id("restart-btn"));
        Assert.assertTrue(restartBtn.isDisplayed(), "Restart button should be displayed");
    }
    
    @Test(priority = 6)
    public void testRestartQuiz() {
        driver.get(BASE_URL);
        
        // Complete quiz quickly
        for (int i = 0; i < 10; i++) {
            List<WebElement> options = driver.findElements(By.className("option"));
            options.get(0).click();
            
            if (i < 9) {
                driver.findElement(By.id("next-btn")).click();
                wait.until(ExpectedConditions.textToBe(By.id("current-question"), 
                    String.valueOf(i + 2)));
            }
        }
        
        driver.findElement(By.id("submit-btn")).click();
        
        // Wait for results
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result-container")));
        
        // Click restart
        WebElement restartBtn = driver.findElement(By.id("restart-btn"));
        restartBtn.click();
        
        // Wait for quiz to reset
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("quiz-body")));
        
        // Verify back to first question
        WebElement currentQuestion = driver.findElement(By.id("current-question"));
        Assert.assertEquals(currentQuestion.getText(), "1", "Should restart at question 1");
        
        // Verify result container is hidden
        WebElement resultContainer = driver.findElement(By.id("result-container"));
        Assert.assertFalse(resultContainer.isDisplayed(), "Result container should be hidden");
    }
    
    @Test(priority = 7)
    public void testProgressBar() {
        driver.get(BASE_URL);
        
        WebElement progress = driver.findElement(By.id("progress"));
        
        // Check initial progress
        String initialWidth = progress.getCssValue("width");
        
        // Navigate to next question
        driver.findElement(By.id("next-btn")).click();
        wait.until(ExpectedConditions.textToBe(By.id("current-question"), "2"));
        
        // Check progress bar updated
        String updatedWidth = progress.getCssValue("width");
        Assert.assertNotEquals(initialWidth, updatedWidth, "Progress bar should update");
    }
    
    @AfterClass
    public void tearDown() {
        // Close the browser
        if (driver != null) {
            driver.quit();
        }
    }
}
