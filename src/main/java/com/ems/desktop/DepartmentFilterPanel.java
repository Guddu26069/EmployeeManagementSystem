package com.ems.desktop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DepartmentFilterPanel extends JPanel {

    private final JComboBox<String> departmentBox;
    private final JTable employeeTable;
    private final DefaultTableModel tableModel;

    public DepartmentFilterPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel(
                "Department-wise Employee Filter",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        departmentBox = new JComboBox<>(
                new String[]{"All", "IT", "HR", "Finance"}
        );

        JButton filterButton = new JButton("Filter Employees");

        topPanel.add(new JLabel("Select Department:"));
        topPanel.add(departmentBox);
        topPanel.add(filterButton);

        String[] columns = {
                "ID", "First Name", "Last Name",
                "Email", "Department", "Designation", "Salary"
        };

        tableModel = new DefaultTableModel(columns, 0);
        employeeTable = new JTable(tableModel);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(title, BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.CENTER);

        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(employeeTable), BorderLayout.CENTER);

        filterButton.addActionListener(e -> filterEmployees());

        loadEmployees("All");
    }

    private void filterEmployees() {

        String department =
                (String) departmentBox.getSelectedItem();

        loadEmployees(department);
    }

    private void loadEmployees(String department) {

        try {

            EmployeeClient client = new EmployeeClient();

            List<EmployeeData> employees =
                    client.getAllEmployees();

            tableModel.setRowCount(0);

            for (EmployeeData employee : employees) {

                if ("All".equalsIgnoreCase(department)
                        || department.equalsIgnoreCase(
                        employee.getDepartment())) {

                    tableModel.addRow(new Object[]{
                            employee.getId(),
                            employee.getFirstName(),
                            employee.getLastName(),
                            employee.getEmail(),
                            employee.getDepartment(),
                            employee.getDesignation(),
                            employee.getSalary()
                    });
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load employees: " + e.getMessage()
            );
        }
    }
}