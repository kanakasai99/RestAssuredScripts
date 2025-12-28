package httpsMethods;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.util.HashMap;
import io.restassured.response.Response;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * Demonstration of all HTTP methods (GET, POST, PUT, DELETE)
 * using Rest Assured + TestNG on a local JSON Server.
 *this is from personal branch
 this is just for pull command reference
 * Base URL: http://localhost:3000/students
 doing stash
 */
public class HttpMethodDemo {

    // Will store new student ID for update/delete
    String studentId;

    @BeforeClass
    void setup() {
        baseURI = "http://localhost:3000";
    }

    /**
     * 1️⃣ GET – Fetch all students
     */
    @Test(priority = 1)
    void getAllStudents() {
        given()
                .when()
                .get("/students")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))  // Verify list not empty
                .body("[0].id", notNullValue())   // Verify first element has ID
                .log().all();
    }

    /**
     * 2️⃣ POST – Create a new student
     */
    @Test(priority = 2)
    void createStudent() {
        HashMap<String, Object> data = new HashMap<>();
        data.put("name", "John Doe");
        data.put("place", "Hyderabad");
        data.put("phone", "9876543210");
        data.put("courses", new String[]{"Java", "Selenium"});

        Response response =
                given()
                        .contentType("application/json")
                        .body(data)
                        .when()
                        .post("/students")
                        .then()
                        .statusCode(201)
                        .body("name", equalTo("John Doe"))
                        .body("place", equalTo("Hyderabad"))
                        .body("phone", equalTo("9876543210"))
                        .extract().response();

        studentId = response.jsonPath().getString("id");
        System.out.println("✅ Created student ID: " + studentId);
    }

    /**
     * 3️⃣ PUT – Update existing student
     */
    @Test(priority = 3, dependsOnMethods = {"createStudent"})
    void updateStudent() {
        HashMap<String, Object> updatedData = new HashMap<>();
        updatedData.put("name", "John Updated");
        updatedData.put("place", "Chennai");
        updatedData.put("phone", "9999999999");

        given()
                .contentType("application/json")
                .body(updatedData)
                .when()
                .put("/students/" + studentId)
                .then()
                .statusCode(200)
                .body("name", equalTo("John Updated"))
                .body("place", equalTo("Chennai"))
                .body("phone", equalTo("9999999999"))
                .log().all();

        System.out.println("✅ Updated student ID: " + studentId);
    }

    /**
     * 4️⃣ DELETE – Remove student
     */
    @Test(priority = 4, dependsOnMethods = {"updateStudent"})
    void deleteStudent() {
        given()
                .when()
                .delete("/students/" + studentId)
                .then()
                .statusCode(200) // json-server returns 200 on delete success
                .log().all();

        System.out.println("🗑️ Deleted student ID: " + studentId);
    }
}
