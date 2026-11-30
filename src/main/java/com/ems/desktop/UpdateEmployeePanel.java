package com.ems.desktop;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UpdateEmployeePanel extends JPanel {

    private JTextField idField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField departmentField;
    private JTextField designationField;
    private JTextField salaryField;
    private JTextField joiningDateField;

    private final HttpClient client = HttpClient.newHttpClient();

    public UpdateEmployeePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel titleLabel = new JLabel("Update Employee Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 15, 15));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        idField = new JTextField();
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        departmentField = new JTextField();
        designationField = new JTextField();
        salaryField = new JTextField();
        joiningDateField = new JTextField();

        addField(formPanel, "Employee ID:", idField);
        addField(formPanel, "First Name:", firstNameField);
        addField(formPanel, "Last Name:", lastNameField);
        addField(formPanel, "Email:", emailField);
        addField(formPanel, "Phone:", phoneField);
        addField(formPanel, "Department:", departmentField);
        addField(formPanel, "Designation:", designationField);
        addField(formPanel, "Salary:", salaryField);
        addField(formPanel, "Joining Date (YYYY-MM-DD):", joiningDateField);

        JButton updateButton = new JButton("Update Employee");
        JButton clearButton = new JButton("Clear");

        updateButton.addActionListener(e -> updateEmployee());
        clearButton.addActionListener(e -> clearFields());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 247, 250));
        buttonPanel.add(clearButton);
        buttonPanel.add(updateButton);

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

    private void updateEmployee() {

        try {
            long id = Long.parseLong(idField.getText().trim());
            double salary = Double.parseDouble(
                    salaryField.getText().trim()
            );

            if (id <= 0 || salary < 0) {
                throw new IllegalArgumentException(
                        "ID and salary must be valid positive values."
                );
            }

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
                    salary,
                    escapeJson(joiningDateField.getText().trim())
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "http://localhost:8080/api/employees/" + id
                    ))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee updated successfully!"
                );

                clearFields();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Update failed! HTTP Status: "
                                + response.statusCode()
                                + "\n" + response.body(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Employee ID and Salary."
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    private void clearFields() {
        idField.setText("");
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
