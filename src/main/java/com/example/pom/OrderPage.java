package com.example.pom;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OrderPage {
    private WebDriver driver;
    // Константа для таймаута по умолчанию (в секундах)
    public static final int DEFAULT_TIMEOUT = 15;

    // локаторы
    // Локатор формы заказа
    public static By orderFormForWhom = By.className("Order_Form__17u6u");
    // Имя
    public static By nameField = By.xpath("//input[@placeholder='* Имя']");
    // Фамилия
    public static By secondNameField = By.xpath("//input[@placeholder='* Фамилия']");
    // Адрес
    public static By addressField = By.xpath("(//input[@placeholder='* Адрес: куда привезти заказ'])[1]");
    // Станция метро
    public static By subwayDropdown = By.xpath("//input[@placeholder='* Станция метро']");
    // Телефон
    public static By phoneField = By.xpath("(//input[@placeholder='* Телефон: на него позвонит курьер'])[1]");
    // кнопка далее
    public static By nextButton = By.xpath("(//button[contains(text(),'Далее')])[1]");
    // кнопка назад
    public static By backButton = By.xpath("(//button[contains(text(),'Назад')])[1]");
    // выпадающий список станций метро
    public static By subwayDropdownValue = By.xpath("//div[@class='select-search__select']/ul/li[1]/button");
    // Срок аренды
    public static By rentalDropdown = By.xpath("//div[@class='Dropdown-root']");
    // кнопка заказать
    public static By orderButton = By.xpath("//button[@class='Button_Button__ra12g Button_Middle__1CSJM']");
    public static By confirmButton = By.xpath("//button[contains(text(),'Да')]");

    public OrderPage(WebDriver driver) {
        this.driver = driver;
    }

    // методы
    // получение формы для кого самокат
    public WebElement getOrderForm() {
        return driver.findElement(orderFormForWhom);
    }

    /**
     * Проверяет готовность формы заказа к заполнению — все ключевые поля видны
     * @return true, если форма готова к взаимодействию
     */
    public boolean isOrderFormReady() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        try {
            // Ждём видимости формы в целом
            wait.until(ExpectedConditions.visibilityOf(getOrderForm()));

            // Ждём видимости ключевых полей
            wait.until(ExpectedConditions.visibilityOfElementLocated(nameField));
            wait.until(ExpectedConditions.visibilityOfElementLocated(secondNameField));
            wait.until(ExpectedConditions.visibilityOfElementLocated(addressField));
            wait.until(ExpectedConditions.visibilityOfElementLocated(subwayDropdown));
            wait.until(ExpectedConditions.visibilityOfElementLocated(phoneField));

            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println("Ошибка: не все поля формы заказа загрузились за " + DEFAULT_TIMEOUT + " сек");
            return false;
        }
    }

    public void fillPersonalInfoForm(String name, String surname, String address, String metro, String phone) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(OrderPage.DEFAULT_TIMEOUT));


        // Заполняем имя
        WebElement nameInput = wait.until(ExpectedConditions.elementToBeClickable(nameField));
        nameInput.clear();
        nameInput.sendKeys(name);


        // Заполняем фамилию
        WebElement surnameInput = wait.until(ExpectedConditions.elementToBeClickable(secondNameField));
        surnameInput.clear();
        surnameInput.sendKeys(surname);

        // Заполняем адрес
        WebElement addressInput = wait.until(ExpectedConditions.elementToBeClickable(addressField));
        addressInput.clear();
        addressInput.sendKeys(address);

        // Выбираем станцию метро (начинаем вводить — появляется выпадающий список)
        WebElement metroInput = wait.until(ExpectedConditions.elementToBeClickable(subwayDropdown));
        metroInput.clear();
        metroInput.sendKeys(metro);

        // Ждём появления списка станций и выбираем первую подходящую
        wait.until(ExpectedConditions.visibilityOfElementLocated(subwayDropdownValue)).click();

        // Заполняем телефон
        WebElement phoneInput = wait.until(ExpectedConditions.elementToBeClickable(phoneField));
        phoneInput.clear();
        phoneInput.sendKeys(phone);

        System.out.println("✅ Форма «Для кого самокат» заполнена");
    }

    /**
     * Заполняет форму «Про аренду»
     * @param deliveryDate дата доставки (в формате ДД.ММ.ГГГГ)
     * @param rentalDays срок аренды (например, «два дня»)
     */
    public void fillRentalInfoForm(String deliveryDate, int rentalDays) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        // Кликаем по полю даты, чтобы открыть календарь
        By dateField = By.xpath("//input[@placeholder='* Когда привезти самокат']");
        WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(dateField));
        dateInput.click();
        System.out.println("Календарь открыт");

        // Формируем XPath для поиска дня в календаре
        By targetDay = By.xpath
                ("//div[contains(@class, 'react-datepicker__day') and text()='" + deliveryDate + "']" +
                        "[not(contains(@class, 'react-datepicker__day--outside-month'))]" +
                        "[not(@aria-disabled='true')]");

        try {
            // Ждём кликабельности элемента и кликаем
            WebElement dayElement = wait.until(ExpectedConditions.elementToBeClickable(targetDay));
            dayElement.click();
            System.out.println("Дата доставки установлена: " + deliveryDate);
        } catch (org.openqa.selenium.TimeoutException e) {
            System.err.println("Ошибка: не удалось выбрать дату " + deliveryDate +
                    " в календаре за " + DEFAULT_TIMEOUT + " сек");
            throw e;
        }

        // Выбираем срок аренды
        wait.until(ExpectedConditions.elementToBeClickable(rentalDropdown)).click();

        // Формируем XPath для поиска срока аренды в выпадашке
        // Ищем элемент с классом Dropdown-menu, содержащий количество суток

        if (rentalDays >=1 && rentalDays <=7){
            By rentalDropdownMenu = By.xpath("//div[@class='Dropdown-menu']/div[" + rentalDays + "]");
            wait.until(ExpectedConditions.elementToBeClickable(rentalDropdownMenu)).click();

            System.out.println("Срок аренды установлен: " + rentalDays);
        }
        else {
            throw new InvalidArgumentException("Срок аренды должен быть от 1 до 7 дней");
        }
    }

    //Подтверждает заказ
    public void confirmOrder() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        // Ждём появления окна подтверждения и нажимаем «Да»
        wait.until(ExpectedConditions.elementToBeClickable(confirmButton)).click();
        System.out.println("✅ Заказ подтверждён нажатием кнопки «Да»");
    }

}
