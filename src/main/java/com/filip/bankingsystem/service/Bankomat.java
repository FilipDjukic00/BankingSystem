package com.filip.bankingsystem.service;

import java.util.regex.Pattern;

public final class Bankomat {

    private static final Pattern ACCOUNT_PATTERN
            = Pattern.compile("^\\d{3}-\\d{3}-\\d{3}$");

    private Bankomat() {
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null
                && ACCOUNT_PATTERN.matcher(accountNumber).matches();
    }
}
