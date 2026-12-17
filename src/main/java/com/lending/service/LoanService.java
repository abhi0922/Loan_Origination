
package com.lending.service;

import com.lending.dao.LoanApplicationDAO;
import com.lending.dao.UserDAO;
import com.lending.model.CustomerProfile;
import com.lending.model.LoanApplication;
import com.lending.model.LoanType;
import com.lending.util.DateUtil;
import com.lending.model.User;
import com.lending.model.EmployeeType;
import com.lending.model.Alert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class LoanService {

    private final LoanApplicationDAO loanDAO = new LoanApplicationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AlertService alertService = new AlertService();
    private final AuditService auditService = new AuditService();

    public boolean applyForLoan(
            CustomerProfile profile,
            LoanApplication loan,
            BigDecimal existingEMI) throws SQLException {

        if (profile == null || loan == null || existingEMI == null) {
            throw new IllegalArgumentException("Loan details cannot be empty");
        }

        if (!DateUtil.isEligibleAge(profile.getDateOfBirth())) {
            throw new IllegalArgumentException("Age must be between 21 and 60");
        }

        BigDecimal minimumAmount;
        BigDecimal maximumAmount;
        BigDecimal minimumIncome;
        BigDecimal interestRate;
        int maximumTenure;

        if (loan.getLoanType() == null) {
            throw new IllegalArgumentException("Select a loan type");
        }

        if (loan.getLoanType().equals(LoanType.PERSONAL.name())) {
            minimumAmount = new BigDecimal("50000");
            maximumAmount = new BigDecimal("500000");
            minimumIncome = new BigDecimal("20000");
            interestRate = new BigDecimal("12");
            maximumTenure = 60;

        } else if (loan.getLoanType().equals(LoanType.EDUCATION.name())) {
            minimumAmount = new BigDecimal("100000");
            maximumAmount = new BigDecimal("1000000");
            minimumIncome = new BigDecimal("15000");
            interestRate = new BigDecimal("10");
            maximumTenure = 84;

        } else {
            throw new IllegalArgumentException("Invalid loan type");
        }

        if (loan.getLoanAmount().compareTo(minimumAmount) < 0 ||
                loan.getLoanAmount().compareTo(maximumAmount) > 0) {
            throw new IllegalArgumentException("Loan amount is outside the allowed range");
        }

        if (loan.getTenureMonths() < 12 ||
                loan.getTenureMonths() > maximumTenure) {
            throw new IllegalArgumentException("Invalid loan tenure");
        }

        BigDecimal monthlyIncome = profile.getAnnualIncome()
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

        if (monthlyIncome.compareTo(minimumIncome) < 0) {
            throw new IllegalArgumentException("Insufficient monthly income");
        }

        BigDecimal emi = EMICalculator.calculateEMI(
                loan.getLoanAmount(), interestRate, loan.getTenureMonths()
        );

        BigDecimal foir = FOIRCalculator.calculateFOIR(
                monthlyIncome, existingEMI, emi
        );

        if (!FOIRCalculator.isEligible(foir)) {
            throw new IllegalArgumentException("FOIR exceeds 50%");
        }

        loan.setUserId(profile.getUserId());
        loan.setInterestRate(interestRate);
        loan.setMonthlyEmi(emi);
        loan.setStatus("UNDER_REVIEW");

        boolean saved = loanDAO.save(loan);

        if (saved) {

            // Audit loan submission
            auditService.logActivity(
                    profile.getUserId(),
                    "LOAN_SUBMITTED",
                    "Application ID: " + loan.getApplicationId()
                            + ", Loan Type: " + loan.getLoanType()
                            + ", Amount: " + loan.getLoanAmount()
            );

            List<User> reviewers =
                    userDAO.findByEmployeeType(EmployeeType.REVIEWER);

            String message = "New " + loan.getLoanType()
                    + " loan application received from Customer ID: "
                    + profile.getUserId()
                    + ". Please review the application.";

            for (User reviewer : reviewers) {

                if (!alertService.alertAlreadyExists(
                        reviewer.getUserId(), message)) {

                    Alert alert = new Alert();
                    alert.setUserId(reviewer.getUserId());
                    alert.setMessage(message);
                    alert.setRead(false);

                    alertService.createAlert(alert);
                }
            }

            List<User> admins = userDAO.findByRole("ADMIN");

            String adminMessage = "New loan application submitted. "
                    + "Application ID: " + loan.getApplicationId()
                    + ", Customer ID: " + profile.getUserId()
                    + ", Loan Type: " + loan.getLoanType();

            for (User admin : admins) {

                if (!alertService.alertAlreadyExists(
                        admin.getUserId(), adminMessage)) {

                    Alert alert = new Alert();
                    alert.setUserId(admin.getUserId());
                    alert.setMessage(adminMessage);
                    alert.setRead(false);

                    alertService.createAlert(alert);
                }
            }
        }

        return saved;
    }

    public List<LoanApplication> getCustomerApplications(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        return loanDAO.findByUserId(userId);
    }

    public boolean updateApplicationStatus(int applicationId, String status)
            throws SQLException {

        if (applicationId <= 0 || status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invalid application details");
        }

        return loanDAO.updateStatus(applicationId, status);
    }
}
