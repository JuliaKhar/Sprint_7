package org.example.tests.orders;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.tests.base.BaseTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;


@DisplayName("Создание заказа")
public class OrderCreateTest extends BaseTest {

    private Integer createdOrderTrack;

    //Шаги
    @Step("Подготовка заказа с цветами или без")
    public Order prepareOrderWithOrWithoutColors(String[] colors) {
        return Order.withOrWithoutColors(colors);
    }


    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/api/v1/orders");
    }

    @Step("Получение track из ответа")
    public int getTrack(Response response) {
        return response.jsonPath().getInt("track");
    }

    @Step("Отмена заказа: track={track}")
    public void cancelOrder(Integer track) {
        RestAssured.given()
                .header("Content-type", "application/json")
                .queryParam("track", track)
                .when()
                .put("/api/v1/orders/cancel");
    }

    @Step("Проверка: код ответа = expectedCode")
    public void checkStatusCode(Response response, int expectedCode) {
        response
                .then()
                .statusCode(expectedCode);
    }

    @Step("Проверка: track в теле ответа больше нуля")
    public void checkTrackPositive(int track) {
        assertTrue(track > 0, "track должен быть положительным числом");
    }

    //Очистка данных после каждого теста
    @AfterEach
    public void tearDown() {
        if (createdOrderTrack != null) {
            cancelOrder(createdOrderTrack);
        }
    }

    //Тесты
    static Stream<Arguments> orderColors() {
        return Stream.of(
                Arguments.of("только BLACK", new String[]{"BLACK"}),
                Arguments.of("только GREY", new String[]{"GREY"}),
                Arguments.of("оба цвета", new String[]{"BLACK", "GREY"}),
                Arguments.of("без цвета", null)
        );
    }

    //Создание заказа с цветами или без дает одинаковый результат, т.к.поле color необязательное
    @ParameterizedTest(name = "{0}")
    @DisplayName("Создание заказа с цветами или без дает одинаковый результат: 201 и track в теле ответа")
    @MethodSource("orderColors")
    public void createOrderWithDifferentColorsOrWithoutColorsReturns201AndTrack(String description, String[] colors) {
        Order order = prepareOrderWithOrWithoutColors(colors);
        Response response = createOrder(order);
        checkStatusCode(response, 201);

        int track = getTrack(response);
        createdOrderTrack = track; // запоминаем для очистки после теста
        checkTrackPositive(track);

    }


}
