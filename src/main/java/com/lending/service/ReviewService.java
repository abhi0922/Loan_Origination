
package com.lending.service;

import com.lending.dao.LoanApplicationDAO;
import com.lending.dao.CustomerProfileDAO;
import com.lending.dao.UserDAO;
import com.lending.model.LoanApplication;
import com.lending.model.CustomerProfile;
import com.lending.model.User;
import com.lending.model.EmployeeType;
import com.lending.model.Alert;

import java.sql.SQLException;
import java.util.List;

public class ReviewService {

    private final LoanApplicationDAO loanDAO = new LoanApplicationDAO();
    private final CustomerProfileDAO profileDAO = new CustomerProfileDAO();
    private final UserDAO userDAO = new UserDAO();

    private final AuthorizationService authorizationService =
            new AuthorizationService();

    private final AlertService alertService = new AlertService();
    private final AuditService auditService = new AuditService();

    private void notifyEmployees(EmployeeType type, String message)
            throws SQLException {

        List<User> employees = userDAO.findByEmployeeType(type);

        for (User employee : employees) {
            if (!alertService.alertAlreadyExists(
                    employee.getUserId(), message)) {

                Alert alert = new Alert();
                alert.setUserId(employee.getUserId());
                alert.setMessage(message);
                alert.setRead(false);

                alertService.createAlert(alert);
            }
        }
    }

    private void notifyAdmins(String message) throws SQLException {

        List<User> admins = userDAO.findByRole("ADMIN");

        for (User admin : admins) {
            if (!alertService.alertAlreadyExists(
                    admin.getUserId(), message)) {

                Alert alert = new Alert();
                alert.setUserId(admin.getUserId());
                alert.setMessage(message);
                alert.setRead(false);

                alertService.createAlert(alert);
            }
        }
    }

    private void notifyCustomer(int userId, String message)
            throws SQLException {

        if (!alertService.alertAlreadyExists(userId, message)) {
            Alert alert = new Alert();
            alert.setUserId(userId);
            alert.setMessage(message);
            alert.setRead(false);
            alertService.createAlert(alert);
        }
    }

    // Reviewer queue
    public List<LoanApplication> getReviewQueue(User employee)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.REVIEWER);

        return loanDAO.findByStatus("UNDER_REVIEW");
    }

    // Get customer's KYC details
    public CustomerProfile getCustomerKyc(User employee, int userId)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.REVIEWER);

        return profileDAO.findByUserId(userId);
    }

    // Verify or reject customer KYC
    public boolean updateKycStatus(
            User employee, int userId, boolean verified)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.REVIEWER);

        String status = verified ? "VERIFIED" : "REJECTED";

        boolean success = profileDAO.updateKycStatus(
                userId, status, employee.getUserId());

        if (success) {

            auditService.logActivity(
                    employee.getUserId(),
                    verified ? "KYC_VERIFIED" : "KYC_REJECTED",
                    "Customer ID: " + userId
            );

            notifyCustomer(
                    userId,
                    verified
                            ? "Your KYC documents have been verified successfully."
                            : "Your KYC documents were rejected. Please resubmit your KYC details."
            );
        }

        return success;
    }

    // Reviewer approves loan
    public boolean approveApplication(User employee, int applicationId)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.REVIEWER);

        LoanApplication loan = loanDAO.findById(applicationId);

        if (loan == null) {
            throw new IllegalArgumentException("Application not found.");
        }

        CustomerProfile profile =
                profileDAO.findByUserId(loan.getUserId());

        if (profile == null
                || !"VERIFIED".equals(profile.getKycStatus())) {
            throw new IllegalStateException(
                    "Customer KYC must be verified before loan approval.");
        }

        boolean success = loanDAO.updateStatus(
                applicationId, "CREDIT_APPROVAL_PENDING");

        if (success) {

            auditService.logActivity(
                    employee.getUserId(),
                    "LOAN_REVIEW_APPROVED",
                    "Application ID: " + applicationId
            );

            notifyCustomer(
                    loan.getUserId(),
                    "Your loan application #" + applicationId
                            + " has passed initial review and is awaiting final credit approval."
            );

            notifyEmployees(
                    EmployeeType.CREDIT_APPROVER,
                    "Loan application #" + applicationId
                            + " is awaiting your final credit approval."
            );
        }

        return success;
    }

    // Reviewer rejects loan
    public boolean rejectApplication(User employee, int applicationId)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.REVIEWER);

        LoanApplication loan = loanDAO.findById(applicationId);

        if (loan == null) {
            throw new IllegalArgumentException("Application not found.");
        }

        boolean success = loanDAO.updateStatus(
                applicationId, "REJECTED");

        if (success) {

            auditService.logActivity(
                    employee.getUserId(),
                    "LOAN_REVIEW_REJECTED",
                    "Application ID: " + applicationId
            );

            notifyCustomer(
                    loan.getUserId(),
                    "Your loan application #" + applicationId
                            + " has been rejected during initial review."
            );

            notifyAdmins(
                    "Loan application #" + applicationId
                            + " was rejected during initial review."
            );
        }

        return success;
    }

    // Credit approver queue
    public List<LoanApplication> getCreditApprovalQueue(User employee)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.CREDIT_APPROVER);

        return loanDAO.findByStatus("CREDIT_APPROVAL_PENDING");
    }

    // Final credit approval
    public boolean approveCredit(User employee, int applicationId)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.CREDIT_APPROVER);

        LoanApplication loan = loanDAO.findById(applicationId);

        if (loan == null) {
            throw new IllegalArgumentException("Application not found.");
        }

        boolean success = loanDAO.updateStatus(
                applicationId, "APPROVED");

        if (success) {

            auditService.logActivity(
                    employee.getUserId(),
                    "CREDIT_APPROVED",
                    "Application ID: " + applicationId
            );

            notifyCustomer(
                    loan.getUserId(),
                    "Congratulations! Your loan application #"
                            + applicationId + " has received final credit approval."
            );

            notifyEmployees(
                    EmployeeType.DISBURSEMENT_OFFICER,
                    "Loan application #" + applicationId
                            + " is approved and ready for disbursement."
            );
        }

        return success;
    }

    // Final credit rejection
    public boolean rejectCredit(User employee, int applicationId)
            throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.CREDIT_APPROVER);

        LoanApplication loan = loanDAO.findById(applicationId);

        if (loan == null) {
            throw new IllegalArgumentException("Application not found.");
        }

        boolean success = loanDAO.updateStatus(
                applicationId, "REJECTED");

        if (success) {

            auditService.logActivity(
                    employee.getUserId(),
                    "CREDIT_REJECTED",
                    "Application ID: " + applicationId
            );

            notifyCustomer(
                    loan.getUserId(),
                    "Your loan application #" + applicationId
                            + " has been rejected during final credit approval."
            );

            notifyAdmins(
                    "Loan application #" + applicationId
                            + " was rejected during final credit approval."
            );
        }

        return success;
    }

    // Customer profile for Credit Approver
    public CustomerProfile getCustomerProfileForCreditApproval(
            User employee, int userId) throws SQLException {

        authorizationService.requireEmployeeType(
                employee, EmployeeType.CREDIT_APPROVER);

        return profileDAO.findByUserId(userId);
    }
}
