package common.utils;

import java.util.Random;

public class TestData {
    private TestData() {}

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin";
    public static final String ADMIN_TOKEN = "Basic YWRtaW46YWRtaW4=";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final int MAX_DEPOSIT_AMOUNT = 5000;
    public static int INVALID_AMOUNT_FOR_DEPOSIT = new Random().nextInt(5000, 6001);
    // Fraud check status
    public static final String FRAUD_CHECK_SUCCESS = "SUCCESS";

    // Fraud decisions
    public static final String DECISION_APPROVED = "APPROVED";
    public static final String DECISION_BLOCKED = "BLOCKED";
    public static final String DECISION_REVIEW_REQUIRED = "REVIEW_REQUIRED";
    public static final String DECISION_VERIFICATION_REQUIRED = "VERIFICATION_REQUIRED";

    // Transfer statuses
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_BLOCKED = "BLOCKED";
    public static final String STATUS_MANUAL_REVIEW_REQUIRED = "MANUAL_REVIEW_REQUIRED";
    public static final String STATUS_VERIFICATION_REQUIRED = "VERIFICATION_REQUIRED";

    // Transfer messages
    public static final String MESSAGE_TRANSFER_APPROVED =
            "Transfer approved and processed immediately";
    public static final String MESSAGE_TRANSFER_BLOCKED =
            "Transfer blocked due to fraud detection";
    public static final String MESSAGE_MANUAL_REVIEW =
            "Transfer requires manual review";
    public static final String MESSAGE_VERIFICATION_REQUIRED =
            "Additional verification required";

    // Fraud reasons
    public static final String REASON_LOW_RISK = "Low risk transaction";
    public static final String REASON_HIGH_RISK = "High risk transaction";
    public static final String REASON_MANUAL_REVIEW =
            "Transaction requires manual review";
    public static final String REASON_MANUAL_REVIEW_BY_FLAG =
            "Manual review required";
    public static final String REASON_ADDITIONAL_VERIFICATION =
            "Additional verification required";

    // Risk scores
    public static final double RISK_SCORE_LOW = 0.2;
    public static final double RISK_SCORE_MEDIUM = 0.7;
    public static final double RISK_SCORE_HIGH = 0.9;
    public static final double RISK_SCORE_FALLBACK = 0.5;

    // HTTP errors
    public static final int HTTP_STATUS_INTERNAL_SERVER_ERROR = 500;
    public static final String CONNECTION_RESET_BY_PEER = "CONNECTION_RESET_BY_PEER";
    public static final String HTTP_500_ERROR_REASON_PREFIX =
            "Unexpected error during fraud check: 500 Server Error";

}