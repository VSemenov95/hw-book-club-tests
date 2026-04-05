package tests;

import models.login.LoginBodyModel;
import models.login.RequiredFieldsResponseModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.InvalidCredentialsResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.BaseSpec.requestSpec;
import static specs.login.LoginSpec.*;
import static specs.registration.RegistrationSpec.*;
import static tests.TestData.*;

@DisplayName("Проверка авторизации пользователя")
public class LoginTests extends TestBase {
    TestData testData = new TestData();

    @Test
    @DisplayName("Успешная авторизация")
    public void successfulLogin() {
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

        LoginBodyModel loginData = new LoginBodyModel(testData.username, testData.password);

        SuccessfulLoginResponseModel loginResponse = given(requestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successLoginResponseSpec)
                .extract().as(SuccessfulLoginResponseModel.class);

        String expectedTokenPath = LOGIN_TOKEN_PREFIX;
        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();

        assertThat(actualAccess).startsWith(expectedTokenPath);
        assertThat(actualRefresh).startsWith(expectedTokenPath);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    public void invalidCredentialLogin() {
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

        LoginBodyModel loginData = new LoginBodyModel(testData.username, testData.password + "1");

        InvalidCredentialsResponseModel loginResponse = given(requestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(invalidCredentialLoginResponseSpec)
                .extract().as(InvalidCredentialsResponseModel.class);

        String actualDetail = loginResponse.detail();
        assertThat(actualDetail).isEqualTo(LOGIN_INVALID_CREDENTIALS_ERROR);
    }

    @Test
    @DisplayName("Авторизация с незаполненным полем \"Username\"")
    public void emptyUsernameFieldLogin() {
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

        LoginBodyModel loginData = new LoginBodyModel("", testData.password);

        RequiredFieldsResponseModel emptyUsernameLoginResponse = given(requestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(emptyFieldLoginResponseSpec)
                .extract()
                .as(RequiredFieldsResponseModel.class);

        String actualUsername = emptyUsernameLoginResponse.username().get(0);
        assertThat(actualUsername).isEqualTo(EMPTY_FIELD_ERROR);
    }
}