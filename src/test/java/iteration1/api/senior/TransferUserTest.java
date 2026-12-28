package iteration1.api.senior;

import api.dao.AccountDao;
import api.generators.RandomData;
import api.models.AccountResponse;
import api.generators.RandomData;
import iteration1.api.senior.BaseTest;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.MakeDepositRequest;
import api.models.MakeTransferRequest;
import api.requests.steps.DataBaseSteps;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.stream.Stream;

import static api.generators.TestUtils.repeat;
import static common.utils.TestData.MAX_DEPOSIT_AMOUNT;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class TransferUserTest extends BaseTest {
    @ParameterizedTest
    @ValueSource(doubles = {10000.0, 9999.99})
    public void userCanTransfer(double amount) {
        //Создаём пользователя
        CreateUserRequest userRequest = AdminSteps.createUser();

        //Создаём счёт
        AccountResponse account =
                new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                        .post();

        //Создаём второй счёт
        AccountResponse secondAccount =
                new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                        .post();

        //Создаём запрос на депозит
        MakeDepositRequest depositRequest = MakeDepositRequest.builder()
                .id(account.getId())
                .balance(MAX_DEPOSIT_AMOUNT)
                .build();

        //Выполняем депозит 5 раз
        CrudRequester depositRequester = new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK()
        );

        repeat(5, () -> depositRequester.post(depositRequest));

        // Сохраняем балансы счетов из БД перед трансфером
        AccountDao senderBeforeTransfer = DataBaseSteps.getAccountById(account.getId());
        AccountDao receiverBeforeTransfer = DataBaseSteps.getAccountById(secondAccount.getId());

        //Создаём запрос на трансфер
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(account.getId())
                .receiverAccountId(secondAccount.getId())
                .amount(amount)
                .build();
        //Выполняем трансфер
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);
        //Проверяем состояния сервера через get запрос
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.transferTransactionExists(account.getId(), amount))
                .get(account.getId());

        // Получаем балансы счетов из БД после трансфера
        AccountDao senderAfterTransfer = DataBaseSteps.getAccountById(account.getId());
        AccountDao receiverAfterTransfer = DataBaseSteps.getAccountById(secondAccount.getId());

        // Проверяем, что баланс отправителя уменьшился на сумму трансфера
        assertThat(senderAfterTransfer.getBalance())
                .isEqualTo(senderBeforeTransfer.getBalance() - amount);

        // Проверяем, что баланс получателя увеличился на сумму трансфера
        assertThat(receiverAfterTransfer.getBalance())
                .isEqualTo(receiverBeforeTransfer.getBalance() + amount);
    }

    //Позитивный тест-кейс перевод со счета первого пользователя на счет второго пользователя 1000
    @Test
    public void userCanTransferMoneyToAnotherUser() {

        //Создаём первого пользователя
        CreateUserRequest firstUserRequest = AdminSteps.createUser();

        //Создаём счёт первого пользователя
        AccountResponse firstUserAccount =
                new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(firstUserRequest.getUsername(), firstUserRequest.getPassword()),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                        .post();

        //Создаём второго пользователя
        CreateUserRequest secondUserRequest = AdminSteps.createUser();

        //Создаём счёт второго пользователя
        AccountResponse secondUserAccount =
                new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(secondUserRequest.getUsername(), secondUserRequest.getPassword()),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                        .post();

        //Создаём запрос на депозит
        MakeDepositRequest depositRequest = MakeDepositRequest.builder()
                .id(firstUserAccount.getId())
                .balance(MAX_DEPOSIT_AMOUNT)
                .build();

        //Выполняем депозит 5 раз
        CrudRequester depositRequester = new CrudRequester(RequestSpecs.authAsUser(firstUserRequest.getUsername(), firstUserRequest.getPassword()),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsOK()
        );
        repeat(5, () -> depositRequester.post(depositRequest));

        // Сохраняем балансы обоих счетов из БД до трансфера
        AccountDao firstUserAccountBeforeTransfer =
                DataBaseSteps.getAccountById(firstUserAccount.getId());

        AccountDao secondUserAccountBeforeTransfer =
                DataBaseSteps.getAccountById(secondUserAccount.getId());

        //Создаём запрос на трансфер
        double amountForTransfer = RandomData.getRandomAmount();
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(firstUserAccount.getId())
                .receiverAccountId(secondUserAccount.getId())
                .amount(amountForTransfer)
                .build();

        //Выполняем трансфер amountForTransfer второму пользователю
        new CrudRequester(RequestSpecs.authAsUser(firstUserRequest.getUsername(), firstUserRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(transferRequest);
        //Проверяем состояния сервера через get запрос
        new CrudRequester(RequestSpecs.authAsUser(firstUserRequest.getUsername(), firstUserRequest.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.transferTransactionExists(firstUserAccount.getId(), amountForTransfer))
                .get(firstUserAccount.getId());

        // Получаем балансы обоих счетов из БД после трансфера
        AccountDao firstUserAccountAfterTransfer =
                DataBaseSteps.getAccountById(firstUserAccount.getId());

        AccountDao secondUserAccountAfterTransfer =
                DataBaseSteps.getAccountById(secondUserAccount.getId());

        // Проверяем, что баланс первого пользователя уменьшился на сумму трансфера
        assertThat(firstUserAccountAfterTransfer.getBalance())
                .isEqualTo(firstUserAccountBeforeTransfer.getBalance() - amountForTransfer);

        // Проверяем, что баланс второго пользователя увеличился на сумму трансфера
        assertThat(secondUserAccountAfterTransfer.getBalance())
                .isEqualTo(secondUserAccountBeforeTransfer.getBalance() + amountForTransfer);

    }

    //Негативные проверки
    private static CreateUserRequest userRequest;
    private static AccountResponse firstAccount;
    private static AccountResponse secondAccount;

    @BeforeAll
    static void setUp() {
        //Создаём пользователя
        userRequest = AdminSteps.createUser();

        //Создаём первый счёт
        firstAccount = new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.ACCOUNTS,
                ResponseSpecs.entityWasCreated())
                .post();

        //Создаём второй счёт
        secondAccount = new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.ACCOUNTS,
                ResponseSpecs.entityWasCreated())
                .post();
    }
    static Stream<Arguments> transferInvalidData() {
        return Stream.of(
                Arguments.of(10001.0, 400, "Transfer amount cannot exceed 10000"),
                Arguments.of(10000.1, 400, "Transfer amount cannot exceed 10000"),
                Arguments.of(0.0, 400, "Invalid transfer: insufficient funds or invalid accounts"),
                Arguments.of(6000.0, 400, "Invalid transfer: insufficient funds or invalid accounts")
        );
    }

    @ParameterizedTest
    @MethodSource("transferInvalidData")
    public void userCannotMakeInvalidTransfer(double amount, int expectedStatus, String expectedMessage) {

        // Сохраняем балансы обоих счетов из БД до трансфера
        AccountDao firstAccountBeforeTransfer = DataBaseSteps.getAccountById(firstAccount.getId());
        AccountDao secondAccountBeforeTransfer = DataBaseSteps.getAccountById(secondAccount.getId());

        //Создаём запрос на трансфер
        MakeTransferRequest transferRequest = MakeTransferRequest.builder()
                .senderAccountId(firstAccount.getId())
                .receiverAccountId(secondAccount.getId())
                .amount(amount)
                .build();

        //Выполняем негативный трансфер
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsError(expectedStatus, expectedMessage))
                .post(transferRequest);
        //Проверяем, что трансфер не появился
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.transferTransactionDoesNotExist(firstAccount.getId(), amount))
                .get(firstAccount.getId());

        // Получаем состояние счетов из БД после трансфера
        AccountDao firstAccountAfterTransfer = DataBaseSteps.getAccountById(firstAccount.getId());
        AccountDao secondAccountAfterTransfer = DataBaseSteps.getAccountById(secondAccount.getId());

        // Проверяем, что баланс отправителя не изменился
        assertThat(firstAccountAfterTransfer.getBalance())
                .isEqualTo(firstAccountBeforeTransfer.getBalance());

        // Проверяем, что баланс получателя не изменился
        assertThat(secondAccountAfterTransfer.getBalance())
                .isEqualTo(secondAccountBeforeTransfer.getBalance());
    }
}


