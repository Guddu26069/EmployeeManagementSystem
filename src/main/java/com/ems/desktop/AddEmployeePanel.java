package com.ems.desktop;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AddEmployeePanel extends JPanel {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField departmentField;
    private JTextField designationField;
    private JTextField salaryField;
    private JTextField joiningDateField;

    private final HttpClient client = HttpClient.newHttpClient();

    public AddEmployeePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel titleLabel = new JLabel("Add New Employee");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 15, 15));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        firstNameField = new JTextField();
        lastNameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        departmentField = new JTextField();
        designationField = new JTextField();
        salaryField = new JTextField();
        joiningDateField = new JTextField();

        addField(formPanel, "First Name:", firstNameField);
        addField(formPanel, "Last Name:", lastNameField);
        addField(formPanel, "Email:", emailField);
        addField(formPanel, "Phone:", phoneField);
        addField(formPanel, "Department:", departmentField);
        addField(formPanel, "Designation:", designationField);
        addField(formPanel, "Salary:", salaryField);
        addField(formPanel, "Joining Date (YYYY-MM-DD):", joiningDateField);

        JButton saveButton = new JButton("Save Employee");
        JButton clearButton = new JButton("Clear");

        saveButton.addActionListener(e -> saveEmployee());
        clearButton.addActionListener(e -> clearFields());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 247, 250));

        buttonPanel.add(clearButton);
        buttonPanel.add(saveButton);

        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addField(
            JPanel panel,
            String label,
            JTextField field
    ) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    // Validate Employee Fields

    private boolean validateFields() {

        // 1. Check Empty Fields
        if (firstNameField.getText().trim().isEmpty()
                || lastNameField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty()
                || departmentField.getText().trim().isEmpty()
                || designationField.getText().trim().isEmpty()
                || salaryField.getText().trim().isEmpty()
                || joiningDateField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "All fields are required!"
            );

            return false;
        }

        // 2. Validate Email
        String email = emailField.getText().trim();

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address!"
            );

            return false;
        }

        // 3. Validate Phone
        String phone = phoneField.getText().trim();

        if (!phone.matches("\\d{10}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Phone number must contain exactly 10 digits!"
            );

            return false;
        }

        // 4. Validate Salary
        try {

            double salary = Double.parseDouble(
                    salaryField.getText().trim()
            );

            if (!Double.isFinite(salary) || salary <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Salary must be a positive number!"
                );

                return false;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid salary!"
            );

            return false;
        }

        // 5. Validate Joining Date
        try {

            java.time.LocalDate.parse(
                    joiningDateField.getText().trim()
            );

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Date must be valid and in YYYY-MM-DD format!"
            );

            return false;
        }

        return true;
    }


    // Save Employee

    private void saveEmployee() {

        if (!validateFields()) {
            return;
        }

        try {

            String json = String.format(
                    "{\"firstName\":\"%s\",\"lastName\":\"%s\","
                            + "\"email\":\"%s\",\"phone\":\"%s\","
                            + "\"department\":\"%s\",\"designation\":\"%s\","
                            + "\"salary\":%s,\"joiningDate\":\"%s\"}",

                    escapeJson(firstNameField.getText().trim()),
                    escapeJson(lastNameField.getText().trim()),
                    escapeJson(emailField.getText().trim()),
                    escapeJson(phoneField.getText().trim()),
                    escapeJson(departmentField.getText().trim()),
                    escapeJson(designationField.getText().trim()),
                    salaryField.getText().trim(),
                    joiningDateField.getText().trim()
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/employees"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200
                    || response.statusCode() == 201) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee added successfully!"
                );

                clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to add employee. HTTP Status: "
                                + response.statusCode()
                                + "\n" + response.body(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Escape JSON Special Characters
    private String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    // Clear All Fields
    private void clearFields() {

        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        departmentField.setText("");
        designationField.setText("");
        salaryField.setText("");
        joiningDateField.setText("");
    }
}
