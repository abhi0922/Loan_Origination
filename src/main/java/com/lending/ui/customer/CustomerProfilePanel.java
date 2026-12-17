
package com.lending.ui.customer;

import com.lending.model.User;
import com.lending.model.CustomerProfile;
import com.lending.service.ProfileService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CustomerProfilePanel extends JPanel {

    private final User customer;
    private final ProfileService profileService = new ProfileService();

    // Profile fields
    private final JTextField dobField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField incomeField = new JTextField();

    private final JComboBox<String> employmentBox =
            new JComboBox<>(new String[]{
                    "SALARIED", "SELF_EMPLOYED", "BUSINESS", "STUDENT"
            });

    private final JButton editButton = new JButton("Edit Profile");
    private final JButton saveButton = new JButton("Save Profile");

    // KYC fields
    private final JComboBox<String> documentTypeBox =
            new JComboBox<>(new String[]{
                    "PAN Card", "Passport", "Voter ID"
            });

    private final JTextField documentNumberField = new JTextField();

    private final JButton submitKycButton = new JButton("Submit KYC");

    private final JLabel kycStatusLabel =
            new JLabel("KYC Status: Not Submitted");

    public CustomerProfilePanel(User customer) {

        this.customer = customer;

        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel title = new JLabel("My Customer Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Profile section
        JPanel profilePanel = new JPanel(new BorderLayout(10, 10));
        profilePanel.setBorder(BorderFactory.createTitledBorder(
                "Personal & Employment Details"
        ));

        JPanel profileForm = new JPanel(new GridLayout(4, 2, 12, 15));

        profileForm.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        profileForm.add(dobField);

        profileForm.add(new JLabel("Address:"));
        profileForm.add(addressField);

        profileForm.add(new JLabel("Annual Income:"));
        profileForm.add(incomeField);

        profileForm.add(new JLabel("Employment Type:"));
        profileForm.add(employmentBox);

        JPanel profileButtons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        profileButtons.add(editButton);
        profileButtons.add(saveButton);

        profilePanel.add(profileForm, BorderLayout.CENTER);
        profilePanel.add(profileButtons, BorderLayout.SOUTH);

        // KYC section
        JPanel kycPanel = new JPanel(new BorderLayout(10, 15));
        kycPanel.setBorder(BorderFactory.createTitledBorder(
                "KYC Verification Details"
        ));

        JPanel kycForm = new JPanel(new GridLayout(2, 2, 12, 15));

        kycForm.add(new JLabel("Document Type:"));
        kycForm.add(documentTypeBox);

        kycForm.add(new JLabel("Document Number:"));
        kycForm.add(documentNumberField);

        JPanel kycBottom = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        kycBottom.add(kycStatusLabel);
        kycBottom.add(submitKycButton);

        kycPanel.add(kycForm, BorderLayout.CENTER);
        kycPanel.add(kycBottom, BorderLayout.SOUTH);

        content.add(profilePanel);
        content.add(Box.createVerticalStrut(20));
        content.add(kycPanel);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);

        // Actions
        editButton.addActionListener(e -> enableEditing());
        saveButton.addActionListener(e -> saveProfile());
        submitKycButton.addActionListener(e -> submitKyc());

        loadProfile();
    }

    private void loadProfile() {

        try {
            CustomerProfile profile =
                    profileService.getProfile(customer.getUserId());

            if (profile == null) {

                setFieldsEditable(true);

                editButton.setVisible(false);
                saveButton.setVisible(true);

                setKycEnabled(false);
                kycStatusLabel.setText(
                        "KYC Status: Save your profile first"
                );

                return;
            }

            if (profile.getDateOfBirth() != null) {
                dobField.setText(profile.getDateOfBirth().toString());
            }

            addressField.setText(profile.getAddress());
            incomeField.setText(
                    profile.getAnnualIncome() == null
                            ? ""
                            : profile.getAnnualIncome().toString()
            );

            employmentBox.setSelectedItem(profile.getEmploymentType());

            setFieldsEditable(false);

            editButton.setVisible(true);
            saveButton.setVisible(false);

            // Load KYC details
            String documentType = profile.getKycDocumentType();
            String documentNumber = profile.getKycDocumentNumber();
            String status = profile.getKycStatus();

            if (documentType == null || documentNumber == null
                    || documentNumber.trim().isEmpty()) {

                documentNumberField.setText("");
                documentTypeBox.setSelectedIndex(0);

                kycStatusLabel.setText("KYC Status: Not Submitted");
                setKycEnabled(true);

            } else {

                documentTypeBox.setSelectedItem(documentType);
                documentNumberField.setText(documentNumber);

                if (status == null) {
                    status = "PENDING";
                }

                kycStatusLabel.setText("KYC Status: " + status);

                boolean canEdit = status.equalsIgnoreCase("REJECTED");

                setKycEnabled(canEdit);

                if (!canEdit) {
                    submitKycButton.setVisible(false);
                } else {
                    submitKycButton.setVisible(true);
                    submitKycButton.setText("Resubmit KYC");
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load profile: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void enableEditing() {

        setFieldsEditable(true);

        editButton.setVisible(false);
        saveButton.setVisible(true);
        saveButton.setText("Save Changes");
    }

    private void setFieldsEditable(boolean editable) {

        dobField.setEditable(editable);
        addressField.setEditable(editable);
        incomeField.setEditable(editable);
        employmentBox.setEnabled(editable);
    }

    private void setKycEnabled(boolean enabled) {

        documentTypeBox.setEnabled(enabled);
        documentNumberField.setEditable(enabled);
        submitKycButton.setVisible(enabled);

        if (enabled) {
            submitKycButton.setText("Submit KYC");
        }
    }

    private void saveProfile() {

        try {
            if (dobField.getText().trim().isEmpty()
                    || addressField.getText().trim().isEmpty()
                    || incomeField.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Please fill all profile fields."
                );
            }

            BigDecimal income =
                    new BigDecimal(incomeField.getText().trim());

            if (income.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Annual income must be greater than zero."
                );
            }

            CustomerProfile profile = new CustomerProfile();

            profile.setUserId(customer.getUserId());
            profile.setDateOfBirth(
                    LocalDate.parse(dobField.getText().trim())
            );
            profile.setAddress(addressField.getText().trim());
            profile.setAnnualIncome(income);
            profile.setEmploymentType(
                    (String) employmentBox.getSelectedItem()
            );

            boolean saved = profileService.saveProfile(profile);

            if (saved) {
                JOptionPane.showMessageDialog(
                        this,
                        "Profile saved successfully!"
                );

                loadProfile();
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void submitKyc() {

        try {
            String documentNumber =
                    documentNumberField.getText().trim();

            if (documentNumber.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter your document number."
                );
            }

            CustomerProfile profile = new CustomerProfile();

            profile.setUserId(customer.getUserId());
            profile.setKycDocumentType(
                    (String) documentTypeBox.getSelectedItem()
            );
            profile.setKycDocumentNumber(documentNumber);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to submit your KYC details?",
                    "Confirm KYC Submission",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean submitted = profileService.submitKyc(profile);

            if (submitted) {

                JOptionPane.showMessageDialog(
                        this,
                        "KYC submitted successfully! Awaiting reviewer verification."
                );

                loadProfile();
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "KYC Submission Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
