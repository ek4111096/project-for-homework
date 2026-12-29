package iteration1.api.senior;

import api.dao.UserDao;
import api.generators.RandomData;
import api.requests.steps.DataBaseSteps;
import iteration1.api.senior.BaseTest;
import api.models.ChangeUserNameRequest;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.GetUserProfileResponce;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class ChangeUserNameTest extends BaseTest {
    //Позитивный тест
    @Test
    public void changeUserName() {
        String newName = RandomData.getName();
        //Создаём пользователя
        CreateUserRequest userRequest = AdminSteps.createUser();

        //Создаём запрос на изменение имени пользователя
        ChangeUserNameRequest changeUserNameRequest =
                ChangeUserNameRequest.builder()
                        .name(newName)
                        .build();

        //Меняем имя пользователя
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.PUT_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .update(changeUserNameRequest);
        //Проверяем, что имя изменилось
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.GET_PROFILE,
                ResponseSpecs.usernameChanged(newName))
                .get();

        // Получаем пользователя из БД
        UserDao userFromDb = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        // Проверяем, что имя в БД изменилось
        assertThat(userFromDb.getName()).isEqualTo(newName);

    }

    //Негативные проверки
    private static CreateUserRequest userRequest;
    private static String originalName;

    @BeforeAll
    static void setUp() {
        userRequest = AdminSteps.createUser();

        // Получаем исходное имя пользователя
        originalName = new ValidatedCrudRequester<GetUserProfileResponce>(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.GET_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .get()
                .getName();
    }

    static Stream<Arguments> userNameInvalidData() {
        return Stream.of(
                Arguments.of("Elena ", 400, "Name must contain two words with letters only"),
                Arguments.of("Elena", 400, "Name must contain two words with letters only"),
                Arguments.of("Elena  Kuz", 400, "Name must contain two words with letters only"),
                Arguments.of("Elena  Kuz ", 400, "Name must contain two words with letters only"),
                Arguments.of("Elena!  Kuz$", 400, "Name must contain two words with letters only"),
                Arguments.of("123 456", 400, "Name must contain two words with letters only"),
                Arguments.of(" ", 400, "Name must contain two words with letters only"),
                Arguments.of("", 400, "Name must contain two words with letters only")
        );
    }

    @ParameterizedTest
    @MethodSource("userNameInvalidData")
    public void userCannotChangeNameWithInvalidData(String name, int expectedStatus, String expectedMessage) {

        // Получаем исходное имя пользователя из БД
        UserDao userBeforeChange = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        //Создаём запрос на изменение имени
        ChangeUserNameRequest changeUserNameRequest = ChangeUserNameRequest.builder()
                .name(name)
                .build();

        //Выполняем PUT с невалидным именем
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.PUT_PROFILE,
                ResponseSpecs.requestReturnsError(expectedStatus, expectedMessage))
                .update(changeUserNameRequest);

        //Проверяем через GET, что имя не изменилось
        new CrudRequester(RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                Endpoint.GET_PROFILE,
                ResponseSpecs.usernameNotChanged(originalName))
                .get();

        // Получаем пользователя из БД после PUT
        UserDao userAfterChange = DataBaseSteps.getUserByUsername(userRequest.getUsername());

        // Проверяем, что имя в БД не изменилось
        assertThat(userAfterChange.getName())
                .isEqualTo(userBeforeChange.getName());
    }
}
