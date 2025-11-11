import Entities.BookingDates;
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

public class BookingDatesTests {
    public static Faker faker;
    private static RequestSpecification request;
    private static BookingDates bookingDates;

    @BeforeAll
    public static void Setup(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        faker = new Faker();
        bookingDates = new BookingDates("2025-01-10", "2025-01-15");
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter(), new ErrorLoggingFilter());
    }

    @BeforeEach
    void setRequest(){
        request = given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .auth().basic("admin", "password123");
    }

    @Test
    public void getAllBookings_returnOk(){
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
    public void createBooking_WithValidDates_returnOk(){
        given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .when()
                .body(bookingDates)
                .post("/booking")
                .then()
                .assertThat()
                .statusCode(anyOf(is(200), is(201)))
                .contentType(ContentType.JSON)
                .and()
                .time(lessThan(2000L));
    }

    @Test
    public void validateBookingDates_NotNullOrEmpty(){
        Assertions.assertNotNull(bookingDates.getCheckin());
        Assertions.assertFalse(bookingDates.getCheckin().isEmpty());
        Assertions.assertNotNull(bookingDates.getCheckout());
        Assertions.assertFalse(bookingDates.getCheckout().isEmpty());
    }

    @Test
    public void createBookingDates_ValidateResponseSchema(){
        given().config(RestAssured.config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
                .contentType(ContentType.JSON)
                .when()
                .body(bookingDates)
                .post("/booking")
                .then()
                .body(matchesJsonSchemaInClasspath("createBookingDatesSchema.json"))
                .and()
                .statusCode(anyOf(is(200), is(201)));
    }

    @Test
    public void validateCheckinBeforeCheckout(){
        String checkin = bookingDates.getCheckin();
        String checkout = bookingDates.getCheckout();
        Assertions.assertTrue(checkout.compareTo(checkin) > 0);
    }
}