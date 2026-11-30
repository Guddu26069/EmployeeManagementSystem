
package com.ems.desktop;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    public MainFrame() {

        setTitle("Employee Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Header
        JLabel titleLabel = new JLabel(
                "Employee Management System",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(31, 58, 95));
        headerPanel.setPreferredSize(new Dimension(1000, 80));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebarPanel = new JPanel(
                new GridLayout(7, 1, 10, 15)
        );

        sidebarPanel.setBackground(new Color(230, 235, 242));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 12, 20, 12)
        );

        JButton dashboardButton = new JButton("Dashboard");
        JButton addEmployeeButton = new JButton("Add Employee");
        JButton viewEmployeeButton = new JButton("View Employees");
        JButton updateEmployeeButton = new JButton("Update Employee");
        JButton deleteEmployeeButton = new JButton("Delete Employee");
        JButton searchEmployeeButton = new JButton("Search Employee");
        JButton departmentFilterButton = new JButton("Department Filter");

        // Button Colors
        styleButton(dashboardButton, new Color(31, 58, 95));
        styleButton(addEmployeeButton, new Color(40, 167, 69));
        styleButton(viewEmployeeButton, new Color(0, 123, 255));
        styleButton(updateEmployeeButton, new Color(230, 145, 30));
        styleButton(deleteEmployeeButton, new Color(220, 53, 69));
        styleButton(searchEmployeeButton, new Color(108, 117, 125));
        styleButton(departmentFilterButton, new Color(111, 66, 193));

        sidebarPanel.add(dashboardButton);
        sidebarPanel.add(addEmployeeButton);
        sidebarPanel.add(viewEmployeeButton);
        sidebarPanel.add(updateEmployeeButton);
        sidebarPanel.add(deleteEmployeeButton);
        sidebarPanel.add(searchEmployeeButton);
        sidebarPanel.add(departmentFilterButton);

        add(sidebarPanel, BorderLayout.WEST);

        // Register Panels
        contentPanel.add(createDashboardPanel(), "Dashboard");
        contentPanel.add(new ViewEmployeePanel(), "ViewEmployees");
        contentPanel.add(new AddEmployeePanel(), "AddEmployee");
        contentPanel.add(new UpdateEmployeePanel(), "UpdateEmployee");
        contentPanel.add(new DeleteEmployeePanel(), "DeleteEmployee");
        contentPanel.add(new SearchEmployeePanel(), "SearchEmployee");
        contentPanel.add(new DepartmentFilterPanel(), "DepartmentFilter");

        add(contentPanel, BorderLayout.CENTER);

        // Button Actions

        dashboardButton.addActionListener(e -> {

            contentPanel.remove(contentPanel.getComponent(0));

            contentPanel.add(createDashboardPanel(), "Dashboard");

            cardLayout.show(contentPanel, "Dashboard");

            contentPanel.revalidate();
            contentPanel.repaint();
        });

        addEmployeeButton.addActionListener(e ->
                cardLayout.show(contentPanel, "AddEmployee")
        );

        viewEmployeeButton.addActionListener(e ->
                cardLayout.show(contentPanel, "ViewEmployees")
        );

        updateEmployeeButton.addActionListener(e -> {
            cardLayout.show(contentPanel, "UpdateEmployee");
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        deleteEmployeeButton.addActionListener(e ->
                cardLayout.show(contentPanel, "DeleteEmployee")
        );

        searchEmployeeButton.addActionListener(e ->
                cardLayout.show(contentPanel, "SearchEmployee")
        );

        departmentFilterButton.addActionListener(e ->
                cardLayout.show(contentPanel, "DepartmentFilter")
        );

        cardLayout.show(contentPanel, "Dashboard");
    }

    // Create Dashboard
    private JPanel createDashboardPanel() {

        JPanel dashboardPanel = new JPanel(
                new GridLayout(2, 3, 20, 20)
        );

        dashboardPanel.setBackground(new Color(245, 247, 250));

        dashboardPanel.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        try {

            EmployeeClient employeeClient = new EmployeeClient();

            List<EmployeeData> employeeList =
                    employeeClient.getAllEmployees();

            // Total Employees
            int totalCount = employeeList.size();

            // Department Counts
            long itCount = employeeList.stream()
                    .filter(e -> "IT".equalsIgnoreCase(e.getDepartment()))
                    .count();

            long hrCount = employeeList.stream()
                    .filter(e -> "HR".equalsIgnoreCase(e.getDepartment()))
                    .count();

            long financeCount = employeeList.stream()
                    .filter(e -> "Finance".equalsIgnoreCase(e.getDepartment()))
                    .count();

            // Total Salary Expense
            double totalSalary = employeeList.stream()
                    .mapToDouble(EmployeeData::getSalary)
                    .sum();

            // Average Salary
            double averageSalary = totalCount > 0
                    ? totalSalary / totalCount
                    : 0;

            // Format Salary
            String totalSalaryText = String.format(
                    "₹%,.2f", totalSalary
            );

            String averageSalaryText = String.format(
                    "₹%,.2f", averageSalary
            );

            // Dashboard Cards
            dashboardPanel.add(createDashboardCard(
                    "Total Employees: " + totalCount
            ));

            dashboardPanel.add(createDashboardCard(
                    "IT Department: " + itCount
            ));

            dashboardPanel.add(createDashboardCard(
                    "HR Department: " + hrCount
            ));

            dashboardPanel.add(createDashboardCard(
                    "Finance Department: " + financeCount
            ));

            dashboardPanel.add(createSalaryDashboardCard("Total Salary Expense", totalSalaryText));

            dashboardPanel.add(createSalaryDashboardCard("Average Salary",averageSalaryText));

        } catch (Exception e) {

            dashboardPanel.add(createDashboardCard(
                    "Unable to load employee data"
            ));

            e.printStackTrace();
        }

        return dashboardPanel;
    }


    private JPanel createSalaryDashboardCard(
            String title,
            String amount
    ) {

        JPanel card = new JPanel(
                new GridLayout(2, 1, 5, 5)
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(getBackground());

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        25, 25
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        card.setBackground(new Color(111, 66, 193));

        card.setBorder(
                BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        titleLabel.setForeground(Color.WHITE);

        JLabel amountLabel = new JLabel(amount, SwingConstants.CENTER);

        amountLabel.setFont(
                new Font("Arial", Font.BOLD, 24));

        amountLabel.setForeground(Color.WHITE);

        card.add(titleLabel);
        card.add(amountLabel);

        return card;
    }

    // Button Styling
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Dashboard Card
    private JLabel createDashboardCard(String text) {

        Color cardColor;

        if (text.startsWith("Total Employees")) {

            cardColor = new Color(31, 58, 95);

        } else if (text.startsWith("IT Department")) {

            cardColor = new Color(0, 123, 255);

        } else if (text.startsWith("HR Department")) {

            cardColor = new Color(40, 167, 69);

        } else if (text.startsWith("Finance Department")) {

            cardColor = new Color(230, 145, 30);

        } else {

            cardColor = Color.GRAY;
        }

        JLabel label = new JLabel(
                text,
                SwingConstants.CENTER
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(getBackground());

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        25, 25
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        label.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        label.setForeground(Color.WHITE);

        label.setBackground(cardColor);

        label.setOpaque(false);

        label.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 10, 20, 10
                )
        );

        return label;
    }

    // Main Method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();frame.setVisible(true);
        });
    }
}
