package com.example.pom;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;


public class MainPage {
    private WebDriver driver;
    // Константа для таймаута по умолчанию (в секундах)
    public static final int DEFAULT_TIMEOUT = 15;


    //локаторы FAQ
    public static final class FAQ {
        // заголовок Вопросы о важном
        public static By title = By.xpath("//div[@class='Home_FourPart__1uthg']/div[1]");
        // вопрос "Сколько это стоит? И как оплатить?"
        public static By howCostHeading = By.id("accordion__heading-0");
        // ответ "Сколько это стоит? И как оплатить?"
        public static By howCostText = By.id("accordion__panel-0");
        // вопрос "Хочу сразу несколько самокатов! Так можно?"
        public static By severalScootersHeading = By.id("accordion__heading-1");
        // ответ "Хочу сразу несколько самокатов! Так можно?"
        public static By severalScootersText = By.id("accordion__panel-1");
        // вопрос "Как рассчитывается время аренды?"
        public static By rentalTimeHeading = By.id("accordion__heading-2");
        // ответ "Как рассчитывается время аренды?"
        public static By rentalTimeText = By.id("accordion__panel-2");
        // вопрос "Можно ли заказать самокат прямо на сегодня?"
        public static By orderTodayHeading = By.id("accordion__heading-3");
        // ответ "Можно ли заказать самокат прямо на сегодня?"
        public static By orderTodayText = By.id("accordion__panel-3");
        // вопрос "Можно ли продлить заказ или вернуть самокат раньше?"
        public static By extendOrderHeading = By.id("accordion__heading-4");
        // ответ "Можно ли продлить заказ или вернуть самокат раньше?"
        public static By extendOrderText = By.id("accordion__panel-4");
        // вопрос "Вы привозите зарядку вместе с самокатом?"
        public static By chargingHeading = By.id("accordion__heading-5");
        // ответ "Вы привозите зарядку вместе с самокатом?"
        public static By chargingText = By.id("accordion__panel-5");
        // вопрос "Можно ли отменить заказ?"
        public static By cancelOrderHeading = By.id("accordion__heading-6");
        // ответ "Можно ли отменить заказ?"
        public static By cancelOrderText = By.id("accordion__panel-6");
        // вопрос "Я жизу за МКАДом, привезёте?"
        public static By liveOutsideMkadHeading = By.id("accordion__heading-7");
        // ответ "Я жизу за МКАДом, привезёте?"
        public static By liveOutsideMkadText = By.id("accordion__panel-7");
    }

    // получение локаторов FAQ
    private static final Map<String, By> FAQ_LOCATORS = new HashMap<>() {{
        put("title", FAQ.title);
        put("howCostHeading", FAQ.howCostHeading);
        put("howCostText", FAQ.howCostText);
        put("severalScootersHeading", FAQ.severalScootersHeading);
        put("severalScootersText", FAQ.severalScootersText);
        put("rentalTimeHeading", FAQ.rentalTimeHeading);
        put("rentalTimeText", FAQ.rentalTimeText);
        put("orderTodayHeading", FAQ.orderTodayHeading);
        put("orderTodayText", FAQ.orderTodayText);
        put("extendOrderHeading", FAQ.extendOrderHeading);
        put("extendOrderText", FAQ.extendOrderText);
        put("chargingHeading", FAQ.chargingHeading);
        put("chargingText", FAQ.chargingText);
        put("cancelOrderHeading", FAQ.cancelOrderHeading);
        put("cancelOrderText", FAQ.cancelOrderText);
        put("liveOutsideMkadHeading", FAQ.liveOutsideMkadHeading);
        put("liveOutsideMkadText", FAQ.liveOutsideMkadText);
    }};

    // кнопка "Заказать вверху страницы"
    public static By buttonAtTopOfPage = By.xpath("//button[@class='Button_Button__ra12g']");
    // кнопка "Заказать внизу страницы"
    public static By buttonAtBottomOfPage = By.xpath("//div[@class='Home_FinishButton__1_cWm']//button");
    // кнопка "Да все превыкли"
    public static By buttonWithCookies = By.xpath("//button[@class='App_CookieButton__3cvqF']");


    public MainPage(WebDriver driver){
        this.driver = driver;
    }

    // перечислить все методы
    // открываем сайт
    public void openMainPage(){
        driver.get("https://qa-scooter.education-services.ru/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(buttonWithCookies));
        button.click();
    }

    //получение локатора по имени для FAQ
    public By getFAQLocatorByName(String locatorName) {
        By locator = FAQ_LOCATORS.get(locatorName);
        if (locator == null) {
            throw new IllegalArgumentException(
                    "Локатор с именем '" + locatorName + "' не найден. " +
                            "Доступные локаторы: " + FAQ_LOCATORS.keySet()
            );
        }
        return locator;
    }

    // Скроллим до элемента
    public void scrollToElement(By locator){
        try {
            WebElement element = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView();", element);
        }
        catch (TimeoutException e) {
            int timeoutInSeconds = DEFAULT_TIMEOUT;
            throw new RuntimeException("Не удалось найти элемент для скролла за " + timeoutInSeconds + " сек: " + locator, e);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при скролле до элемента: " + locator, e);
        }

    }

    /**
     * Навигация к форме заказа через указанную точку входа
     * @param entryPoint идентификатор точки входа (buttonAtTopOfPage или buttonAtBottomOfPage)
     */
    public void navigateToOrderPage(String entryPoint) {
        switch (entryPoint) {
            case "buttonAtTopOfPage":
                clickAtTopOfPageOrderButton();
                break;
            case "buttonAtBottomOfPage":
                clickAtBottomOfPageOrderButton();
                break;
            default:
                throw new IllegalArgumentException("Неизвестная точка входа: " + entryPoint);
        }
    }

    // нажатие кнопки заказать вверху страницв
    private void clickAtTopOfPageOrderButton() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(buttonAtTopOfPage));
        button.click();
    }

    // нажатие кнопки заказать внизу страницы
    private void clickAtBottomOfPageOrderButton() {
        scrollToElement(buttonAtBottomOfPage);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(buttonAtBottomOfPage));
        link.click();
    }
}
