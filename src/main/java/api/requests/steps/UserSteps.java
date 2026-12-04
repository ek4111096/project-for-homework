package api.requests.steps;

//import api.models.AccountResponse;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.MakeDepositRequest;
import api.models.TransactionResponse;
import api.requests.GetAccountTransactionsRequester;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.List;

public class UserSteps {
    private String username;
    private String password;

    public UserSteps(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public  List<AccountResponse> getAllAccounts() {
        return new ValidatedCrudRequester<AccountResponse>(
                RequestSpecs.authAsUser(username, password),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.requestReturnsOK()).getAll(AccountResponse[].class);
    }

    public static AccountResponse createAccountForUser(CreateUserRequest user) {
        return new ValidatedCrudRequester<AccountResponse>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.ACCOUNTS,
                ResponseSpecs.entityWasCreated())
                .post();
    }

    public static void makeDeposit(CreateUserRequest userRequest, long accountId, double amount) {
        MakeDepositRequest depositRequest = MakeDepositRequest.builder()
                .accountId(accountId)
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);
    }

    public List<TransactionResponse> getAccountTransactions(long accountId) {
        TransactionResponse[] transactions = new GetAccountTransactionsRequester(
                RequestSpecs.authAsUser(username, password),
                ResponseSpecs.requestReturnsOK())
                .get(accountId)
                .extract()
                .as(TransactionResponse[].class);

        return List.of(transactions);
    }
}