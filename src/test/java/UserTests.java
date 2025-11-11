import Entities.User;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.given;
import static io.restassured.config.LogConfig.logConfig;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class UserTests {
    public static Faker faker;
    private static RequestSpecification request;
    private static User user;

    @BeforeAll
    public static void Setup(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        faker = new Faker();
        user = new User(
                faker.name().username(),
                faker.name().firstName(),
                faker.name().lastName(),
                faker.internet().emailAddress(),
                faker.internet().password(8,12),
                faker.phoneNumber().cellPhone()
        );
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter(), new ErrorLoggingFilter());
    }

    @BeforeEach
    void setRequest(){
        request = given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .auth().basic("admin", "password123");
    }

    @Test
    public void getAllUsers_returnOk(){
        Response response = request
                .when()
                .get("/booking")
                .then()
                .extract()
                .response();

        Assertions.assertNotNull(response);
        Assertions.assertEquals(200, response.statusCode());
    }

    @Test
    public void createUser_WithValidData_returnOk(){
        given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .when()
                .body(user)
                .post("/booking")
                .then()
                .assertThat()
                .statusCode(anyOf(is(200), is(201)))
                .contentType(ContentType.JSON)
                .and()
                .time(lessThan(2000L));
    }

    @Test
    public void validateUserFields_NotNullOrEmpty(){
        Assertions.assertNotNull(user.getUsername());
        Assertions.assertFalse(user.getUsername().isEmpty());
        Assertions.assertNotNull(user.getFirstName());
        Assertions.assertFalse(user.getFirstName().isEmpty());
        Assertions.assertNotNull(user.getLastName());
        Assertions.assertFalse(user.getLastName().isEmpty());
        Assertions.assertNotNull(user.getEmail());
        Assertions.assertTrue(user.getEmail().contains("@"));
        Assertions.assertNotNull(user.getPassword());
        Assertions.assertTrue(user.getPassword().length() >= 8);
        Assertions.assertNotNull(user.getPhone());
        Assertions.assertFalse(user.getPhone().isEmpty());
    }

    @Test
    public void createUser_ValidateResponseSchema(){
        given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .when()
                .body(user)
                .post("/booking")
                .then()
                .body(matchesJsonSchemaInClasspath("createUserSchema.json"))
                .and()
                .statusCode(anyOf(is(200), is(201)));
    }
}