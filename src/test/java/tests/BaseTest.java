package tests;

import constants.Constants;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

import static io.restassured.RestAssured.baseURI;

public class BaseTest {

    public String token = "Bearer 940462fb-fd37-4952-853d-44cfa0af384e";
    public Constants constants = new Constants();

    @BeforeTest
    public void setup() {
        baseURI = "https://ivanovma1986.kaiten.ru/api/latest";
        RestAssured.filters(new AllureRestAssured());
    }

    @AfterTest
    public void tearDown() {

    }
}

// allure serve ./target/allure-results (запуск отчета в алюре)
