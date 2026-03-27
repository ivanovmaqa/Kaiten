package tests;

import io.qameta.allure.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CreateSpace extends BaseTest{

    @Step("Создание нового пространства (space)")
    @Description("Создание нового пространства")
    @Severity(SeverityLevel.NORMAL)
    @Test
    public void createNewSpace() {
    Response response = given()
            .contentType(ContentType.JSON)
            .header("Authorization", token)
            .body("{\n" +
                    " \"title\": \"rest-assured\",\n" +
                    " \"external_id\": 1}")
            .when()
            .post(constants.SPACES)
            .then()
            .log()
            .all()
            .extract().response();
    Assert.assertEquals(200, response.statusCode());
    Assert.assertEquals(response.jsonPath().getString("title"), "rest-assured");
    Assert.assertNotEquals(response.jsonPath().getString("title"), "rest");
    Assert.assertEquals(response.jsonPath().getString("archived"), "false");
    Assert.assertEquals(response.jsonPath().getString("external_id"), "1");
}
}
