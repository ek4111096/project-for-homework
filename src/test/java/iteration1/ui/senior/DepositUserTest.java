package iteration1.ui.senior;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.TransactionResponse;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;


import static common.utils.TestData.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import api.models.*;
import api.requests.GetAccountTransactionsRequester;
import api.specs.ResponseSpecs;

import java.util.List;

public class DepositUserTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanMakeDepositTest() {
        CreateUserRequest user = SessionStorage.getUser(1);

        AccountResponse account = UserSteps.createAccountForUser(user);

        String accountNumber = account.getAccountNumber();

        new UserDashboard()
                .open()
                .openDepositPage()
                .chooseAnAccount(accountNumber)
                .enterAmount(MAX_DEPOSIT_AMOUNT)
                .depositMoney();

        new UserDashboard().checkAlertMessageAndAccept(
                BankAlert.DEPOSIT_MADE_SUCCESSFULLY.getMessage() + account.getId() + "!");

        // Проверяем транзакцию через API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(account.getId());

        assertThat(existingTransactions).hasSize(1);

        assertThat(existingTransactions).anySatisfy(transaction -> {
            assertThat(transaction.getAmount()).isEqualTo(MAX_DEPOSIT_AMOUNT);
            assertThat(transaction.getType())
                    .isEqualTo(TransactionType.DEPOSIT.getValue());
        });
    }

    @Test
    @UserSession
    public void userCannotMakeDepositWithInvalidData() {
        CreateUserRequest user = SessionStorage.getUser(1);

        AccountResponse account = UserSteps.createAccountForUser(user);

        String accountNumber = account.getAccountNumber();

        new UserDashboard()
                .open()
                .openDepositPage()
                .chooseAnAccount(accountNumber)
                .enterAmount(INVALID_AMOUNT_FOR_DEPOSIT)
                .depositMoney();

        new UserDashboard().checkAlertMessageAndAccept
                (BankAlert.DEPOSIT_UNSUCCESSFUL.getMessage());

        // ШАГ 6: проверка, что транзакция с депозитом не была создана на API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(account.getId());

        assertThat(existingTransactions).noneMatch(transaction ->
                transaction.getAmount() == INVALID_AMOUNT_FOR_DEPOSIT &&
                        TransactionType.DEPOSIT.getValue().equals(transaction.getType()));
    }
}
