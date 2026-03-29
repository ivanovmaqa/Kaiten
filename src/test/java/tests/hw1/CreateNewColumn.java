package tests.hw1;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import tests.BaseTest;

import java.io.File;
import java.util.HashMap;

import static io.restassured.RestAssured.given;

public class CreateNewColumn extends BaseTest {
    private final HashMap<String, String> dataMap = new HashMap<>();

    @Step("Создание пространства")
    @Description("Пространство для добавления новой колонки с названием Test")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 1)
    public void createNewSpace() {
        File jsonFile = new File("src\\test\\resources\\jsonFiles\\createSpace.json");
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body(jsonFile)
                .when()
                .post(constants.SPACES)
                .then()
                .log()
                .all()
                .extract().response();
        dataMap.put("space_id", response.jsonPath().getString("id"));
        Assert.assertEquals(200, response.statusCode());
        Assert.assertNotEquals(400, response.statusCode());
        Assert.assertEquals(response.jsonPath().getString("title"), "test");
        Assert.assertEquals(response.jsonPath().getString("archived"), "false");
        Assert.assertEquals(response.jsonPath().getString("external_id"), "1");
        Assert.assertNotEquals(response.jsonPath().getString("id"),null);
    }

    @Step("Создание доски")
    @Description("Доска с названием BoardForNewColumn")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2)
    public void createBoard() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"BoardForNewColumn\",\n" +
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
                .post(constants.SPACES + dataMap.get("space_id") + constants.BOARDS)
                .then()
                .log()
                .all()
                .extract().response();
        dataMap.put("board_id", response.jsonPath().getString("id"));
        dataMap.put("column_id", response.jsonPath().getString("columns.id"));
        Assert.assertEquals(response.jsonPath().getString("title"), "BoardForNewColumn");
        Assert.assertEquals(200, response.statusCode());
    }

    @Step("Создание новой колонки")
    @Description("Колонка с названием NewColumn")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 3)
    public void createColumn() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"NewColumn\",\n" +
                        " \"sort_order\": 1,\n" +
                        " \"type\": 1,\n" +
                        " \"last_moved_warning_after_days\": 1,\n" +
                        " \"last_moved_warning_after_hours\": 1,\n" +
                        " \"last_moved_warning_after_minutes\": 1,\n" +
                        " \"wip_limit\": 1,\n" +
                        " \"wip_limit_type\": 1,\n" +
                        " \"col_count\": 1,\n" +
                        " \"archive_after_days\": 1,\n" +
                        " \"months_to_hide_cards\": 1,\n" +
                        " \"card_hide_after_days\": 1,\n" +
                        " \"rules\": 1\n" +
                        "}")
                .when()
                .post(constants.BOARDS + "/" + dataMap.get("board_id") + "/" + constants.COLUMNS)
                .then()
                .log()
                .all()
                .extract().response();
        Assert.assertEquals(response.jsonPath().getString("title"), "NewColumn");
        Assert.assertEquals(200, response.statusCode());
    }
}
