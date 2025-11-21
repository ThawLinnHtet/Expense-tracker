package com.budgetmate.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import com.budgetmate.utils.DatabaseUtil;
import com.budgetmate.services.GoogleAuthService;
import com.budgetmate.services.GoogleAuthService.GoogleUserInfo;
import com.budgetmate.dao.UserDAO;
import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.models.User;
import com.google.api.client.auth.oauth2.Credential;

public class Signup extends JFrame {

    // Instance variables for form fields
    private JTextField usernameField;
    private JTextField emailField;
    private PasswordPanel passwordPanel;
    private JLabel usernameErrorLabel;
    private JLabel emailErrorLabel;
    private JLabel passwordErrorLabel;

    public Signup() {
        setTitle("Signup");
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

        // Logo and Text placeholder
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(20, 30, 0, 0));

        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/icons/Logo_white.png"));
        Image scaledLogoImage = logoIcon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogoImage));

        JLabel budgetMateLabel = new JLabel("BUDGET MATE");
        budgetMateLabel.setFont(new Font("Cooper Black", Font.BOLD, 18));
        budgetMateLabel.setForeground(Color.WHITE);

        logoPanel.add(logoLabel);
        logoPanel.add(budgetMateLabel);
        leftPanel.add(logoPanel, BorderLayout.NORTH);

        // Right panel (form)
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new EmptyBorder(40, 60, 40, 60));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        // Adding glue at the top and bottom to center the content vertically
        rightPanel.add(Box.createVerticalGlue());

        JLabel titleLabel = new JLabel("Welcome");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 22));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel(
                "<html>Sign up to gain access to budgeting tools and achieve your financial goals.</html>");
        subLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        subLabel.setForeground(Color.GRAY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Username components
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("DM Sans", Font.BOLD, 15));
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameLabel.setBorder(new EmptyBorder(0, 0, 5, 0));

        usernameField = new RoundedTextField(15);
        usernameField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        usernameField.setMaximumSize(new Dimension(480, 40));
        usernameField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username validation label
        usernameErrorLabel = new JLabel("");
        usernameErrorLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        usernameErrorLabel.setForeground(new Color(220, 53, 69)); // Red color for errors
        usernameErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameErrorLabel.setBorder(new EmptyBorder(2, 0, 0, 0));

        // Create panel for username error
        // JPanel usernameInfoPanel = new JPanel();
        // usernameInfoPanel.setLayout(new BorderLayout());
        // usernameInfoPanel.setOpaque(false);
        // usernameInfoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // usernameInfoPanel.add(usernameErrorLabel, BorderLayout.WEST);

        // Email components
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("DM Sans", Font.BOLD, 15));
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailLabel.setBorder(new EmptyBorder(5, 0, 5, 0));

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

        // Password components
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("DM Sans", Font.BOLD, 15));
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordLabel.setBorder(new EmptyBorder(5, 0, 5, 0));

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

        JButton createAccountBtn = new RoundedButton("Create account", 15);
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
                    // Form is valid, proceed with account creation
                    if (createUserAccount()) {
                        JOptionPane.showMessageDialog(Signup.this,
                                "Account created successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new Login().setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(Signup.this,
                                "Failed to create account. Please try again.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        // "OR" separator panel
        JPanel orPanel = new JPanel();
        orPanel.setOpaque(false);
        orPanel.setMaximumSize(new Dimension(480, 30));
        orPanel.setLayout(new BoxLayout(orPanel, BoxLayout.X_AXIS));
        orPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        orPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        orPanel.add(Box.createHorizontalGlue());

        JLabel orLabel = new JLabel("OR");
        orLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        orLabel.setForeground(Color.GRAY);
        orPanel.add(orLabel);

        orPanel.add(Box.createHorizontalGlue());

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

        // Add Google signup action listener
        googleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGoogleSignup();
            }
        });

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footerPanel.setOpaque(false);
        footerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerPanel.setBorder(new EmptyBorder(30, 0, 0, 0));

        JLabel staticTextLabel = new JLabel("Already have an account? ");
        staticTextLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        staticTextLabel.setForeground(Color.GRAY);

        JLabel loginLink = new JLabel("Log in");
        loginLink.setFont(new Font("DM Sans", Font.BOLD, 14));
        loginLink.setForeground(Color.BLACK);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new Login().setVisible(true);
            }
        });

        footerPanel.add(staticTextLabel);
        footerPanel.add(loginLink);

        // Add components to right panel
        rightPanel.add(titleLabel);
        rightPanel.add(subLabel);
        rightPanel.add(usernameLabel);
        rightPanel.add(usernameField);
        rightPanel.add(usernameErrorLabel);
        // rightPanel.add(usernameInfoPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(emailLabel);
        rightPanel.add(emailField);
        rightPanel.add(emailErrorLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(passwordLabel);
        rightPanel.add(passwordPanel);
        rightPanel.add(passwordErrorLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        rightPanel.add(createAccountBtn);
        rightPanel.add(orPanel);
        rightPanel.add(googleBtn);
        rightPanel.add(Box.createVerticalGlue());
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

            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

            passwordField = new JPasswordField();
            passwordField.setFont(new Font("DM Sans", Font.PLAIN, 14));
            passwordField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
            passwordField.setOpaque(false);

            this.add(passwordField, BorderLayout.CENTER);

            ImageIcon eyeOpenIcon = new ImageIcon(getClass().getResource("/icons/eye_open.png"));
            ImageIcon eyeClosedIcon = new ImageIcon(getClass().getResource("/icons/eye_closed.png"));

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
            showPasswordBtn.setMargin(new Insets(0, 0, 0, 5));

            showPasswordBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    passwordVisible = !passwordVisible;
                    if (passwordVisible) {
                        passwordField.setEchoChar((char) 0);
                        showPasswordBtn.setIcon(finalOpenIcon);
                    } else {
                        passwordField.setEchoChar('*');
                        showPasswordBtn.setIcon(finalClosedIcon);
                    }
                }
            });

            this.add(showPasswordBtn, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Fill the background of the panel
            g2.setColor(Color.WHITE);
            RoundRectangle2D roundedRect = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.fill(roundedRect);

            // Draw the border of the panel
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(roundedRect);

            g2.dispose();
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

        // Validate username
        if (!validateUsername(usernameField.getText())) {
            isValid = false;
        }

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
     * Validates username field with real-time feedback and character counter
     * (Option 3)
     */
    private boolean validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            setUsernameError("Username is required", false);
            return false;
        }

        String trimmed = username.trim();

        // Progressive validation (show different messages as user types)
        if (trimmed.length() < 3) {
            if (trimmed.length() == 1) {
                setUsernameError("Keep typing... (minimum 3 characters)", false);
            } else if (trimmed.length() == 2) {
                setUsernameError("Almost there! Need " + (3 - trimmed.length()) + " more", false);
            }
            return false;
        }

        if (trimmed.length() > 20) {
            setUsernameError("Too long! Maximum 20 characters", false);
            return false;
        }

        // Character validation with specific feedback
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                setUsernameError("'" + c + "' is not allowed. Use letters, numbers, or _", false);
                return false;
            }
        }

        // Check for consecutive underscores
        if (trimmed.contains("__")) {
            setUsernameError("Avoid consecutive underscores", false);
            return false;
        }

        // Check starting/ending with underscore
        if (trimmed.startsWith("_")) {
            setUsernameError("Username cannot start with underscore", false);
            return false;
        }

        if (trimmed.endsWith("_")) {
            setUsernameError("Username cannot end with underscore", false);
            return false;
        }

        // Check for database availability (optional enhancement)
        if (isUsernameAvailableInDatabase(trimmed)) {
            setUsernameError("✓ Available!", true);
            return true;
        } else {
            setUsernameError("Username already taken. Try adding numbers", false);
            return false;
        }
    }

    /**
     * Set username error with visual feedback
     */
    private void setUsernameError(String message, boolean isValid) {
        usernameErrorLabel.setText(message);
        if (isValid) {
            usernameErrorLabel.setForeground(new Color(34, 197, 94)); // Green for valid
        } else if (!message.isEmpty()) {
            usernameErrorLabel.setForeground(new Color(239, 68, 68)); // Red for error
        } else {
            usernameErrorLabel.setForeground(new Color(107, 114, 128)); // Gray for neutral
        }
    }

    /**
     * Check if username is available in database
     */
    private boolean isUsernameAvailableInDatabase(String username) {
        try {
            // Check if username exists using a direct SQL query
            java.sql.Connection conn = com.budgetmate.utils.DatabaseUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM users WHERE display_name = ?";
            java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            java.sql.ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                rs.close();
                stmt.close();
                conn.close();
                return count == 0; // Available if count is 0
            }

            rs.close();
            stmt.close();
            conn.close();
            return true; // Available if query fails

        } catch (Exception e) {
            System.err.println("Error checking username availability: " + e.getMessage());
            // If we can't check, assume it's available for better UX
            return true;
        }
    }

    /**
     * Validates email field with comprehensive checks
     */
    private boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            emailErrorLabel.setText("Email is required");
            return false;
        }

        String trimmedEmail = email.trim().toLowerCase();

        // 1. Length validation (reasonable limits)
        if (trimmedEmail.length() > 254) {
            emailErrorLabel.setText("Email address is too long (max 254 characters)");
            return false;
        }

        if (trimmedEmail.length() < 5) {
            emailErrorLabel.setText("Email address is too short (min 5 characters)");
            return false;
        }

        // 2. Format validation using improved regex
        if (!isValidEmailFormat(trimmedEmail)) {
            emailErrorLabel.setText("Please enter a valid email address");
            return false;
        }

        // 3. Check if email already exists in database
        if (isEmailAlreadyRegistered(trimmedEmail)) {
            emailErrorLabel.setText("Email already exists. Please use a different email.");
            return false;
        }

        emailErrorLabel.setText("");
        return true;
    }

    /**
     * Validates email format using comprehensive regex
     */
    private boolean isValidEmailFormat(String email) {
        // Comprehensive email validation regex matching ProfileSettings
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Check if email is already registered in database
     */
    private boolean isEmailAlreadyRegistered(String email) {
        try {
            com.budgetmate.dao.UserDAO userDAO = new com.budgetmate.dao.UserDAO();
            com.budgetmate.models.User existingUser = userDAO.findByEmail(email.toLowerCase().trim());
            return existingUser != null;
        } catch (Exception e) {
            System.err.println("Error checking email existence during signup: " + e.getMessage());
            // If we can't check, assume it might exist to be safe
            return true;
        }
    }

    /**
     * Validates password field
     */
    private boolean validatePassword(char[] password) {
        if (password == null || password.length == 0) {
            passwordErrorLabel.setText("Password is required");
            return false;
        }
        String passwordStr = new String(password);
        if (passwordStr.length() < 6) {
            passwordErrorLabel.setText("Password must be at least 6 characters");
            return false;
        }
        if (passwordStr.length() > 50) {
            passwordErrorLabel.setText("Password must be less than 50 characters");
            return false;
        }
        // Check for at least one letter and one number (more user-friendly)
        if (!passwordStr.matches(".*[A-Za-z].*")) {
            passwordErrorLabel.setText("Password must contain at least one letter");
            return false;
        }
        if (!passwordStr.matches(".*\\d.*")) {
            passwordErrorLabel.setText("Password must contain at least one number");
            return false;
        }
        passwordErrorLabel.setText("");
        return true;
    }

    /**
     * Adds real-time validation listeners to all input fields
     */
    private void addValidationListeners() {

        // Username validation listener
        usernameField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                validateUsernameField();
            }

            public void removeUpdate(DocumentEvent e) {
                validateUsernameField();
            }

            public void insertUpdate(DocumentEvent e) {
                validateUsernameField();
            }

            private void validateUsernameField() {
                SwingUtilities.invokeLater(() -> validateUsername(usernameField.getText()));
            }
        });

        // Email validation listener
        emailField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                validateEmailField();
            }

            public void removeUpdate(DocumentEvent e) {
                validateEmailField();
            }

            public void insertUpdate(DocumentEvent e) {
                validateEmailField();
            }

            private void validateEmailField() {
                SwingUtilities.invokeLater(() -> validateEmail(emailField.getText()));
            }
        });

        // Password validation listener
        passwordPanel.getPasswordField().getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                validatePasswordField();
            }

            public void removeUpdate(DocumentEvent e) {
                validatePasswordField();
            }

            public void insertUpdate(DocumentEvent e) {
                validatePasswordField();
            }

            private void validatePasswordField() {
                SwingUtilities.invokeLater(() -> validatePassword(passwordPanel.getPassword()));
            }
        });
    }

    /**
     * Creates a new user account in the database
     */
    private boolean createUserAccount() {
        try {
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordPanel.getPassword());

            // Insert user into database
            boolean success = DatabaseUtil.insertUser(email, username, password);

            if (success) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error creating account: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Handles Google signup process
     */
    private void handleGoogleSignup() {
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

                        // Handle Google user signup
                        handleGoogleUserSignup(email, name, googleId);
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        String userFriendlyMessage = getDiagnosticErrorMessage(ex);
                        JOptionPane.showMessageDialog(Signup.this,
                                userFriendlyMessage,
                                "Google Signup Failed", JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        };
        worker.execute();
    }

    /**
     * Handles Google user signup or existing account detection
     */
    private void handleGoogleUserSignup(String email, String name, String googleId) {
        try {
            // Validate Google user data
            if (!validateGoogleUserData(email, name, googleId)) {
                return; // Validation failed, error already shown
            }

            UserDAO userDAO = new UserDAO();
            User existingUser = userDAO.findByEmail(email);

            if (existingUser != null) {
                // Check if existing user is already Google account
                if ("google".equals(existingUser.getLoginMethod())) {
                    JOptionPane.showMessageDialog(this,
                            "This Google account is already registered.\n" +
                                    "You will be redirected to the login page.",
                            "Account Already Exists", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Existing password account
                    JOptionPane.showMessageDialog(this,
                            "An account with this email already exists with password login.\n" +
                                    "You will be redirected to the login page where you can link accounts.",
                            "Account Exists", JOptionPane.INFORMATION_MESSAGE);
                }

                // Close signup and open login
                dispose();
                new Login().setVisible(true);
                return;
            }

            // Check for duplicate Google ID
            User existingGoogleUser = userDAO.findByGoogleId(googleId);
            if (existingGoogleUser != null) {
                JOptionPane.showMessageDialog(this,
                        "This Google account is already linked to another email.\n" +
                                "Please contact support if this is an error.",
                        "Google Account Already Linked", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create new Google user with validated data
            User newUser = new User();
            newUser.setEmail(email.toLowerCase().trim()); // Normalize email
            newUser.setDisplayName(sanitizeName(name));
            newUser.setUsername(sanitizeName(name));
            newUser.setLoginMethod("google");
            newUser.setGoogleId(googleId);
            newUser.setActive(true);

            int userId = userDAO.create(newUser);
            if (userId > 0) {
                newUser.setId(userId);

                // Update last login timestamp
                userDAO.updateLastLogin(userId);

                JOptionPane.showMessageDialog(this,
                        "Welcome! Your Google account has been linked successfully.\n" +
                                "Let's set up your monthly budget to get started.",
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);

                // Close signup and route to appropriate next screen
                dispose();

                // Check if user needs to set monthly budget (same logic as Login)
                SwingUtilities.invokeLater(() -> {
                    try {
                        MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                        if (budgetDAO.hasCurrentMonthBudget(userId)) {
                            // User already has budget (shouldn't happen for new user, but safe check)
                            double existingBudget = budgetDAO.getCurrentMonthBudget(userId);
                            new com.budgetmate.ui.BudgetMateUI(existingBudget, userId).setVisible(true);
                        } else {
                            // New user needs to set monthly budget - show MonthlyGoalUI
                            new com.budgetmate.ui.MonthlyGoalUI(userId).setVisible(true);
                        }
                    } catch (Exception e) {
                        System.err.println("Error routing to monthly goal setup: " + e.getMessage());
                        e.printStackTrace();
                        // Fallback to login if routing fails
                        new Login().setVisible(true);
                    }
                });
            } else {
                throw new Exception("Failed to create Google user account");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error during Google signup: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Validates Google user data received from OAuth
     */
    private boolean validateGoogleUserData(String email, String name, String googleId) {
        // Validate email
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Google did not provide a valid email address.\n" +
                            "Please ensure your Google account has a verified email.",
                    "Invalid Google Data", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate email format
        if (!isValidEmailFormat(email.trim())) {
            JOptionPane.showMessageDialog(this,
                    "Google provided an invalid email format: " + email + "\n" +
                            "Please contact support.",
                    "Invalid Email Format", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate name
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Google did not provide a valid name.\n" +
                            "Please ensure your Google profile has a display name set.",
                    "Invalid Google Data", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate name length
        if (name.trim().length() > 100) {
            JOptionPane.showMessageDialog(this,
                    "Google name is too long (max 100 characters).\n" +
                            "Please contact support.",
                    "Name Too Long", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate Google ID
        if (googleId == null || googleId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Google did not provide a valid user ID.\n" +
                            "Please try again or contact support.",
                    "Invalid Google Data", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    /**
     * Sanitizes user name from Google to prevent issues
     */
    private String sanitizeName(String name) {
        if (name == null)
            return "User";

        String sanitized = name.trim();

        // Remove any potentially problematic characters
        sanitized = sanitized.replaceAll("[<>\"'&]", "");

        // Limit length
        if (sanitized.length() > 50) {
            sanitized = sanitized.substring(0, 50).trim();
        }

        // Ensure not empty after sanitization
        if (sanitized.isEmpty()) {
            sanitized = "User";
        }

        return sanitized;
    }

    /**
     * Provides user-friendly diagnostic error messages for Google authentication
     * failures
     */
    private String getDiagnosticErrorMessage(Exception ex) {
        String errorMessage = ex.getMessage();
        if (errorMessage == null)
            errorMessage = "";
        errorMessage = errorMessage.toLowerCase();

        // Connection-related issues
        if (errorMessage.contains("connection") || errorMessage.contains("timeout") ||
                errorMessage.contains("network") || errorMessage.contains("unknownhost")) {
            return "🌐 Connection Issue\n\n" +
                    "Cannot connect to Google servers. Please:\n" +
                    "• Check your internet connection\n" +
                    "• Try disabling VPN/proxy temporarily\n" +
                    "• Check firewall settings\n" +
                    "• Try again in a few moments";
        }

        // Missing client secret file
        if (errorMessage.contains("client_secret.json not found")) {
            return "🔧 Configuration Issue\n\n" +
                    "Google authentication is not properly configured.\n" +
                    "Please contact support for assistance.";
        }

        // Port conflicts
        if (errorMessage.contains("port") || errorMessage.contains("address already in use")) {
            return "🔌 Port Conflict\n\n" +
                    "Another application is using the required port.\n" +
                    "Please:\n" +
                    "• Close other applications\n" +
                    "• Restart BudgetMate\n" +
                    "• Try again";
        }

        // OAuth configuration issues
        if (errorMessage.contains("invalid_client") || errorMessage.contains("unauthorized") ||
                errorMessage.contains("oauth")) {
            return "🔐 Authentication Issue\n\n" +
                    "Google authentication configuration has an issue.\n" +
                    "Please contact support for assistance.";
        }

        // User denied access
        if (errorMessage.contains("access_denied") || errorMessage.contains("denied")) {
            return "🚫 Access Denied\n\n" +
                    "Google authentication was cancelled.\n" +
                    "Please try again and allow BudgetMate to access your Google account.";
        }

        // Browser/system issues
        if (errorMessage.contains("browser") || errorMessage.contains("desktop")) {
            return "🖥️ Browser Issue\n\n" +
                    "Cannot open browser for Google authentication.\n" +
                    "Please:\n" +
                    "• Ensure you have a default browser set\n" +
                    "• Try restarting the application\n" +
                    "• Use regular signup instead";
        }

        // Generic fallback
        return "❌ Google Signup Failed\n\n" +
                "An unexpected error occurred during Google authentication.\n\n" +
                "Error details: " + ex.getMessage() + "\n\n" +
                "Please:\n" +
                "• Try again in a few moments\n" +
                "• Check your internet connection\n" +
                "• Use regular signup instead\n" +
                "• Contact support if the issue persists";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Signup().setVisible(true);
        });
    }
}