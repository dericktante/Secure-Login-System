package com.example.project02;

import org.mindrot.jbcrypt.BCrypt;

public class Hash2 {
    public static String hashWithBcrypt(String input) {
        String salt = BCrypt.gensalt();
        return BCrypt.hashpw(input, salt);
    }

    public static boolean verifyPassword(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
