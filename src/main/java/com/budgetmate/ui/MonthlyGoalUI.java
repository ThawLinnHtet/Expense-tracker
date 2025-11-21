package com.budgetmate.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane; // Import JOptionPane for error messages
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.ui.BudgetMateUI;

public class MonthlyGoalUI extends JFrame {

    private double monthlyBudget = 0.0; // Field to store the monthly budget
    private int userId; // Field to store the user ID
    private boolean returnToExistingUI; // Flag to indicate if we should return to existing UI
    private BudgetMateUI parentUI; // Reference to parent UI if returning

    // Budget validation constants
    private static final double MIN_BUDGET = 1000.0; // Minimum budget: 1,000 MMK
    private static final double MAX_BUDGET = 10000000.0; // Maximum budget: 10,000,000 MMK
    private static final int MAX_DIGITS = 9; // Maximum 9 digits for input (allows typing 10,000,000)

    // Helper text label for real-time validation feedback
    private JLabel helperTextLabel;

    public MonthlyGoalUI(int userId) {
        this(userId, false, null);
    }

    public MonthlyGoalUI(int userId, boolean returnToExistingUI, BudgetMateUI parentUI) {
        this.userId = userId;
        this.returnToExistingUI = returnToExistingUI;
        this.parentUI = parentUI;
        setTitle("BUDGET MATE");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // --- Top Panel for Logo and Title ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        topPanel.setOpaque(false);

        BufferedImage dummyLogo = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dummyLogo.createGraphics();
        g2.setColor(Color.BLACK);
        g2.fillOval(0, 0, 24, 24);
        g2.dispose();

        ImageIcon budgetMateIcon = com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/Logo.png", 20, 20);
        JLabel logoLabel = new JLabel(budgetMateIcon);
        JLabel brandLabel = new JLabel("BUDGET MATE");
        brandLabel.setFont(new Font("Cooper Black", Font.BOLD, 18));
        brandLabel.setForeground(Color.BLACK);

        topPanel.add(logoLabel);
        topPanel.add(brandLabel);
        add(topPanel, BorderLayout.NORTH);

        // --- Outer container for centering the centerPanel ---
        JPanel outerCenterContainer = new JPanel(new GridBagLayout());
        outerCenterContainer.setOpaque(false);

        // --- Center Panel (title, description, input) ---
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 30, 20));

        JLabel heading = new JLabel("Set Your Monthly Goal");
        heading.setFont(new Font("DM Sans", Font.BOLD, 22));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextPane subText = new JTextPane();
        subText.setText(
                "This goal helps you track how much you’ve spent and how much you have left, so you can manage your money with clarity and confidence.");
        subText.setFont(new Font("DM Sans", Font.PLAIN, 16));
        subText.setEditable(false);
        subText.setOpaque(false);
        subText.setFocusable(false);
        subText.setHighlighter(null);
        subText.setBorder(BorderFactory.createEmptyBorder(20, 10, 30, 10));
        subText.setAlignmentX(Component.CENTER_ALIGNMENT);
        subText.setMaximumSize(new Dimension(600, 60));
        subText.setMinimumSize(new Dimension(600, 85));

        StyledDocument doc = subText.getStyledDocument();
        SimpleAttributeSet centerAttributes = new SimpleAttributeSet();
        StyleConstants.setAlignment(centerAttributes, StyleConstants.ALIGN_CENTER);
        StyleConstants.setForeground(centerAttributes, new Color(150, 150, 150));
        doc.setParagraphAttributes(0, doc.getLength(), centerAttributes, false);

        JPanel inputGroup = new JPanel();
        inputGroup.setLayout(new BoxLayout(inputGroup, BoxLayout.Y_AXIS));
        inputGroup.setOpaque(false);

        // Input row panel
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        inputRow.setOpaque(false);
        inputRow.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Add padding around input field

        JTextField inputField = new JTextField(10);
        inputField.setFont(new Font("DM Sans", Font.PLAIN, 16));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.setPreferredSize(new Dimension(150, 35));
        inputField.setBackground(Color.WHITE);
        // Make border more prominent and always visible
        inputField.setBorder(new RoundedBorder(new Color(180, 180, 180), 2, 15));
        inputField.setMargin(new Insets(5, 5, 5, 5)); // Add internal padding
        inputField.setOpaque(true); // Ensure background is painted

        // Apply numeric-only DocumentFilter with validation
        ((AbstractDocument) inputField.getDocument()).setDocumentFilter(new BudgetInputFilter());

        // Add real-time validation feedback
        inputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateHelperText();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateHelperText();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateHelperText();
            }

            private void updateHelperText() {
                String text = inputField.getText().trim();

                if (text.isEmpty()) {
                    helperTextLabel.setText("Enter your monthly budget amount");
                    helperTextLabel.setForeground(new Color(107, 114, 128)); // Light grey
                    return;
                }

                try {
                    double value = Double.parseDouble(text);

                    if (value < MIN_BUDGET) {
                        int remaining = (int) MIN_BUDGET - (int) value;
                        helperTextLabel
                                .setText(String.format("Almost there! Need %,d more MMK to reach minimum", remaining));
                        helperTextLabel.setForeground(new Color(245, 158, 11)); // Orange
                    } else if (value > MAX_BUDGET) {
                        helperTextLabel
                                .setText(String.format("Too high! Maximum allowed is %,d MMK", (int) MAX_BUDGET));
                        helperTextLabel.setForeground(new Color(239, 68, 68)); // Red
                    } else {
                        helperTextLabel.setText("✓ Perfect! Amount is within valid range");
                        helperTextLabel.setForeground(new Color(34, 197, 94)); // Green
                    }
                } catch (NumberFormatException ex) {
                    helperTextLabel.setText("Please enter a valid number");
                    helperTextLabel.setForeground(new Color(239, 68, 68)); // Red
                }
            }
        });

        JLabel mmkLabel = new JLabel("MMK");
        mmkLabel.setFont(new Font("DM Sans", Font.BOLD, 14));
        mmkLabel.setForeground(Color.BLACK);

        inputRow.add(inputField);
        inputRow.add(mmkLabel);

        // Add dynamic helper text label for real-time validation feedback
        helperTextLabel = new JLabel("Enter your monthly budget amount");
        helperTextLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        helperTextLabel.setForeground(new Color(107, 114, 128)); // Light grey
        helperTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        helperTextLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Center the helper text label horizontally
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        hintPanel.setOpaque(false);
        hintPanel.add(helperTextLabel);

        inputGroup.add(inputRow);
        inputGroup.add(hintPanel);

        centerPanel.add(heading);
        centerPanel.add(subText);
        centerPanel.add(inputGroup);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        outerCenterContainer.add(centerPanel, gbc);

        add(outerCenterContainer, BorderLayout.CENTER);

        // --- Bottom Panel for Continue Button ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        bottomPanel.setOpaque(false);

        JButton continueButton = new JButton("Continue") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int stringWidth = fm.stringWidth(getText());
                int stringHeight = fm.getAscent();
                g2.drawString(getText(), (getWidth() - stringWidth) / 2, (getHeight() + stringHeight) / 2 - 3);
                g2.dispose();
            }
        };
        continueButton.setPreferredSize(new Dimension(110, 40));
        continueButton.setBorderPainted(false);
        continueButton.setContentAreaFilled(false);
        continueButton.setFocusPainted(false);
        continueButton.setBorder(null);
        continueButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String inputText = inputField.getText().trim();

                // Check if input is empty
                if (inputText.isEmpty()) {
                    showValidationError("Please enter your monthly budget amount.");
                    inputField.requestFocus();
                    return;
                }

                try {
                    // Parse the input amount
                    monthlyBudget = Double.parseDouble(inputText);

                    // Validate budget range
                    if (monthlyBudget < MIN_BUDGET) {
                        showValidationError(String.format(
                                "Budget amount is too low. Please enter at least %,d MMK.",
                                (int) MIN_BUDGET));
                        inputField.requestFocus();
                        inputField.selectAll();
                        return;
                    }

                    if (monthlyBudget > MAX_BUDGET) {
                        showValidationError(String.format(
                                "Budget amount is too high. Please enter no more than %,d MMK.",
                                (int) MAX_BUDGET));
                        inputField.requestFocus();
                        inputField.selectAll();
                        return;
                    }

                    // Save to database
                    MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                    boolean saved = budgetDAO.saveCurrentMonthBudget(userId, monthlyBudget);

                    if (saved) {
                        dispose(); // Close the current MonthlyGoalUI frame

                        if (returnToExistingUI && parentUI != null) {
                            // Update the parent UI with new budget and show it
                            parentUI.updateMonthlyBudget(monthlyBudget);
                            parentUI.setVisible(true);
                        } else {
                            // Create and show the BudgetMateUI
                            SwingUtilities.invokeLater(() -> {
                                BudgetMateUI budgetUI = new BudgetMateUI(monthlyBudget, userId);
                                budgetUI.setVisible(true);
                            });
                        }
                    } else {
                        JOptionPane.showMessageDialog(MonthlyGoalUI.this,
                                "Failed to save budget to database. Please try again.", "Database Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    showValidationError("Please enter a valid number for your monthly budget.");
                    inputField.requestFocus();
                    inputField.selectAll();
                }
            }
        });

        bottomPanel.add(continueButton);
        add(bottomPanel, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(500, 400));
        setVisible(true);
    }

    /**
     * Show validation error message to user
     */
    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Budget Validation Error",
                JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Custom DocumentFilter for budget input validation
     * Only allows numeric input with length limits
     */
    private class BudgetInputFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string == null)
                return;

            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

            if (isValidInput(newText)) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null)
                return;

            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

            if (isValidInput(newText)) {
                super.replace(fb, offset, length, text, attrs);
            }
        }

        /**
         * Validate input: only digits, max length, and reasonable range
         */
        private boolean isValidInput(String text) {
            // Allow empty input
            if (text.isEmpty())
                return true;

            // Check if all characters are digits
            if (!text.matches("\\d+"))
                return false;

            // Check maximum length
            if (text.length() > MAX_DIGITS)
                return false;

            // Check if number is within reasonable range
            try {
                double value = Double.parseDouble(text);
                // Only check basic numeric validation during typing
                // Allow any positive number during typing (range validation happens on save)
                return value >= 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }

    // Custom Rounded Border class (unchanged)
    class RoundedBorder extends AbstractBorder {
        private Color color;
        private int thickness;
        private int radius;

        public RoundedBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Double(x, y, width - 1, height - 1, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 2, radius / 2, radius / 2, radius / 2);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.bottom = insets.top = radius / 2;
            return insets;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MonthlyGoalUI(1)); // For testing with user ID 1
    }
}