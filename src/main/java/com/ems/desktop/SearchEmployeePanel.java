
package com.ems.desktop;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class SearchEmployeePanel extends JPanel {

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextArea resultArea;

    public SearchEmployeePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        // Title
        JLabel title = new JLabel(
                "Search Employee",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 26));

        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        idField = new JTextField(15);
        nameField = new JTextField(15);

        JButton searchButton = new JButton("Search");

        topPanel.add(new JLabel("Employee ID:"));
        topPanel.add(idField);

        topPanel.add(new JLabel("Employee Name:"));
        topPanel.add(nameField);

        topPanel.add(searchButton);

        // Result Area
        resultArea = new JTextArea();
        resultArea.setFont(new Font("Arial", Font.PLAIN, 16));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        // Add Components
        add(title, BorderLayout.NORTH);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Search Button Action
        searchButton.addActionListener(e -> searchEmployee());
    }

    private void searchEmployee() {

        try {

            String idText = idField.getText().trim();
            String name = nameField.getText().trim();

            // Check Empty Fields
            if (idText.isEmpty() && name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter Employee ID or Employee Name."
                );

                return;
            }

            // Check Both Fields
            if (!idText.isEmpty() && !name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter either ID or Name, not both."
                );

                return;
            }

            String url;

            // Search By ID
            if (!idText.isEmpty()) {

                Long id = Long.parseLong(idText);

                if (id <= 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Employee ID must be positive."
                    );

                    return;
                }

                url = "http://localhost:8080/api/employees/" + id;

            } else {

                // Search By Name
                url = "http://localhost:8080/api/employees/search?name="
                        + URLEncoder.encode(
                        name,
                        StandardCharsets.UTF_8
                );
            }

            // Create HTTP Request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response =
                    HttpClient.newHttpClient().send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            ObjectMapper mapper = new ObjectMapper();

            // Successful Response
            if (response.statusCode() == 200) {

                if (!idText.isEmpty()) {

                    // Single Employee
                    EmployeeData employee = mapper.readValue(
                            response.body(),
                            EmployeeData.class
                    );

                    resultArea.setText(formatEmployee(employee));

                } else {

                    // Multiple Employees
                    List<EmployeeData> employees = mapper.readValue(
                            response.body(),
                            new TypeReference<List<EmployeeData>>() {}
                    );

                    StringBuilder result = new StringBuilder();

                    for (EmployeeData employee : employees) {

                        result.append(formatEmployee(employee));
                        result.append("\n--------------------------\n");
                    }

                    resultArea.setText(
                            employees.isEmpty()
                                    ? "Employee not found!"
                                    : result.toString()
                    );
                }

            } else if (response.statusCode() == 404) {

                resultArea.setText("Employee not found!");

            } else {

                resultArea.setText(
                        "API Error: " + response.statusCode()
                                + "\n" + response.body()
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Employee ID."
            );

        } catch (Exception e) {

            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // Format Employee Details
    private String formatEmployee(EmployeeData employee) {

        return "Employee ID: " + employee.getId() +
                "\nFull Name: " + employee.getFirstName()
                + " " + employee.getLastName() +
                "\nEmail: " + employee.getEmail() +
                "\nPhone: " + employee.getPhone() +
                "\nDepartment: " + employee.getDepartment() +
                "\nDesignation: " + employee.getDesignation() +
                "\nSalary: " + employee.getSalary() +
                "\nJoining Date: " + employee.getJoiningDate();
    }
}
