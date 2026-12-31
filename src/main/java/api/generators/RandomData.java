package api.generators;

import org.apache.commons.lang3.RandomStringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

public class RandomData {
    private RandomData() {}

    public static String getUsername() {
        return RandomStringUtils.randomAlphabetic(10);
    }

    public static String getPassword() {
        return RandomStringUtils.randomAlphabetic(3).toUpperCase() +
                RandomStringUtils.randomAlphabetic(5).toLowerCase() +
                RandomStringUtils.randomNumeric(3) + "$" ;
    }

    public static String getName() {
        String firstName = RandomStringUtils.randomAlphabetic(5).toLowerCase();
        String lastName = RandomStringUtils.randomAlphabetic(8).toLowerCase();

        return capitalize(firstName) + " " + capitalize(lastName);
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() +
                value.substring(1);
    }

    public static String getInvalidName() {
        String firstName = RandomStringUtils.randomAlphabetic(5).toLowerCase();
        String lastName = RandomStringUtils.randomAlphabetic(8).toLowerCase();

        return capitalize(firstName) +
                RandomStringUtils.randomNumeric(3) + " " +
                capitalize(lastName) + "!";
    }

//    public static int getRandomAmount() {
//        return ThreadLocalRandom.current().nextInt(1, 1001);
//    }

    public static double getRandomAmount() {
        return BigDecimal.valueOf(
                        ThreadLocalRandom.current().nextDouble(1, 1000))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static int getRandomAmountUpTo600() {
        return ThreadLocalRandom.current().nextInt(1, 601);
    }
}