
package com.ems.desktop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.io.BufferedWriter;
import java.util.List;

public class ViewEmployeePanel extends JPanel {

    private JTable employeeTable;
    private DefaultTableModel tableModel;

    public ViewEmployeePanel() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));

        // Title
        JLabel titleLabel = new JLabel("View All Employees");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        // Table Columns
        String[] columns = {
                "ID", "First Name", "Last Name", "Email",
                "Phone", "Department", "Designation",
                "Salary", "Joining Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Employee Table
        employeeTable = new JTable(tableModel);
        employeeTable.setAutoCreateRowSorter(true);

        employeeTable.setRowHeight(30);
        employeeTable.setFont(new Font("Arial", Font.PLAIN, 13));

        employeeTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(employeeTable);

        // Refresh Button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadEmployees());

        // Export Button
        JButton exportButton = new JButton("Export Employees");
        exportButton.addActionListener(e -> exportEmployees());

        // Bottom Panel
        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.add(exportButton);
        bottomPanel.add(refreshButton);

        // Add Components
        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadEmployees();
    }

    // Load Employees
    private void loadEmployees() {

        try {

            EmployeeClient employeeClient = new EmployeeClient();

            List<EmployeeData> employees =
                    employeeClient.getAllEmployees();

            tableModel.setRowCount(0);

            for (EmployeeData employee : employees) {

                Object[] row = {
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName(),
                        employee.getEmail(),
                        employee.getPhone(),
                        employee.getDepartment(),
                        employee.getDesignation(),
                        employee.getSalary(),
                        employee.getJoiningDate()
                };

                tableModel.addRow(row);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load employees: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Export Employees to CSV
    private void exportEmployees() {

        if (tableModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No employees available to export!"
            );

            return;
        }

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Save Employee Data");

        fileChooser.setSelectedFile(
                new File("employees.csv")
        );

        fileChooser.setFileFilter(
                new FileNameExtensionFilter(
                        "CSV Files (*.csv)", "csv"
                )
        );

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try {

                File file = fileChooser.getSelectedFile();

                // Add CSV extension if missing
                if (!file.getName().toLowerCase().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }

                // Confirm overwrite
                if (file.exists()) {

                    int choice = JOptionPane.showConfirmDialog(
                            this,
                            "File already exists. Replace it?",
                            "Confirm Overwrite",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                // Write CSV File
                try (BufferedWriter writer = Files.newBufferedWriter(
                        file.toPath(),
                        StandardCharsets.UTF_8
                )) {

                    // Write Headers
                    for (int col = 0;
                         col < tableModel.getColumnCount();
                         col++) {

                        writer.write(
                                escapeCsv(tableModel.getColumnName(col))
                        );

                        if (col < tableModel.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }

                    writer.newLine();

                    // Write Employee Data
                    for (int row = 0;
                         row < tableModel.getRowCount();
                         row++) {

                        for (int col = 0;
                             col < tableModel.getColumnCount();
                             col++) {

                            Object value = tableModel.getValueAt(row, col);

                            writer.write(
                                    escapeCsv(
                                            value == null ? "" : value.toString()
                                    )
                            );

                            if (col < tableModel.getColumnCount() - 1) {
                                writer.write(",");
                            }
                        }

                        writer.newLine();
                    }
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Employees exported successfully!\n"
                                + file.getAbsolutePath(),
                        "Export Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Export failed: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Escape CSV Values
    private String escapeCsv(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
