
package com.lending.service;

import com.lending.dao.DisbursementDAO;
import com.lending.dao.LoanApplicationDAO;
import com.lending.dao.UserDAO;
import com.lending.model.Disbursement;
import com.lending.model.LoanApplication;
import com.lending.model.User;
import com.lending.model.EmployeeType;
import com.lending.model.Alert;

import java.sql.SQLException;
import java.util.List;

public class DisbursementService {

    private final DisbursementDAO disbursementDAO = new DisbursementDAO();
    private final LoanApplicationDAO loanDAO = new LoanApplicationDAO();
    private final AuthorizationService authorizationService =
            new AuthorizationService();
    private final UserDAO userDAO = new UserDAO();
    private final AlertService alertService = new AlertService();
    private final AuditService auditService = new AuditService();

    public List<LoanApplication> getApprovedLoans(User employee)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.DISBURSEMENT_OFFICER);

        return loanDAO.findByStatus("APPROVED");
    }

    public boolean disburseLoan(User employee, int applicationId,
                                String transactionReference)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.DISBURSEMENT_OFFICER);

        if (applicationId <= 0 || transactionReference == null
                || transactionReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid disbursement details");
        }

        List<LoanApplication> loans = loanDAO.findByStatus("APPROVED");

        LoanApplication selectedLoan = null;

        for (LoanApplication loan : loans) {
            if (loan.getApplicationId() == applicationId) {
                selectedLoan = loan;
                break;
            }
        }

        if (selectedLoan == null) {
            throw new IllegalArgumentException(
                    "Approved loan not found");
        }

        Disbursement disbursement = new Disbursement();
        disbursement.setApplicationId(applicationId);
        disbursement.setAmount(selectedLoan.getLoanAmount());
        disbursement.setTransactionReference(
                transactionReference.trim());

        if (!disbursementDAO.save(disbursement)) {
            return false;
        }

        boolean success = loanDAO.updateStatus(applicationId, "DISBURSED");

        if (success) {

            // Audit disbursement
            auditService.logActivity(
                    employee.getUserId(),
                    "LOAN_DISBURSED",
                    "Application ID: " + applicationId
                            + ", Customer ID: " + selectedLoan.getUserId()
                            + ", Amount: " + selectedLoan.getLoanAmount()
                            + ", Transaction Reference: "
                            + transactionReference.trim()
            );

            // Notify Customer
            User customer = userDAO.findById(selectedLoan.getUserId());

            if (customer != null) {
                String message = "Your loan application #" + applicationId
                        + " has been successfully disbursed.";

                if (!alertService.alertAlreadyExists(
                        customer.getUserId(), message)) {

                    Alert alert = new Alert();
                    alert.setUserId(customer.getUserId());
                    alert.setMessage(message);
                    alert.setRead(false);

                    alertService.createAlert(alert);
                }
            }

            // Notify Admins
            List<User> admins = userDAO.findByRole("ADMIN");

            String adminMessage = "Loan application #" + applicationId
                    + " has been successfully disbursed. Amount: "
                    + selectedLoan.getLoanAmount();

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

        return success;
    }
}
