package com.lending.service;

import java.math.BigDecimal;

public class CalculatorTest {

    public static void main(String[] args) {

        BigDecimal emi = EMICalculator.calculateEMI(
                new BigDecimal("500000"),
                new BigDecimal("12"),
                60
        );

        System.out.println("Monthly EMI: ₹" + emi);

        BigDecimal foir = FOIRCalculator.calculateFOIR(
                new BigDecimal("50000"),
                new BigDecimal("5000"),
                emi
        );

        System.out.println("FOIR: " + foir + "%");
        System.out.println("Eligible: " + FOIRCalculator.isEligible(foir));
    }
}