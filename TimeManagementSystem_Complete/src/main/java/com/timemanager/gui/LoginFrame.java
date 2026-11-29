
package com.timemanager.gui;

import com.timemanager.dao.UserDAO;
import com.timemanager.model.User;
import com.timemanager.util.Session;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();

    public LoginFrame() {

        setTitle("Time Management System - Login");
        setSize(430, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel(
                "TIME MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 20));

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        p.add(title, g);

        g.gridwidth = 1;

        // Email
        g.gridy = 1;
        g.gridx = 0;
        p.add(new JLabel("Email"), g);

        g.gridx = 1;
        p.add(email, g);

        // Password
        g.gridy = 2;
        g.gridx = 0;
        p.add(new JLabel("Password"), g);

        g.gridx = 1;
        p.add(password, g);

        // LOGIN button
        JButton login = new JButton("LOGIN");

        g.gridy = 3;
        g.gridx = 0;
        g.gridwidth = 2;
        p.add(login, g);

        // CREATE ACCOUNT button
        JButton register = new JButton("CREATE ACCOUNT");

        g.gridy = 4;
        p.add(register, g);

        login.addActionListener(e -> doLogin());

        register.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        setContentPane(p);
    }
        private boolean busy = false;

    private void doLogin() {

        if (busy) {
            return;
        }

        final String userEmail = email.getText().trim();
        final String userPassword = new String(password.getPassword());

        busy = true;

        new SwingWorker<User, Void>() {

            @Override
            protected User doInBackground() throws Exception {
                // JDBC + BCrypt run off the Event Dispatch Thread
                return new UserDAO().login(userEmail, userPassword);
            }

            @Override
            protected void done() {

                busy = false;

                try {

                    User user = get();

                    if (user == null) {
                        JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Invalid email or password."
                        );
                        return;
                    }

                    Session.setUser(user);
                    dispose();

                    if ("ADMIN".equals(user.getRole())) {
                        new AdminFrame().setVisible(true);
                    } else {
                        new UserFrame().setVisible(true);
                    }

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Database error: " + cause.getMessage()
                    );
                }
            }

        }.execute();
    }
}
