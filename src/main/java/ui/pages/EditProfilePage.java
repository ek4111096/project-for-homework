package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.utils.RetryUtils;

import static com.codeborne.selenide.Selenide.$;

public class EditProfilePage extends BasePage<EditProfilePage> {
    private SelenideElement nameInput = $("[placeholder='Enter new name']");
    private SelenideElement saveChangesButton = $(Selectors.byText("💾 Save Changes"));

    @Override
    public String url() {
        return "/edit-profile";
    }

    public EditProfilePage nameInputShouldBeVisible() {
        nameInput.shouldBe(Condition.visible, Condition.enabled);
        return this;
    }

//    public EditProfilePage enterNameInput(String newName) {
//        nameInput.shouldBe(Condition.visible, Condition.enabled);
//        nameInput.clear();
//        nameInput.setValue(newName);
//        nameInput.shouldHave(Condition.value(newName));
//        return this;
//    }

    public EditProfilePage enterNameInput(String newName) {
        nameInput.shouldBe(Condition.visible, Condition.enabled);

        RetryUtils.retry(
                () -> {
                    nameInput.clear();
                    nameInput.setValue(newName);
                    return nameInput.getValue();
                },
                newName::equals,
                5,
                500
        );

        return this;
    }

    public EditProfilePage newNameWasEntered(String newName) {
        nameInput.shouldHave(Condition.value(newName));
        return this;
    }

    public EditProfilePage saveChanges() {
        saveChangesButton.click();
        return this;
    }
}
