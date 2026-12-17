package com.lending.util;

import java.time.LocalDate;
import java.time.Period;

public class DateUtil {

    public static int calculateAge(LocalDate dateOfBirth) {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public static boolean isEligibleAge(LocalDate dateOfBirth) {
        int age = calculateAge(dateOfBirth);
        return age >= 21 && age <= 60;
    }
}