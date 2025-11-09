package ru.netology.test;

import org.junit.jupiter.api.*;
import ru.netology.data.DataHelper;
import ru.netology.data.SQLHelper;
import ru.netology.data.MyWiremockAPI;
import ru.netology.page.DashboardPage;
import ru.netology.page.LoginPage;

import static com.codeborne.selenide.Selenide.open;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static ru.netology.data.SQLHelper.cleanAuthCodes;

class BankLoginTest {
    // loginPage в качестве переменной экземпляра класса
    LoginPage loginPage;
    MyWiremockAPI wiremock;
    @BeforeEach
    void setup() {
        loginPage = open("http://localhost:9999", LoginPage.class);
        wiremock.startWireMock(); // запускаем WireMock сервер перед каждым тестом
    }

    @AfterEach
    void teardown() {
        wiremock.stopWireMock(); // останавливаем WireMock сервер после каждого теста
    }

    // очистка таблицы AuthCode после каждого автотеста, для того чтоб сбрасывать счетчик
    @AfterEach
    void tearDown() {
        cleanAuthCodes();
    }

    // метод перед каждым автотестом открытием страницы помещаем ее в переменную LoginPage
    @BeforeEach
    void setUp() {
        loginPage = open("http://localhost:9999", LoginPage.class);
    }

    @Test
    @DisplayName("Позитивный тест")
    void shouldSuccessfulLogin() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationPage = loginPage.validLogin(authInfo);
        verificationPage.verifyVerificationPageVisibility();
        var verificationCode = SQLHelper.getVerificationCode();
        verificationPage.validVerify(verificationCode.getCode());
    }

    @Test
    @DisplayName("Неверно указано имя пользователя")
    void shouldErrorInvalidLogin() {
        var authInfo = DataHelper.generateRandomUser();
        loginPage.validLogin(authInfo);
        loginPage.verifyErrorNotification("Ошибка! Неверно указан логин или пароль");
    }

    @Test
    @DisplayName("Неверно указан код верификации")
    void shouldInvalidCodes() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationPage = loginPage.validLogin(authInfo);
        verificationPage.verifyVerificationPageVisibility();
        var verificationCode = DataHelper.generateRandomVerificationCode();
        verificationPage.verify(verificationCode.getCode());
        verificationPage.verifyErrorNotification("Ошибка! Неверно указан код! Попробуйте ещё раз.");
    }

    @Test
    @DisplayName("Ввод неправильного пароля 3 раза")
    void shouldLockAfterThreeUnsuccessfulPasswords() {
        var authInfo = DataHelper.generateRandomUser();
        var verificationPage = loginPage.validLogin(authInfo);
        verificationPage.verifyErrorNotification("Ошибка! Неверно указан логин или пароль");
        for (int count = 0; count < 3; count++) {
            loginPage.validLogin(DataHelper.generateRandomUser());
        }
        verificationPage.verifyErrorNotification("Превышено максимальное количество попыток авторизации");
    }

    @Test
    @DisplayName("Позитивный тест с использованием WireMock")
    void mockShouldSuccessfulLogin() {
        var authInfo = DataHelper.getAuthInfo();
        var verificationPage = loginPage.validLogin(authInfo);
        // Настройка моков для запросов
        stubFor(post(urlEqualTo("/api/auth"))
                .withRequestBody(containing(String.valueOf(authInfo)))
                .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")));

        verificationPage.verifyVerificationPageVisibility();
        stubFor(get(urlEqualTo("/api/auth/verification"))
                .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"token\": \"eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJsb2dpbiI6InZhc3lhIn0.JmhHh8NXwfqktXSFbzkPohUb90gnc3yZ9tiXa0uUpRY\"}")));
        new DashboardPage();
    }
}