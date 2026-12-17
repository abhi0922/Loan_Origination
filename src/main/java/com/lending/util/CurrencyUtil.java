package com.lending.util;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtil {

    private static final NumberFormat FORMATTER =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public static String formatINR(double amount) {
        return FORMATTER.format(amount);
    }
}