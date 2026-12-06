package tests;

import models.login.LoginBodyModel;
import models.registration.RegistrationBodyModel;
import models.updateuser.UpdateUserBodyModel;
import models.updateuser.UpdateUserFirstNameBodyModel;
import models.updateuser.UpdateUserInvalidTokenResponseModel;
import models.updateuser.UpdateUserPutBodyModel;
import models.updateuser.UpdateUserResponseModel;
import models.updateuser.UpdateUserValidationErrorResponseModel;
import models.updateuser.UpdateUserWithoutRequiredFieldsBodyModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@DisplayName("Обновление профиля пользователя")
public class UpdateUserTests extends TestBase {

    String username;
    String password;
    String accessToken;

    @BeforeEach
    public void prepareTestData() {
        step("Подготовка данных: регистрация и авторизация пользователя", () -> {
            username = "user_" + System.currentTimeMillis();
            password = "pass_" + System.currentTimeMillis();
            api.users.register(new RegistrationBodyModel(username, password));
            accessToken = api.auth.loginAndGetAccessToken(new LoginBodyModel(username, password));
        });
    }

    @Test
    @DisplayName("PUT: успешная замена всех полей профиля")
    public void successfulPutUpdateUserTest() {
        UpdateUserPutBodyModel updateData =
                new UpdateUserPutBodyModel(username, "Ivan", "Petrov", "ivan.petrov@example.com");

        UpdateUserResponseModel updateResponse =
                step("Замена профиля пользователя", () ->
                        api.users.replaceUser(accessToken, updateData));

        step("Проверка обновлённого профиля", () -> {
            assertThat(updateResponse.username()).isEqualTo(username);
            assertThat(updateResponse.firstName()).isEqualTo("Ivan");
            assertThat(updateResponse.lastName()).isEqualTo("Petrov");
            assertThat(updateResponse.email()).isEqualTo("ivan.petrov@example.com");
        });
    }

    @Test
    @DisplayName("PATCH: успешное частичное обновление профиля")
    public void successfulPatchUpdateUserTest() {
        UpdateUserFirstNameBodyModel updateData = new UpdateUserFirstNameBodyModel("Anna");

        UpdateUserResponseModel updateResponse =
                step("Частичное обновление профиля", () ->
                        api.users.updateUser(accessToken, updateData));

        step("Проверка обновлённого профиля", () -> {
            assertThat(updateResponse.username()).isEqualTo(username);
            assertThat(updateResponse.firstName()).isEqualTo("Anna");
            assertThat(updateResponse.lastName()).isEqualTo("");
            assertThat(updateResponse.email()).isEqualTo("");
        });
    }

    @Test
    @DisplayName("Обновление профиля без токена возвращает ошибку")
    public void updateUserWithoutTokenTest() {
        UpdateUserBodyModel updateData = new UpdateUserBodyModel("Ivan", "Petrov", "ivan.petrov@example.com");

        UpdateUserInvalidTokenResponseModel updateResponse =
                step("Обновление профиля без токена", () ->
                        api.users.updateUserWithoutToken(updateData));

        step("Проверка сообщения об ошибке", () ->
                assertThat(updateResponse.detail()).isEqualTo(UNAUTHORIZED_ERROR));
    }

    @Test
    @DisplayName("Обновление профиля с невалидным токеном возвращает ошибку")
    public void updateUserWithInvalidTokenTest() {
        UpdateUserBodyModel updateData = new UpdateUserBodyModel("Ivan", "Petrov", "ivan.petrov@example.com");

        UpdateUserInvalidTokenResponseModel updateResponse =
                step("Обновление профиля с невалидным токеном", () ->
                        api.users.updateUserWithInvalidToken(updateData));

        step("Проверка ответа", () -> {
            assertThat(updateResponse.detail()).isEqualTo(UPDATE_USER_INVALID_TOKEN_ERROR);
            assertThat(updateResponse.code()).isEqualTo(INVALID_TOKEN_CODE);
        });
    }

    @Test
    @DisplayName("PUT без обязательных полей возвращает ошибку валидации")
    public void putWithoutRequiredFieldsTest() {
        UpdateUserWithoutRequiredFieldsBodyModel updateData =
                new UpdateUserWithoutRequiredFieldsBodyModel(username);

        UpdateUserValidationErrorResponseModel updateResponse =
                step("Замена профиля без обязательных полей", () ->
                        api.users.replaceUserWithValidationError(accessToken, updateData));

        step("Проверка ошибок валидации", () -> {
            assertThat(updateResponse.firstName()).containsExactly(REQUIRED_FIELD_ERROR);
            assertThat(updateResponse.lastName()).containsExactly(REQUIRED_FIELD_ERROR);
            assertThat(updateResponse.email()).containsExactly(REQUIRED_FIELD_ERROR);
        });
    }
}
