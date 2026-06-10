package com.example;

import com.example.pom.MainPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainPageTests {
    private static final Properties testProps = new Properties();

    private WebDriver driver;
    private MainPage mainPage;

    @BeforeAll
    static void loadProperties() throws IOException {
        try (InputStream is = MainPageTests.class.getResourceAsStream("/test-config.properties")) {
            testProps.load(is);
        }
    }

    @BeforeEach
    public void setUp() {
        String browser = "chrome";
        if (testProps.isEmpty()) {
          browser = testProps.getProperty("browser", "chrome");
        }// по умолчанию — chrome
        if ("chrome".equals(browser)) {
            driver = new ChromeDriver();
        } else if ("firefox".equals(browser)) {
            driver = new FirefoxDriver();
        }
        mainPage = new MainPage(driver);
        mainPage.openMainPage();
    }

    @Test
    @DisplayName("Проверка корректности названия FAQ")
    public void testQuestionsBar(){
        mainPage.scrollToElement(MainPage.FAQ.title);
        String actual = driver.findElement(MainPage.FAQ.title).getText();
        assertEquals("Вопросы о важном", actual);

    }

    @ParameterizedTest
    @DisplayName("Проверка ответов выпадающего списка FAQ")
    @CsvSource(
            delimiter = ';',
            value = {
            "howCostHeading; howCostText; Сутки — 400 рублей. Оплата курьеру — наличными или картой.",
            "severalScootersHeading; severalScootersText; Пока что у нас так: один заказ — один самокат. Если хотите покататься с друзьями, можете просто сделать несколько заказов — один за другим.",
            "rentalTimeHeading; rentalTimeText; Допустим, вы оформляете заказ на 8 мая. Мы привозим самокат 8 мая в течение дня. Отсчёт времени аренды начинается с момента, когда вы оплатите заказ курьеру. Если мы привезли самокат 8 мая в 20:30, суточная аренда закончится 9 мая в 20:30.",
            "orderTodayHeading; orderTodayText; Только начиная с завтрашнего дня. Но скоро станем расторопнее.",
            "extendOrderHeading; extendOrderText; Пока что нет! Но если что-то срочное — всегда можно позвонить в поддержку по красивому номеру 1010.",
            "chargingHeading; chargingText; Самокат приезжает к вам с полной зарядкой. Этого хватает на восемь суток — даже если будете кататься без передышек и во сне. Зарядка не понадобится.",
            "cancelOrderHeading; cancelOrderText; Да, пока самокат не привезли. Штрафа не будет, объяснительной записки тоже не попросим. Все же свои.",
            "liveOutsideMkadHeading; liveOutsideMkadText; Да, обязательно. Всем самокатов! И Москве, и Московской области."
    })

    public void testCheckCorrespondenceBetweenAnswersAndQuestions(String questionLocatorName,
                                                String answerLocatorName,
                                                String expectedText){


        // 1. Прокрутка до вопроса
        mainPage.scrollToElement(mainPage.getFAQLocatorByName(questionLocatorName));

        // 2. Клик по вопросу (раскрытие ответа)
        WebElement questionElement = driver.findElement(mainPage.getFAQLocatorByName(questionLocatorName));
        questionElement.click();

        // 3. Ожидание появления ответа
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                mainPage.getFAQLocatorByName(answerLocatorName)
        ));

        // 4. Получение текста ответа
        WebElement answerElement = driver.findElement(mainPage.getFAQLocatorByName(answerLocatorName));
        String actualText = answerElement.getText();

        // 5. Проверка соответствия текста
        assertEquals(expectedText, actualText,
                "Текст ответа не соответствует ожидаемому для вопроса '" + questionLocatorName + "'");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit(); // Закрытие браузера
        }
    }

}
