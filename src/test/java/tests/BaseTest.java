package tests;

import constants.Constants;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

import static io.restassured.RestAssured.baseURI;

public class BaseTest {

    public String token = "Bearer 940462fb-fd37-4952-853d-44cfa0af384e";
    public Constants constants = new Constants();

    @BeforeTest
    public void setup() {
        baseURI = "https://ivanovma1986.kaiten.ru/api/latest/";
    }

    @AfterTest
    public void tearDown() {

    }
}
