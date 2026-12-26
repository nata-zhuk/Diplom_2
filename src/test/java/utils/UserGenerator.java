package utils;

import java.util.UUID;

public class UserGenerator {

    public static final String DEFAULT_PASSWORD = "password123";

    public static String uniqueEmail() {
        return "test_" + UUID.randomUUID() + "@yandex.ru";
    }

    public static String uniqueName() {
        return "User_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public static String uniquePassword() {
        return "pass_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
