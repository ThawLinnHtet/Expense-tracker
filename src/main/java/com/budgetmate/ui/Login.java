package com.budgetmate.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.SwingUtilities;

import com.budgetmate.utils.DatabaseUtil;
import com.budgetmate.ui.MonthlyGoalUI;
import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.dao.UserDAO;
import com.budgetmate.ui.BudgetMateUI;
import com.budgetmate.services.GoogleAuthService;
import com.budgetmate.services.GoogleAuthService.GoogleUserInfo;
import com.budgetmate.models.User;
import com.google.api.client.auth.oauth2.Credential;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

public class Login extends JFrame {

    // Instance variables for form fields
    private JTextField emailField;
    private PasswordPanel passwordPanel;
    private JLabel emailErrorLabel;
    private JLabel passwordErrorLabel;

    public Login() {
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600); // Set minimum size
        setLocationRelativeTo(null);

        // Main content panel
        JPanel contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        contentPane.setLayout(new GridLayout(1, 2));
        setContentPane(contentPane);

        // Left panel with image and rounded corners
        JPanel leftPanel = new JPanel(new BorderLayout()) {
            private final Image img = new ImageIcon(getClass().getResource("/icons/LoginLogo.png")).getImage();
            private final int cornerRadius = 20;
            private final int padding = 20;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(Color.LIGHT_GRAY);
                g2.draw(new RoundRectangle2D.Double(padding, padding, getWidth() - 2 * padding,
                        getHeight() - 2 * padding, cornerRadius, cornerRadius));

                RoundRectangle2D roundedClip = new RoundRectangle2D.Double(
                        padding, padding, getWidth() - 2 * padding, getHeight() - 2 * padding, cornerRadius,
                        cornerRadius);
                g2.setClip(roundedClip);

                if (img != null) {
                    g2.drawImage(img, padding, padding, getWidth() - 2 * padding, getHeight() - 2 * padding, this);
                } else {
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.fill(roundedClip);
                }

                g2.dispose();
            }
        };
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(650, getHeight()));

        // --- New code for the Logo and Text placeholder ---
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logoPanel.setOpaque(false); // Make the panel transparent
        logoPanel.setBorder(new EmptyBorder(20, 30, 0, 0)); // Add some padding to the left

        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/icons/Logo_white.png")); // Replace with your logo
        // icon
        Image scaledLogoImage = logoIcon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogoImage));

        JLabel budgetMateLabel = new JLabel("BUDGET MATE");
        budgetMateLabel.setFont(new Font("Cooper Black", Font.BOLD, 18));
        budgetMateLabel.setForeground(Color.WHITE);

        logoPanel.add(logoLabel);
        logoPanel.add(budgetMateLabel);

        leftPanel.add(logoPanel, BorderLayout.NORTH); // Add the logo panel to the top of the left panel
        // --- End of new code ---
        // Right panel (form)
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new EmptyBorder(40, 60, 40, 60));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        // Adding glue at the top and bottom to center the content vertically
        rightPanel.add(Box.createVerticalGlue());

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 22));
        titleLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel(
                "<html>Log in to stay on top of your expenses and track your balance easily.</html>");
        subLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        subLabel.setForeground(Color.GRAY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLabel.setBorder(new EmptyBorder(5, 0, 30, 0));

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("DM Sans", Font.BOLD, 15));
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailLabel.setBorder(new EmptyBorder(0, 0, 8, 0));

        emailField = new RoundedTextField(15);
        emailField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        emailField.setMaximumSize(new Dimension(480, 40));
        emailField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email validation label
        emailErrorLabel = new JLabel("");
        emailErrorLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        emailErrorLabel.setForeground(new Color(220, 53, 69)); // Red color for errors
        emailErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailErrorLabel.setBorder(new EmptyBorder(2, 0, 0, 0));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("DM Sans", Font.BOLD, 15));
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordLabel.setBorder(new EmptyBorder(15, 0, 8, 0));

        // Use the new PasswordPanel here
        passwordPanel = new PasswordPanel(15);
        passwordPanel.setMaximumSize(new Dimension(480, 40));
        passwordPanel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password validation label
        passwordErrorLabel = new JLabel("");
        passwordErrorLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        passwordErrorLabel.setForeground(new Color(220, 53, 69)); // Red color for errors
        passwordErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordErrorLabel.setBorder(new EmptyBorder(2, 0, 0, 0));

        JButton createAccountBtn = new RoundedButton("Log in", 15);
        createAccountBtn.setBackground(Color.BLACK);
        createAccountBtn.setForeground(Color.WHITE);
        createAccountBtn.setFont(new Font("DM Sans", Font.BOLD, 14));
        createAccountBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccountBtn.setFocusPainted(false);
        createAccountBtn.setMaximumSize(new Dimension(480, 40));
        createAccountBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        createAccountBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add validation action listener
        createAccountBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateForm()) {
                    // Form is valid, proceed with login
                    int userId = authenticateUser();
                    if (userId > 0) {
                        // Login successful - close login window
                        dispose();

                        // Check if user already has a monthly budget
                        MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                        if (budgetDAO.hasCurrentMonthBudget(userId)) {
                            // User already has budget, go directly to BudgetMateUI
                            double existingBudget = budgetDAO.getCurrentMonthBudget(userId);
                            SwingUtilities.invokeLater(() -> {
                                BudgetMateUI budgetUI = new BudgetMateUI(existingBudget, userId);
                                budgetUI.setVisible(true);
                            });
                        } else {
                            // User doesn't have budget, show MonthlyGoalUI
                            SwingUtilities.invokeLater(() -> {
                                new MonthlyGoalUI(userId).setVisible(true);
                            });
                        }
                    } else {
                        JOptionPane.showMessageDialog(Login.this,
                                "Invalid email or password. Please try again.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        // --- Start of new "OR" panel implementation without separators ---
        JPanel orPanel = new JPanel();
        orPanel.setOpaque(false);
        orPanel.setMaximumSize(new Dimension(480, 30));
        orPanel.setLayout(new BoxLayout(orPanel, BoxLayout.X_AXIS));
        orPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        orPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        // Create horizontal glue to push the OR label to the center
        orPanel.add(Box.createHorizontalGlue());

        JLabel orLabel = new JLabel("OR");
        orLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        orLabel.setForeground(Color.GRAY);
        orPanel.add(orLabel);

        // Create horizontal glue to balance the spacing
        orPanel.add(Box.createHorizontalGlue());
        // --- End of new "OR" panel implementation ---

        // Google Button with resized icon and now using RoundedButton
        ImageIcon googleIcon = new ImageIcon(getClass().getResource("/icons/google.png"));
        Image googleImage = googleIcon.getImage();
        Image scaledImage = googleImage.getScaledInstance(18, 18, Image.SCALE_SMOOTH);
        ImageIcon scaledGoogleIcon = new ImageIcon(scaledImage);

        JButton googleBtn = new RoundedButton("Continue with Google", 15);
        googleBtn.setIcon(scaledGoogleIcon);
        googleBtn.setFont(new Font("DM Sans", Font.PLAIN, 14));
        googleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        googleBtn.setMaximumSize(new Dimension(480, 40));
        googleBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        googleBtn.setFocusPainted(false);
        googleBtn.setBackground(Color.WHITE);
        googleBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        // googleBtn.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Add Google login action listener
        googleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGoogleLogin();
            }
        });

        // Add email field listener to show/hide Google button based on existing account
        emailField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                checkAccountTypeAndUpdateUI();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                checkAccountTypeAndUpdateUI();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                checkAccountTypeAndUpdateUI();
            }
        });

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footerPanel.setOpaque(false);
        footerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerPanel.setBorder(new EmptyBorder(30, 0, 0, 0));

        JLabel staticTextLabel = new JLabel("Don't have an account? ");
        staticTextLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        staticTextLabel.setForeground(Color.GRAY);

        JLabel createAccountLink = new JLabel("Create account");
        createAccountLink.setFont(new Font("DM Sans", Font.BOLD, 14));
        createAccountLink.setForeground(Color.BLACK); // You can choose a different color
        createAccountLink.setCursor(new Cursor(Cursor.HAND_CURSOR)); // To show a hand on hover

        // Add MouseListener to the footer label
        createAccountLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                // Close the current Login window
                dispose();
                // Open the Signup window
                new Signup().setVisible(true);
            }
        });

        footerPanel.add(staticTextLabel);
        footerPanel.add(createAccountLink);

        // Add components to right panel
        rightPanel.add(titleLabel);
        rightPanel.add(subLabel);
        rightPanel.add(emailLabel);
        rightPanel.add(emailField);
        rightPanel.add(emailErrorLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(passwordLabel);
        rightPanel.add(passwordPanel);
        rightPanel.add(passwordErrorLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        rightPanel.add(createAccountBtn);
        rightPanel.add(orPanel); // The new "OR" panel
        rightPanel.add(googleBtn);
        rightPanel.add(Box.createVerticalGlue()); // This pushes the footer down
        rightPanel.add(footerPanel);

        // Add real-time validation listeners
        addValidationListeners();

        // Add panels to the frame
        contentPane.add(leftPanel);
        contentPane.add(rightPanel);
    }

    /**
     * A panel that combines a JPasswordField and a button to toggle password
     * visibility.
     */
    /**
     * A panel that combines a JPasswordField and a button to toggle password
     * visibility.
     */
    private static class PasswordPanel extends JPanel {
        private final JPasswordField passwordField;
        private final JButton showPasswordBtn;
        private boolean passwordVisible = false;

        // Getter method for password field
        public JPasswordField getPasswordField() {
            return passwordField;
        }

        // Getter method for password
        public char[] getPassword() {
            return passwordField.getPassword();
        }

        public PasswordPanel(int arc) {
            super(new BorderLayout());
            setOpaque(false);
            setBackground(Color.WHITE);

            // Create a custom border for the entire panel
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

            passwordField = new JPasswordField();
            passwordField.setFont(new Font("DM Sans", Font.PLAIN, 14));
            // Remove the default border and add padding to the left and right
            passwordField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
            passwordField.setOpaque(false);

            this.add(passwordField, BorderLayout.CENTER);

            // Eye icon button
            ImageIcon eyeOpenIcon = new ImageIcon(getClass().getResource("/icons/eye_open.png"));
            ImageIcon eyeClosedIcon = new ImageIcon(getClass().getResource("/icons/eye_closed.png"));

            // Scale icons to fit the button
            Image scaledOpen = eyeOpenIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
            Image scaledClosed = eyeClosedIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
            ImageIcon finalOpenIcon = new ImageIcon(scaledOpen);
            ImageIcon finalClosedIcon = new ImageIcon(scaledClosed);

            showPasswordBtn = new JButton();
            showPasswordBtn.setIcon(finalClosedIcon);
            showPasswordBtn.setOpaque(false);
            showPasswordBtn.setContentAreaFilled(false);
            showPasswordBtn.setBorderPainted(false);
            showPasswordBtn.setFocusPainted(false);
            showPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Add a small margin to the button to prevent it from touching the right edge
            showPasswordBtn.setMargin(new Insets(0, 0, 0, 5));

            showPasswordBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    passwordVisible = !passwordVisible;
                    if (passwordVisible) {
                        passwordField.setEchoChar((char) 0); // Show password
                        showPasswordBtn.setIcon(finalOpenIcon);
                    } else {
                        passwordField.setEchoChar('*'); // Hide password
                        showPasswordBtn.setIcon(finalClosedIcon);
                    }
                }
            });

            this.add(showPasswordBtn, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            RoundRectangle2D roundedRect = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.fill(roundedRect);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(roundedRect);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Custom JTextField with a rounded border.
     */
    private static class RoundedTextField extends JTextField {
        private int arc;

        public RoundedTextField(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBorder(new EmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));

            super.paintComponent(g2);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, arc, arc));

            g2.dispose();
        }
    }

    /**
     * Custom JPasswordField with a rounded border.
     */
    private static class RoundedPasswordField extends JPasswordField {
        private int arc;

        public RoundedPasswordField(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBorder(new EmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));

            super.paintComponent(g2);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, arc, arc));

            g2.dispose();
        }
    }

    /**
     * Custom JButton with rounded corners.
     */
    private static class RoundedButton extends JButton {
        private int arc;

        public RoundedButton(String text, int arc) {
            super(text);
            this.arc = arc;
            setContentAreaFilled(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));

            super.paintComponent(g2);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, arc, arc));

            g2.dispose();
        }
    }

    /**
     * Validates the entire form and returns true if all fields are valid
     */
    private boolean validateForm() {
        boolean isValid = true;

        // Validate email
        if (!validateEmail(emailField.getText())) {
            isValid = false;
        }

        // Validate password
        if (!validatePassword(passwordPanel.getPassword())) {
            isValid = false;
        }

        return isValid;
    }

    /**
     * Validates email field with enhanced UX
     */
    private boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            setEmailError("Email is required", false);
            return false;
        }

        String trimmedEmail = email.trim().toLowerCase();

        // Check for common typos and provide helpful suggestions
        if (trimmedEmail.contains(" ")) {
            setEmailError("Email cannot contain spaces", false);
            return false;
        }

        if (!trimmedEmail.contains("@")) {
            setEmailError("Email must contain @ symbol", false);
            return false;
        }

        if (trimmedEmail.startsWith("@") || trimmedEmail.endsWith("@")) {
            setEmailError("Invalid email format", false);
            return false;
        }

        // Count @ symbols
        long atCount = trimmedEmail.chars().filter(ch -> ch == '@').count();
        if (atCount > 1) {
            setEmailError("Email can only have one @ symbol", false);
            return false;
        }

        // Check for domain part
        String[] parts = trimmedEmail.split("@");
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            setEmailError("Invalid email format", false);
            return false;
        }

        // Check domain has a dot
        if (!parts[1].contains(".")) {
            setEmailError("Email domain must contain a dot (.)", false);
            return false;
        }

        // Enhanced email validation regex
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!trimmedEmail.matches(emailRegex)) {
            setEmailError("Please enter a valid email address", false);
            return false;
        }

        // Length validation
        if (trimmedEmail.length() > 254) {
            setEmailError("Email is too long", false);
            return false;
        }

        if (trimmedEmail.length() < 5) {
            setEmailError("Email is too short", false);
            return false;
        }

        setEmailError("", true);
        return true;
    }

    /**
     * Validates password field with enhanced UX
     */
    private boolean validatePassword(char[] password) {
        if (password == null || password.length == 0) {
            setPasswordError("Password is required", false);
            return false;
        }

        String passwordStr = new String(password);

        // Check for minimum length with helpful message
        if (password.length < 6) {
            int remaining = 6 - password.length;
            setPasswordError("Password too short (need " + remaining + " more characters)", false);
            return false;
        }

        // Check for maximum reasonable length
        if (password.length > 128) {
            setPasswordError("Password is too long (max 128 characters)", false);
            return false;
        }

        // Check for common weak passwords (optional for login, but good UX)
        if (isWeakPassword(passwordStr)) {
            setPasswordError("Password appears to be weak", false);
            return false;
        }

        setPasswordError("", true);
        return true;
    }

    /**
     * Check for commonly weak passwords
     */
    private boolean isWeakPassword(String password) {
        String lowerPassword = password.toLowerCase();
        String[] weakPasswords = {
                "123456", "password", "123456789", "12345678", "12345",
                "1234567", "1234567890", "qwerty", "abc123", "111111",
                "123123", "admin", "letmein", "welcome", "monkey"
        };

        for (String weak : weakPasswords) {
            if (lowerPassword.equals(weak)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Set email error with text feedback only
     */
    private void setEmailError(String message, boolean isValid) {
        emailErrorLabel.setText(message);
        if (isValid) {
            emailErrorLabel.setForeground(new Color(34, 197, 94)); // Green for valid
        } else if (!message.isEmpty()) {
            emailErrorLabel.setForeground(new Color(239, 68, 68)); // Red for error
        } else {
            emailErrorLabel.setForeground(Color.BLACK);
        }
    }

    /**
     * Set password error with text feedback only
     */
    private void setPasswordError(String message, boolean isValid) {
        passwordErrorLabel.setText(message);

        if (isValid) {
            passwordErrorLabel.setForeground(new Color(34, 197, 94)); // Green for valid
        } else if (!message.isEmpty()) {
            passwordErrorLabel.setForeground(new Color(239, 68, 68)); // Red for error
        } else {
            passwordErrorLabel.setForeground(Color.BLACK);
        }
    }

    /**
     * Adds real-time validation listeners to all input fields with enhanced UX
     */
    private void addValidationListeners() {

        // Email validation listener with debouncing
        Timer emailTimer = new Timer(300, null); // 300ms delay
        emailTimer.setRepeats(false);

        emailField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                scheduleEmailValidation();
            }

            public void removeUpdate(DocumentEvent e) {
                scheduleEmailValidation();
            }

            public void insertUpdate(DocumentEvent e) {
                scheduleEmailValidation();
            }

            private void scheduleEmailValidation() {
                emailTimer.stop();
                emailTimer.addActionListener(e -> {
                    SwingUtilities.invokeLater(() -> {
                        String email = emailField.getText();
                        if (!email.trim().isEmpty()) {
                            validateEmail(email);
                        } else {
                            setEmailError("", false);
                        }
                    });
                });
                emailTimer.start();
            }
        });

        // Password validation listener with debouncing
        Timer passwordTimer = new Timer(300, null); // 300ms delay
        passwordTimer.setRepeats(false);

        passwordPanel.getPasswordField().getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                schedulePasswordValidation();
            }

            public void removeUpdate(DocumentEvent e) {
                schedulePasswordValidation();
            }

            public void insertUpdate(DocumentEvent e) {
                schedulePasswordValidation();
            }

            private void schedulePasswordValidation() {
                passwordTimer.stop();
                passwordTimer.addActionListener(e -> {
                    SwingUtilities.invokeLater(() -> {
                        char[] password = passwordPanel.getPassword();
                        if (password.length > 0) {
                            validatePassword(password);
                        } else {
                            setPasswordError("", false);
                        }
                    });
                });
                passwordTimer.start();
            }
        });

        // Add focus listeners for better UX
        addFocusListeners();
    }

    /**
     * Add focus listeners for enhanced user experience
     */
    private void addFocusListeners() {
        // Email field focus listener
        emailField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // Validate on focus lost
                validateEmail(emailField.getText());
            }
        });

        // Password field focus listener
        JPasswordField passwordField = passwordPanel.getPasswordField();
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // Validate on focus lost
                validatePassword(passwordPanel.getPassword());
            }
        });
    }

    /**
     * Authenticates user login against the database
     */
    private int authenticateUser() {
        try {
            String email = emailField.getText().trim();
            String password = new String(passwordPanel.getPassword());

            // Authenticate user with database
            int userId = DatabaseUtil.authenticateUser(email, password);
            return userId;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error during authentication: " + e.getMessage(),
                    "Authentication Error",
                    JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    /**
     * Handles Google login authentication
     */
    private void handleGoogleLogin() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    GoogleAuthService googleService = new GoogleAuthService();
                    Credential credential = googleService.authenticate();
                    GoogleUserInfo userInfo = googleService.getUserInfo(credential);

                    SwingUtilities.invokeLater(() -> {
                        String email = userInfo.getEmail();
                        String name = userInfo.getName();
                        String googleId = userInfo.getGoogleId();
                        // Don't use Google profile picture - keep default system
                        // String pictureUrl = userInfo.getPictureUrl();

                        // Create or get user from database
                        handleGoogleUser(email, name, googleId);
                    });

                } catch (Exception ex) {
                    ex.printStackTrace(); // Print full stack trace to console
                    SwingUtilities.invokeLater(() -> {
                        String errorMessage = "Google login failed: " + ex.getMessage();
                        if (ex.getCause() != null) {
                            errorMessage += "\nCause: " + ex.getCause().getMessage();
                        }
                        JOptionPane.showMessageDialog(Login.this,
                                errorMessage,
                                "Login Error", JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        };
        worker.execute();
    }

    /**
     * Handles Google user creation or login with account linking
     */
    private void handleGoogleUser(String email, String name, String googleId) {
        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.findByEmail(email);
            int userId;

            if (user == null) {
                // User does not exist, create a new one
                user = new User();
                user.setEmail(email);
                user.setDisplayName(name);
                user.setLoginMethod("google");
                user.setUsername(name); // Use name as username
                user.setGoogleId(googleId); // Set Google ID
                user.setActive(true);

                userId = userDAO.create(user);
                if (userId > 0) {
                    user.setId(userId);
                    JOptionPane.showMessageDialog(this,
                            "Welcome! Your account has been created.",
                            "Account Created", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    throw new Exception("Failed to create user account");
                }
            } else {
                // User exists - check if it's a password account or Google account
                userId = user.getId();

                if ("password".equals(user.getLoginMethod())) {
                    // User exists with password login - offer account linking
                    boolean shouldLink = showAccountLinkingDialog(email, name);

                    if (shouldLink) {
                        // Link the accounts
                        user.setDisplayName(name);
                        user.setUsername(name);
                        user.setGoogleId(googleId);
                        user.setLoginMethod("google"); // Change to Google login
                        // Don't update profile picture - keep existing one
                        userDAO.updateGoogleInfo(userId, googleId, null);
                        userDAO.updateLoginMethod(userId, "google");

                        JOptionPane.showMessageDialog(this,
                                "Your accounts have been linked successfully!\n" +
                                        "You can now use Google login for faster access.",
                                "Account Linked", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        // User chose not to link - show password login instead
                        JOptionPane.showMessageDialog(this,
                                "Please use your email and password to login to your existing account.",
                                "Use Password Login", JOptionPane.INFORMATION_MESSAGE);
                        return; // Don't proceed with Google login
                    }
                } else {
                    // User exists with Google login - normal update
                    if (!name.equals(user.getDisplayName()) || !googleId.equals(user.getGoogleId())) {
                        user.setDisplayName(name);
                        user.setUsername(name);
                        user.setGoogleId(googleId);
                        // Don't update profile picture - keep existing one
                        userDAO.updateGoogleInfo(userId, googleId, null);
                    }
                }

                // Update last login
                userDAO.updateLastLogin(userId);

                JOptionPane.showMessageDialog(this,
                        "Welcome back, " + user.getDisplayName() + "!",
                        "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            }

            // Close login window
            dispose();

            // Check if user already has a monthly budget
            MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
            if (budgetDAO.hasCurrentMonthBudget(userId)) {
                // User already has budget, go directly to BudgetMateUI
                double existingBudget = budgetDAO.getCurrentMonthBudget(userId);
                SwingUtilities.invokeLater(() -> {
                    BudgetMateUI budgetUI = new BudgetMateUI(existingBudget, userId);
                    budgetUI.setVisible(true);
                });
            } else {
                // User doesn't have budget, show MonthlyGoalUI
                SwingUtilities.invokeLater(() -> {
                    new MonthlyGoalUI(userId).setVisible(true);
                });
            }

        } catch (Exception e) {
            System.err.println("❌ Error handling Google user: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error handling Google user: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Shows account linking dialog when user tries to login with Google
     * but already has a password account
     */
    private boolean showAccountLinkingDialog(String email, String name) {
        int choice = JOptionPane.showConfirmDialog(this,
                "We found an existing account with email: " + email + "\n\n" +
                        "Would you like to link your Google account with your existing account?\n\n" +
                        "This will allow you to:\n" +
                        "• Login faster with Google\n" +
                        "• Keep all your existing data\n" +
                        "• Use either method in the future\n\n" +
                        "Click 'Yes' to link accounts, or 'No' to use password login.",
                "Link Your Accounts",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        return choice == JOptionPane.YES_OPTION;
    }

    /**
     * Checks account type and updates UI accordingly
     */
    private void checkAccountTypeAndUpdateUI() {
        String email = emailField.getText().trim();

        if (email.isEmpty() || email.length() < 5) {
            // Show both options for new users or invalid email
            return;
        }

        // Check if user exists and what type of account they have
        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.findByEmail(email);

            if (user != null) {
                String loginMethod = user.getLoginMethod();
                if ("google".equals(loginMethod)) {
                    // User has Google account - show Google button prominently
                    showGoogleLoginHint();
                } else if ("password".equals(loginMethod)) {
                    // User has password account - show password field prominently
                    showPasswordLoginHint();
                }
            }
        } catch (Exception e) {
            // If error, show both options
            System.err.println("Error checking account type: " + e.getMessage());
        }
    }

    /**
     * Shows hint for Google login
     */
    private void showGoogleLoginHint() {
        // This could show a subtle hint or change button text
        // For now, we'll just log it
    }

    /**
     * Shows hint for password login
     */
    private void showPasswordLoginHint() {
        // This could show a subtle hint or change button text
        // For now, we'll just log it
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }

    /**
     * Test method to verify account linking dialog works
     * This can be called manually for testing
     */
    public void testAccountLinkingDialog() {
        boolean result = showAccountLinkingDialog("test@example.com", "Test User");
    }
}