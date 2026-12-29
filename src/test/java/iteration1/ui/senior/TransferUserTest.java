package iteration1.ui.senior;

import api.generators.RandomData;
import api.models.*;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;

import java.util.List;

import static common.utils.TestData.MAX_DEPOSIT_AMOUNT;
import static org.assertj.core.api.Assertions.assertThat;

public class TransferUserTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanMakeTransfer() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер
        new UserDashboard()
                .open()
                .openTransferPage()
                .chooseAnAccount(firstAccountNumber)
                .enterRecipientName(userRequest.getUsername())
                .enterRecipientAccountNumber(secondAccountNumber)
                .enterAmount(String.valueOf(amount))
                .confirmDetails()
                .sendTransfer()
                .checkAlertMessageAndAccept(
                        BankAlert.TRANSFER_MADE_SUCCESSFULLY.getMessage()
                                .formatted(amount, secondAccountNumber));


        // Проверяем транзакции через API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        assertThat(existingTransactions).hasSize(2);

        assertThat(existingTransactions).anySatisfy(transaction -> {
            assertThat(transaction.getAmount()).isEqualTo(amount);
            assertThat(transaction.getType()).isEqualTo(TransactionType.TRANSFER_OUT.getValue());
        });
    }

    //НЕГАТИВНЫЕ КЕЙСЫ
    @Test
    @UserSession
    public void userCannotTransferWithInvalidAccount() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер с невалидным номером счёта
        new UserDashboard()
                .open()
                .openTransferPage()
                .chooseAnAccount(firstAccountNumber)
                .enterRecipientName(userRequest.getUsername())
                .enterRecipientAccountNumber("ACC2900")
                .enterAmount(String.valueOf(amount))
                .confirmDetails()
                .sendTransfer()
                .checkAlertMessageAndAccept(BankAlert.TRANSFER_UNSUCCESSFUL.getMessage());

        // Проверяем транзакции через API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        // Проверяем, что депозит есть, а перевод не создан
        assertThat(existingTransactions).hasSize(1);

        assertThat(existingTransactions).noneMatch(transaction ->
                transaction.getAmount() == amount &&
                        transaction.getType().equals(TransactionType.TRANSFER_OUT.getValue()));
    }

    @Test
    @UserSession
    public void userCannotTransferWithoutCheckbox() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер
        new UserDashboard()
                .open()
                .openTransferPage()
                .chooseAnAccount(firstAccountNumber)
                .enterRecipientName(userRequest.getUsername())
                .enterRecipientAccountNumber(secondAccountNumber)
                .enterAmount(String.valueOf(amount))
                .sendTransfer()
                .checkAlertMessageAndAccept
                        (BankAlert.TRANSFER_NOT_CONFIRMED.getMessage());


        // ШАГ 8: проверка, что транзакция с трансфером НЕ была создана на API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        assertThat(existingTransactions).hasSize(1);

        assertThat(existingTransactions).noneMatch(transaction ->
                transaction.getAmount() == amount &&
                        transaction.getType().equals(TransactionType.TRANSFER_OUT.getValue()));
    }

    @Test
    @UserSession
    public void userCanRepeatTransfer() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(firstAccount.getId())
                .receiverAccountId(secondAccount.getId())
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);

        // ШАГИ ТЕСТА
        // ШАГ 8: юзер выполняет трансфер
        // ШАГ 9: находит TRANSFER_OUT и нажимает Repeat
        // ШАГ 10: выбирает счёт для повторного перевода
        // ШАГ 11: подтверждает данные перевода
        // ШАГ 12: отправляет повторный перевод
        new UserDashboard()
                .open()
                .openTransferPage()
                .transferAgain()
                .chooseAnAccount(firstAccountNumber)
                .findTransfer()
                .selectAccountForRepeatTransfer(firstAccountNumber)
                .confirmDetailsForRepeatTransfer()
                .sendRepeatTransfer()
                .checkAlertMessageAndAccept(
                        BankAlert.TRANSFER_REPEAT_SUCCESSFULLY.getMessage()
                                .formatted(amount, firstAccount.getId(), secondAccount.getId()));

        // ШАГ 13: проверка, что транзакция с трансфером была создана на API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        assertThat(existingTransactions).hasSize(3);

    }

    @Disabled("Поиск транзакций по имени отсутствует в версии фронтенда preprod_version")
    @Test
    @UserSession
    public void userCanRepeatTransferWithSearch() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(firstAccount.getId())
                .receiverAccountId(secondAccount.getId())
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);

        // ШАГИ ТЕСТА
        // ШАГ 8: юзер выполняет трансфер
        // ШАГ 9: вводит username в поле поиска
        // ШАГ 10: нажимает Search Transactions
        // ШАГ 11: находит TRANSFER_OUT и нажимает Repeat
        // ШАГ 12: выбирает счёт для повторного перевода
        // ШАГ 13: подтверждает данные перевода
        // ШАГ 14: отправляет повторный перевод
        new UserDashboard()
                .open()
                .openTransferPage()
                .transferAgain()
                .searchByName(userRequest.getUsername())
                .searchTransactions()
                .findTransfer()
                .selectAccountForRepeatTransfer(secondAccountNumber)
                .confirmDetailsForRepeatTransfer()
                .sendRepeatTransfer()
                .checkAlertMessageAndAccept
                        (BankAlert.TRANSFER_REPEAT_SUCCESSFULLY.getMessage() + secondAccount.getId() +  " to " + firstAccount.getId() + "!");


        // ШАГ 15: проверка, что транзакция с трансфером была создана на API
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        assertThat(existingTransactions).hasSize(3);
    }

    //негативный тест с поиском транзакции
    @Disabled("Поиск транзакций по имени отсутствует в версии фронтенда preprod_version")
    @Test
    @UserSession
    public void userCannotRepeatTransferWithSearchWithInvalidData() {
        // Получаем пользователя
        CreateUserRequest userRequest = SessionStorage.getUser(1);

        // Создаём два счёта
        AccountResponse firstAccount = UserSteps.createAccountForUser(userRequest);
        AccountResponse secondAccount = UserSteps.createAccountForUser(userRequest);

        String firstAccountNumber = firstAccount.getAccountNumber();
        String secondAccountNumber = secondAccount.getAccountNumber();

        int amount = RandomData.getRandomAmountUpTo600();

        // Выполняем депозит на первый счёт
        UserSteps.makeDeposit(userRequest, firstAccount.getId(), MAX_DEPOSIT_AMOUNT);

        // Выполняем трансфер
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(firstAccount.getId())
                .receiverAccountId(secondAccount.getId())
                .amount(amount)
                .build();

        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);

        // ШАГИ ТЕСТА
        // ШАГ 8: юзер выполняет трансфер
        // ШАГ 9: вводим невалидное имя в поле поиска
        String invalidName = RandomData.getInvalidName();
        // ШАГ 10: нажимает Search Transactions
        new UserDashboard()
                .open()
                .openTransferPage()
                .transferAgain()
                .searchByName(invalidName)
                .searchTransactions()
                .checkAlertMessageAndAccept
                        (BankAlert.WRONG_USERNAME.getMessage());

        // ШАГ 12: проверяем, что исходные транзакции не изменились
        List<TransactionResponse> existingTransactions =
                SessionStorage.getSteps(1).getAccountTransactions(firstAccount.getId());

        assertThat(existingTransactions).hasSize(2);
    }
}
