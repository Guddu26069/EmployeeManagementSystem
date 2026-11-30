package com.ems.desktop;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DeleteEmployeePanel extends JPanel {

    private JTextField idField;
    private final HttpClient client = HttpClient.newHttpClient();

    public DeleteEmployeePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        );

        // Title
        JLabel titleLabel = new JLabel(
                "Delete Employee",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));

        // Form Panel
        JPanel formPanel = new JPanel(
                new GridLayout(2, 2, 15, 15)
        );

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel idLabel = new JLabel("Employee ID:");

        idLabel.setFont(new Font("Arial", Font.BOLD, 16));

        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 16));

        formPanel.add(idLabel);
        formPanel.add(idField);

        // Buttons
        JButton deleteButton = new JButton("Delete Employee");
        JButton clearButton = new JButton("Clear");

        deleteButton.addActionListener(e -> deleteEmployee());

        clearButton.addActionListener(e -> clearFields());

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Add Components
        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Delete Employee Method
    private void deleteEmployee() {

        try {

            String idText = idField.getText().trim();

            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter Employee ID."
                );
                return;
            }

            long id = Long.parseLong(idText);

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Employee ID must be greater than zero."
                );
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete Employee ID " + id + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "http://localhost:8080/api/employees/" + id
                    ))
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200 ||
                    response.statusCode() == 204) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee deleted successfully!"
                );

                clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Delete failed! HTTP Status: "
                                + response.statusCode()
                                + "\n" + response.body(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Employee ID."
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

    // Clear Fields
    private void clearFields() {
        idField.setText("");
    }
}
