package com.budgetmate.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import com.budgetmate.dao.MonthlyBudgetDAO;

// Budget validation constants - matching MonthlyGoalUI
class BudgetValidationConstants {
    static final double MIN_BUDGET = 1000.0; // Minimum budget: 1,000 MMK
    static final double MAX_BUDGET = 10000000.0; // Maximum budget: 10,000,000 MMK
    static final int MAX_DIGITS = 9; // Maximum 9 digits for input (allows typing 10,000,000)
}

// Custom DocumentFilter for numeric-only input with comma formatting
class BudgetNumericDocumentFilter extends DocumentFilter {
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null) {
            return;
        }

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

        if (isValidNumericInput(newText)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text == null) {
            return;
        }

        try {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());

            // Validate bounds to prevent StringIndexOutOfBoundsException
            if (offset < 0 || offset > currentText.length() ||
                    offset + length > currentText.length() || length < 0) {
                return; // Invalid bounds, don't allow the operation
            }

            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

            if (isValidNumericInput(newText)) {
                super.replace(fb, offset, length, text, attrs);
            }
        } catch (Exception e) {
            // If any error occurs, don't allow the operation
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        try {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());

            // Validate bounds to prevent StringIndexOutOfBoundsException
            if (offset < 0 || offset > currentText.length() ||
                    offset + length > currentText.length() || length < 0) {
                return; // Invalid bounds, don't allow the operation
            }

            String newText = currentText.substring(0, offset) + currentText.substring(offset + length);

            if (isValidNumericInput(newText)) {
                super.remove(fb, offset, length);
            }
        } catch (Exception e) {
            // If any error occurs, don't allow the operation
        }
    }

    private boolean isValidNumericInput(String text) {
        if (text == null || text.trim().isEmpty()) {
            return true; // Allow empty text
        }

        // Remove commas for validation
        String cleanText = text.replace(",", "");

        // Check maximum length (limit to 9 digits)
        if (cleanText.length() > BudgetValidationConstants.MAX_DIGITS) {
            return false;
        }

        // Check if it's a valid number
        try {
            double value = Double.parseDouble(cleanText);

            // Only check basic numeric validation during typing
            // Allow any positive number during typing (range validation happens on save)
            if (value < 0) {
                return false; // Don't allow negative numbers
            }

            // Check decimal places (max 2 decimal places)
            if (cleanText.contains(".")) {
                String[] parts = cleanText.split("\\.");
                if (parts.length > 2 || parts[1].length() > 2) {
                    return false;
                }
            }

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

public class BudgetGoalUI extends JPanel {

    // Custom RoundedBorder class for rounded corners
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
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
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            // Draw border with proper offset to ensure all sides are visible
            int offset = thickness / 2;
            g2d.drawRoundRect(x + offset, y + offset,
                    width - thickness, height - thickness, radius, radius);
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + 1, thickness + 1, thickness + 1, thickness + 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    // Custom RoundedButton class for rounded buttons
    private static class RoundedButton extends JButton {
        private Color backgroundColor;
        private Color textColor;
        private int radius;

        public RoundedButton(String text, Color backgroundColor, Color textColor, int radius) {
            super(text);
            this.backgroundColor = backgroundColor;
            this.textColor = textColor;
            this.radius = radius;

            // Configure button properties
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw rounded background
            g2d.setColor(backgroundColor);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            // Draw text
            g2d.setColor(textColor);
            g2d.setFont(getFont());
            FontMetrics fm = g2d.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(getText())) / 2;
            int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2d.drawString(getText(), textX, textY);

            g2d.dispose();
        }
    }

    private JTextField budgetGoalField;
    private JTable budgetGoalsTable;
    private DefaultTableModel tableModel;
    private BudgetMateUI parentUI;
    private JLabel helperTextLabel;
    private boolean isLoadingBudget = false;

    public BudgetGoalUI(BudgetMateUI parentUI) {
        this.parentUI = parentUI;
        initializeUI();
        // Load data after UI is fully initialized
        SwingUtilities.invokeLater(() -> {
            loadCurrentBudgetGoal(); // Load current budget goal value
            loadBudgetGoalsData(); // Load table data
        });
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE); // White background for content area

        // Create budget goal content area
        createBudgetGoalContent();

        // Add component listener for responsive behavior
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLayoutForSize();
            }
        });
    }

    private void createBudgetGoalContent() {
        // Main content panel with more restrictive layout
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 20, 40)); // Increased left padding from 20 to 30
                                                                                 // for comfortable spacing

        // Prevent content panel from expanding unnecessarily
        contentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Budget goal input section - Make it more prominent
        createBudgetGoalInputSection(contentPanel);

        // Add controlled spacing to separate input from table
        JPanel spacingPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(0, 20); // Reduced from 40 to 20
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(0, 20); // Reduced from 40 to 20
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(0, 20); // Reduced from 40 to 20
            }
        };
        spacingPanel.setOpaque(false);
        contentPanel.add(spacingPanel);

        // All budget goals table section
        createBudgetGoalsTableSection(contentPanel);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void createBudgetGoalInputSection(JPanel parentPanel) {
        // Create a main container panel for the input section
        JPanel inputSectionPanel = new JPanel(new BorderLayout());
        inputSectionPanel.setOpaque(false);
        inputSectionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        inputSectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, inputSectionPanel.getPreferredSize().height)); // Prevent
                                                                                                                         // vertical
                                                                                                                         // expansion

        // Budget Goal label
        JLabel labelLabel = new JLabel("Budget Goal");
        labelLabel.setFont(new Font("DM Sans", Font.BOLD, 16));
        labelLabel.setForeground(Color.BLACK);
        labelLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Small bottom padding

        // Input field and Save button panel - using BoxLayout for simple positioning
        JPanel inputButtonPanel = new JPanel();
        inputButtonPanel.setLayout(new BoxLayout(inputButtonPanel, BoxLayout.X_AXIS));
        inputButtonPanel.setOpaque(false);

        // Input field - will be populated with current budget goal from database
        budgetGoalField = new JTextField();
        budgetGoalField.setFont(new Font("DM Sans", Font.BOLD, 14));
        budgetGoalField.setForeground(Color.BLACK);
        budgetGoalField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(156, 163, 175), 2, 15), // Darker border with 2px thickness for better
                                                                    // visibility
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        budgetGoalField.setBackground(Color.WHITE);
        budgetGoalField.setPreferredSize(new Dimension(400, 40)); // Increased width from 300 to 400
        budgetGoalField.setMaximumSize(new Dimension(1200, 40));
        budgetGoalField.setMinimumSize(new Dimension(400, 40)); // Increased minimum width

        // Apply numeric-only DocumentFilter for real-time validation
        ((javax.swing.text.PlainDocument) budgetGoalField.getDocument())
                .setDocumentFilter(new BudgetNumericDocumentFilter());

        // Add placeholder text for better user experience

        // Add helper text label below the input field
        helperTextLabel = new JLabel("Enter your monthly budget amount");
        helperTextLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        helperTextLabel.setForeground(new Color(107, 114, 128)); // Light grey
        helperTextLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0)); // Small top padding

        // Add focus listener to show current value when editing
        budgetGoalField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                // When user clicks on the field, select all text for easy editing
                budgetGoalField.selectAll();
            }
        });

        // Add document listener for real-time formatting and helper text updates
        budgetGoalField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                formatInput();
                updateHelperText();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                formatInput();
                updateHelperText();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                formatInput();
                updateHelperText();
            }

            private void formatInput() {
                // Skip formatting if we're loading budget from database
                if (isLoadingBudget) {
                    return;
                }

                // Use invokeLater to avoid IllegalStateException
                SwingUtilities.invokeLater(() -> {
                    try {
                        // Remove the document listener temporarily to avoid infinite loop
                        budgetGoalField.getDocument().removeDocumentListener(this);

                        String text = budgetGoalField.getText();
                        if (text != null && !text.trim().isEmpty()) {
                            // Remove existing commas
                            String cleanText = text.replace(",", "");

                            try {
                                double value = Double.parseDouble(cleanText);
                                // Format with commas
                                String formattedText = String.format("%,.0f", value);
                                budgetGoalField.setText(formattedText);
                            } catch (NumberFormatException ex) {
                                // If not a valid number, keep the original text
                            }
                        }

                        // Re-add the document listener
                        budgetGoalField.getDocument().addDocumentListener(this);
                    } catch (Exception e) {
                        // Error in formatting, continue silently
                    }
                });
            }

            private void updateHelperText() {
                updateHelperTextForField();
            }
        });

        // Save button using RoundedButton
        RoundedButton saveButton = new RoundedButton("Save", Color.BLACK, Color.WHITE, 15);
        saveButton.setFont(new Font("DM Sans", Font.BOLD, 12));
        saveButton.setPreferredSize(new Dimension(100, 40));
        saveButton.setMaximumSize(new Dimension(100, 40));
        saveButton.setMinimumSize(new Dimension(100, 40));
        saveButton.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        saveButton.addActionListener(e -> saveBudgetGoal());

        // Add components with simple spacing
        inputButtonPanel.add(budgetGoalField);
        inputButtonPanel.add(Box.createHorizontalStrut(20)); // Fixed 20px spacing
        inputButtonPanel.add(saveButton);

        // Create input panel with BorderLayout for full width expansion
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setOpaque(false);

        // Add label at top
        inputPanel.add(labelLabel, BorderLayout.NORTH);

        // Add input and button panel in center
        inputPanel.add(inputButtonPanel, BorderLayout.CENTER);

        // Add helper text below
        inputPanel.add(helperTextLabel, BorderLayout.SOUTH);

        // Add input panel to the input section panel (takes full width)
        inputSectionPanel.add(inputPanel, BorderLayout.CENTER);

        parentPanel.add(inputSectionPanel);
    }

    private void createBudgetGoalsTableSection(JPanel parentPanel) {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Title
        JLabel tableTitleLabel = new JLabel("All Budget Goals");
        tableTitleLabel.setFont(new Font("DM Sans", Font.BOLD, 16));
        tableTitleLabel.setForeground(new Color(31, 41, 55));
        tableTitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Add controlled spacing below title
        JPanel titleSpacingPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(0, 25);
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(0, 25);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(0, 25);
            }
        };
        titleSpacingPanel.setOpaque(false);

        // Create table
        createBudgetGoalsTable();

        // Wrap table in scroll pane
        JScrollPane scrollPane = new JScrollPane(budgetGoalsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Set scroll pane to show scroll bars only when needed
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Create rounded panel to wrap the scroll pane
        JPanel roundedTablePanel = new JPanel(new BorderLayout());
        roundedTablePanel.setBackground(Color.WHITE);
        roundedTablePanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(229, 231, 235), 1, 15), // Rounded border with 15px radius
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        roundedTablePanel.add(scrollPane, BorderLayout.CENTER);

        // Add title and spacing to a sub-panel to control layout
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(tableTitleLabel, BorderLayout.NORTH);
        titlePanel.add(titleSpacingPanel, BorderLayout.CENTER);

        tablePanel.add(titlePanel, BorderLayout.NORTH);
        tablePanel.add(roundedTablePanel, BorderLayout.CENTER);

        parentPanel.add(tablePanel);
    }

    private void createBudgetGoalsTable() {
        // Define column names
        String[] columnNames = { "No", "Month & Year", "Amount (MMK)" };

        // Create table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }

        };

        // Create table - matching transaction table style
        budgetGoalsTable = new JTable(tableModel);

        // Set table properties to match transaction table
        budgetGoalsTable.setRowHeight(50);
        budgetGoalsTable.setFont(new Font("DM Sans", Font.PLAIN, 14));
        budgetGoalsTable.setSelectionBackground(new Color(245, 245, 255));
        budgetGoalsTable.setSelectionForeground(Color.BLACK);
        budgetGoalsTable.setRowSelectionAllowed(true);
        budgetGoalsTable.setShowGrid(false);
        budgetGoalsTable.setIntercellSpacing(new Dimension(0, 0));
        budgetGoalsTable.setBackground(Color.WHITE);

        // Set column widths matching transaction table style
        budgetGoalsTable.getColumnModel().getColumn(0).setPreferredWidth(80); // No column
        budgetGoalsTable.getColumnModel().getColumn(0).setMinWidth(60);
        budgetGoalsTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Month column
        budgetGoalsTable.getColumnModel().getColumn(1).setMinWidth(120);
        budgetGoalsTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Amount column
        budgetGoalsTable.getColumnModel().getColumn(2).setMinWidth(120);

        // Create cell renderers matching transaction table style
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        leftRenderer.setVerticalAlignment(SwingConstants.CENTER);
        leftRenderer.setFont(new Font("DM Sans", Font.PLAIN, 14));
        leftRenderer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0)); // Match transaction table padding

        // Create special renderer for No column with left padding
        DefaultTableCellRenderer noColumnRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    label.setVerticalAlignment(SwingConstants.CENTER);
                    label.setFont(new Font("DM Sans", Font.PLAIN, 14));
                    label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0)); // Left padding for No column values
                }
                return c;
            }
        };

        // Apply renderers to columns - No column gets special renderer, others get
        // standard
        budgetGoalsTable.getColumnModel().getColumn(0).setCellRenderer(noColumnRenderer); // No column with left padding
        budgetGoalsTable.getColumnModel().getColumn(1).setCellRenderer(leftRenderer); // Month column
        budgetGoalsTable.getColumnModel().getColumn(2).setCellRenderer(leftRenderer); // Amount column

        // Set initial table height
        adjustTableHeight();

        // Set table header styling to match transaction table exactly
        JTableHeader header = budgetGoalsTable.getTableHeader();
        header.setFont(new Font("DM Sans", Font.BOLD, 14));
        header.setBackground(new Color(245, 245, 245)); // Match transaction table background
        header.setForeground(Color.BLACK); // Match transaction table text color
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 50));

        // Create header renderer matching transaction table style
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                        column);
                label.setBackground(new Color(245, 245, 245)); // Match transaction table background
                label.setForeground(Color.BLACK); // Match transaction table text color
                label.setFont(new Font("DM Sans", Font.BOLD, 14));

                if (column == 0) {
                    // No column header - left aligned with left padding
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0)); // Left padding for No column header
                } else if (column == 1) {
                    // Month column header - left aligned
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    // No border padding like transaction table
                } else if (column == 2) {
                    // Amount column header - left aligned
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    // No border padding like transaction table
                }
                return label;
            }
        };

        // Apply header renderer to all columns
        for (int i = 0; i < budgetGoalsTable.getColumnCount(); i++) {
            budgetGoalsTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
    }

    private void updateLayoutForSize() {
        // This method is now simplified - just trigger a revalidation
        // The GridBagLayout will handle the responsive behavior automatically
        revalidate();
        repaint();
    }

    private void loadBudgetGoalsData() {
        // Clear existing data
        tableModel.setRowCount(0);

        try {
            // Get current user ID
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                // Load budget goals from database
                MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                java.util.List<Object[]> budgetGoals = budgetDAO.getAllBudgetGoals(currentUserId);

                if (budgetGoals != null && !budgetGoals.isEmpty()) {
                    // Add data from database to table
                    for (Object[] row : budgetGoals) {
                        tableModel.addRow(row);
                    }
                } else {
                    // Show message if no budget goals exist
                }

                // Force table refresh - matching transaction table approach
                budgetGoalsTable.revalidate();
                budgetGoalsTable.repaint();

                // Ensure the table displays the data properly
                budgetGoalsTable.setModel(tableModel);

                // Adjust table height based on data
                adjustTableHeight();
            }
        } catch (Exception e) {
            // Show empty table if database error occurs
        }
    }

    private void loadCurrentBudgetGoal() {
        try {
            // Get current user ID
            int currentUserId = getCurrentUserId();

            if (currentUserId > 0) {
                // Load current month's budget goal from database
                MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                double currentBudget = budgetDAO.getCurrentMonthBudget(currentUserId);

                if (currentBudget > 0) {
                    // Format the amount with commas only (no MMK for input field)
                    String formattedAmount = formatAmountForInput(currentBudget);

                    // Set loading flag to prevent DocumentListener interference
                    isLoadingBudget = true;

                    // Set the text
                    budgetGoalField.setText(formattedAmount);

                    // Clear loading flag
                    isLoadingBudget = false;

                    // Update helper text after setting the value
                    updateHelperTextForField();
                } else {
                    // Set empty field if no budget exists
                    budgetGoalField.setText("");
                    updateHelperTextForField();
                }
            } else {
                budgetGoalField.setText("");
                updateHelperTextForField();
            }
        } catch (Exception e) {
            // Set empty field if error occurs
            budgetGoalField.setText("");
            updateHelperTextForField();
        }
    }

    private void updateHelperTextForField() {
        String text = budgetGoalField.getText();
        if (text == null || text.trim().isEmpty()) {
            helperTextLabel.setText("Enter your monthly budget amount");
            helperTextLabel.setForeground(new Color(107, 114, 128)); // Light grey
            return;
        }

        try {
            // Remove commas for validation
            String cleanText = text.replace(",", "");
            double value = Double.parseDouble(cleanText);

            if (value < BudgetValidationConstants.MIN_BUDGET) {
                int remaining = (int) BudgetValidationConstants.MIN_BUDGET - (int) value;
                helperTextLabel
                        .setText(String.format("Almost there! Need %,d more MMK to reach minimum", remaining));
                helperTextLabel.setForeground(new Color(245, 158, 11)); // Orange
            } else if (value > BudgetValidationConstants.MAX_BUDGET) {
                helperTextLabel.setText(String.format("Too high! Maximum allowed is %,d MMK",
                        (int) BudgetValidationConstants.MAX_BUDGET));
                helperTextLabel.setForeground(new Color(239, 68, 68)); // Red
            } else {
                helperTextLabel.setText("✓ Perfect! Amount is within valid range");
                helperTextLabel.setForeground(new Color(34, 197, 94)); // Green
            }
        } catch (NumberFormatException e) {
            helperTextLabel.setText("Please enter a valid number");
            helperTextLabel.setForeground(new Color(239, 68, 68)); // Red
        }
    }

    private String formatCurrency(double amount) {
        // Format amount with commas and MMK suffix (for table display)
        return String.format("%,.0f", amount) + " MMK";
    }

    private String formatAmountForInput(double amount) {
        // Format amount with commas only (no MMK for input field)
        return String.format("%,.0f", amount);
    }

    private void adjustTableHeight() {
        // Calculate table height based on number of rows
        int rowCount = budgetGoalsTable.getRowCount();
        int rowHeight = budgetGoalsTable.getRowHeight();
        int headerHeight = budgetGoalsTable.getTableHeader().getHeight();

        // Calculate total height needed
        int totalHeight = (rowCount * rowHeight) + headerHeight;

        // Set minimum height to show at least 3 rows, maximum to show all rows
        int minHeight = (3 * rowHeight) + headerHeight;
        int preferredHeight = Math.max(minHeight, totalHeight);

        // Set the table's preferred size
        budgetGoalsTable.setPreferredScrollableViewportSize(
                new Dimension(budgetGoalsTable.getPreferredSize().width, preferredHeight));

        // Force revalidation
        budgetGoalsTable.revalidate();
        budgetGoalsTable.repaint();
    }

    private void saveBudgetGoal() {
        String budgetAmount = budgetGoalField.getText();
        if (budgetAmount != null && !budgetAmount.trim().isEmpty()) {
            try {
                // Remove commas for parsing
                String cleanAmount = budgetAmount.replace(",", "");
                double amount = Double.parseDouble(cleanAmount);

                // Enhanced validation - matching MonthlyGoalUI
                if (amount < BudgetValidationConstants.MIN_BUDGET) {
                    JOptionPane.showMessageDialog(this,
                            String.format("Budget amount is too low. Please enter at least %,d MMK.",
                                    (int) BudgetValidationConstants.MIN_BUDGET),
                            "Budget Validation Error",
                            JOptionPane.WARNING_MESSAGE);
                    budgetGoalField.requestFocus();
                    budgetGoalField.selectAll();
                    return;
                }

                if (amount > BudgetValidationConstants.MAX_BUDGET) {
                    JOptionPane.showMessageDialog(this,
                            String.format("Budget amount is too high. Please enter no more than %,d MMK.",
                                    (int) BudgetValidationConstants.MAX_BUDGET),
                            "Budget Validation Error",
                            JOptionPane.WARNING_MESSAGE);
                    budgetGoalField.requestFocus();
                    budgetGoalField.selectAll();
                    return;
                }

                // Save to database
                int currentUserId = getCurrentUserId();
                if (currentUserId > 0) {
                    MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                    boolean success = budgetDAO.saveCurrentMonthBudget(currentUserId, amount);

                    if (success) {
                        JOptionPane.showMessageDialog(this,
                                "Budget goal updated successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Update the monthly budget in BudgetMateUI
                        parentUI.updateMonthlyBudget(amount);

                        // Refresh both the input field and table with new data
                        loadCurrentBudgetGoal(); // Refresh the input field with new value
                        loadBudgetGoalsData(); // Refresh table to show updated data

                        // Clear the selection and show the new value
                        budgetGoalField.setCaretPosition(0);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to save budget goal. Please try again.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "User session error. Please log in again.",
                            "Session Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid numeric amount (e.g., 500,000).",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);
                budgetGoalField.requestFocus(); // Focus back to the field for correction
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please enter a budget amount.",
                    "Missing Input",
                    JOptionPane.ERROR_MESSAGE);
            budgetGoalField.requestFocus(); // Focus back to the field for input
        }
    }

    // Get current user ID from parent UI
    private int getCurrentUserId() {
        try {
            // Use reflection to access the currentUserId field from BudgetMateUI
            java.lang.reflect.Field userIdField = parentUI.getClass().getDeclaredField("currentUserId");
            userIdField.setAccessible(true);
            Object userIdObj = userIdField.get(parentUI);

            if (userIdObj instanceof Integer) {
                int userId = (Integer) userIdObj;
                return userId;
            } else {
                return 1; // Fallback
            }
        } catch (NoSuchFieldException e) {
            return 1; // Fallback to default user ID
        } catch (Exception e) {
            return 1; // Fallback to default user ID
        }
    }
}
