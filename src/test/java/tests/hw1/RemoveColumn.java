package tests.hw1;

import io.qameta.allure.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import tests.BaseTest;

import java.io.File;
import java.util.HashMap;

import static io.restassured.RestAssured.given;

@Epic("E2E тесты для создания пространства, доски, создание новой колонки и удаление ее")
public class RemoveColumn extends BaseTest {
    private final HashMap<String, String> dataMap = new HashMap<>();

    @Step("Создание пространства")
    @Description("Пространство с названием SpaceForRemoveColumn")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 1)
    public void createNewSpace() {
        File jsonFile = new File("src\\test\\resources\\jsonFiles\\createSpaceForRemove.json");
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
        Assert.assertEquals(response.jsonPath().getString("title"), "SpaceForRemove");
        Assert.assertEquals(response.jsonPath().getString("archived"), "false");
        Assert.assertEquals(response.jsonPath().getString("external_id"), "1");
        Assert.assertNotEquals(response.jsonPath().getString("id"),null);
    }

    @Step("Создание доски")
    @Description("Доска с названием BoardForRemoveColumn")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 2)
    public void createBoard() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"BoardForRemoveColumn\",\n" +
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
        Assert.assertEquals(response.jsonPath().getString("title"), "BoardForRemoveColumn");
        Assert.assertEquals(200, response.statusCode());
    }

    @Step("Создание новой колонки")
    @Description("Колонка с названием ColumnForRemove")
    @Severity(SeverityLevel.NORMAL)
    @Test(priority = 3)
    public void createColumn() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"title\": \"ColumnForRemove\",\n" +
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
        dataMap.put("new_column_id", response.jsonPath().getString("id"));
        Assert.assertEquals(response.jsonPath().getString("title"), "ColumnForRemove");
        Assert.assertEquals(200, response.statusCode());
    }

    @Step("Удаление созданной колонки")
    @Description("Колонка с названием ColumnForRemove")
    @Severity(SeverityLevel.CRITICAL)
    @Test(priority = 4)
    public void removeColumn() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body("{\n" +
                        " \"force\": true\n"  +
                        "}")
                .when()
                .delete(constants.BOARDS + "/" + dataMap.get("board_id") + "/" + constants.COLUMNS + "/" + dataMap.get("new_column_id"))
                .then()
                .log()
                .all()
                .extract().response();
        Assert.assertEquals(200, response.statusCode());
    }
}
