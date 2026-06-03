package com.banking.account.utils;

import java.util.UUID;

public class AccountUtils {
    public static String generateAccountNumber() {
        String prefix = "2026";
        int accountNumber = (int)(Math.random() * 900000) + 100000;
        return prefix + accountNumber;
    }
}
