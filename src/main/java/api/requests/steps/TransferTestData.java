package api.requests.steps;

import api.models.*;
import common.helpers.StepLogger;

public class TransferTestData {

    private CreateUserRequest sender;
    private CreateUserRequest receiver;

    private AccountResponse senderAccount;
    private AccountResponse receiverAccount;

    private AccountSteps senderSteps;

    private double depositAmount;
    private double transferAmount;

    public TransferTestData createUsersAndAccounts() {
        return StepLogger.log("Create users and accounts for transfer", () -> {

            // Создаём отправителя
            sender = AdminSteps.createUser();

            senderSteps = new AccountSteps(
                    sender.getUsername(),
                    sender.getPassword()
            );

            senderAccount = senderSteps.createAccount();

            // Создаём получателя
            receiver = AdminSteps.createUser();

            AccountSteps receiverSteps = new AccountSteps(
                    receiver.getUsername(),
                    receiver.getPassword()
            );

            receiverAccount = receiverSteps.createAccount();

            return this;
        });
    }

    public TransferTestData depositToSenderAccount() {
        return StepLogger.log("Deposit money to sender account", () -> {

            depositAmount = Math.random() * 4999.9 + 0.1;

            senderSteps.depositToAccount(
                    senderAccount.getId(),
                    depositAmount
            );

            return this;
        });
    }

    public TransferTestData generateTransferAmount() {
        return StepLogger.log("Generate transfer amount", () -> {

            transferAmount = Math.random() * (depositAmount - 0.1) + 0.1;

            return this;
        });
    }

    public TransferResponse transferWithFraudCheck() {
        return senderSteps.transferWithFraudCheck(
                senderAccount.getId(),
                receiverAccount.getId(),
                transferAmount
        );
    }

    public AccountResponse getSenderAccount() {
        return senderAccount;
    }

    public AccountResponse getReceiverAccount() {
        return receiverAccount;
    }

    public double getDepositAmount() {
        return depositAmount;
    }

    public double getTransferAmount() {
        return transferAmount;
    }
}
