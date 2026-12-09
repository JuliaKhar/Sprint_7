package org.example.tests.orders;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.tests.base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Список заказов")
public class OrdersListTest extends BaseTest {

    //Шаги
    @Step("Получение полного списка заказов")
    public Response getOrdersList() {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .when()
                .get("/api/v1/orders");
    }

    @Step("Проверка: код ответа = expectedCode")
    public void checkStatusCode(Response response, int expectedCode) {
        response
                .then()
                .statusCode(expectedCode);
    }

    @Step("Проверка: в ответе есть заполненный orders")
    public void checkOrdersArrayPresent(Response response) {
        response
                .then()
                .body("orders", notNullValue());
    }

    //Тесты
    @Test
    @DisplayName("При получении списка заказов в тело ответа возвращается список заказов orders")
    public void ordersListReturns200AndOrdersArray() {
        Response response = getOrdersList();
        checkStatusCode(response, 200);
        checkOrdersArrayPresent(response);
    }

}
