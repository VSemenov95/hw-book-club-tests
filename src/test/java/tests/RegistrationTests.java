package tests;

import models.login.RequiredFieldsResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.BaseSpec.requestSpec;
import static specs.registration.RegistrationSpec.*;
import static tests.TestData.*;

@DisplayName("Проверка регистрации пользователя")
public class RegistrationTests extends TestBase {
    TestData testData = new TestData();

    @Test
    @DisplayName("Успешная регистрация")
    public void successfulRegistration() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(testData.username, testData.password);

        SuccessfulRegistrationResponseModel registrationResponse = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);

        assertThat(registrationResponse.username()).isEqualTo(testData.username);
        assertThat(registrationResponse.firstName()).isEqualTo("");
        assertThat(registrationResponse.lastName()).isEqualTo("");
        assertThat(registrationResponse.email()).isEqualTo("");

        assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }

    @Test
    @DisplayName("Регистрация существующего пользователя")
    public void existingUserInvalidRegistration() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(testData.username, testData.password);

        SuccessfulRegistrationResponseModel firstRegistrationResponse = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);

        assertThat(firstRegistrationResponse.username()).isEqualTo(testData.username);

        RequiredFieldsResponseModel secondRegistrationResponse = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(negativeRegistrationResponseSpec)
                .extract()
                .as(RequiredFieldsResponseModel.class);

        String actualError = secondRegistrationResponse.username().get(0);
        assertThat(actualError).isEqualTo(REGISTRATION_EXISTING_USER_ERROR);
    }

    @Test
    @DisplayName("Регистрация с пустым полем \"Username\"")
    public void emptyUsernameFieldRegistration() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel("", testData.password);

        RequiredFieldsResponseModel emptyUserResponseModel = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(negativeRegistrationResponseSpec)
                .extract()
                .as(RequiredFieldsResponseModel.class);

        String actualError = emptyUserResponseModel.username().get(0);
        assertThat(actualError).isEqualTo(EMPTY_FIELD_ERROR);
    }

    @Test
    @DisplayName("Успешная валидация поля \"Username\" с вводом 151 символа")
    public void validationLengthCharactersRegistrationInUsername() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(testData.longUsername, testData.password);

        RequiredFieldsResponseModel longUserResponseModel = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(negativeRegistrationResponseSpec)
                .extract()
                .as(RequiredFieldsResponseModel.class);

        String actualError = longUserResponseModel.username().get(0);
        assertThat(actualError).isEqualTo(MORE_THAN_150_CHARACTERS_ERROR);
    }

    @Test
    @DisplayName("Проверка граничного значения поля \"Username\" с вводом 150 символов при регистрации")
    public void maxCharactersRegistrationInUsername() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(testData.usernameIsMaxCharacters, testData.password);

        SuccessfulRegistrationResponseModel registrationResponse = given(requestSpec)
                .body(registrationData)
                .when()
                .post("/users/register/")
                .then()
                .spec(successRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);

            assertThat(registrationResponse.username()).isEqualTo(testData.usernameIsMaxCharacters);
            assertThat(registrationResponse.firstName()).isEqualTo("");
            assertThat(registrationResponse.lastName()).isEqualTo("");
            assertThat(registrationResponse.email()).isEqualTo("");
            assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }
}