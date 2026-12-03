package common.utils;

import api.models.TransferResponse;

public class TransferResponseBuilder {

    private TransferResponseBuilder() {
    }

    public static TransferResponse create(
            double amount,
            long senderAccountId,
            long receiverAccountId,
            String status,
            String message,
            double fraudRiskScore,
            String fraudReason,
            boolean requiresManualReview,
            boolean requiresVerification
    ) {
        return TransferResponse.builder()
                .amount(amount)
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .status(status)
                .message(message)
                .fraudRiskScore(fraudRiskScore)
                .fraudReason(fraudReason)
                .requiresManualReview(requiresManualReview)
                .requiresVerification(requiresVerification)
                .build();
    }
}
