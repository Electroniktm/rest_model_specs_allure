package tests;

import models.login.LoginBodyModel;
import models.login.LoginValidationErrorResponseModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@DisplayName("Авторизация")
public class LoginTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        // регистрируем нового пользователя под каждый тест — учебный user8 больше не работает
        step("Подготовка данных: регистрация нового пользователя", () -> {
            username = "user_" + System.currentTimeMillis();
            password = "pass_" + System.currentTimeMillis();
            api.users.register(new RegistrationBodyModel(username, password));
        });
    }

    @Test
    @DisplayName("Успешная авторизация: возвращаются access и refresh токены")
    public void successfulLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        SuccessfulLoginResponseModel loginResponse =
                step("Авторизация пользователя", () ->
                        api.auth.login(loginData));

        step("Проверка токенов access и refresh", () -> {
            String actualAccess = loginResponse.access();
            String actualRefresh = loginResponse.refresh();
            assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualAccess).isNotEqualTo(actualRefresh);
        });
    }

    @Test
    @DisplayName("Авторизация с неверным паролем возвращает ошибку")
    public void wrongCredentialsLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password + "_wrong");

        WrongCredentialsLoginResponseModel loginResponse =
                step("Авторизация с неверным паролем", () ->
                        api.auth.loginWrongCredentials(loginData));

        step("Проверка сообщения об ошибке", () -> {
            String expectedDetailError = LOGIN_WRONG_CREDENTIALS_ERROR;
            String actualDetailError = loginResponse.detail();
            assertThat(actualDetailError).isEqualTo(expectedDetailError);
        });
    }

    @Test
    @DisplayName("Авторизация с несуществующим пользователем возвращает ошибку")
    public void nonexistentUserLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_NONEXISTENT_USERNAME, password);

        WrongCredentialsLoginResponseModel loginResponse =
                step("Авторизация с несуществующим пользователем", () ->
                        api.auth.loginWrongCredentials(loginData));

        step("Проверка сообщения об ошибке", () -> {
            String expectedDetailError = LOGIN_WRONG_CREDENTIALS_ERROR;
            String actualDetailError = loginResponse.detail();
            assertThat(actualDetailError).isEqualTo(expectedDetailError);
        });
    }

    @Test
    @DisplayName("Авторизация с пустым username возвращает ошибку валидации")
    public void emptyUsernameLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel("", password);

        LoginValidationErrorResponseModel loginResponse =
                step("Авторизация с пустым username", () ->
                        api.auth.loginWithValidationError(loginData));

        step("Проверка ошибки валидации username", () ->
                assertThat(loginResponse.username()).containsExactly(BLANK_FIELD_ERROR));
    }

    @Test
    @DisplayName("Авторизация с пустым password возвращает ошибку валидации")
    public void emptyPasswordLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, "");

        LoginValidationErrorResponseModel loginResponse =
                step("Авторизация с пустым password", () ->
                        api.auth.loginWithValidationError(loginData));

        step("Проверка ошибки валидации password", () ->
                assertThat(loginResponse.password()).containsExactly(BLANK_FIELD_ERROR));
    }
}
