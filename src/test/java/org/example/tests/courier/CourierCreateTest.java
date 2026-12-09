package org.example.tests.courier;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.tests.base.BaseTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Создание курьера")
public class CourierCreateTest extends BaseTest {

    private Integer createdCourierId;

    //Шаги
    @Step("Подготовка тестового курьера с уникальными данными")
    public Courier prepareRandomCourier() {
        return Courier.getRandom();
    }

    @Step("Подготовка тестового курьера без логина")
    public Courier prepareCourierWithoutLogin() {
        return Courier.withoutLogin();
    }

    @Step("Подготовка тестового курьера без пароля")
    public Courier prepareCourierWithoutPassword() {
        return Courier.withoutPassword();
    }

    @Step("Подготовка тестового курьера без FirstName")
    public Courier prepareCourierWithoutFirstName() {
        return Courier.withoutFirstName();
    }

    @Step("Подготовка дубликата курьера по логину: тот же логин, другой пароль")
    public Courier prepareDuplicateLoginCourier(Courier duplicateLogin) {
        return new Courier(duplicateLogin.getLogin(), "newPass", "newFirstName");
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

    @Step("Проверка: тело ответа содержит ok=true")
    public void checkOkIsTrue(Response response) {
        response
                .then()
                .body("ok", equalTo(true));
    }

    @Step("Проверка: тело ответа содержит сообщение об ошибке (message)")
    public void checkErrorMessage(Response response, String message) {
        response
                .then()
                .body("message", equalTo(message));
    }

    //Выполнение для каждого теста
    @AfterEach
    public void tearDown() {
        // Удаляем созданного курьера, если он был создан
        if (createdCourierId != null) {
            deleteCourier(createdCourierId);
        }
    }


    //Тесты
    @Test
    @DisplayName("Курьер успешно создаётся: 201 и ok=true")
    public void createCourierReturns201AndOk() {
        Courier courier = prepareRandomCourier();
        Response response = createCourier(courier);

        checkStatusCode(response, 201);
        checkOkIsTrue(response);

        // Запоминаем id для очистки
        createdCourierId = getCourierId(loginCourier(courier));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров: 409 и сообщение об ошибке")
    public void createDuplicateCourierReturns409AndErrorMessage() {
        Courier courier = prepareRandomCourier();
        Response firstCourier = createCourier(courier);
        checkStatusCode(firstCourier, 201);
        // Запоминаем id для очистки
        createdCourierId = getCourierId(loginCourier(courier));

        Response duplicateCourier = createCourier(courier);
        checkStatusCode(duplicateCourier, 409);
        checkErrorMessage(duplicateCourier, "Этот логин уже используется. Попробуйте другой.");
    }

    @Test
    @DisplayName("Если при создании курьера нет обязательного поля login: 400 и сообщение об ошибке")
    public void createCourierWithoutLoginReturns400AndErrorMessage() {
        Courier courier = prepareCourierWithoutLogin();
        Response response = createCourier(courier);
        checkStatusCode(response, 400);
        checkErrorMessage(response, "Недостаточно данных для создания учетной записи");
    }

    @Test
    @DisplayName("Если при создании курьера нет обязательного поля password: 400 и сообщение об ошибке")
    public void createCourierWithoutPasswordReturns400AndErrorMessage() {
        Courier courier = prepareCourierWithoutPassword();
        Response response = createCourier(courier);
        checkStatusCode(response, 400);
        checkErrorMessage(response, "Недостаточно данных для создания учетной записи");
    }

    //В документации API указано, что ошибка возвращается только при отсутствии логина или пароля,
    // в реализации ошибок про firstName не написано, т.е. оно как будто должно быть необязательное,
    // хотя firstName не указано как необязательное в таблице(несостыковка в документации),
    // сделала тест, как реализованно на данный момент
    @Test
    @DisplayName("Если при создании курьера нет НЕобязательного поля firstName: 201 и ok=true")
    public void createCourierWithoutFirstNameReturns201AndOk() {
        Courier courier = prepareCourierWithoutFirstName();
        Response response = createCourier(courier);

        checkStatusCode(response, 201);
        checkOkIsTrue(response);

        // Запоминаем id для очистки
        createdCourierId = getCourierId(loginCourier(courier));
    }

    @Test
    @DisplayName("Создание курьера с существующим логином возвращает: 409 и сообщение об ошибке")
    public void createCourierWithExistingLoginReturns409AndErrorMessage() {
        Courier courier = prepareRandomCourier();
        Response firstResponse  = createCourier(courier);
        checkStatusCode(firstResponse , 201);
        createdCourierId = getCourierId(loginCourier(courier));

        Courier duplicateCourier = prepareDuplicateLoginCourier(courier);
        Response duplicateResponse = createCourier(duplicateCourier);
        checkStatusCode(duplicateResponse, 409);
        checkErrorMessage(duplicateResponse, "Этот логин уже используется. Попробуйте другой.");
    }

}
