package iteration1.api.senior;

import api.dao.AccountDao;
import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.models.DepositRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class DepositUserTest extends BaseTest {
    //Данные для негативных тестов
    private static CreateUserRequest owner;
    private static long accountId;

    @BeforeAll
    static void setUp() {
        //Создаём пользователя
        owner = AdminSteps.createUser();

        //Создаём счёт
        AccountResponse account = new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(owner.getUsername(), owner.getPassword()),
                Endpoint.ACCOUNTS,
                ResponseSpecs.entityWasCreated())
                .post();

        accountId = account.getId();
    }


    @ParameterizedTest
    @ValueSource(doubles = {4999.99, 5000})
    public void userCanDeposit(double amount) {
        //Создаём пользователя
        CreateUserRequest userRequest = AdminSteps.createUser();

        //Создаём счёт
        AccountResponse account =
                new ValidatedCrudRequester<AccountResponse>(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                        Endpoint.ACCOUNTS,
                        ResponseSpecs.entityWasCreated())
                        .post();

        //Создаём запрос на депозит
        DepositRequest depositRequest = DepositRequest.builder()
                .accountId(account.getId())
                .amount(amount)
                .build();

        //Выполняем депозит
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.ACCOUNT_DEPOSIT,
                ResponseSpecs.requestReturnsOK())
                .post(depositRequest);

        // Получаем состояние счёта через GET
        AccountResponse[] accounts = new CrudRequester(
                RequestSpecs.authAsUser(
                        userRequest.getUsername(),
                        userRequest.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.accountBalanceEquals(
                        account.getId(),
                        account.getBalance() + amount))
                .get()
                .extract()
                .as(AccountResponse[].class);

        // Находим нужный счёт в GET-ответе
        AccountResponse accountAfterDeposit = Arrays.stream(accounts)
                .filter(a -> a.getId() == account.getId())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Account not found in GET response"));

        // Получаем этот же счёт из БД
        AccountDao accountFromDb = DataBaseSteps.getAccountById(account.getId());

        // Проверяем, что баланс в API совпадает с балансом в БД
        assertThat(accountAfterDeposit.getBalance())
                .isEqualTo(accountFromDb.getBalance());
    }

    //Негативные проверки
    static Stream<Arguments> depositInvalidData() {
        return Stream.of(
                Arguments.of(accountId, 5001.0, 400, "Deposit amount exceeds the 5000 limit"),
                Arguments.of(accountId, 5000.1, 400, "Deposit amount exceeds the 5000 limit"),
                Arguments.of(accountId, 0.0, 400, "Invalid account or amount"),
                Arguments.of(88L, 1000.0, 403, "Unauthorized access to account")
        );
    }

    @ParameterizedTest
    @MethodSource("depositInvalidData")
    void userCannotMakeInvalidDeposit(long accountId, double amount, int expectedStatus, String expectedMessage) {
        // Сохраняем состояние счёта в БД до депозита
        AccountDao accountBeforeDeposit = DataBaseSteps.getAccountById(accountId);

        AccountDao ownerAccountBeforeDeposit =
                DataBaseSteps.getAccountById(DepositUserTest.accountId);

        DepositRequest depositRequest = DepositRequest.builder()
                .accountId(accountId)
                .amount(amount)
                .build();

        //Выполняем негативный депозит
        new CrudRequester(RequestSpecs.authAsUser(owner.getUsername(), owner.getPassword()),
                Endpoint.ACCOUNT_DEPOSIT,
                ResponseSpecs.requestReturnsError(expectedStatus, expectedMessage))
                .post(depositRequest);

        //Проверяем, что невалидный депозит не создал транзакцию через GET
        new CrudRequester(
                RequestSpecs.authAsUser(owner.getUsername(), owner.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.accountBalanceEquals(
                        DepositUserTest.accountId,
                        ownerAccountBeforeDeposit.getBalance()))
                .get();

        // Получаем состояние счёта из БД после депозита
        AccountDao accountAfterDeposit = DataBaseSteps.getAccountById(accountId);

        // Проверяем, что данные счёта в БД не изменились
        assertThat(accountAfterDeposit)
                .usingRecursiveComparison()
                .isEqualTo(accountBeforeDeposit);
    }
}
