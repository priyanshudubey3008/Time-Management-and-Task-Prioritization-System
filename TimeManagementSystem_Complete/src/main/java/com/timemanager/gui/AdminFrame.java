
package com.timemanager.gui;

import com.timemanager.dao.PerformanceDAO;
import com.timemanager.dao.CategoryDAO;
import com.timemanager.dao.RuleDAO;
import com.timemanager.util.Session;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {

    public AdminFrame() {

        setTitle("Admin Dashboard");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // =========================
        // TITLE
        // =========================

        JLabel title = new JLabel(
                "👑 ADMIN DASHBOARD",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        // =========================
        // MAIN PANEL
        // =========================

        JPanel p = new JPanel(new BorderLayout(15, 15));

        p.add(title, BorderLayout.NORTH);

        // =========================
        // BUTTONS
        // =========================

        JButton rules =
                new JButton("Configure Prioritization Rules");

        JButton categories =
                new JButton("Manage Task Categories");

        JButton performance =
                new JButton("Monitor System Performance");

        JButton logout =
                new JButton("Logout");

        JPanel buttons =
                new JPanel(new GridLayout(2, 3, 15, 15));

        buttons.add(rules);
        buttons.add(categories);
        buttons.add(performance);
        buttons.add(logout);

        p.add(buttons, BorderLayout.CENTER);

        // =========================
        // BUTTON ACTIONS
        // =========================

        rules.addActionListener(e -> configureRules());

        categories.addActionListener(e -> manageCategories());

        performance.addActionListener(e -> showPerformanceGraph());

        logout.addActionListener(e -> {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        setContentPane(p);
    }

    // =====================================================
    // CONFIGURE PRIORITIZATION RULES
    // =====================================================

    private void configureRules() {

        JTextField name =
                new JTextField("Default Rule");

        JTextField importance =
                new JTextField("60");

        JTextField deadline =
                new JTextField("40");

        JPanel panel = new JPanel(
                new GridLayout(3, 2, 10, 10)
        );

        panel.add(new JLabel("Rule Name"));
        panel.add(name);

        panel.add(new JLabel("Importance Weight"));
        panel.add(importance);

        panel.add(new JLabel("Deadline Weight"));
        panel.add(deadline);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Configure Prioritization Rules",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {

                int importanceWeight =
                        Integer.parseInt(importance.getText().trim());

                int deadlineWeight =
                        Integer.parseInt(deadline.getText().trim());

                if (importanceWeight < 0 ||
                        deadlineWeight < 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Weights cannot be negative."
                    );

                    return;
                }

                if (importanceWeight + deadlineWeight != 100) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Importance + Deadline weight must equal 100."
                    );

                    return;
                }

                final String ruleName = name.getText().trim();

                runInBackground(
                        () -> new RuleDAO().save(
                                ruleName,
                                importanceWeight,
                                deadlineWeight
                        ),
                        saved -> JOptionPane.showMessageDialog(
                                this,
                                saved
                                        ? "Prioritization rule saved successfully!"
                                        : "Rule could not be saved."
                        )
                );

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid numeric weights."
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage()
                );
            }
        }
    }

    // =====================================================
    // MANAGE TASK CATEGORIES
    // =====================================================

    private void manageCategories() {

        JTextField categoryName =
                new JTextField();

        JTextField description =
                new JTextField();

        JPanel panel = new JPanel(
                new GridLayout(2, 2, 10, 10)
        );

        panel.add(new JLabel("Category Name"));
        panel.add(categoryName);

        panel.add(new JLabel("Description"));
        panel.add(description);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Manage Task Categories",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String name =
                    categoryName.getText().trim();

            String desc =
                    description.getText().trim();

            if (name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Category name is required."
                );

                return;
            }

            runInBackground(
                    () -> new CategoryDAO().add(name, desc),
                    added -> JOptionPane.showMessageDialog(
                            this,
                            added
                                    ? "Category created successfully!"
                                    : "Category could not be created."
                    )
            );
        }
    }

    // =====================================================
    // MONITOR SYSTEM PERFORMANCE
    // =====================================================

    private void showPerformanceGraph() {

        new SwingWorker<int[], Void>() {

            private boolean databaseOnline;

            @Override
            protected int[] doInBackground() throws Exception {
                PerformanceDAO dao = new PerformanceDAO();
                int completed = dao.getCompletedTasks();
                int pending = dao.getPendingTasks();
                databaseOnline =
                        com.timemanager.DatabaseConnection.testConnection();
                return new int[]{completed, pending};
            }

            @Override
            protected void done() {

                try {

                    int[] counts = get();

                    JFrame graphFrame =
                            new JFrame("System Performance Graph");

                    graphFrame.setSize(550, 470);
                    graphFrame.setLocationRelativeTo(AdminFrame.this);
                    graphFrame.setDefaultCloseOperation(
                            JFrame.DISPOSE_ON_CLOSE
                    );

                    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
                    mainPanel.setBackground(Color.WHITE);

                    mainPanel.add(
                            new PerformancePanel(counts[0], counts[1]),
                            BorderLayout.CENTER
                    );

                    JPanel statusPanel = new JPanel(
                            new GridLayout(2, 1, 5, 5)
                    );
                    statusPanel.setBorder(
                            BorderFactory.createTitledBorder(
                                    "System Monitoring Status"
                            )
                    );

                    JLabel appStatus = new JLabel(
                            "Application Status: Running"
                    );
                    appStatus.setForeground(new Color(0, 128, 0));

                    JLabel dbStatus = new JLabel(
                            "Database Status: "
                                    + (databaseOnline ? "Online" : "Offline")
                    );
                    dbStatus.setForeground(
                            databaseOnline ? new Color(0, 128, 0) : Color.RED
                    );

                    statusPanel.add(appStatus);
                    statusPanel.add(dbStatus);

                    mainPanel.add(statusPanel, BorderLayout.SOUTH);

                    graphFrame.setContentPane(mainPanel);
                    graphFrame.setVisible(true);

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    JOptionPane.showMessageDialog(
                            AdminFrame.this,
                            "Unable to load performance graph.\n"
                                    + "Error: " + cause.getMessage(),
                            "System Performance",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private <T> void runInBackground(
            java.util.concurrent.Callable<T> task,
            java.util.function.Consumer<T> onSuccess) {

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            AdminFrame.this,
                            "Error: " + cause.getMessage()
                    );
                }
            }

        }.execute();
    }
}
