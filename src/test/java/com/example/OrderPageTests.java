package com.example;

import com.example.pom.MainPage;
import com.example.pom.OrderPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderPageTests {
    private static final Properties testProps = new Properties();

    private WebDriver driver;
    private MainPage mainPage;
    private OrderPage orderPage;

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
        orderPage = new OrderPage(driver);
    }

    @ParameterizedTest
    @DisplayName("Оформление заказа через разные точки входа")
    @CsvSource({
            "buttonAtTopOfPage, Кнопка вверху страницы",
            "buttonAtBottomOfPage, Кнопка внизу страницы"
    })
    public void testOrderFlowFromDifferentEntryPoints(
        String entryPointLocator,
        String entryPointName
    ) {
        // 1. Переход к форме заказа через указанную точку входа

        mainPage.navigateToOrderPage(entryPointLocator);

        // 2. Ожидание загрузки страницы заказа и проверка URL
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(MainPage.DEFAULT_TIMEOUT));
        wait.until(driver -> driver.getCurrentUrl().contains("/order"));
        String currentUrl = driver.getCurrentUrl();
        assertEquals("https://qa-scooter.education-services.ru/order", currentUrl,
                "Страница заказа не открылась при входе через '" + entryPointName + "'. Текущий URL: " + currentUrl);

        System.out.println("✅ Успешно: Открыта страница заказа через '" + entryPointName + "' (URL: " + currentUrl + ")");

        // 3. Дополнительная проверка видимости элементов формы заказа
        wait = new WebDriverWait(driver, Duration.ofSeconds(MainPage.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOf(orderPage.getOrderForm()));
        assertTrue(orderPage.isOrderFormReady(),
                "Форма заказа не отображается при входе через '" + entryPointName + "'");

        // 4. Заполнение формы «Для кого самокат»
        orderPage.fillPersonalInfoForm(
                "Иван",           // имя
                "Петров",       // фамилия
                "ул. Ленина, 15", // адрес
                "Тверская",      // станция метро
                "+79991234567" // телефон
        );

        // 5. Нажатие кнопки «Далее»
        WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(OrderPage.nextButton));
        nextBtn.click();
        System.out.println("✅ Нажата кнопка «Далее», переход к форме «Про аренду»");

        // 6. Заполнение формы «Про аренду»
        orderPage.fillRentalInfoForm("30", 2);

        // 7. Повторное нажатие кнопки «Заказать»
        nextBtn = wait.until(ExpectedConditions.elementToBeClickable(OrderPage.orderButton));
        nextBtn.click();
        System.out.println("✅ Нажата вторая кнопка «Заказать», переход к подтверждению заказа");

        // 8. Подтверждение заказа
        orderPage.confirmOrder();

        // 9. Проверка результата — появление окна «Заказ оформлен»
        By orderConfirmation = By.xpath("//div[contains(text(), 'Заказ оформлен')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(orderConfirmation));
        System.out.println("✅ Успешно: Заказ оформлен! Появилось окно подтверждения.");

    }

    @Test
    @DisplayName("Возврат со формы 'Про аренду' к форме 'Для кого самокат'")
    public void testReturnFromOrderPageToMainPage(){
        // 1. Переход к форме заказа
        mainPage.navigateToOrderPage("buttonAtTopOfPage");

        // 2. Ожидание загрузки страницы заказа и проверка URL
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(MainPage.DEFAULT_TIMEOUT));
        wait.until(driver -> driver.getCurrentUrl().contains("/order"));
        String currentUrl = driver.getCurrentUrl();
        assertEquals("https://qa-scooter.education-services.ru/order", currentUrl,
                "Страница заказа не открылась при входе через 'Кнопка вверху страницы'. Текущий URL: " + currentUrl);

        System.out.println("✅ Успешно: Открыта страница заказа через 'Кнопка вверху страницы' (URL: " + currentUrl + ")");

        // 3. Дополнительная проверка видимости элементов формы заказа
        wait = new WebDriverWait(driver, Duration.ofSeconds(MainPage.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOf(orderPage.getOrderForm()));
        assertTrue(orderPage.isOrderFormReady(),
                "Форма заказа не отображается при входе через 'Кнопка вверху страницы'");

        // 4. Заполнение формы «Для кого самокат»
        orderPage.fillPersonalInfoForm(
                "Иван",           // имя
                "Петров",       // фамилия
                "ул. Ленина, 15", // адрес
                "Тверская",      // станция метро
                "+79991234567" // телефон
        );

        // 5. Нажатие кнопки «Далее»
        WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(OrderPage.nextButton));
        nextBtn.click();
        System.out.println("✅ Нажата кнопка «вперед», переход к форме «Про аренду»");

        // 6. Нажатие кнопки «Назад»
        WebElement backBtn = wait.until(ExpectedConditions.elementToBeClickable(OrderPage.backButton));
        backBtn.click();
        System.out.println("✅ Нажата кнопка «Назад», возврат к форме «Для кого самокат»");

        // 7. проверка возврата
        wait = new WebDriverWait(driver, Duration.ofSeconds(MainPage.DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.visibilityOf(orderPage.getOrderForm()));
        assertTrue(orderPage.isOrderFormReady(),
                "Не удалось вернуться к форме 'Для кого самокат'");

    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit(); // Закрытие браузера
        }
    }
}
