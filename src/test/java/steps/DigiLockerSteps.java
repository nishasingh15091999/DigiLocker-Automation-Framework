package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import org.testng.Assert;

import com.github.tomakehurst.wiremock.WireMockServer;
import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class DigiLockerSteps {

    private WireMockServer wireMockServer;
    private final String BASE_URL = "http://localhost:8085";

    private Response initResponse;
    private Response fillDetailsResponse;
    private Response otpResponse;
    private Response submitOtpResponse;
    private Response callbackResponse;

    @Given("DigiLocker init API is called")
    public void digi_locker_init_api_is_called() {
        // Start WireMock server
        wireMockServer = new WireMockServer(8085);
        wireMockServer.start();
        configureFor("localhost", 8085);

        // Stub APIs
        stubFor(post(urlEqualTo("/digilocker/init"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{ \"dgl_link\": \"" + BASE_URL + "/fillDetails\" }")
                        .withStatus(200)));

        stubFor(post(urlEqualTo("/fillDetails"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{ \"status\": \"DETAILS_FILLED\" }")
                        .withStatus(200)));

        stubFor(post(urlEqualTo("/generateOTP"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{ \"otp\": \"123456\" }")
                        .withStatus(200)));

        stubFor(post(urlEqualTo("/submitOTP"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{ \"status\": \"VERIFIED\" }")
                        .withStatus(200)));

        // Call /digilocker/init API
        initResponse = RestAssured.given()
                .baseUri(BASE_URL)
                .post("/digilocker/init");

        Assert.assertEquals(initResponse.getStatusCode(), 200);
        System.out.println("DigiLocker init response: " + initResponse.asString());
    }

    @When("Customer completes DigiLocker verification")
    public void customer_completes_digi_locker_verification() {
        // 1️⃣ Fill customer details
        fillDetailsResponse = RestAssured.given()
                .baseUri(BASE_URL)
                .post("/fillDetails");
        Assert.assertEquals(fillDetailsResponse.getStatusCode(), 200);

        // 2️⃣ Generate OTP
        otpResponse = RestAssured.given()
                .baseUri(BASE_URL)
                .post("/generateOTP");
        Assert.assertEquals(otpResponse.getStatusCode(), 200);
        String otp = otpResponse.jsonPath().getString("otp");
        System.out.println("Generated OTP: " + otp);

        // 3️⃣ Submit OTP
        submitOtpResponse = RestAssured.given()
                .baseUri(BASE_URL)
                .body("{ \"otp\": \"" + otp + "\" }")
                .post("/submitOTP");

        Assert.assertEquals(submitOtpResponse.getStatusCode(), 200);
        callbackResponse = submitOtpResponse; // store for final validation
    }

    @Then("Verification should be completed successfully")
    public void verification_should_be_completed_successfully() {
        Assert.assertEquals(callbackResponse.getStatusCode(), 200);
        Assert.assertEquals(callbackResponse.jsonPath().getString("status"), "VERIFIED");
        System.out.println("Customer verified successfully via DigiLocker!");

        // Stop WireMock server
        wireMockServer.stop();
    }
}
