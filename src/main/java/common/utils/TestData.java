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

}