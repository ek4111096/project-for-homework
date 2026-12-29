package api.requests;

import api.models.BaseModel;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;

public class GetAccountTransactionsRequester extends Request {

    public GetAccountTransactionsRequester(
            RequestSpecification requestSpecification,
            ResponseSpecification responseSpecification) {
        super(requestSpecification, responseSpecification);
    }

    public ValidatableResponse get(long accountId) {
        return given()
                .spec(requestSpecification)
                .get("/accounts/" + accountId + "/transactions")
                .then()
                .assertThat()
                .spec(responseSpecification);
    }

    @Override
    public ValidatableResponse get() {
        return null;
    }

    @Override
    public ValidatableResponse post(BaseModel model) {
        return null;
    }

    @Override
    public ValidatableResponse put(BaseModel model) {
        return null;
    }
}
