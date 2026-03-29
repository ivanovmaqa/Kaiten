package tests;

import io.qameta.allure.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.util.HashMap;

import static io.restassured.RestAssured.given;

@Epic("E2E тесты для создания пространства, доски, карточки")
public class CreateSpaceBoardCard extends BaseTest {

    private final HashMap<String, String> dataMap = new HashMap<>();

    @Step("Создание пространства")
    @Description("Пространство с названием Rest-assured")
    @Severity(SeverityLevel.MINOR)
    @Test(priority = 1)
    public void createNewSpace() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"rest-assured\",\n" +
                        " \"external_id\": 1" +
                        "}")
                .when()
                .post(constants.SPACES)
                .then()
                .log()
                .all()
                .extract().response();

        dataMap.put("id", response.jsonPath().getString("id"));
        Assert.assertEquals(200, response.statusCode());
        Assert.assertEquals(response.jsonPath().getString("title"), "rest-assured");
        Assert.assertEquals(response.jsonPath().getString("archived"), "false");
        Assert.assertEquals(response.jsonPath().getString("external_id"), "1");
    }

    @Step("Создание доски")
    @Description("Доска с названием TestForQA")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 2)
    public void createBoard() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"TestForQA\",\n" +
                        " \"columns\": [\n" +
                        "   {\n" +
                        "     \"title\": \"To do\",\n" +
                        "     \"type\": 1\n" +
                        "   },\n " +
                        "   {\n" +
                        "     \"title\": \"In progress\",\n" +
                        "     \"type\": 2\n" +
                        "   },\n " +
                        "   {\n" +
                        "     \"title\": \"Done\",\n" +
                        "     \"type\": 3\n" +
                        "   }\n " +
                        " ],\n" +
                        " \"lanes\": [\n" +
                        "   {\n" +
                        "     \"title\": \"Вот что такое lanes\",\n" +
                        "     \"type\": 2\n" +
                        "   }\n " +
                        " ],\n" +
                        " \"description\": \"my description\",\n" +
                        " \"top\": 1,\n" +
                        " \"left\": 1,\n" +
                        " \"default_card_type_id\": 1,\n" +
                        " \"first_image_is_cover\": false,\n" +
                        " \"reset_lane_spent_time\": false,\n" +
                        " \"automove_cards\": false,\n" +
                        " \"backward_moves_enabled\": false,\n" +
                        " \"auto_assign_enabled\": false,\n" +
                        " \"sort_order\": 1,\n" +
                        " \"external_id\": 5\n" +
                        "}")
                .when()
                .post(constants.SPACES + dataMap.get("id") + constants.BOARDS)
                .then()
                .log()
                .all()
                .extract().response();
        dataMap.put("board_id", response.jsonPath().getString("id"));
        dataMap.put("column_id", response.jsonPath().getString("columns.id"));
        Assert.assertEquals(response.jsonPath().getString("title"), "TestForQA");
        Assert.assertEquals(200, response.statusCode());
    }

    @Step("Создание карточки")
    @Description("Карточка с названием First task")
    @Severity(SeverityLevel.BLOCKER)
    @Test(priority = 3)
    public void createCard() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"First task\",\n" +
                        " \"board_id\": " + dataMap.get("board_id") + ",\n" +
                        " \"asap\": false,\n" +
                        " \"due_date\": \"2005-08-09\",\n" +
                        " \"due_date_time_present\": false,\n" +
                        " \"sort_order\": 1,\n" +
                        " \"description\": 1,\n" +
                        " \"expires_later\": false,\n" +
                        " \"size_text\": 1,\n" +
                        " \"column_id\": " + dataMap.get("column_id") + "\n" +
                        "}")
                .when()
                .post(constants.CARDS)
                .then()
                .log()
                .all()
                .extract().response();
        dataMap.put("card_id", response.jsonPath().getString("id"));
        Assert.assertEquals(response.jsonPath().getString("title"), "First task");
        Assert.assertEquals(200, response.statusCode());
    }

    @Step("Добавление файла")
    @Description("Добавления файла с названием fileForAdd")
    @Severity(SeverityLevel.BLOCKER)
    @Test(priority = 4)
    public void attachFileToCard() {
        File pngFile = new File("src\\test\\resources\\jsonFiles\\fileForAdd.png");
        Response response = given()
                .contentType(ContentType.MULTIPART)
                .header("Authorization", token)
                .multiPart("file", pngFile)
                .when()
                .put(constants.CARDS + "/" + dataMap.get("card_id") + "/files")
                .then()
                .log()
                .all()
                .extract().response();
        Assert.assertEquals(200, response.statusCode());
    }
}
