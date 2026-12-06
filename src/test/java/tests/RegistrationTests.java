package tests;

import models.registration.ExistingUserResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationValidationErrorResponseModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static tests.TestData.*;

@DisplayName("Регистрация")
public class RegistrationTests extends TestBase {

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        // оставляем генерацию данных в тесте, чтобы каждый запуск был с новыми пользователями
        username = "user_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse =
                step("Регистрация пользователя", () ->
                        api.users.register(registrationData));

        step("Проверка данных зарегистрированного пользователя", () -> {
            assertThat(registrationResponse.id()).isGreaterThan(0);
            assertThat(registrationResponse.username()).isEqualTo(username);
            assertThat(registrationResponse.firstName()).isEqualTo("");
            assertThat(registrationResponse.lastName()).isEqualTo("");
            assertThat(registrationResponse.email()).isEqualTo("");

            assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
        });
    }

    @Test
    @DisplayName("Повторная регистрация с существующим username возвращает ошибку")
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel firstRegistrationResponse =
                step("Регистрация пользователя", () ->
                        api.users.register(registrationData));

        step("Проверка данных первой регистрации", () ->
                assertThat(firstRegistrationResponse.username()).isEqualTo(username));

        ExistingUserResponseModel secondRegistrationResponse =
                step("Повторная регистрация того же пользователя", () ->
                        api.users.registerExistingUser(registrationData));

        step("Проверка сообщения об ошибке", () -> {
            String expectedError = REGISTRATION_EXISTING_USER_ERROR;
            String actualError = secondRegistrationResponse.username().get(0);
            assertThat(actualError).isEqualTo(expectedError);
        });
    }

    @Test
    @DisplayName("Регистрация с пустым username возвращает ошибку валидации")
    public void emptyUsernameRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel("", password);

        RegistrationValidationErrorResponseModel registrationResponse =
                step("Регистрация с пустым username", () ->
                        api.users.registerWithValidationError(registrationData));

        step("Проверка ошибки валидации username", () ->
                assertThat(registrationResponse.username()).containsExactly(BLANK_FIELD_ERROR));
    }

    @Test
    @DisplayName("Регистрация с пустым password возвращает ошибку валидации")
    public void emptyPasswordRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, "");

        RegistrationValidationErrorResponseModel registrationResponse =
                step("Регистрация с пустым password", () ->
                        api.users.registerWithValidationError(registrationData));

        step("Проверка ошибки валидации password", () ->
                assertThat(registrationResponse.password()).containsExactly(BLANK_FIELD_ERROR));
    }
}
