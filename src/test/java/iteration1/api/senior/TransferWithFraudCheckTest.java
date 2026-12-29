package iteration1.api.senior;

import api.models.TransferResponse;
import api.models.comparison.ModelAssertions;
import api.requests.steps.TransferTestData;
import common.annotations.FraudCheckMock;
import static common.utils.TransferResponseBuilder.create;
import common.extensions.FraudCheckWireMockExtension;
import common.extensions.TimingExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static common.utils.TestData.*;

@ExtendWith({TimingExtension.class, FraudCheckWireMockExtension.class})
public class TransferWithFraudCheckTest extends BaseTest {

    private TransferTestData transferTestData;

    @BeforeEach
    public void prepareTestData() {
        transferTestData = new TransferTestData()
                .createUsersAndAccounts()
                .depositToSenderAccount()
                .generateTransferAmount();
    }

    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_APPROVED,
            riskScore = RISK_SCORE_LOW,
            reason = REASON_LOW_RISK,
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @DisplayName("Transfer is approved when fraud check returns APPROVED")
    void transferApprovedTest() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_APPROVED,
                MESSAGE_TRANSFER_APPROVED,
                RISK_SCORE_LOW,
                REASON_LOW_RISK,
                false,
                false
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }

    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_BLOCKED,
            riskScore = RISK_SCORE_HIGH,
            reason = REASON_HIGH_RISK,
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    @DisplayName("Transfer is blocked when fraud check returns BLOCKED")
    void testTransferBlockedByFraudCheck() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_BLOCKED,
                MESSAGE_TRANSFER_BLOCKED,
                RISK_SCORE_HIGH,
                REASON_HIGH_RISK,
                false,
                false
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }


    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_REVIEW_REQUIRED,
            riskScore = RISK_SCORE_MEDIUM,
            reason = REASON_MANUAL_REVIEW,
            requiresManualReview = true,
            additionalVerificationRequired = false
    )
    @DisplayName("Transfer requires manual review when fraud check returns REVIEW_REQUIRED")
    void testTransferRequiresManualReview() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_MANUAL_REVIEW_REQUIRED,
                MESSAGE_MANUAL_REVIEW,
                RISK_SCORE_MEDIUM,
                REASON_MANUAL_REVIEW,
                true,
                false
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }

    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_APPROVED,
            riskScore = RISK_SCORE_MEDIUM,
            reason = REASON_MANUAL_REVIEW_BY_FLAG,
            requiresManualReview = true,
            additionalVerificationRequired = false
    )
    @DisplayName("Transfer requires manual review when requiresManualReview is true")
    void testTransferRequiresManualReviewByFlag() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_MANUAL_REVIEW_REQUIRED,
                MESSAGE_MANUAL_REVIEW,
                RISK_SCORE_MEDIUM,
                REASON_MANUAL_REVIEW_BY_FLAG,
                true,
                false
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }

    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_VERIFICATION_REQUIRED,
            riskScore = RISK_SCORE_MEDIUM,
            reason = REASON_ADDITIONAL_VERIFICATION,
            requiresManualReview = false,
            additionalVerificationRequired = true
    )
    @DisplayName("Transfer requires additional verification when fraud check returns VERIFICATION_REQUIRED")
    void testTransferRequiresAdditionalVerification() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_VERIFICATION_REQUIRED,
                MESSAGE_VERIFICATION_REQUIRED,
                RISK_SCORE_MEDIUM,
                REASON_ADDITIONAL_VERIFICATION,
                false,
                true
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }

    @Test
    @FraudCheckMock(
            status = FRAUD_CHECK_SUCCESS,
            decision = DECISION_APPROVED,
            riskScore = RISK_SCORE_MEDIUM,
            reason = REASON_ADDITIONAL_VERIFICATION,
            requiresManualReview = false,
            additionalVerificationRequired = true
    )
    @DisplayName("Transfer requires additional verification when additionalVerificationRequired is true")
    void testTransferRequiresAdditionalVerificationByFlag() {

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_APPROVED,
                MESSAGE_TRANSFER_APPROVED,
                RISK_SCORE_MEDIUM,
                REASON_ADDITIONAL_VERIFICATION,
                false,
                true
        );

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();
    }

    @Test
    @FraudCheckMock(
            httpStatus = HTTP_STATUS_INTERNAL_SERVER_ERROR
    )
    @DisplayName("Transfer requires manual review when fraud detection service returns HTTP 500")
    void testTransferRequiresManualReviewWhenFraudCheckReturnsHttp5001() {

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_MANUAL_REVIEW_REQUIRED,
                MESSAGE_MANUAL_REVIEW,
                RISK_SCORE_FALLBACK,
                actualResponse.getFraudReason(),
                true,
                false
        );

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        softly.assertThat(actualResponse.getFraudReason())
                .startsWith(HTTP_500_ERROR_REASON_PREFIX);
    }

    @Test
    @FraudCheckMock(
            fault = CONNECTION_RESET_BY_PEER
    )
    @DisplayName("При ошибке соединения с Fraud Detection Service перевод отправляется на ручную проверку")
    void transferWithFraudCheckConnectionReset1() {

        TransferResponse actualResponse = transferTestData.transferWithFraudCheck();

        TransferResponse expectedResponse = create(
                transferTestData.getTransferAmount(),
                transferTestData.getSenderAccount().getId(),
                transferTestData.getReceiverAccount().getId(),
                STATUS_MANUAL_REVIEW_REQUIRED,
                MESSAGE_MANUAL_REVIEW,
                RISK_SCORE_FALLBACK,
                actualResponse.getFraudReason(),
                true,
                false
        );

        ModelAssertions.assertThatModels(expectedResponse, actualResponse).match();

        softly.assertThat(actualResponse.getFraudReason())
                .isNotBlank();
    }
}
