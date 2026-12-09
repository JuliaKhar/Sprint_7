package org.example.tests.courier;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.tests.base.BaseTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Логин курьера")
public class CourierLoginTest extends BaseTest {

    private Courier courier;
    private Integer createdCourierId;

    //Шаги
    @Step("Подготовка тестового курьера с уникальными данными")
    public Courier prepareRandomCourier() {
        return Courier.getRandom();
    }

    @Step("Подготовка курьера с неверным логином: реальный пароль, случайный логин")
    public Courier prepareCourierWithWrongLogin() {
        return new Courier(Courier.getRandom().getLogin(), courier.getPassword(), courier.getFirstName());
    }

    @Step("Подготовка курьера с неверным паролем: реальный логин, случайный пароль")
    public Courier prepareCourierWithWrongPassword() {
        return new Courier(courier.getLogin(), Courier.getRandom().getPassword(), courier.getFirstName());
    }

    @Step("Подготовка курьера без поля «логин»")
    public Courier prepareCourierWithoutLogin() {
        return new Courier(null, courier.getPassword(), courier.getFirstName());
    }

    @Step("Подготовка курьера без поля «пароль»")
    public Courier prepareCourierWithoutPassword() {
        return new Courier(courier.getLogin(), null, courier.getFirstName());
    }


    @Step("Создание курьера")
    public Response createCourier(Courier courier) {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Логин курьера")
    public Response loginCourier(Courier courier) {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удаление курьера: id={courierId}")
    public void deleteCourier(Integer courierId) {
        RestAssured.given()
                .header("Content-type", "application/json")
                .when()
                .delete("/api/v1/courier/{courierId}", courierId);
    }

    @Step("Получение id курьера из ответа логина")
    public Integer getCourierId(Response loginResponse) {
        return loginResponse.jsonPath().getInt("id");
    }

    @Step("Проверка: код ответа = expectedCode")
    public void checkStatusCode(Response response, int expectedCode) {
        response
                .then()
                .statusCode(expectedCode);
    }

    @Step("Проверка: тело ответа содержит id")
    public void checkIdPresent(Response response) {
        response
                .then()
                .body("id", notNullValue());
    }

    @Step("Проверка: тело ответа содержит сообщение об ошибке (message)")
    public void checkErrorMessage(Response response, String message) {
        response
                .then()
                .body("message", equalTo(message));
    }

    @Step("Проверка: id положительный")
    public void checkIdPositive(int id) {
        assertTrue(id > 0, "id должен быть положительным числом");
    }

    //Выполнение для каждого теста
    //Пользователь создаётся перед тестом и удаляется после
    @BeforeEach
    public void createCourierForLogin() {
        courier = prepareRandomCourier();
        Response createResponse = createCourier(courier);
        checkStatusCode(createResponse, 201);
        createdCourierId = getCourierId(loginCourier(courier));
    }

    @AfterEach
    public void tearDown() {
        if (createdCourierId != null) {
            deleteCourier(createdCourierId);
        }
    }


    //Тесты
    @Test
    @DisplayName("Курьер может авторизоваться: 200 и возвращается id")
    public void loginCourierReturns200AndId() {
        Response response = loginCourier(courier);
        checkStatusCode(response, 200);
        checkIdPresent(response);
    }

    @Test
    @DisplayName("Ошибка 404 и сообщение об ошибке при неверном логине")
    public void loginWithWrongLoginReturns404AndErrorMessage() {
        Response response = loginCourier(prepareCourierWithWrongLogin());
        checkStatusCode(response, 404);
        checkErrorMessage(response, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Ошибка 404 и сообщение об ошибке при неверном пароле")
    public void loginWithWrongPasswordReturns404AndErrorMessage() {
        Response response = loginCourier(prepareCourierWithWrongPassword());
        checkStatusCode(response, 404);
        checkErrorMessage(response, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Ошибка 404 и сообщение об ошибке при авторизации под несуществующим пользователем")
    public void loginNonExistentUserReturns404AndErrorMessage() {
        Response response = loginCourier(prepareRandomCourier());
        checkStatusCode(response, 404);
        checkErrorMessage(response, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Ошибка 400 и сообщение об ошибке при авторизации без поля логин")
    public void loginWithoutLoginReturns400AndErrorMessage() {
        Response response = loginCourier(prepareCourierWithoutLogin());
        checkStatusCode(response, 400);
        checkErrorMessage(response, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Ошибка 400 и сообщение об ошибке при авторизации без поля пароль")
    public void loginWithoutPasswordReturns400AndErrorMessage() {
        Response response = loginCourier(prepareCourierWithoutPassword());
        checkStatusCode(response, 400);
        checkErrorMessage(response, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Успешный логин возвращает id больше нуля")
    public void loginReturnsPositiveId() {
        int id = getCourierId(loginCourier(courier));
        checkIdPositive(id);
    }

}
