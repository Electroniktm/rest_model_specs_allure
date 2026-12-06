package tests;

import io.restassured.response.Response;
import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import models.logout.LogoutInvalidTokenResponseModel;
import models.logout.LogoutValidationErrorResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Map;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@DisplayName("Выход из аккаунта")
public class LogoutTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        username = "user_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();
    }

    private String registerAndLogin() {
        api.users.register(new RegistrationBodyModel(username, password));
        return api.auth.loginAndGetRefreshToken(new LoginBodyModel(username, password));
    }

    @Test
    @DisplayName("Успешный выход: 200 и пустое тело ответа")
    public void successfulLogoutTest() {
        String refreshToken =
                step("Подготовка данных: регистрация и авторизация пользователя", () ->
                        registerAndLogin());

        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        Response logoutResponse =
                step("Выход из аккаунта", () ->
                        api.auth.logout(logoutData));

        step("Проверка ответа", () -> {
            Map<String, Object> responseBody = logoutResponse.jsonPath().getMap("$");
            assertThat(responseBody).isEmpty();
        });
    }

    @Test
    @DisplayName("Выход с невалидным refresh-токеном возвращает ошибку")
    public void invalidRefreshTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(LOGOUT_INVALID_REFRESH_TOKEN);

        LogoutInvalidTokenResponseModel logoutResponse =
                step("Выход с невалидным refresh-токеном", () ->
                        api.auth.logoutWithInvalidToken(logoutData));

        step("Проверка ответа", () -> {
            assertThat(logoutResponse.detail()).isEqualTo(LOGOUT_INVALID_TOKEN_ERROR);
            assertThat(logoutResponse.code()).isEqualTo(INVALID_TOKEN_CODE);
        });
    }

    @Test
    @DisplayName("Выход с пустым refresh-токеном возвращает ошибку валидации")
    public void emptyRefreshTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel("");

        LogoutValidationErrorResponseModel logoutResponse =
                step("Выход с пустым refresh-токеном", () ->
                        api.auth.logoutWithValidationError(logoutData));

        step("Проверка ошибки валидации refresh", () ->
                assertThat(logoutResponse.refresh()).containsExactly(BLANK_FIELD_ERROR));
    }

    @Test
    @DisplayName("Повторный выход с тем же refresh-токеном возвращает ошибку")
    public void repeatedLogoutTest() {
        String refreshToken =
                step("Подготовка данных: регистрация и авторизация пользователя", () ->
                        registerAndLogin());

        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        step("Выход из аккаунта", () ->
                api.auth.logout(logoutData));

        LogoutInvalidTokenResponseModel secondLogoutResponse =
                step("Повторный выход с тем же refresh-токеном", () ->
                        api.auth.logoutWithInvalidToken(logoutData));

        step("Проверка ответа", () -> {
            assertThat(secondLogoutResponse.detail()).isEqualTo(LOGOUT_TOKEN_BLACKLISTED_ERROR);
            assertThat(secondLogoutResponse.code()).isEqualTo(INVALID_TOKEN_CODE);
        });
    }
}
