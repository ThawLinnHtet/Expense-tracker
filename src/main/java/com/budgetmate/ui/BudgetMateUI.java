package com.budgetmate.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.AlphaComposite;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Calendar;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.Action;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;

import com.budgetmate.utils.ImageUtils;
import com.budgetmate.dao.TransactionDAO;
import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.dao.UserDAO;
import com.budgetmate.models.Transaction;
import com.budgetmate.models.User;
import com.budgetmate.models.Expense;
import com.budgetmate.models.Income;
import com.budgetmate.services.MonthlyBudgetService;

import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDateChooser;

/**
 * Enhanced DocumentFilter for numeric-only input with visual feedback and
 * better UX
 */
class EnhancedNumericDocumentFilter extends DocumentFilter {
    private final int maxDecimalPlaces;
    private final JTextField textField;
    private final JLabel validationIcon;
    private final JLabel validationMessage;

    public EnhancedNumericDocumentFilter(int maxDecimalPlaces, JTextField textField, JLabel validationIcon,
            JLabel validationMessage) {
        this.maxDecimalPlaces = maxDecimalPlaces;
        this.textField = textField;
        this.validationIcon = validationIcon;
        this.validationMessage = validationMessage;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null)
            return;

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

        if (isValidNumericInput(newText)) {
            super.insertString(fb, offset, string, attr);
            // Update validation UI after successful insertion
            SwingUtilities.invokeLater(() -> updateValidationUI(newText));
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null)
            return;

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset + length);

        if (isValidNumericInput(newText)) {
            super.replace(fb, offset, length, string, attr);
            // Update validation UI after successful replacement
            SwingUtilities.invokeLater(() -> updateValidationUI(newText));
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + currentText.substring(offset + length);

        if (isValidNumericInput(newText)) {
            super.remove(fb, offset, length);
            // Update validation UI after successful removal
            SwingUtilities.invokeLater(() -> updateValidationUI(newText));
        }
    }

    private boolean isValidNumericInput(String text) {
        // Allow empty text
        if (text.isEmpty())
            return true;

        // Check if it's a valid number with optional decimal
        if (!text.matches("^\\d*\\.?\\d{0," + maxDecimalPlaces + "}$")) {
            return false;
        }

        // Prevent multiple decimal points
        int decimalCount = 0;
        for (char c : text.toCharArray()) {
            if (c == '.')
                decimalCount++;
        }
        if (decimalCount > 1)
            return false;

        // Prevent leading zeros (except for decimal numbers like 0.5)
        if (text.length() > 1 && text.startsWith("0") && text.charAt(1) != '.') {
            return false;
        }

        return true;
    }

    /**
     * Update validation UI with visual feedback
     */
    private void updateValidationUI(String text) {
        ValidationState state = getValidationState(text);

        switch (state) {
            case VALID:
                textField.setBorder(new RoundedBorder(10, new Color(34, 197, 94))); // Green
                if (validationIcon != null) {
                    validationIcon.setText("✓");
                    validationIcon.setForeground(new Color(34, 197, 94));
                    validationIcon.setVisible(true);
                }
                validationMessage.setText("✓ Valid amount");
                validationMessage.setForeground(new Color(34, 197, 94));
                break;
            case INVALID:
                textField.setBorder(new RoundedBorder(10, new Color(239, 68, 68))); // Red
                if (validationIcon != null) {
                    validationIcon.setText("✗");
                    validationIcon.setForeground(new Color(239, 68, 68));
                    validationIcon.setVisible(true);
                }
                validationMessage.setText("✗ Invalid amount");
                validationMessage.setForeground(new Color(239, 68, 68));
                break;
            case WARNING:
                textField.setBorder(new RoundedBorder(10, new Color(245, 158, 11))); // Orange
                if (validationIcon != null) {
                    validationIcon.setText("⚠");
                    validationIcon.setForeground(new Color(245, 158, 11));
                    validationIcon.setVisible(true);
                }
                validationMessage.setText("⚠ Please check amount");
                validationMessage.setForeground(new Color(245, 158, 11));
                break;
            case PENDING:
                textField.setBorder(new RoundedBorder(10, new Color(209, 213, 219))); // Gray
                if (validationIcon != null) {
                    validationIcon.setVisible(false);
                }
                validationMessage.setText("Enter amount");
                validationMessage.setForeground(new Color(107, 114, 128));
                break;
        }
    }

    /**
     * Get validation state for the given text
     */
    private boolean validateIncomeDate(Date selectedDate, JDialog dialog) {
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(dialog, "Please select a date.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Check if date is too old (more than 1 year)
        Calendar oneYearAgo = Calendar.getInstance();
        oneYearAgo.add(Calendar.YEAR, -1);
        Date minDate = oneYearAgo.getTime();

        if (selectedDate.before(minDate)) {
            JOptionPane.showMessageDialog(dialog, "Please select a date within the past year.", "Date Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Allow future income with confirmation
        Date today = new Date();
        if (selectedDate.after(today)) {
            int result = JOptionPane.showConfirmDialog(dialog,
                    "You're recording income for a future date. Is this expected income (salary, bonus, etc.)?",
                    "Future Income", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            return result == JOptionPane.YES_OPTION;
        }

        return true;
    }

    /**
     * Get validation state for the given text
     */
    private ValidationState getValidationState(String text) {
        if (text.isEmpty()) {
            return ValidationState.PENDING;
        }

        try {
            double amount = Double.parseDouble(text);
            if (amount <= 0) {
                return ValidationState.INVALID;
            } else if (amount > 1000000) { // 1M MMK warning
                return ValidationState.WARNING;
            } else {
                return ValidationState.VALID;
            }
        } catch (NumberFormatException e) {
            return ValidationState.INVALID;
        }
    }

    /**
     * Validation states enum
     */
    private enum ValidationState {
        VALID, INVALID, WARNING, PENDING
    }
}

/**
 * Legacy NumericDocumentFilter for backward compatibility
 */
class NumericDocumentFilter extends DocumentFilter {
    private final int maxDecimalPlaces;

    public NumericDocumentFilter(int maxDecimalPlaces) {
        this.maxDecimalPlaces = maxDecimalPlaces;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null)
            return;

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

        if (isValidNumericInput(newText)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null)
            return;

        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset + length);

        if (isValidNumericInput(newText)) {
            super.replace(fb, offset, length, string, attr);
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + currentText.substring(offset + length);

        if (isValidNumericInput(newText)) {
            super.remove(fb, offset, length);
        }
    }

    private boolean isValidNumericInput(String text) {
        // Allow empty text
        if (text.isEmpty())
            return true;

        // Check if it's a valid number with optional decimal
        if (!text.matches("^\\d*\\.?\\d{0," + maxDecimalPlaces + "}$")) {
            return false;
        }

        // Prevent multiple decimal points
        int decimalCount = 0;
        for (char c : text.toCharArray()) {
            if (c == '.')
                decimalCount++;
        }
        if (decimalCount > 1)
            return false;

        // Prevent leading zeros (except for decimal numbers like 0.5)
        if (text.length() > 1 && text.startsWith("0") && text.charAt(1) != '.') {
            return false;
        }

        return true;
    }
}

public class BudgetMateUI extends JFrame {

    private JButton activeButton;
    private JLabel header;
    private JPanel mainContentPanel;
    private JPanel dynamicContentPanel; // This will hold either empty state or expense list
    private JPanel topHeaderContainer; // Top header container for dynamic switching
    private JLabel remainingBalanceLabel;
    private JLabel monthlyBudgetLabel; // New JLabel for the monthly budge
    private JButton headerAddNewButton; // Renamed to differentiate from empty state button

    private List<Expense> expenses = new ArrayList<>(); // Store expense data
    private List<Income> incomes = new ArrayList<>();
    private double currentBalance; // This will now be set by the constructor
    // private double initialMonthlyBudget; // Store the initial budget
    private double monthlyBudget; // New variable to store the monthly budget value
    private static final String SEARCH_PLACEHOLDER = "Search by category or description";

    // Low budget warning system
    private boolean lowBudgetWarningShown = false; // Track if warning has been shown
    private boolean zeroBudgetWarningShown = false; // Track if zero budget warning has been shown
    private int expenseActionsInSession = 0;

    // Month filter functionality
    private JComboBox<String> monthFilter;
    public String currentSelectedMonth;
    private List<Transaction> allTransactions;

    // Database integration
    private TransactionDAO transactionDAO;
    private UserDAO userDAO;
    private int currentUserId = 1; // Default user ID for demo

    // Profile image management
    private ImageIcon currentUserIcon;
    private JLabel profileIconLabel; // Reference to the profile icon in top bar

    // New constructor that accepts the monthly budget
    public BudgetMateUI(double monthlyBudget) {
        this(); // Call the no-argument constructor to set up the UI
        this.monthlyBudget = monthlyBudget;
        this.currentBalance = 0; // Set initial balance from the monthly budget
        this.transactionDAO = new TransactionDAO();
        this.userDAO = new UserDAO();
        loadTransactionsFromDatabase(currentUserId);
        updateBalanceAndBudgetLabels(false); // Not from user action
    }

    // Constructor that accepts both monthly budget and user ID
    public BudgetMateUI(double monthlyBudget, int userId) {
        this(); // Call the no-argument constructor to set up the UI
        this.monthlyBudget = monthlyBudget;
        this.currentUserId = userId; // Set the correct user ID
        this.currentBalance = 0; // Set initial balance from the monthly budget
        this.transactionDAO = new TransactionDAO();

        // Clear any existing data and load fresh data for the new user
        expenses.clear();
        incomes.clear();
        loadTransactionsFromDatabase(userId); // Load transactions for the specific user
        updateBalanceAndBudgetLabels(false); // Not from user action

        // Register with monthly budget service for automatic budget requests
        MonthlyBudgetService.getInstance().registerUser(userId, this);
    }

    // Constructor that loads budget from database
    public BudgetMateUI(boolean loadFromDatabase, int userId) {
        this(); // Call the no-argument constructor to set up the UI
        this.currentUserId = userId;
        this.transactionDAO = new TransactionDAO();
        if (loadFromDatabase) {
            loadBudgetFromDatabase(userId);
        }
        loadTransactionsFromDatabase(userId);

        // Register with monthly budget service for automatic budget requests
        MonthlyBudgetService.getInstance().registerUser(userId, this);
    }

    public BudgetMateUI() {
        this.transactionDAO = new TransactionDAO();
        this.userDAO = new UserDAO();
        this.currentUserId = 1; // Default user ID
        setTitle("Budget Mate");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Add window listener to handle cleanup when window is closed
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // Unregister from monthly budget service when window is closed
                if (currentUserId > 0) {
                    MonthlyBudgetService.getInstance().unregisterUser(currentUserId);
                }
            }
        });

        setSize(1000, 600);
        setMinimumSize(new Dimension(800, 500)); // Add minimum size for better responsive design
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar Panel
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, getHeight()));
        sidebar.setBackground(Color.WHITE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Load and resize the logo icon with high resolution
        ImageIcon logoIcon = ImageUtils.loadHighResIcon("/icons/Logo.png", 20, 20);

        // Create logo label with icon and text
        JLabel logo = new JLabel("BUDGET MATE", logoIcon, SwingConstants.LEFT);
        logo.setFont(new Font("Cooper Black", Font.BOLD, 18));
        logo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        logo.setIconTextGap(9);
        logo.setVerticalTextPosition(SwingConstants.CENTER);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(20));

        // Create buttons and add them to the sidebar directly
        JButton expenseButton = createNavButton("Expense");
        JButton incomeButton = createNavButton("Income");
        JButton historyButton = createNavButton("Transaction History");

        sidebar.add(expenseButton);
        sidebar.add(incomeButton);
        sidebar.add(historyButton);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(Box.createVerticalStrut(20));

        // Main Content Panel
        mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(new Color(248, 248, 248));

        // --- TOP HEADER AREA START ---
        topHeaderContainer = new JPanel();
        topHeaderContainer.setLayout(new BoxLayout(topHeaderContainer, BoxLayout.Y_AXIS));
        topHeaderContainer.setBackground(Color.WHITE);

        // Create header label
        header = new JLabel("Expense");
        header.setFont(new Font("DM Sans", Font.BOLD, 15));

        // Create remaining balance and monthly budget labels
        remainingBalanceLabel = new JLabel(
                "<html>Remaining Balance: <b>" + formatBudget(currentBalance) + " MMK</b></html>");
        remainingBalanceLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        remainingBalanceLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 25));

        monthlyBudgetLabel = new JLabel("<html>Monthly Budget: <b>" + formatBudget(monthlyBudget) + " MMK</b></html>");
        monthlyBudgetLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        monthlyBudgetLabel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 0));
        monthlyBudgetLabel.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Make it clickable

        // Add click listener to monthly budget label
        monthlyBudgetLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Check if current month has no budget set
                String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
                double selectedMonthBudget = getBudgetForSelectedMonth(monthToUse);

                if (selectedMonthBudget <= 0) {
                    // Open MonthlyGoalUI for budget setting
                    MonthlyGoalUI monthlyGoalUI = new MonthlyGoalUI(currentUserId, true, BudgetMateUI.this);
                    monthlyGoalUI.setVisible(true);
                }
            }
        });

        // Create header add new button
        headerAddNewButton = new RoundedButton("Add New +", 15);
        headerAddNewButton.setFont(new Font("DM Sans", Font.PLAIN, 15));
        headerAddNewButton.setBackground(new Color(40, 40, 40));
        headerAddNewButton.setForeground(Color.WHITE);
        headerAddNewButton.setFocusPainted(false);
        headerAddNewButton.setPreferredSize(new Dimension(120, 40));
        headerAddNewButton.setBorderPainted(false);
        headerAddNewButton.addActionListener(e -> {
            if (header.getText().equals("Expense")) {
                showAddExpenseDialog();
            } else if (header.getText().equals("Income")) {
                showAddIncomeDialog();
            }
        });

        // Add the top header to the main content panel
        mainContentPanel.add(topHeaderContainer, BorderLayout.NORTH);

        // Initialize the main top bar
        showMainTopBar();

        // --- DYNAMIC CONTENT PANEL START ---
        dynamicContentPanel = new JPanel();
        dynamicContentPanel.setLayout(new BoxLayout(dynamicContentPanel, BoxLayout.Y_AXIS));
        dynamicContentPanel.setBackground(new Color(248, 248, 248)); // Changed to WHITE
        dynamicContentPanel.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(dynamicContentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setOpaque(false); // Make scroll pane transparent
        scrollPane.getViewport().setOpaque(false); // Make viewport transparent

        // Initially show the expense view
        showEmptyState("Expense");

        // Add the scroll pane (containing dynamic content panel) to the main content
        // panel
        mainContentPanel.add(scrollPane, BorderLayout.CENTER);

        // Add the main content panel to the frame
        add(mainContentPanel, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);

        // Add window listener for responsive design
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowStateChanged(WindowEvent e) {
                // Update table column widths when window state changes
                SwingUtilities.invokeLater(() -> updateTableColumnWidths());
            }
        });

        // Add component listener for responsive design when window is resized
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Update table column widths when window is resized
                SwingUtilities.invokeLater(() -> updateTableColumnWidths());
            }
        });

        // Explicitly set the initial state for the Expense button
        activeButton = expenseButton;
        activeButton.setForeground(Color.BLACK); // Set the initial text color
        activeButton.setBackground(new Color(240, 240, 240)); // This line must remain to set the *initial* selected
                                                              // button's color.
        activeButton.setFont(activeButton.getFont().deriveFont(Font.BOLD));
        header.setText("Expense");

        showEmptyState("Expense"); // Show the initial empty state for Expense

        setVisible(true);
    }

    /**
     * Switch to the main top bar (for Expense, Income, Transaction History)
     */
    private void showMainTopBar() {
        // Clear existing top header
        topHeaderContainer.removeAll();

        // Panel for main header (e.g., "Expense") and User Icon
        JPanel mainHeaderPanel = new JPanel(new BorderLayout());
        mainHeaderPanel.setOpaque(false);
        mainHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        header.setFont(new Font("DM Sans", Font.BOLD, 15));
        mainHeaderPanel.add(header, BorderLayout.WEST);

        // Create circular profile image with dropdown arrow
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        profilePanel.setOpaque(false);

        // Initialize with default profile icon first
        currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);

        profileIconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Calculate circle dimensions with border
                int borderWidth = 2;
                int diameter = Math.min(getWidth(), getHeight()) - borderWidth * 2;
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;

                // Draw the image with circular clipping
                if (currentUserIcon != null) {
                    // Create circular clip for the image
                    g2d.setClip(new java.awt.geom.Ellipse2D.Double(x, y, diameter, diameter));
                    g2d.drawImage(currentUserIcon.getImage(), x, y, diameter, diameter, null);

                    // Reset clipping to draw border
                    g2d.setClip(null);
                }

                // Draw black circular border
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(borderWidth));
                g2d.draw(new java.awt.geom.Ellipse2D.Double(x - borderWidth / 2, y - borderWidth / 2,
                        diameter + borderWidth, diameter + borderWidth));

                g2d.dispose();
            }
        };
        profileIconLabel.setPreferredSize(new Dimension(40, 40));
        profileIconLabel.setOpaque(false);
        profileIconLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Dropdown arrow (chevron)
        JLabel dropdownArrow = new JLabel();
        ImageIcon downArrowIcon = ImageUtils.loadHighResIcon("/icons/down_arrow.png", 20, 20);
        dropdownArrow.setIcon(downArrowIcon);
        dropdownArrow.setPreferredSize(new Dimension(20, 20));
        dropdownArrow.setCursor(new Cursor(Cursor.HAND_CURSOR));

        profilePanel.add(profileIconLabel);
        profilePanel.add(dropdownArrow);

        // Create profile dropdown menu
        JPopupMenu profileDropdown = new JPopupMenu();
        profileDropdown.setBorder(new RoundedBorder(15, new Color(200, 200, 200)));
        profileDropdown.setBackground(Color.WHITE);
        profileDropdown.setForeground(Color.BLACK);

        // Profile Settings menu item with icon
        ImageIcon settingsIcon = ImageUtils.loadHighResIcon("/icons/profile-setting.png", 16, 16);
        JMenuItem profileSettingsItem = new JMenuItem("Profile Settings", settingsIcon);
        profileSettingsItem.setFont(new Font("DM Sans", Font.PLAIN, 14));
        profileSettingsItem.setPreferredSize(new Dimension(150, 35));
        profileSettingsItem.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        profileSettingsItem.setBackground(Color.WHITE);
        profileSettingsItem.setForeground(Color.BLACK);
        profileSettingsItem.addActionListener(e -> {
            profileDropdown.setVisible(false);
            showProfileSettings();
        });

        // Logout menu item with icon
        ImageIcon logoutIcon = ImageUtils.loadHighResIcon("/icons/logout.png", 16, 16);
        JMenuItem logoutItem = new JMenuItem("Logout", logoutIcon);
        logoutItem.setFont(new Font("DM Sans", Font.PLAIN, 14));
        logoutItem.setPreferredSize(new Dimension(150, 35));
        logoutItem.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        logoutItem.setBackground(Color.WHITE);
        logoutItem.setForeground(Color.BLACK);
        logoutItem.addActionListener(e -> {
            profileDropdown.setVisible(false);
            handleLogout();
        });

        profileDropdown.add(profileSettingsItem);
        profileDropdown.addSeparator();
        profileDropdown.add(logoutItem);

        // Add click listener to show dropdown (both profile icon and arrow are
        // clickable)
        MouseAdapter dropdownListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Smart dropdown positioning to prevent overflow
                int x = 0;
                int y = profilePanel.getHeight() + 5;

                // Get the dropdown size
                profileDropdown.pack();
                int dropdownWidth = profileDropdown.getPreferredSize().width;
                int dropdownHeight = profileDropdown.getPreferredSize().height;

                // Get the profile panel location relative to the main window
                Point panelLocation = SwingUtilities.convertPoint(profilePanel, 0, 0, BudgetMateUI.this);

                // Calculate available space
                int windowWidth = BudgetMateUI.this.getWidth();
                int windowHeight = BudgetMateUI.this.getHeight();

                // Adjust X position if dropdown would overflow right edge
                if (panelLocation.x + dropdownWidth > windowWidth) {
                    x = -(dropdownWidth - profilePanel.getWidth());
                }

                // Adjust Y position if dropdown would overflow bottom edge
                if (panelLocation.y + profilePanel.getHeight() + dropdownHeight > windowHeight) {
                    y = -(dropdownHeight + 5);
                }

                profileDropdown.show(profilePanel, x, y);
            }
        };

        profileIconLabel.addMouseListener(dropdownListener);
        dropdownArrow.addMouseListener(dropdownListener);

        mainHeaderPanel.add(profilePanel, BorderLayout.EAST);
        topHeaderContainer.add(mainHeaderPanel);

        // Month Filter Panel
        JPanel monthFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        monthFilterPanel.setOpaque(false);
        monthFilterPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));

        // Month filter label
        JLabel monthFilterLabel = new JLabel("View Month:");
        monthFilterLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        monthFilterLabel.setForeground(new Color(100, 100, 100));
        monthFilterPanel.add(monthFilterLabel);

        // Month filter dropdown
        monthFilter = new JComboBox<>(getMonthOptions());
        monthFilter.setFont(new Font("DM Sans", Font.PLAIN, 13));
        monthFilter.setBackground(Color.WHITE);
        monthFilter.setBorder(new RoundedBorder(8));
        monthFilter.setPreferredSize(new Dimension(150, 30));
        monthFilter.setMaximumSize(new Dimension(150, 30));

        // Set current month as default
        String currentMonthDisplay = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"));
        monthFilter.setSelectedItem(currentMonthDisplay);

        // Add action listener for month change
        monthFilter.addActionListener(e -> {
            String selectedMonth = (String) monthFilter.getSelectedItem();
            if (selectedMonth != null) {
                currentSelectedMonth = convertDisplayMonthToDB(selectedMonth);
                loadTransactionsFromDatabase(currentUserId, false);
            }
        });

        monthFilterPanel.add(monthFilter);
        topHeaderContainer.add(monthFilterPanel);

        // Panel for Remaining Balance and Header "Add New +" Button
        JPanel balanceAndAddPanel = new JPanel(new BorderLayout());
        balanceAndAddPanel.setOpaque(false);
        balanceAndAddPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        // Use a sub-panel for the two labels
        JPanel labelsPanel = new JPanel();
        labelsPanel.setLayout(new BoxLayout(labelsPanel, BoxLayout.X_AXIS));
        labelsPanel.setOpaque(false);

        labelsPanel.add(remainingBalanceLabel);
        labelsPanel.add(monthlyBudgetLabel);

        balanceAndAddPanel.add(labelsPanel, BorderLayout.WEST);

        JPanel addButtonWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addButtonWrapper.setOpaque(false);
        addButtonWrapper.add(headerAddNewButton);

        balanceAndAddPanel.add(addButtonWrapper, BorderLayout.EAST);
        topHeaderContainer.add(balanceAndAddPanel);

        // Load user's profile image from database after UI is set up
        loadUserProfileIcon();

        // Refresh the UI
        topHeaderContainer.revalidate();
        topHeaderContainer.repaint();
    }

    /**
     * Switch to the profile settings top bar
     */
    public void showProfileTopBar() {
        // Clear existing top header
        topHeaderContainer.removeAll();

        // Panel for profile settings header
        JPanel profileHeaderPanel = new JPanel(new BorderLayout());
        profileHeaderPanel.setOpaque(false);
        profileHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Profile Settings label on the left
        JLabel profileSettingsLabel = new JLabel("Profile Settings");
        profileSettingsLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        profileSettingsLabel.setForeground(Color.BLACK);
        profileHeaderPanel.add(profileSettingsLabel, BorderLayout.WEST);

        // Logout button on the right
        RoundedButton logoutButton = new RoundedButton("Logout", 15);
        logoutButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(Color.BLACK);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setPreferredSize(new Dimension(120, 45)); // Increased height from default to 45
        logoutButton.addActionListener(e -> handleLogout());

        // Add logout icon
        ImageIcon whiteLogoutIcon = ImageUtils.loadHighResIcon("/icons/white_logout.png", 16, 16);
        logoutButton.setIcon(whiteLogoutIcon);
        logoutButton.setHorizontalTextPosition(SwingConstants.LEFT);
        logoutButton.setIconTextGap(8);

        profileHeaderPanel.add(logoutButton, BorderLayout.EAST);
        topHeaderContainer.add(profileHeaderPanel);

        // Refresh the UI
        topHeaderContainer.revalidate();
        topHeaderContainer.repaint();
    }

    /**
     * Switch to the budget goal top bar
     */
    public void showBudgetGoalTopBar() {
        // Clear existing top header
        topHeaderContainer.removeAll();

        // Panel for budget goal header
        JPanel budgetGoalHeaderPanel = new JPanel(new BorderLayout());
        budgetGoalHeaderPanel.setOpaque(false);
        budgetGoalHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Left side: Back arrow and title
        JPanel leftHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftHeaderPanel.setOpaque(false);

        // Back arrow button
        JButton backButton = new JButton();
        backButton.setIcon(ImageUtils.loadHighResIcon("/icons/left_arrow.png", 20, 20));
        backButton.setPreferredSize(new Dimension(20, 20));
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> showProfileSettings());

        // Title
        JLabel titleLabel = new JLabel("Budget Goal");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(Color.BLACK);

        leftHeaderPanel.add(backButton);
        leftHeaderPanel.add(titleLabel);

        // Logout button on the right
        RoundedButton logoutButton = new RoundedButton("Log out", 15);
        logoutButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(Color.BLACK);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setPreferredSize(new Dimension(120, 45));
        logoutButton.addActionListener(e -> handleLogout());

        // Add logout icon
        ImageIcon whiteLogoutIcon = ImageUtils.loadHighResIcon("/icons/white_logout.png", 16, 16);
        logoutButton.setIcon(whiteLogoutIcon);
        logoutButton.setHorizontalTextPosition(SwingConstants.LEFT);
        logoutButton.setIconTextGap(8);

        budgetGoalHeaderPanel.add(leftHeaderPanel, BorderLayout.WEST);
        budgetGoalHeaderPanel.add(logoutButton, BorderLayout.EAST);
        topHeaderContainer.add(budgetGoalHeaderPanel);

        // Refresh the UI
        topHeaderContainer.revalidate();
        topHeaderContainer.repaint();
    }

    /**
     * Convert an icon to white color
     */
    private ImageIcon createWhiteIcon(ImageIcon originalIcon) {
        try {
            Image originalImage = originalIcon.getImage();
            int width = originalIcon.getIconWidth();
            int height = originalIcon.getIconHeight();

            // Create a new buffered image with transparency
            BufferedImage whiteImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = whiteImage.createGraphics();

            // Set rendering hints for better quality
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            // Draw the original image
            g2d.drawImage(originalImage, 0, 0, null);

            // Apply white color overlay
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 1.0f));
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);

            g2d.dispose();

            return new ImageIcon(whiteImage);
        } catch (Exception e) {
            // If conversion fails, return the original icon
            return originalIcon;
        }
    }

    /**
     * Load monthly budget from database
     */
    private void loadBudgetFromDatabase(int userId) {
        try {
            MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
            double dbBudget = budgetDAO.getCurrentMonthBudget(userId);

            if (dbBudget > 0) {
                this.monthlyBudget = dbBudget;
                this.currentBalance = dbBudget; // Set initial balance from database
                updateBalanceAndBudgetLabels(false); // Not from user action
            } else {
                // No budget found in database, show error or redirect to MonthlyGoalUI
                JOptionPane.showMessageDialog(this,
                        "No monthly budget found. Please set your budget first.",
                        "Budget Not Found",
                        JOptionPane.WARNING_MESSAGE);
                dispose();
                new MonthlyGoalUI(userId).setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading budget from database: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Load transactions from database and refresh UI
     */
    private void loadTransactionsFromDatabase(int userId) {
        loadTransactionsFromDatabase(userId, false); // Default: not from user action
    }

    private void loadTransactionsFromDatabase(int userId, boolean fromUserAction) {
        try {
            // Store current active tab
            String currentTab = header.getText();

            // Initialize current month if not set
            if (currentSelectedMonth == null) {
                currentSelectedMonth = getCurrentMonth();
            }

            // Load all transactions from database (cached for performance)
            if (allTransactions == null) {
                allTransactions = transactionDAO.getTransactionsByUserId(userId);
            }

            // Get transactions for current selected month
            List<Transaction> monthTransactions = getTransactionsForMonth(currentSelectedMonth);

            // Separate expenses and incomes for individual tabs
            expenses.clear();
            incomes.clear();

            for (Transaction transaction : monthTransactions) {
                if (transaction instanceof Expense) {
                    expenses.add((Expense) transaction);
                } else if (transaction instanceof Income) {
                    incomes.add((Income) transaction);
                }
            }

            // Refresh UI based on current tab
            if (currentTab.equals("Expense")) {
                displayExpenses();
            } else if (currentTab.equals("Income")) {
                displayIncomes();
            } else if (currentTab.equals("Transaction History")) {
                showTransactionHistory();
            } else {
                // Default to expense tab
                displayExpenses();
            }

            updateBalanceAndBudgetLabels(fromUserAction, true); // From expense action

        } catch (Exception e) {
            System.err.println("Error loading transactions from database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Refresh the month filter and reload data
     */
    private void refreshMonthFilter() {
        if (monthFilter != null) {
            // Clear cache to force reload
            allTransactions = null;

            // Reload transactions for current month
            loadTransactionsFromDatabase(currentUserId, false);
        }
    }

    /**
     * Update monthly budget from BudgetGoalUI
     * This method is called when the user updates their budget goal
     */
    public void updateMonthlyBudget(double newBudget) {
        this.monthlyBudget = newBudget;
        this.lowBudgetWarningShown = false; // Reset warning for new budget
        this.zeroBudgetWarningShown = false; // Reset zero budget warning for new budget
        updateBalanceAndBudgetLabels(false); // Not from user action
    }

    /**
     * Reset low budget warning when month changes
     * This method is called by MonthlyBudgetService when a new month is detected
     */
    public void resetLowBudgetWarning() {
        this.lowBudgetWarningShown = false;
        this.zeroBudgetWarningShown = false; // Also reset zero budget warning
    }

    /**
     * Calculate days remaining in current month
     */
    private int getDaysRemainingInMonth() {
        try {
            java.time.LocalDate today = java.time.LocalDate.now();
            java.time.LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
            return (int) java.time.temporal.ChronoUnit.DAYS.between(today, lastDayOfMonth) + 1;
        } catch (Exception e) {
            return 15; // Fallback to 15 days
        }
    }

    /**
     * Generate smart, context-aware budget warning message
     */
    private String generateSmartBudgetMessage(double percentage, double remainingBudget, int daysRemaining,
            double dailyBudgetRemaining) {
        StringBuilder message = new StringBuilder();

        // Main warning
        message.append("<html><div style='text-align: center;'>");
        message.append("<b>⚠️ Budget Alert: ").append(String.format("%.1f", percentage)).append("% Used</b><br><br>");

        // Context-aware messaging
        if (daysRemaining <= 3) {
            message.append("🚨 <b>Critical:</b> Only ").append(daysRemaining).append(" days left!");
        } else if (daysRemaining <= 7) {
            message.append("⚠️ <b>Urgent:</b> ").append(daysRemaining).append(" days remaining");
        } else {
            message.append("📊 <b>Warning:</b> ").append(daysRemaining).append(" days left in month");
        }

        message.append("<br><br>");

        // Remaining budget info
        message.append("💰 <b>Remaining Budget:</b> ").append(formatBudget(remainingBudget)).append(" MMK<br>");
        message.append("📅 <b>Daily Allowance:</b> ").append(formatBudget(dailyBudgetRemaining))
                .append(" MMK/day<br><br>");

        // Actionable guidance
        if (dailyBudgetRemaining < 1000) {
            message.append("🔴 <b>Action Required:</b> Consider reducing expenses or adding income");
        } else if (dailyBudgetRemaining < 5000) {
            message.append("🟡 <b>Caution:</b> Monitor daily spending closely");
        } else {
            message.append("🟢 <b>Manageable:</b> Stay within daily limits to finish strong");
        }

        message.append("</div></html>");
        return message.toString();
    }

    /**
     * Generate smart, context-aware over-budget warning message
     */
    private String generateOverBudgetMessage(double percentage, double overBudgetAmount, int daysRemaining,
            double dailyOverBudget) {
        StringBuilder message = new StringBuilder();

        // Main warning
        message.append("<html><div style='text-align: center;'>");
        message.append("<b>🚨 Critical Alert: ").append(String.format("%.1f", percentage)).append("% Used</b><br><br>");

        // Over-budget amount
        message.append("💰 <b>Over Budget by:</b> ").append(formatBudget(overBudgetAmount)).append(" MMK<br><br>");

        // Context-aware messaging
        if (daysRemaining <= 3) {
            message.append("🚨 <b>Critical:</b> Only ").append(daysRemaining).append(" days left!");
        } else if (daysRemaining <= 7) {
            message.append("⚠️ <b>Urgent:</b> ").append(daysRemaining).append(" days remaining");
        } else {
            message.append("📊 <b>Warning:</b> ").append(daysRemaining).append(" days left in month");
        }

        message.append("<br><br>");

        // Daily over-budget info
        message.append("📅 <b>Daily Over-Budget:</b> ").append(formatBudget(dailyOverBudget))
                .append(" MMK/day<br><br>");

        // Recovery suggestions
        if (overBudgetAmount > 50000) {
            message.append("🔴 <b>Action Required:</b> Consider increasing budget or reducing expenses significantly");
        } else if (overBudgetAmount > 20000) {
            message.append("🟡 <b>Caution:</b> Monitor spending closely and consider budget adjustment");
        } else {
            message.append("🟢 <b>Manageable:</b> Small overage - easy to recover with minor adjustments");
        }

        message.append("</div></html>");
        return message.toString();
    }

    /**
     * Show budget adjustment dialog
     */
    private void showBudgetAdjustmentDialog() {
        try {
            // Open MonthlyGoalUI for budget adjustment
            MonthlyGoalUI monthlyGoalUI = new MonthlyGoalUI(currentUserId, true, this);
            monthlyGoalUI.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error opening budget adjustment dialog: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Get current month in YYYY-MM format
     */
    public String getCurrentMonth() {
        return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    /**
     * Helper class for expense percentage information
     */
    public static class ExpensePercentageInfo {
        public final String text;
        public final Color color;
        public final String context;

        public ExpensePercentageInfo(String text, Color color, String context) {
            this.text = text;
            this.color = color;
            this.context = context;
        }
    }

    /**
     * Validate income date with flexible future allowance
     */
    private boolean validateIncomeDate(Date selectedDate, JDialog dialog) {
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(dialog, "Please select a date.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Check if date is too old (more than 1 year)
        Calendar oneYearAgo = Calendar.getInstance();
        oneYearAgo.add(Calendar.YEAR, -1);
        Date minDate = oneYearAgo.getTime();

        if (selectedDate.before(minDate)) {
            JOptionPane.showMessageDialog(dialog, "Please select a date within the past year.", "Date Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Allow future income with confirmation
        Date today = new Date();
        if (selectedDate.after(today)) {
            int result = JOptionPane.showConfirmDialog(dialog,
                    "You're recording income for a future date. Is this expected income (salary, bonus, etc.)?",
                    "Future Income", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            return result == JOptionPane.YES_OPTION;
        }

        return true;
    }

    /**
     * Generate month options for the filter (last 12 months + current month)
     */
    private String[] getMonthOptions() {
        List<String> months = new ArrayList<>();
        java.time.LocalDate currentDate = java.time.LocalDate.now();

        // Add current month
        months.add(currentDate.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")));

        // Add last 11 months
        for (int i = 1; i <= 11; i++) {
            java.time.LocalDate previousMonth = currentDate.minusMonths(i);
            months.add(previousMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")));
        }

        return months.toArray(new String[0]);
    }

    /**
     * Convert display month to database format (YYYY-MM)
     */
    private String convertDisplayMonthToDB(String displayMonth) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse("01 " + displayMonth,
                    java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            return date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (Exception e) {
            return getCurrentMonth(); // Fallback to current month
        }
    }

    /**
     * Get transactions for a specific month
     */
    private List<Transaction> getTransactionsForMonth(String monthYear) {
        if (allTransactions == null) {
            allTransactions = transactionDAO.getTransactionsByUserId(currentUserId);
        }

        return allTransactions.stream()
                .filter(transaction -> {
                    String transactionMonth = new java.text.SimpleDateFormat("yyyy-MM")
                            .format(transaction.getDate());
                    return transactionMonth.equals(monthYear);
                })
                .sorted((t1, t2) -> t2.getDate().compareTo(t1.getDate())) // Newest first
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get total expenses for a specific month
     */
    private double getTotalExpensesForMonth(String monthYear) {
        List<Transaction> monthTransactions = getTransactionsForMonth(monthYear);
        return monthTransactions.stream()
                .filter(transaction -> transaction instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Get total income for a specific month
     */
    private double getTotalIncomeForMonth(String monthYear) {
        List<Transaction> monthTransactions = getTransactionsForMonth(monthYear);
        return monthTransactions.stream()
                .filter(transaction -> transaction instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Get budget for a specific month
     * 
     * @param monthYear the month and year (YYYY-MM format)
     * @return the budget amount for the specified month, or 0.0 if not found
     */
    private double getBudgetForSelectedMonth(String monthYear) {
        try {
            MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
            return budgetDAO.getMonthlyBudget(currentUserId, monthYear);
        } catch (Exception e) {
            System.err.println("Error getting budget for month " + monthYear + ": " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Convert month format (YYYY-MM) to display name (Month YYYY)
     */
    private String getMonthDisplayName(String monthYear) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(monthYear + "-01");
            return date.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"));
        } catch (Exception e) {
            return "Current Month"; // Fallback
        }
    }

    /**
     * Calculate percentage of expense amount relative to the correct month's budget
     */
    public double calculateExpensePercentage(double expenseAmount, String monthYear) {
        try {
            MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
            double monthBudget = budgetDAO.getMonthlyBudget(currentUserId, monthYear);

            if (monthBudget <= 0) {
                return 0.0; // No budget set for that month
            }

            return (expenseAmount / monthBudget) * 100;
        } catch (Exception e) {
            // Fallback to current month budget if database error
            if (monthlyBudget <= 0)
                return 0.0;
            return (expenseAmount / monthlyBudget) * 100;
        }
    }

    /**
     * Get expense percentage with enhanced visual indicators and context
     */
    public ExpensePercentageInfo getExpensePercentageInfo(double expenseAmount, String monthYear) {
        String currentMonth = getCurrentMonth();
        boolean isCurrentMonth = monthYear.equals(currentMonth);

        try {
            MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
            double monthBudget = budgetDAO.getMonthlyBudget(currentUserId, monthYear);

            if (monthBudget <= 0) {
                return new ExpensePercentageInfo("No budget", new Color(107, 114, 128),
                        "No budget set for " + getMonthDisplayName(monthYear));
            }

            double percentage = (expenseAmount / monthBudget) * 100;
            String displayText = formatPercentage(percentage);

            // Color coding based on percentage
            Color color;
            String context;

            if (percentage >= 100) {
                color = new Color(220, 38, 38); // Red - over budget
                context = "Over budget";
            } else if (percentage >= 80) {
                color = new Color(245, 158, 11); // Orange - warning
                context = "High spending";
            } else if (percentage >= 50) {
                color = new Color(59, 130, 246); // Blue - moderate
                context = "Moderate spending";
            } else {
                color = new Color(34, 197, 94); // Green - low
                context = "Low spending";
            }

            if (!isCurrentMonth) {
                context += " (" + getMonthDisplayName(monthYear) + ")";
            }

            return new ExpensePercentageInfo(displayText, color, context);

        } catch (Exception e) {
            return new ExpensePercentageInfo("N/A", new Color(107, 114, 128), "Unable to calculate");
        }
    }

    /**
     * Format percentage with 1 decimal place
     */
    public String formatPercentage(double percentage) {
        return String.format("%.1f", percentage) + "%";
    }

    /**
     * Get expense percentage display with smart context
     */
    public String getExpensePercentageDisplay(double expenseAmount, String monthYear) {
        String currentMonth = getCurrentMonth();

        if (monthYear.equals(currentMonth)) {
            // Current month - show simple percentage
            double percentage = calculateExpensePercentage(expenseAmount, monthYear);
            return formatPercentage(percentage);
        } else {
            // Historical month - show relative to that month's budget
            try {
                MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                double monthBudget = budgetDAO.getMonthlyBudget(currentUserId, monthYear);

                if (monthBudget <= 0) {
                    return "No budget";
                }

                double percentage = (expenseAmount / monthBudget) * 100;
                return formatPercentage(percentage) + " (" + getMonthDisplayName(monthYear) + ")";
            } catch (Exception e) {
                return "Historical";
            }
        }
    }

    private JButton createNavButton(String title) {
        JButton button;

        String iconPath = switch (title) {
            case "Expense" -> "/icons/expense.png";
            case "Income" -> "/icons/income.jpg";
            case "Transaction History" -> "/icons/transaction.jpg";
            default -> null;
        };

        RoundedButton roundedButton = new RoundedButton(title, 15);

        if (iconPath != null) {
            ImageIcon icon = ImageUtils.loadHighResIcon(iconPath, 20, 20);

            roundedButton.setIcon(icon); // Set the icon on the RoundedButton
            roundedButton.setHorizontalTextPosition(SwingConstants.RIGHT);
            roundedButton.setIconTextGap(10);
        }

        button = roundedButton;

        button.setFocusPainted(false);
        // button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("DM Sans", Font.PLAIN, 13));
        button.setForeground(new Color(153, 153, 153));
        button.setBackground(Color.white);
        // Set the maximum size to make buttons expand horizontally
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton finalButton = button;

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (finalButton != activeButton) {
                    finalButton.setForeground(Color.BLACK);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (finalButton != activeButton) {
                    finalButton.setForeground(new Color(153, 153, 153));
                }
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                // Reset previous active button's style
                if (activeButton != null) {
                    activeButton.setForeground(new Color(153, 153, 153));
                    activeButton.setBackground(Color.WHITE);
                    activeButton.setFont(activeButton.getFont().deriveFont(Font.PLAIN));
                    // activeButton.setContentAreaFilled(false); // Ensure content area is not
                    // filled
                }

                // Set new active button's style
                finalButton.setForeground(Color.BLACK);
                finalButton.setBackground(new Color(240, 240, 240)); // Gray background
                finalButton.setFont(finalButton.getFont().deriveFont(Font.BOLD));
                // finalButton.setOpaque(true); // Make the background visible

                activeButton = finalButton;

                header.setText(title);

                // Logic to show/hide headerAddNewButton based on content
                if (title.equals("Expense")) {
                    displayExpenses();
                } else if (title.equals("Income")) {
                    displayIncomes();
                } else if (title.equals("Transaction History")) {
                    showTransactionHistory();
                    headerAddNewButton.setVisible(false); // No add button for transaction history
                }
            }
        });

        return button;
    }

    /**
     * Force refresh all transaction data for the current user
     */
    private void refreshAllTransactionData() {
        try {
            // Clear existing data
            expenses.clear();
            incomes.clear();

            // Reload from database
            loadTransactionsFromDatabase(currentUserId);

            // Force refresh the current view
            String currentTab = header.getText();
            if (currentTab.equals("Expense")) {
                displayExpenses();
            } else if (currentTab.equals("Income")) {
                displayIncomes();
            } else if (currentTab.equals("Transaction History")) {
                showTransactionHistory();
            }

            // Update balance labels
            updateBalanceAndBudgetLabels(false); // Not from user action

        } catch (Exception e) {
            System.err.println("Error refreshing transaction data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Shows the empty state when there are no transactions to display
     */
    private void showEmptyState(String type) {
        // Switch to main top bar for expense, income, and transaction history
        showMainTopBar();

        dynamicContentPanel.removeAll();
        headerAddNewButton.setVisible(false); // Hide the header button

        JPanel emptyStatePanel = new JPanel();
        emptyStatePanel.setLayout(new BoxLayout(emptyStatePanel, BoxLayout.Y_AXIS));
        emptyStatePanel.setOpaque(true);
        emptyStatePanel.setBackground(Color.WHITE);
        emptyStatePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyStatePanel.setAlignmentY(Component.CENTER_ALIGNMENT);

        ImageIcon boxIcon = ImageUtils.loadHighResIcon("/icons/empty-box.png", 200, 200);
        ImageIcon scaledIcon = boxIcon;

        JLabel iconLabel = new JLabel(scaledIcon);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel("You have no " + type.toLowerCase() + " record.");
        message.setFont(new Font("DM Sans", Font.PLAIN, 14));
        message.setForeground(new Color(153, 153, 153));
        message.setAlignmentX(Component.CENTER_ALIGNMENT);
        message.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Add New + button specifically for the empty state
        RoundedButton emptyStateAddButton = new RoundedButton("Add New +", 15);
        emptyStateAddButton.setFont(new Font("DM Sans", Font.PLAIN, 15));
        emptyStateAddButton.setBackground(new Color(40, 40, 40));
        emptyStateAddButton.setForeground(Color.WHITE);
        emptyStateAddButton.setFocusPainted(false);
        emptyStateAddButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyStateAddButton.setPreferredSize(new Dimension(120, 40));
        emptyStateAddButton.setBorderPainted(false);
        emptyStateAddButton.addActionListener(e -> {
            if (type.equals("Expense")) {
                showAddExpenseDialog();
            } else if (type.equals("Income")) {
                showAddIncomeDialog();
            }
        });

        emptyStatePanel.add(Box.createVerticalGlue());
        emptyStatePanel.add(iconLabel);
        emptyStatePanel.add(message);
        emptyStatePanel.add(Box.createVerticalStrut(10));
        // The following if-else block ensures the "Add New" button is not added for the
        // "Transaction History" empty state.
        if (!type.equals("Transaction History")) {
            emptyStatePanel.add(emptyStateAddButton);
        }

        emptyStatePanel.add(Box.createVerticalGlue());

        dynamicContentPanel.add(emptyStatePanel);
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();
    }

    private void displayExpenses() {
        // Switch to main top bar for expense view
        showMainTopBar();

        dynamicContentPanel.removeAll();
        dynamicContentPanel.setLayout(new BoxLayout(dynamicContentPanel, BoxLayout.Y_AXIS));

        // Check if there are expenses to display
        if (expenses.isEmpty()) {
            showEmptyState("Expense"); // If no expenses, show the empty state
            return; // Exit here, as empty state handles its own button
        }

        headerAddNewButton.setVisible(true); // Show the header button if there are expenses

        // Sort expenses by date in descending order (most recent first)
        expenses.sort(Comparator.comparing(Expense::getDate).reversed());

        JPanel cardsContainer = new JPanel();
        cardsContainer.setLayout(new GridLayout(0, 2, 20, 20)); // 2 columns, 20px horizontal and vertical gap
        cardsContainer.setOpaque(false); // Keep container transparent
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding around the grid

        for (Expense expense : expenses) {
            cardsContainer.add(new ExpenseCardPanel(expense, this, 20));
        }

        // Add the cardsContainer to the dynamicContentPanel, but wrap it in another
        // panel to prevent stretching.
        JPanel wrapperPanel = new JPanel();
        wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(cardsContainer);
        wrapperPanel.add(Box.createVerticalGlue()); // This pushes all content to the top

        dynamicContentPanel.add(wrapperPanel);
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();
    }

    private void displayIncomes() {
        // Switch to main top bar for income view
        showMainTopBar();

        dynamicContentPanel.removeAll();
        dynamicContentPanel.setLayout(new BoxLayout(dynamicContentPanel, BoxLayout.Y_AXIS));

        if (incomes.isEmpty()) {
            showEmptyState("Income");
            return;
        }

        headerAddNewButton.setVisible(true);
        incomes.sort(Comparator.comparing(Income::getDate).reversed());

        JPanel cardsContainer = new JPanel();
        cardsContainer.setLayout(new GridLayout(0, 2, 20, 20));
        cardsContainer.setOpaque(false);
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (Income income : incomes) {
            cardsContainer.add(new IncomeCardPanel(income, this, 20));
        }

        JPanel wrapperPanel = new JPanel();
        wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(cardsContainer);
        wrapperPanel.add(Box.createVerticalGlue());

        dynamicContentPanel.add(wrapperPanel);
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();
    }

    private void showTransactionHistory() {
        // Switch to main top bar for transaction history view
        showMainTopBar();

        dynamicContentPanel.removeAll();
        dynamicContentPanel.setLayout(new BorderLayout()); // Use BorderLayout for this panel
        headerAddNewButton.setVisible(false); // Hide the header button

        if (expenses.isEmpty() && incomes.isEmpty()) {
            showEmptyState("Transaction History"); // If no transactions, show the empty state
            return; // Exit here, as empty state handles its own button
        }

        // The user's code for adding the transaction history UI
        JPanel contentBodyPanel = new JPanel();
        contentBodyPanel.setLayout(new BoxLayout(contentBodyPanel, BoxLayout.Y_AXIS));
        contentBodyPanel.setBackground(new Color(248, 248, 248));
        contentBodyPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Search and Filter Panel using GridBagLayout
        JPanel searchAndFilterPanel = new JPanel(new GridBagLayout());
        searchAndFilterPanel.setBackground(new Color(248, 248, 248));
        searchAndFilterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchAndFilterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Search Field with icon
        JPanel searchFieldPanel = new JPanel(new BorderLayout());
        searchFieldPanel.setBackground(Color.WHITE);
        searchFieldPanel.setBorder(new RoundedCornerBorder(new Color(220, 220, 220), 1, 8));

        // Use image icon instead of SVG to prevent crashes
        try {
            ImageIcon searchIcon = new ImageIcon(getClass().getResource("/icons/search.png"));
            if (searchIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image scaledImage = searchIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                JLabel searchLabel = new JLabel(new ImageIcon(scaledImage));
                searchLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
                searchFieldPanel.add(searchLabel, BorderLayout.WEST);
            } else {
                // Fallback to text icon if image not found
                JLabel fallbackIcon = new JLabel("🔍");
                fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 16));
                fallbackIcon.setForeground(new Color(100, 100, 100));
                fallbackIcon.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
                searchFieldPanel.add(fallbackIcon, BorderLayout.WEST);
            }
        } catch (Exception e) {
            // Fallback to text icon if any error
            JLabel fallbackIcon = new JLabel("🔍");
            fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 16));
            fallbackIcon.setForeground(new Color(100, 100, 100));
            fallbackIcon.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
            searchFieldPanel.add(fallbackIcon, BorderLayout.WEST);
        }

        JTextField searchField = new JTextField(SEARCH_PLACEHOLDER);
        searchField.setForeground(new Color(150, 150, 150));
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        searchField.setOpaque(false);
        searchField.setPreferredSize(new Dimension(300, 35));
        searchField.setMinimumSize(new Dimension(200, 35));
        searchField.setUI(new BasicTextFieldUI() {
            @Override
            protected Rectangle getVisibleEditorRect() {
                Rectangle r = super.getVisibleEditorRect();
                return new Rectangle(r.x, r.y, r.width, r.height);
            }
        });

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(SEARCH_PLACEHOLDER)) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText(SEARCH_PLACEHOLDER);
                    searchField.setForeground(new Color(150, 150, 150));
                }
            }
        });
        searchFieldPanel.add(searchField, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        searchAndFilterPanel.add(searchFieldPanel, gbc);

        // Type Filter Dropdown - same as expense dialog
        JComboBox<String> typeFilter = new JComboBox<>(new String[] { "All Types", "Income", "Expense" }) {
            @Override
            public void paint(Graphics g) {
                // Let the RoundedBorder handle the border painting
                super.paint(g);
            }
        };
        typeFilter.setBackground(Color.WHITE);
        typeFilter.setBorder(new RoundedBorder(10));
        typeFilter.setFont(new Font("DM Sans", Font.PLAIN, 13));
        typeFilter.setEditable(false);
        typeFilter.setMaximumRowCount(15);
        typeFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        typeFilter.setPreferredSize(new Dimension(120, 35));

        // Same renderer as expense dialog
        typeFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("DM Sans", Font.BOLD, 13));
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        searchAndFilterPanel.add(typeFilter, gbc);

        // Category Filter Dropdown - load dynamically from database
        List<String> categoryFilterItems = new ArrayList<>();
        categoryFilterItems.add("All Categories");

        try {
            TransactionDAO transactionDAO = new TransactionDAO();
            // Add income categories (excluding "Other")
            List<String> incomeCategories = transactionDAO.getCategoriesByType("income");
            incomeCategories.removeIf(category -> "Other".equalsIgnoreCase(category));
            categoryFilterItems.addAll(incomeCategories);

            // Add expense categories (excluding "Other")
            List<String> expenseCategories = transactionDAO.getCategoriesByType("expense");
            expenseCategories.removeIf(category -> "Other".equalsIgnoreCase(category));
            categoryFilterItems.addAll(expenseCategories);
        } catch (Exception e) {
            // Fallback to default categories if database fails
            categoryFilterItems.addAll(List.of("Salary", "Freelance", "Investments", "Business Income", "Bonus",
                    "Food and Drinks", "Transport", "Utilities", "Shopping", "Entertainment", "Health", "Education",
                    "Housing/Rent", "Insurance"));
        }

        JComboBox<String> categoryFilter = new JComboBox<>(categoryFilterItems.toArray(new String[0])) {
            @Override
            public void paint(Graphics g) {
                // Let the RoundedBorder handle the border painting
                super.paint(g);
            }
        };
        categoryFilter.setBackground(Color.WHITE);
        categoryFilter.setBorder(new RoundedBorder(10));
        categoryFilter.setFont(new Font("DM Sans", Font.PLAIN, 13));
        categoryFilter.setEditable(false);
        categoryFilter.setMaximumRowCount(15);
        categoryFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        categoryFilter.setPreferredSize(new Dimension(140, 35));

        // Same renderer as expense dialog
        categoryFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("DM Sans", Font.BOLD, 13));
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        searchAndFilterPanel.add(categoryFilter, gbc);

        contentBodyPanel.add(searchAndFilterPanel);

        contentBodyPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Table Panel (white background as in Figma)
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new RoundedCornerBorder(new Color(220, 220, 220), 1, 8));
        JTable transactionTable = createTransactionTable();

        // Add action listeners for both filters after table is created
        typeFilter.addActionListener(
                e -> filterTransactionTable(typeFilter, categoryFilter, searchField, transactionTable));
        categoryFilter.addActionListener(
                e -> filterTransactionTable(typeFilter, categoryFilter, searchField, transactionTable));

        // Add search field listener for real-time filtering
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTransactionTable(typeFilter, categoryFilter, searchField, transactionTable);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTransactionTable(typeFilter, categoryFilter, searchField, transactionTable);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTransactionTable(typeFilter, categoryFilter, searchField, transactionTable);
            }
        });

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tablePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        contentBodyPanel.add(tablePanel);
        contentBodyPanel.add(Box.createVerticalGlue());

        dynamicContentPanel.add(contentBodyPanel, BorderLayout.CENTER);
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();

        // Update column widths for responsive design after table is displayed
        SwingUtilities.invokeLater(() -> updateTableColumnWidths());
    }

    private void updateBalanceAndBudgetLabels() {
        updateBalanceAndBudgetLabels(false); // Default: not from user action
    }

    private void updateBalanceAndBudgetLabels(boolean fromUserAction) {
        updateBalanceAndBudgetLabels(fromUserAction, false); // Default: not from expense action
    }

    private void updateBalanceAndBudgetLabels(boolean fromUserAction, boolean fromExpenseAction) {
        try {
            // Get totals for current selected month
            String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
            double totalExpenses = getTotalExpensesForMonth(monthToUse);
            double totalIncomes = getTotalIncomeForMonth(monthToUse);

            currentBalance = totalIncomes - totalExpenses;

            // Get the budget for the selected month
            double selectedMonthBudget = getBudgetForSelectedMonth(monthToUse);
            double remainingBudget = selectedMonthBudget - totalExpenses;

            // Update labels based on whether budget exists for selected month
            if (selectedMonthBudget > 0) {
                // Budget exists for this month
                monthlyBudgetLabel
                        .setText("<html><font color=\"#999999\">Monthly Budget: </font><font color=\"black\"><b>"
                                + formatBudget(remainingBudget) + " MMK</b></font></html>");
                monthlyBudgetLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); // Reset cursor
            } else {
                // No budget set for this month - show warning style
                String monthDisplayName = getMonthDisplayName(monthToUse);
                monthlyBudgetLabel
                        .setText("<html><font color=\"#999999\">Monthly Budget: </font><font color=\"#FF6B6B\"><b>"
                                + "⚠️ No budget set for " + monthDisplayName + "</b></font></html>");
                monthlyBudgetLabel.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Make it clickable
            }

            remainingBalanceLabel
                    .setText("<html><font color=\"#999999\">Remaining Balance: </font><font color=\"black\"><b>"
                            + formatBudget(currentBalance) + " MMK</b></font></html>");

            // Check for budget warnings - only show when from expense action
            if (fromUserAction && fromExpenseAction) {

                if (selectedMonthBudget > 0) {
                    // Budget exists - check usage warnings
                    double budgetUsagePercentage = (totalExpenses / selectedMonthBudget) * 100;

                    if (budgetUsagePercentage >= 100 && !lowBudgetWarningShown) {
                        // Over budget warning (100%+ usage)
                        showOverBudgetWarning();
                        lowBudgetWarningShown = true; // Prevent showing warning multiple times
                    } else if (budgetUsagePercentage >= 80 && budgetUsagePercentage < 100 && !lowBudgetWarningShown) {
                        // Low budget warning (80-99% usage)
                        showLowBudgetWarning();
                        lowBudgetWarningShown = true; // Prevent showing warning multiple times
                    }
                } else {
                    // No budget set - show zero budget warning
                    if (!zeroBudgetWarningShown) {
                        showZeroBudgetWarning();
                        zeroBudgetWarningShown = true; // Prevent showing warning multiple times
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating balance labels: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Shows an enhanced low budget warning dialog when user reaches 80% of monthly
     * budget
     */
    private void showLowBudgetWarning() {
        // Get current budget information for smart messaging
        String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
        double totalExpenses = getTotalExpensesForMonth(monthToUse);
        double selectedMonthBudget = getBudgetForSelectedMonth(monthToUse);
        double budgetUsagePercentage = (totalExpenses / selectedMonthBudget) * 100;
        double remainingBudget = selectedMonthBudget - totalExpenses;

        // Calculate days remaining in month
        int daysRemaining = getDaysRemainingInMonth();
        double dailyBudgetRemaining = remainingBudget / Math.max(daysRemaining, 1);

        // Smart messaging based on context
        String smartMessage = generateSmartBudgetMessage(budgetUsagePercentage, remainingBudget, daysRemaining,
                dailyBudgetRemaining);
        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 120)); // Semi-transparent black
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);

        // Create dialog
        JDialog dialog = new JDialog(this, "Enhanced Budget Warning", false);
        dialog.setSize(420, 480);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));

        // Add click outside to close
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });

        setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create rounded panel
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
        roundedPanel.setBackground(Color.WHITE);

        // Title panel with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(340, Integer.MAX_VALUE));

        // Close button (X)
        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("DM Sans", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);

        // Warning icon panel
        JPanel iconPanel = new JPanel();
        iconPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        iconPanel.setOpaque(false);

        // Create warning icon using warning.png image
        ImageIcon warningImageIcon = new ImageIcon(getClass().getResource("/icons/warning.png"));
        if (warningImageIcon.getImageLoadStatus() == MediaTracker.ERRORED || warningImageIcon.getImage() == null) {
            System.err.println("Error loading /icons/warning.png. Check if file exists and path is correct.");
            // Fallback to text warning if image not found
            JLabel warningIcon = new JLabel("⚠");
            warningIcon.setFont(new Font("Arial", Font.BOLD, 48));
            warningIcon.setForeground(new Color(255, 140, 0)); // Orange color
            warningIcon.setHorizontalAlignment(SwingConstants.CENTER);
            iconPanel.add(warningIcon);
        } else {
            // Scale the warning image to very small size
            Image scaledWarning = warningImageIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
            ImageIcon finalWarningIcon = new ImageIcon(scaledWarning);
            JLabel warningIcon = new JLabel(finalWarningIcon);
            warningIcon.setHorizontalAlignment(SwingConstants.CENTER);
            iconPanel.add(warningIcon);
        }

        // Title label
        JLabel titleLabel = new JLabel("Low Budget Warning");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 24));
        titleLabel.setForeground(new Color(255, 140, 0)); // Orange color
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Progress bar panel
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressPanel.setOpaque(false);
        progressPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressPanel.setMaximumSize(new Dimension(300, 60));

        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) budgetUsagePercentage);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f%% Used", budgetUsagePercentage));
        progressBar.setPreferredSize(new Dimension(280, 25));
        progressBar.setMaximumSize(new Dimension(280, 25));

        // Color coding based on usage
        if (budgetUsagePercentage >= 100) {
            progressBar.setForeground(new Color(220, 38, 38)); // Red
        } else if (budgetUsagePercentage >= 90) {
            progressBar.setForeground(new Color(245, 158, 11)); // Orange
        } else {
            progressBar.setForeground(new Color(59, 130, 246)); // Blue
        }

        // Progress bar labels
        JPanel progressLabelsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        progressLabelsPanel.setOpaque(false);

        JLabel usedLabel = new JLabel("Used: " + formatBudget(totalExpenses) + " MMK");
        usedLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        usedLabel.setForeground(new Color(100, 100, 100));

        JLabel totalLabel = new JLabel("Budget: " + formatBudget(monthlyBudget) + " MMK");
        totalLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        totalLabel.setForeground(new Color(100, 100, 100));

        progressLabelsPanel.add(usedLabel);
        progressLabelsPanel.add(totalLabel);

        progressPanel.add(progressBar);
        progressPanel.add(Box.createVerticalStrut(5));
        progressPanel.add(progressLabelsPanel);

        // Smart message label
        JLabel messageLabel = new JLabel(smartMessage);
        messageLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        messageLabel.setForeground(Color.BLACK);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Action buttons panel
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actionButtonsPanel.setOpaque(false);
        actionButtonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Adjust Budget button - Enhanced label for low budget warning
        RoundedButton adjustBudgetButton = new RoundedButton("Increase Budget", 12);
        adjustBudgetButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        adjustBudgetButton.setForeground(Color.WHITE);
        adjustBudgetButton.setBackground(new Color(59, 130, 246)); // Blue
        adjustBudgetButton.setPreferredSize(new Dimension(150, 40));
        adjustBudgetButton.setFocusPainted(false);
        adjustBudgetButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
            // Open budget adjustment dialog
            showBudgetAdjustmentDialog();
        });

        // Continue button
        RoundedButton continueButton = new RoundedButton("Continue", 12);
        continueButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        continueButton.setForeground(Color.WHITE);
        continueButton.setBackground(Color.BLACK);
        continueButton.setPreferredSize(new Dimension(150, 40));
        continueButton.setFocusPainted(false);
        continueButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        actionButtonsPanel.add(adjustBudgetButton);
        actionButtonsPanel.add(continueButton);

        // Add components
        roundedPanel.add(titlePanel);
        roundedPanel.add(Box.createVerticalStrut(8));
        roundedPanel.add(iconPanel);
        roundedPanel.add(Box.createVerticalStrut(10));
        roundedPanel.add(titleLabel);
        roundedPanel.add(Box.createVerticalStrut(15));
        roundedPanel.add(progressPanel);
        roundedPanel.add(Box.createVerticalStrut(15));
        roundedPanel.add(messageLabel);
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(actionButtonsPanel);

        dialog.setContentPane(roundedPanel);

        // Make dialog draggable
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Shows an over-budget warning dialog when user exceeds 100% of monthly budget
     */
    private void showOverBudgetWarning() {
        // Get current budget information for smart messaging
        String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
        double totalExpenses = getTotalExpensesForMonth(monthToUse);
        double selectedMonthBudget = getBudgetForSelectedMonth(monthToUse);
        double budgetUsagePercentage = (totalExpenses / selectedMonthBudget) * 100;
        double overBudgetAmount = totalExpenses - selectedMonthBudget;

        // Calculate days remaining in month
        int daysRemaining = getDaysRemainingInMonth();
        double dailyOverBudget = overBudgetAmount / Math.max(daysRemaining, 1);

        // Smart messaging for over-budget scenario
        String smartMessage = generateOverBudgetMessage(budgetUsagePercentage, overBudgetAmount, daysRemaining,
                dailyOverBudget);

        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 120)); // Semi-transparent black
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);

        // Create dialog
        JDialog dialog = new JDialog(this, "Over Budget Alert", false);
        dialog.setSize(420, 520);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));

        // Add click outside to close
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });

        setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create rounded panel
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
        roundedPanel.setBackground(Color.WHITE);

        // Title panel with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(340, Integer.MAX_VALUE));

        // Close button (X)
        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("DM Sans", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);

        // Warning icon panel
        JPanel iconPanel = new JPanel();
        iconPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        iconPanel.setOpaque(false);

        // Create critical warning icon using red_warning.png
        ImageIcon redWarningImageIcon = new ImageIcon(getClass().getResource("/icons/red_warning.png"));
        if (redWarningImageIcon.getImageLoadStatus() == MediaTracker.ERRORED
                || redWarningImageIcon.getImage() == null) {
            System.err.println("Error loading /icons/red_warning.png. Check if file exists and path is correct.");
            // Fallback to emoji if image not found
            JLabel warningIcon = new JLabel("🚨");
            warningIcon.setFont(new Font("Arial", Font.BOLD, 48));
            warningIcon.setForeground(new Color(220, 38, 38)); // Red color
            warningIcon.setHorizontalAlignment(SwingConstants.CENTER);
            iconPanel.add(warningIcon);
        } else {
            // Scale the red warning image to appropriate size
            Image scaledRedWarning = redWarningImageIcon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            ImageIcon finalRedWarningIcon = new ImageIcon(scaledRedWarning);
            JLabel warningIcon = new JLabel(finalRedWarningIcon);
            warningIcon.setHorizontalAlignment(SwingConstants.CENTER);
            iconPanel.add(warningIcon);
        }

        // Title label
        JLabel titleLabel = new JLabel("Over Budget Alert");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 24));
        titleLabel.setForeground(new Color(220, 38, 38)); // Red color for critical
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Progress bar panel
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressPanel.setOpaque(false);
        progressPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressPanel.setMaximumSize(new Dimension(300, 60));

        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) budgetUsagePercentage);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f%% Used", budgetUsagePercentage));
        progressBar.setPreferredSize(new Dimension(280, 25));
        progressBar.setMaximumSize(new Dimension(280, 25));
        progressBar.setForeground(new Color(220, 38, 38)); // Red for over budget

        // Progress bar labels
        JPanel progressLabelsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        progressLabelsPanel.setOpaque(false);

        JLabel usedLabel = new JLabel("Used: " + formatBudget(totalExpenses) + " MMK");
        usedLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        usedLabel.setForeground(new Color(220, 38, 38)); // Red for over budget

        JLabel totalLabel = new JLabel("Budget: " + formatBudget(monthlyBudget) + " MMK");
        totalLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        totalLabel.setForeground(new Color(100, 100, 100));

        progressLabelsPanel.add(usedLabel);
        progressLabelsPanel.add(totalLabel);

        progressPanel.add(progressBar);
        progressPanel.add(Box.createVerticalStrut(5));
        progressPanel.add(progressLabelsPanel);

        // Smart message label
        JLabel messageLabel = new JLabel(smartMessage);
        messageLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        messageLabel.setForeground(Color.BLACK);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Action buttons panel
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actionButtonsPanel.setOpaque(false);
        actionButtonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Adjust Budget button - Enhanced label for over budget warning
        RoundedButton adjustBudgetButton = new RoundedButton("Fix Budget Now", 12);
        adjustBudgetButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        adjustBudgetButton.setForeground(Color.WHITE);
        adjustBudgetButton.setBackground(new Color(220, 38, 38)); // Red for urgent action
        adjustBudgetButton.setPreferredSize(new Dimension(150, 40));
        adjustBudgetButton.setFocusPainted(false);
        adjustBudgetButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
            // Open budget adjustment dialog
            showBudgetAdjustmentDialog();
        });

        // Continue button
        RoundedButton continueButton = new RoundedButton("Continue", 12);
        continueButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        continueButton.setForeground(Color.WHITE);
        continueButton.setBackground(Color.BLACK);
        continueButton.setPreferredSize(new Dimension(150, 40));
        continueButton.setFocusPainted(false);
        continueButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        actionButtonsPanel.add(adjustBudgetButton);
        actionButtonsPanel.add(continueButton);

        // Add components
        roundedPanel.add(titlePanel);
        roundedPanel.add(Box.createVerticalStrut(8));
        roundedPanel.add(iconPanel);
        roundedPanel.add(Box.createVerticalStrut(10));
        roundedPanel.add(titleLabel);
        roundedPanel.add(Box.createVerticalStrut(15));
        roundedPanel.add(progressPanel);
        roundedPanel.add(Box.createVerticalStrut(15));
        roundedPanel.add(messageLabel);
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(actionButtonsPanel);

        dialog.setContentPane(roundedPanel);

        // Make dialog draggable
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Shows a zero budget warning dialog when user tries to add expenses without
     * setting a budget
     */
    private void showZeroBudgetWarning() {
        // Get current month information
        String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
        String monthDisplayName = getMonthDisplayName(monthToUse);
        double totalExpenses = getTotalExpensesForMonth(monthToUse);

        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 120)); // Semi-transparent black
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);

        // Create dialog
        JDialog dialog = new JDialog(this, "Budget Setup Required", false);
        dialog.setSize(420, 480);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));

        // Add click outside to close
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
            }
        });

        // Create rounded panel
        JPanel roundedPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
            }
        };
        roundedPanel.setOpaque(false);
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Header with warning icon
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setOpaque(false);

        try {
            ImageIcon warningIcon = new ImageIcon(getClass().getResource("/icons/warning.png"));
            Image scaledWarning = warningIcon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            JLabel warningLabel = new JLabel(new ImageIcon(scaledWarning));
            headerPanel.add(warningLabel);
        } catch (Exception e) {
            // Fallback if icon not found
            JLabel warningLabel = new JLabel("⚠️");
            warningLabel.setFont(new Font("Arial", Font.BOLD, 48));
            headerPanel.add(warningLabel);
        }

        // Main message
        String smartMessage = generateZeroBudgetMessage(monthDisplayName, totalExpenses);
        JLabel messageLabel = new JLabel(smartMessage);
        messageLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Action buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        // Set Budget button
        JButton setBudgetButton = new JButton("Set Monthly Budget");
        setBudgetButton.setFont(new Font("DM Sans", Font.BOLD, 13));
        setBudgetButton.setForeground(Color.WHITE);
        setBudgetButton.setBackground(new Color(59, 130, 246)); // Blue
        setBudgetButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        setBudgetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBudgetButton.setFocusPainted(false);

        setBudgetButton.addActionListener(e -> {
            dialog.dispose();
            // Open MonthlyGoalUI for budget setting
            MonthlyGoalUI monthlyGoalUI = new MonthlyGoalUI(currentUserId, true, this);
            monthlyGoalUI.setVisible(true);
        });

        // Continue Without Budget button
        JButton continueButton = new JButton("Continue Without Budget");
        continueButton.setFont(new Font("DM Sans", Font.PLAIN, 13));
        continueButton.setForeground(new Color(100, 100, 100));
        continueButton.setBackground(new Color(243, 244, 246)); // Light gray
        continueButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        continueButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        continueButton.setFocusPainted(false);

        continueButton.addActionListener(e -> {
            dialog.dispose();
        });

        // Close button (X)
        JButton closeButton = new JButton("✕");
        closeButton.setFont(new Font("Arial", Font.BOLD, 16));
        closeButton.setForeground(new Color(150, 150, 150));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setFocusPainted(false);

        closeButton.addActionListener(e -> {
            dialog.dispose();
        });

        // Add close button to top-right
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(closeButton, BorderLayout.EAST);

        buttonPanel.add(setBudgetButton);
        buttonPanel.add(continueButton);

        // Add components to rounded panel
        roundedPanel.add(topPanel, BorderLayout.NORTH);
        roundedPanel.add(headerPanel, BorderLayout.CENTER);
        roundedPanel.add(messageLabel, BorderLayout.CENTER);
        roundedPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add to dialog
        dialog.setGlassPane(glassPane);
        dialog.add(roundedPanel);
        glassPane.setVisible(true);

        // Make dialog draggable
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Generate smart, context-aware zero budget warning message
     */
    private String generateZeroBudgetMessage(String monthDisplayName, double totalExpenses) {
        StringBuilder message = new StringBuilder();

        // Main warning
        message.append("<html><div style='text-align: center;'>");
        message.append("<b>📊 No Monthly Budget Set</b><br><br>");

        // Context-aware messaging
        message.append("💰 <b>Current Month:</b> ").append(monthDisplayName).append("<br>");

        if (totalExpenses > 0) {
            message.append("💸 <b>Expenses So Far:</b> ").append(formatBudget(totalExpenses)).append(" MMK<br><br>");
            message.append("⚠️ <b>Warning:</b> You're tracking expenses without a budget limit!<br><br>");
        } else {
            message.append("💸 <b>Expenses So Far:</b> 0 MMK<br><br>");
            message.append("💡 <b>Tip:</b> Set a monthly budget to track your spending goals!<br><br>");
        }

        // Benefits of setting budget
        message.append("🎯 <b>Benefits of Setting a Budget:</b><br>");
        message.append("• Track spending against your goals<br>");
        message.append("• Get alerts when approaching limits<br>");
        message.append("• Better financial planning<br>");
        message.append("• Achieve your savings targets<br><br>");

        // Action guidance
        message.append("🚀 <b>Ready to get started?</b><br>");
        message.append("Click 'Set Monthly Budget' to begin!");

        message.append("</div></html>");
        return message.toString();
    }

    public void deleteExpense(com.budgetmate.models.Expense expenseToDelete) {
        try {
            // Delete from database
            if (transactionDAO.deleteTransaction(expenseToDelete.getId())) {
                // Remove from local list
                expenses.remove(expenseToDelete);
                // Reset warning state when expense is deleted
                this.lowBudgetWarningShown = false;
                // Refresh from database
                allTransactions = null; // Clear cache
                loadTransactionsFromDatabase(currentUserId);
                JOptionPane.showMessageDialog(this, "Expense deleted successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete expense from database.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting expense: " + e.getMessage(), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public void deleteIncome(com.budgetmate.models.Income income) {
        try {
            // Delete from database
            if (transactionDAO.deleteTransaction(income.getId())) {
                // Remove from local list
                incomes.remove(income);
                // Reset warning state when income is deleted
                this.lowBudgetWarningShown = false;
                // Refresh from database
                allTransactions = null; // Clear cache
                loadTransactionsFromDatabase(currentUserId);
                JOptionPane.showMessageDialog(this, "Income deleted successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete income from database.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting income: " + e.getMessage(), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void showAddExpenseDialog() {
        // Add Expense Dialog Implementation - Unique Identifier EXPENSE
        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create(); // Create a copy
                g2d.setColor(new Color(0, 0, 0, 120)); // Semi-transparent black
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose(); // Dispose the copy
            }
        };
        glassPane.setOpaque(false);
        // Create dialog with exact dimensions from screenshot
        JDialog dialog = new JDialog(this, "Add Expense", false); // Modeless to allow click-outside-to-close

        glassPane.addMouseListener(new MouseAdapter() { // Allow clicking outside to close
            @Override
            public void mouseClicked(MouseEvent e) {
                // Close dialog when clicking outside
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        setGlassPane(glassPane);
        glassPane.setVisible(true);
        dialog.setSize(360, 500); // Increased height to accommodate taller input fields
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this); // Center relative to the main frame
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        // Apply rounded window shape
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false); // Hide glass pane when dialog is closed
            }
        });

        // Close on ESC key
        KeyStroke expenseEsc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action expenseEscAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(
                expenseEscAction,
                "ESCAPE",
                expenseEsc,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel with exact padding from screenshot
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding inside the dialog
        roundedPanel.setBackground(Color.WHITE);

        // Title panel with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        // Title - centered
        JLabel titleLabel = new JLabel("Add Expense");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Close button (X)
        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("Arial", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);

        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // Padding below title

        // Category panel
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setOpaque(false); // Transparent
        categoryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE)); // Max width for content

        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JComboBox<String> categoryCombo = new JComboBox<String>() {
            @Override
            public void paint(Graphics g) {
                // Let the RoundedBorder handle the border painting
                super.paint(g);
            }
        };

        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected,
                        cellHasFocus);

                if (index == -1) { // This is the currently selected item in the JComboBox itself
                    if (value == null || ((String) value).isEmpty()) { // If nothing is selected yet (initial state or
                        // placeholder)
                        setText("Please select category");
                        setFont(new Font("DM Sans", Font.PLAIN, 13)); // Non-bold for placeholder
                        setForeground(new Color(120, 120, 120)); // Gray placeholder text
                    } else { // An actual category is selected
                        setText(value.toString());
                        setFont(new Font("DM Sans", Font.BOLD, 13));
                        setForeground(Color.BLACK);
                    }
                } else { // This is for items in the dropdown list (index >= 0)
                    setFont(new Font("DM Sans", Font.BOLD, 13));
                    setForeground(Color.BLACK);
                }

                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }

                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10)); // Consistent padding for all items
                return this;
            }
        });

        // Add empty item first to show placeholder text
        categoryCombo.addItem(""); // Empty string for the placeholder

        // Load expense categories dynamically from database
        try {
            TransactionDAO transactionDAO = new TransactionDAO();
            List<String> expenseCategories = transactionDAO.getCategoriesByType("expense");
            for (String category : expenseCategories) {
                categoryCombo.addItem(category);
            }
            // Always ensure "Other" is available for creating new categories
            if (!expenseCategories.contains("Other")) {
                categoryCombo.addItem("Other");
            }
        } catch (Exception e) {
            // Fallback to default categories if database fails
            categoryCombo.addItem("Food and Drinks");
            categoryCombo.addItem("Transport");
            categoryCombo.addItem("Utilities");
            categoryCombo.addItem("Shopping");
            categoryCombo.addItem("Entertainment");
            categoryCombo.addItem("Health");
            categoryCombo.addItem("Education");
            categoryCombo.addItem("Housing/Rent");
            categoryCombo.addItem("Insurance");
            categoryCombo.addItem("Other");
        }

        categoryCombo.setFont(new Font("DM Sans", Font.PLAIN, 13));
        categoryCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryCombo.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setEditable(false); // Not editable
        categoryCombo.setMaximumRowCount(15);

        // Set initial border (rounded border)
        categoryCombo.setBorder(new RoundedBorder(10)); // Apply RoundedBorder to the JComboBox

        // Add ActionListener for "Other" category selection
        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                categoryCombo.setEditable(true);
                categoryCombo.getEditor().setItem("Type new category...");
                categoryCombo.getEditor().selectAll();
                categoryCombo.requestFocus();
            } else if (categoryCombo.isEditable()) {
                categoryCombo.setEditable(false);
            }
        });

        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryCombo);

        // Enhanced Amount panel with visual validation
        EnhancedAmountField enhancedAmountField = createEnhancedAmountFieldForAdd("Amount (MMK)",
                "Please enter amount");
        JPanel amountPanel = enhancedAmountField.getPanel();
        JTextField amountField = enhancedAmountField.getTextField();
        amountPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        // Description panel
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setOpaque(false);
        descriptionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel descriptionLabel = new JLabel("Description (Optional)");
        descriptionLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JTextField descriptionField = new JTextField("Add a note...");
        descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
        descriptionField.setForeground(new Color(120, 120, 120));
        descriptionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionField.setHorizontalAlignment(JTextField.LEFT);
        descriptionField.setBorder(new RoundedBorder(10));

        // Add FocusListener to descriptionField
        descriptionField.addFocusListener(new FocusAdapter() {
            private final String PLACEHOLDER = "Add a note...";
            private final Color PLACEHOLDER_COLOR = new Color(120, 120, 120);
            private final Color TYPED_COLOR = Color.BLACK;

            @Override
            public void focusGained(FocusEvent e) {
                if (descriptionField.getText().equals(PLACEHOLDER)) {
                    descriptionField.setText("");
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (descriptionField.getText().isEmpty()) {
                    descriptionField.setText(PLACEHOLDER);
                    descriptionField.setForeground(PLACEHOLDER_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
                } else {
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }
        });

        descriptionPanel.add(descriptionLabel);
        descriptionPanel.add(descriptionField);

        // --- Start of JCalendar Integration with Custom Button Styling ---
        JPanel dateFieldPanel = new JPanel();
        dateFieldPanel.setLayout(new BoxLayout(dateFieldPanel, BoxLayout.Y_AXIS));
        dateFieldPanel.setOpaque(false);
        dateFieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateFieldPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel dateLabel = new JLabel("Date");
        dateLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd / MM / yyyy");
        dateChooser.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateChooser.setForeground(Color.BLACK);
        dateChooser.setBackground(Color.WHITE); // Background of the JDateChooser component

        // Set initial date to today <-- THIS LINE ALREADY DOES IT!
        dateChooser.setDate(new Date()); // Sets the current date

        JCalendar calendarPanel = dateChooser.getJCalendar();

        if (calendarPanel != null) {
            // Set the preferred size for the actual calendar pop-up panel
            calendarPanel.setPreferredSize(new Dimension(270, 260));
            calendarPanel.setMinimumSize(new Dimension(270, 260));
            calendarPanel.setMaximumSize(new Dimension(270, 260));
            calendarPanel.setBackground(Color.WHITE);
        }

        // Access and customize the internal button of JDateChooser
        // Make them final as they are accessed from inner classes (MouseAdapter)
        final JButton calendarButton;
        final JTextField dateTextField;

        JButton foundCalendarButton = null;
        JTextField foundDateTextField = null;

        for (Component comp : dateChooser.getComponents()) {
            if (comp instanceof JButton) {
                foundCalendarButton = (JButton) comp;
            } else if (comp instanceof JTextField) {
                foundDateTextField = (JTextField) comp;
            }
        }
        calendarButton = foundCalendarButton; // Assign to final variable
        dateTextField = foundDateTextField; // Assign to final variable

        if (calendarButton != null) {
            calendarButton.setPreferredSize(new Dimension(30, 30)); // Smaller square button
            calendarButton.setMinimumSize(new Dimension(30, 30));
            calendarButton.setMaximumSize(new Dimension(30, 30));
            calendarButton.setFocusPainted(false);
            calendarButton.setContentAreaFilled(false); // Allow custom paint
            calendarButton.setBorderPainted(false); // Remove default border
            calendarButton.setOpaque(false); // Crucial for custom painting
            calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            calendarButton.setBackground(new Color(240, 240, 240)); // A light gray for the button background

            // Load and scale your custom calendar icon
            ImageIcon calendarIcon = new ImageIcon(getClass().getResource("/icons/calendar.jpg"));
            if (calendarIcon.getImageLoadStatus() == MediaTracker.ERRORED || calendarIcon.getImage() == null) {
                System.err.println("Error loading /icons/calendar.jpg. Check if file exists and path is correct.");
                calendarButton.setText("📅"); // Fallback to emoji
                calendarButton.setFont(new Font("Arial", Font.PLAIN, 20));
            } else {
                Image scaledCalendar = calendarIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                ImageIcon finalCalendarIcon = new ImageIcon(scaledCalendar);
                calendarButton.setIcon(finalCalendarIcon);
                calendarButton.setText(""); // No text if using icon
            }

            // Add MouseListener for hover effects
            calendarButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    calendarButton.setBackground(new Color(220, 220, 220));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    calendarButton.setBackground(new Color(240, 240, 240)); // Reset to default
                }
            });
        }

        if (dateTextField != null) {
            // Customize the text field part of JDateChooser
            dateTextField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0)); // Add left padding to text
            dateTextField.setOpaque(false); // Make transparent so JDateChooser's background shows through
        }

        // Wrap JDateChooser in a panel to apply the RoundedBorder around the whole date
        // input area
        JPanel dateInputContainer = new JPanel(new BorderLayout());
        dateInputContainer.add(dateChooser, BorderLayout.CENTER);
        dateInputContainer.setBorder(new RoundedBorder(10)); // Apply the rounded border
        dateInputContainer.setBackground(Color.WHITE); // Ensure consistent background
        dateInputContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); // Match height
        dateInputContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateFieldPanel.add(dateLabel);
        dateFieldPanel.add(dateInputContainer); // Add the container panel

        // --- End of JCalendar Integration with Custom Button Styling ---

        // Button - exact styling from screenshot
        RoundedButton submitBtn = new RoundedButton("Add Expense", 15); // Make this button rounded too
        submitBtn.setFont(new Font("DM Sans", Font.PLAIN, 15)); // Slightly larger font for main button
        submitBtn.setBackground(new Color(40, 40, 40));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setMaximumSize(new Dimension(280, 40)); // Adjusted height to match screenshot
        submitBtn.setPreferredSize(new Dimension(280, 40));
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitBtn.setBorderPainted(false); // Remove border

        submitBtn.addActionListener(e -> {
            // Retrieve selected category
            String selectedCategory = (String) categoryCombo.getSelectedItem();

            // Handle custom category creation when "Other" is selected and user typed
            // something
            if (categoryCombo.isEditable()) {
                String customCategory = categoryCombo.getEditor().getItem().toString().trim();
                if (customCategory.isEmpty() || "Type new category...".equals(customCategory)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a category name.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                selectedCategory = customCategory;
            }

            if (selectedCategory != null && selectedCategory.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select a category.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Retrieve entered amount
            String amountText = amountField.getText();
            double amount = 0.0;
            if (amountText.equals("Please enter amount") || amountText.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter an amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Amount must be a positive number.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get the selected date from JDateChooser
            Date selectedDate = dateChooser.getDate();

            if (selectedDate == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a date.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Date validation: Check if date is within reasonable range (past 1 year) and
            // not in future
            Calendar oneYearAgo = Calendar.getInstance();
            oneYearAgo.add(Calendar.YEAR, -1);
            Date minDate = oneYearAgo.getTime();
            Date today = new Date();

            if (selectedDate.before(minDate)) {
                JOptionPane.showMessageDialog(dialog, "Please select a date within the past year.", "Date Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectedDate.after(today)) {
                JOptionPane.showMessageDialog(dialog, "Cannot select future dates.", "Date Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get description (optional)
            String description = descriptionField.getText();
            if (description.equals("Add a note...")) {
                description = ""; // Empty string if placeholder is still there
            }

            // Create and add the new expense
            com.budgetmate.models.Expense newExpense = new com.budgetmate.models.Expense(selectedCategory, amount,
                    selectedDate, com.budgetmate.models.ExpenseType.EXPENSE, description);

            // Save to database
            try {
                int expenseId = transactionDAO.saveExpense(newExpense, currentUserId);
                if (expenseId > 0) {
                    // Set the generated ID
                    newExpense.setId(expenseId);
                    newExpense.setUserId(currentUserId);

                    // Add to local list
                    expenses.add(newExpense);

                    // Refresh from database to ensure consistency
                    allTransactions = null; // Clear cache
                    loadTransactionsFromDatabase(currentUserId, true);

                    JOptionPane.showMessageDialog(dialog,
                            "Expense added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to save expense to database.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error saving expense: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return;
            }

            dialog.dispose();
            glassPane.setVisible(false);
        });

        // Add components with exact spacing from screenshot
        roundedPanel.add(titlePanel);
        roundedPanel.add(categoryPanel);
        roundedPanel.add(amountPanel);
        roundedPanel.add(dateFieldPanel);
        roundedPanel.add(descriptionPanel);
        // roundedPanel.add(Box.createVerticalGlue());
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(submitBtn);

        dialog.setContentPane(roundedPanel);
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Shows the edit expense dialog with pre-filled values from the existing
     * expense
     */
    public void showEditExpenseDialog(Expense existingExpense) {
        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);
        // Create dialog first so glassPane can reference it
        JDialog dialog = new JDialog(this, "Edit Expense", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions from screenshot
        dialog.setSize(360, 500);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke editExpenseEsc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action editExpenseEscAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(editExpenseEscAction, "ESCAPE", editExpenseEsc,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        roundedPanel.setBackground(Color.WHITE);

        // Title with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel titleLabel = new JLabel("Edit Expense");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("Arial", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Category panel
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setOpaque(false);
        categoryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JComboBox<String> categoryCombo = new JComboBox<String>() {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
            }
        };

        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("DM Sans", Font.BOLD, 13));
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        // Load expense categories dynamically from database
        try {
            TransactionDAO transactionDAO = new TransactionDAO();
            List<String> expenseCategories = transactionDAO.getCategoriesByType("expense");
            for (String category : expenseCategories) {
                categoryCombo.addItem(category);
            }
            // Always ensure "Other" is available for creating new categories
            if (!expenseCategories.contains("Other")) {
                categoryCombo.addItem("Other");
            }
        } catch (Exception e) {
            // Fallback to default categories if database fails
            categoryCombo.addItem("Food and Drinks");
            categoryCombo.addItem("Transport");
            categoryCombo.addItem("Utilities");
            categoryCombo.addItem("Shopping");
            categoryCombo.addItem("Entertainment");
            categoryCombo.addItem("Health");
            categoryCombo.addItem("Education");
            categoryCombo.addItem("Housing/Rent");
            categoryCombo.addItem("Insurance");
            categoryCombo.addItem("Other");
        }

        // Pre-select the existing category
        categoryCombo.setSelectedItem(existingExpense.getCategory());

        categoryCombo.setFont(new Font("DM Sans", Font.PLAIN, 13));
        categoryCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setEditable(false);
        categoryCombo.setMaximumRowCount(15);
        categoryCombo.setBorder(new RoundedBorder(10));

        // Add ActionListener for "Other" category selection
        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                categoryCombo.setEditable(true);
                categoryCombo.getEditor().setItem("Type new category...");
                categoryCombo.getEditor().selectAll();
                categoryCombo.requestFocus();
            } else if (categoryCombo.isEditable()) {
                categoryCombo.setEditable(false);
            }
        });

        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryCombo);

        // Enhanced Amount panel with visual validation
        EnhancedAmountField enhancedAmountField = createEnhancedAmountFieldForEdit("Amount (MMK)",
                existingExpense.getAmount());
        JPanel amountPanel = enhancedAmountField.getPanel();
        JTextField amountField = enhancedAmountField.getTextField();
        amountPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        // Description panel
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setOpaque(false);
        descriptionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel descriptionLabel = new JLabel("Description (Optional)");
        descriptionLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JTextField descriptionField = new JTextField(
                existingExpense.getDescription() != null && !existingExpense.getDescription().isEmpty()
                        ? existingExpense.getDescription()
                        : "Add a note...");
        descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionField.setForeground(
                existingExpense.getDescription() != null && !existingExpense.getDescription().isEmpty() ? Color.BLACK
                        : new Color(120, 120, 120));
        descriptionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionField.setHorizontalAlignment(JTextField.LEFT);
        descriptionField.setBorder(new RoundedBorder(10));

        // Add FocusListener to descriptionField
        descriptionField.addFocusListener(new FocusAdapter() {
            private final String PLACEHOLDER = "Add a note...";
            private final Color PLACEHOLDER_COLOR = new Color(120, 120, 120);
            private final Color TYPED_COLOR = Color.BLACK;

            @Override
            public void focusGained(FocusEvent e) {
                if (descriptionField.getText().equals(PLACEHOLDER)) {
                    descriptionField.setText("");
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (descriptionField.getText().isEmpty()) {
                    descriptionField.setText(PLACEHOLDER);
                    descriptionField.setForeground(PLACEHOLDER_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
                } else {
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }
        });

        descriptionPanel.add(descriptionLabel);
        descriptionPanel.add(descriptionField);

        // Date panel
        JPanel dateFieldPanel = new JPanel();
        dateFieldPanel.setLayout(new BoxLayout(dateFieldPanel, BoxLayout.Y_AXIS));
        dateFieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateFieldPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));
        dateFieldPanel.setBackground(Color.WHITE);

        JLabel dateLabel = new JLabel("Date");
        dateLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd / MM / yyyy");
        dateChooser.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateChooser.setForeground(Color.BLACK);
        dateChooser.setBackground(Color.WHITE);

        // Set the existing date
        dateChooser.setDate(existingExpense.getDate());

        JCalendar calendarPanel = dateChooser.getJCalendar();
        if (calendarPanel != null) {
            calendarPanel.setPreferredSize(new Dimension(270, 260));
            calendarPanel.setMinimumSize(new Dimension(270, 260));
            calendarPanel.setMaximumSize(new Dimension(270, 260));
            calendarPanel.setBackground(Color.WHITE);
        }

        // Customize calendar button
        JButton calendarButton = null;
        JTextField dateTextField = null;

        for (Component comp : dateChooser.getComponents()) {
            if (comp instanceof JButton) {
                calendarButton = (JButton) comp;
            } else if (comp instanceof JTextField) {
                dateTextField = (JTextField) comp;
            }
        }

        if (calendarButton != null) {
            calendarButton.setPreferredSize(new Dimension(30, 30));
            calendarButton.setMinimumSize(new Dimension(30, 30));
            calendarButton.setMaximumSize(new Dimension(30, 30));
            calendarButton.setFocusPainted(false);
            calendarButton.setContentAreaFilled(false);
            calendarButton.setBorderPainted(false);
            calendarButton.setOpaque(false);
            calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            calendarButton.setBackground(new Color(240, 240, 240));

            ImageIcon calendarIcon = new ImageIcon(getClass().getResource("/icons/calendar.jpg"));
            if (calendarIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image scaledCalendar = calendarIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                ImageIcon finalCalendarIcon = new ImageIcon(scaledCalendar);
                calendarButton.setIcon(finalCalendarIcon);
                calendarButton.setText("");
            } else {
                calendarButton.setText("📅");
                calendarButton.setFont(new Font("Arial", Font.PLAIN, 20));
            }

            // calendarButton.addMouseListener(new MouseAdapter() {
            // @Override
            // public void mouseEntered(MouseEvent e) {
            // calendarButton.setBackground(new Color(220, 220, 220));
            // }

            // @Override
            // public void mouseExited(MouseEvent e) {
            // calendarButton.setBackground(new Color(240, 240, 240));
            // }
            // });
        }

        if (dateTextField != null) {
            dateTextField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
            dateTextField.setOpaque(false);
        }

        JPanel dateInputContainer = new JPanel(new BorderLayout());
        dateInputContainer.add(dateChooser, BorderLayout.CENTER);
        dateInputContainer.setBorder(new RoundedBorder(10));
        dateInputContainer.setBackground(Color.WHITE);
        dateInputContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        dateInputContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateFieldPanel.add(dateLabel);
        dateFieldPanel.add(dateInputContainer);

        // Update button
        RoundedButton updateBtn = new RoundedButton("Update Expense", 15);
        updateBtn.setFont(new Font("DM Sans", Font.PLAIN, 15));
        updateBtn.setBackground(new Color(40, 40, 40));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);
        updateBtn.setMaximumSize(new Dimension(280, 40));
        updateBtn.setPreferredSize(new Dimension(280, 40));
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateBtn.setBorderPainted(false);

        updateBtn.addActionListener(e -> {
            // Validate inputs
            String selectedCategory = (String) categoryCombo.getSelectedItem();

            // Handle custom category creation when "Other" is selected and user typed
            // something
            if (categoryCombo.isEditable()) {
                String customCategory = categoryCombo.getEditor().getItem().toString().trim();
                if (customCategory.isEmpty() || "Type new category...".equals(customCategory)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a category name.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                selectedCategory = customCategory;
            }

            if (selectedCategory == null || selectedCategory.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select a category.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String amountText = amountField.getText().trim();
            double amount = 0.0;
            try {
                amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date selectedDate = dateChooser.getDate();
            if (selectedDate == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a date.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Date validation: Check if date is within reasonable range (past 1 year)
            Calendar oneYearAgo = Calendar.getInstance();
            oneYearAgo.add(Calendar.YEAR, -1);
            Date minDate = oneYearAgo.getTime();

            if (selectedDate.before(minDate)) {
                JOptionPane.showMessageDialog(dialog, "Please select a date within the past year.", "Date Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if date is in the future
            Date today = new Date();
            if (selectedDate.after(today)) {
                JOptionPane.showMessageDialog(dialog, "Cannot select future dates.", "Date Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get description (optional)
            String description = descriptionField.getText();
            if (description.equals("Add a note...")) {
                description = ""; // Empty string if placeholder is still there
            }

            // Update the existing expense
            existingExpense.setCategory(selectedCategory);
            existingExpense.setAmount(amount);
            existingExpense.setDate(selectedDate);
            existingExpense.setDescription(description);

            // Save to database
            try {
                boolean updated = transactionDAO.updateExpense(existingExpense);
                if (updated) {
                    // Refresh from database
                    allTransactions = null; // Clear cache
                    loadTransactionsFromDatabase(currentUserId, true);

                    JOptionPane.showMessageDialog(dialog,
                            "Expense updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to update expense in database.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error updating expense: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return;
            }

            dialog.dispose();
            glassPane.setVisible(false);
        });

        // Add components
        roundedPanel.add(titlePanel);
        roundedPanel.add(categoryPanel);
        roundedPanel.add(amountPanel);
        roundedPanel.add(dateFieldPanel);
        roundedPanel.add(descriptionPanel);
        // roundedPanel.add(Box.createVerticalGlue());
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(updateBtn);

        dialog.setContentPane(roundedPanel);

        // Make dialog draggable
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    /**
     * Shows the edit income dialog with pre-filled values from the existing income
     */
    public void showEditIncomeDialog(Income existingIncome) {
        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);
        // Create dialog first so glassPane can reference it
        JDialog dialog = new JDialog(this, "Edit Income", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions from screenshot
        dialog.setSize(360, 500);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke editIncomeEsc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action editIncomeEscAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(editIncomeEscAction, "ESCAPE", editIncomeEsc,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        roundedPanel.setBackground(Color.WHITE);

        // Title with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel titleLabel = new JLabel("Edit Income");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("Arial", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Category panel
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setOpaque(false);
        categoryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JComboBox<String> categoryCombo = new JComboBox<String>() {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
            }
        };

        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("DM Sans", Font.BOLD, 13));
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        // Load income categories dynamically from database
        try {
            TransactionDAO transactionDAO = new TransactionDAO();
            List<String> incomeCategories = transactionDAO.getCategoriesByType("income");
            for (String category : incomeCategories) {
                categoryCombo.addItem(category);
            }
            // Always ensure "Other" is available for creating new categories
            if (!incomeCategories.contains("Other")) {
                categoryCombo.addItem("Other");
            }
        } catch (Exception e) {
            // Fallback to default categories if database fails
            categoryCombo.addItem("Salary");
            categoryCombo.addItem("Freelance");
            categoryCombo.addItem("Investments");
            categoryCombo.addItem("Business Income");
            categoryCombo.addItem("Bonus");
            categoryCombo.addItem("Other");
        }

        // Pre-select the existing category
        categoryCombo.setSelectedItem(existingIncome.getCategory());

        categoryCombo.setFont(new Font("DM Sans", Font.PLAIN, 13));
        categoryCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setEditable(false);
        categoryCombo.setMaximumRowCount(15);
        categoryCombo.setBorder(new RoundedBorder(10));

        // Add ActionListener for "Other" category selection
        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                categoryCombo.setEditable(true);
                categoryCombo.getEditor().setItem("Type new category...");
                categoryCombo.getEditor().selectAll();
                categoryCombo.requestFocus();
            } else if (categoryCombo.isEditable()) {
                categoryCombo.setEditable(false);
            }
        });

        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryCombo);

        // Enhanced Amount panel with visual validation
        EnhancedAmountField enhancedAmountField = createEnhancedAmountFieldForEdit("Amount (MMK)",
                existingIncome.getAmount());
        JPanel amountPanel = enhancedAmountField.getPanel();
        JTextField amountField = enhancedAmountField.getTextField();
        amountPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        // Description panel
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setOpaque(false);
        descriptionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel descriptionLabel = new JLabel("Description (Optional)");
        descriptionLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JTextField descriptionField = new JTextField(
                existingIncome.getDescription() != null && !existingIncome.getDescription().isEmpty()
                        ? existingIncome.getDescription()
                        : "Add a note...");
        descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionField.setForeground(
                existingIncome.getDescription() != null && !existingIncome.getDescription().isEmpty() ? Color.BLACK
                        : new Color(120, 120, 120));
        descriptionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionField.setHorizontalAlignment(JTextField.LEFT);
        descriptionField.setBorder(new RoundedBorder(10));

        // Add FocusListener to descriptionField
        descriptionField.addFocusListener(new FocusAdapter() {
            private final String PLACEHOLDER = "Add a note...";
            private final Color PLACEHOLDER_COLOR = new Color(120, 120, 120);
            private final Color TYPED_COLOR = Color.BLACK;

            @Override
            public void focusGained(FocusEvent e) {
                if (descriptionField.getText().equals(PLACEHOLDER)) {
                    descriptionField.setText("");
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (descriptionField.getText().isEmpty()) {
                    descriptionField.setText(PLACEHOLDER);
                    descriptionField.setForeground(PLACEHOLDER_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
                } else {
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }
        });

        descriptionPanel.add(descriptionLabel);
        descriptionPanel.add(descriptionField);

        // Date panel
        JPanel dateFieldPanel = new JPanel();
        dateFieldPanel.setLayout(new BoxLayout(dateFieldPanel, BoxLayout.Y_AXIS));
        dateFieldPanel.setBackground(Color.WHITE);
        dateFieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateFieldPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel dateLabel = new JLabel("Date");
        dateLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd / MM / yyyy");
        dateChooser.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateChooser.setForeground(Color.BLACK);
        dateChooser.setBackground(Color.WHITE);

        // Set the existing date
        dateChooser.setDate(existingIncome.getDate());

        JCalendar calendarPanel = dateChooser.getJCalendar();
        if (calendarPanel != null) {
            calendarPanel.setPreferredSize(new Dimension(270, 260));
            calendarPanel.setMinimumSize(new Dimension(270, 260));
            calendarPanel.setMaximumSize(new Dimension(270, 260));
            calendarPanel.setBackground(Color.WHITE);
        }

        // Customize calendar button
        final JButton calendarButton;
        final JTextField dateTextField;

        JButton foundCalendarButton = null;
        JTextField foundDateTextField = null;
        for (Component comp : dateChooser.getComponents()) {
            if (comp instanceof JButton) {
                foundCalendarButton = (JButton) comp;
            } else if (comp instanceof JTextField) {
                foundDateTextField = (JTextField) comp;
            }
        }

        calendarButton = foundCalendarButton;
        dateTextField = foundDateTextField;

        if (calendarButton != null) {
            calendarButton.setPreferredSize(new Dimension(30, 30));
            calendarButton.setMinimumSize(new Dimension(30, 30));
            calendarButton.setMaximumSize(new Dimension(30, 30));
            calendarButton.setFocusPainted(false);
            calendarButton.setContentAreaFilled(false);
            calendarButton.setBorderPainted(false);
            calendarButton.setOpaque(false);
            calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            calendarButton.setBackground(new Color(240, 240, 240));

            ImageIcon calendarIcon = new ImageIcon(getClass().getResource("/icons/calendar.jpg"));
            if (calendarIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image scaledCalendar = calendarIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                ImageIcon finalCalendarIcon = new ImageIcon(scaledCalendar);
                calendarButton.setIcon(finalCalendarIcon);
                calendarButton.setText("");
            } else {
                calendarButton.setText("📅");
                calendarButton.setFont(new Font("Arial", Font.PLAIN, 20));
            }

            calendarButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    calendarButton.setBackground(new Color(220, 220, 220));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    calendarButton.setBackground(new Color(240, 240, 240));
                }
            });
        }

        if (dateTextField != null) {
            dateTextField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
            dateTextField.setOpaque(false);
        }

        JPanel dateInputContainer = new JPanel(new BorderLayout());
        dateInputContainer.add(dateChooser, BorderLayout.CENTER);
        dateInputContainer.setBorder(new RoundedBorder(10));
        dateInputContainer.setBackground(Color.WHITE);
        dateInputContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        dateInputContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateFieldPanel.add(dateLabel);
        dateFieldPanel.add(dateInputContainer);

        // Update button
        RoundedButton updateBtn = new RoundedButton("Update Income", 15);
        updateBtn.setFont(new Font("DM Sans", Font.PLAIN, 15));
        updateBtn.setBackground(new Color(40, 40, 40));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);
        updateBtn.setMaximumSize(new Dimension(280, 40));
        updateBtn.setPreferredSize(new Dimension(280, 40));
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateBtn.setBorderPainted(false);

        updateBtn.addActionListener(e -> {
            // Validate inputs
            String selectedCategory = (String) categoryCombo.getSelectedItem();

            // Handle custom category creation when "Other" is selected and user typed
            // something
            if (categoryCombo.isEditable()) {
                String customCategory = categoryCombo.getEditor().getItem().toString().trim();
                if (customCategory.isEmpty() || "Type new category...".equals(customCategory)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a category name.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                selectedCategory = customCategory;
            }

            if (selectedCategory == null || selectedCategory.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select a category.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String amountText = amountField.getText().trim();
            double amount = 0.0;
            try {
                amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date selectedDate = dateChooser.getDate();
            if (selectedDate == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a date.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Use flexible income date validation
            if (!validateIncomeDate(selectedDate, dialog)) {
                return;
            }

            // Get description (optional)
            String description = descriptionField.getText();
            if (description.equals("Add a note...")) {
                description = ""; // Empty string if placeholder is still there
            }

            // Update the existing income
            existingIncome.setCategory(selectedCategory);
            existingIncome.setAmount(amount);
            existingIncome.setDate(selectedDate);
            existingIncome.setDescription(description);

            // Save to database
            try {
                boolean updated = transactionDAO.updateIncome(existingIncome);
                if (updated) {
                    // Refresh from database
                    allTransactions = null; // Clear cache
                    loadTransactionsFromDatabase(currentUserId, false); // Not from expense action

                    JOptionPane.showMessageDialog(dialog,
                            "Income updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to update income in database.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error updating income: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return;
            }

            dialog.dispose();
            glassPane.setVisible(false);
        });

        // Add components
        roundedPanel.add(titlePanel);
        roundedPanel.add(categoryPanel);
        roundedPanel.add(amountPanel);
        roundedPanel.add(dateFieldPanel);
        roundedPanel.add(descriptionPanel);
        // roundedPanel.add(Box.createVerticalGlue());
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(updateBtn);

        dialog.setContentPane(roundedPanel);

        // Make dialog draggable
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    private void showAddIncomeDialog() {
        // Glass pane for dimming background
        JPanel glassPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create(); // Create a copy
                g2d.setColor(new Color(0, 0, 0, 120)); // Semi-transparent black
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose(); // Dispose the copy
            }
        };
        glassPane.setOpaque(false);
        // Create dialog first so glassPane can reference it
        JDialog dialog = new JDialog(this, "Add Income", false); // Modeless for click-outside-to-close
        glassPane.addMouseListener(new MouseAdapter() { // Click outside to close
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions from screenshot
        dialog.setSize(360, 500); // Increased height to accommodate taller input fields
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(this); // Center relative to the main frame
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false); // Hide glass pane when dialog is closed
            }
        });

        // Close on ESC key
        KeyStroke incomeEsc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action incomeEscAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(
                incomeEscAction,
                "ESCAPE",
                incomeEsc,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel with exact padding from screenshot
        RoundedPanel roundedPanel = new RoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding inside the dialog
        roundedPanel.setBackground(Color.WHITE);

        // Title with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel titleLabel = new JLabel("Add Income");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("Arial", Font.BOLD, 24));
        closeButton.setForeground(new Color(120, 120, 120));
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });
        titlePanel.add(closeButton, BorderLayout.EAST);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Category panel
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setOpaque(false); // Transparent
        categoryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE)); // Max width for content

        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JComboBox<String> categoryCombo = new JComboBox<String>() {
            @Override
            public void paint(Graphics g) {
                // Let the RoundedBorder handle the border painting
                super.paint(g);
            }
        };

        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected,
                        cellHasFocus);

                if (index == -1) { // This is the currently selected item in the JComboBox itself
                    if (value == null || ((String) value).isEmpty()) { // If nothing is selected yet (initial state or
                        // placeholder)
                        setText("Please select category");
                        setFont(new Font("DM Sans", Font.PLAIN, 13)); // Non-bold for placeholder
                        setForeground(new Color(120, 120, 120)); // Gray placeholder text
                    } else { // An actual category is selected
                        setText(value.toString());
                        setFont(new Font("DM Sans", Font.BOLD, 13));
                        setForeground(Color.BLACK);
                    }
                } else { // This is for items in the dropdown list (index >= 0)
                    setFont(new Font("DM Sans", Font.BOLD, 13));
                    setForeground(Color.BLACK);
                }

                if (isSelected) {
                    setBackground(list.getSelectionBackground());
                } else {
                    setBackground(list.getBackground());
                }

                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10)); // Consistent padding for all items
                return this;
            }
        });

        // Add empty item first to show placeholder text
        categoryCombo.addItem(""); // Empty string for the placeholder

        // Load income categories dynamically from database
        try {
            TransactionDAO transactionDAO = new TransactionDAO();
            List<String> incomeCategories = transactionDAO.getCategoriesByType("income");
            for (String category : incomeCategories) {
                categoryCombo.addItem(category);
            }
            // Always ensure "Other" is available for creating new categories
            if (!incomeCategories.contains("Other")) {
                categoryCombo.addItem("Other");
            }
        } catch (Exception e) {
            // Fallback to default categories if database fails
            categoryCombo.addItem("Salary");
            categoryCombo.addItem("Freelance");
            categoryCombo.addItem("Investments");
            categoryCombo.addItem("Business Income");
            categoryCombo.addItem("Bonus");
            categoryCombo.addItem("Other");
        }

        categoryCombo.setFont(new Font("DM Sans", Font.PLAIN, 13));
        categoryCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setEditable(false); // Not editable
        categoryCombo.setMaximumRowCount(15);

        // Set initial border (rounded border)
        categoryCombo.setBorder(new RoundedBorder(10)); // Apply RoundedBorder to the JComboBox

        // Add ActionListener for "Other" category selection
        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Other".equals(selected)) {
                categoryCombo.setEditable(true);
                categoryCombo.getEditor().setItem("Type new category...");
                categoryCombo.getEditor().selectAll();
                categoryCombo.requestFocus();
            } else if (categoryCombo.isEditable()) {
                categoryCombo.setEditable(false);
            }
        });

        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryCombo);

        // Enhanced Amount panel with visual validation
        EnhancedAmountField enhancedAmountField = createEnhancedAmountFieldForAdd("Amount (MMK)",
                "Please enter amount");
        JPanel amountPanel = enhancedAmountField.getPanel();
        JTextField amountField = enhancedAmountField.getTextField();
        amountPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        // Description panel
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setOpaque(false);
        descriptionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel descriptionLabel = new JLabel("Description (Optional)");
        descriptionLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JTextField descriptionField = new JTextField("Add a note...");
        descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
        descriptionField.setForeground(new Color(120, 120, 120));
        descriptionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        descriptionField.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionField.setHorizontalAlignment(JTextField.LEFT);
        descriptionField.setBorder(new RoundedBorder(10));

        // Add FocusListener to descriptionField
        descriptionField.addFocusListener(new FocusAdapter() {
            private final String PLACEHOLDER = "Add a note...";
            private final Color PLACEHOLDER_COLOR = new Color(120, 120, 120);
            private final Color TYPED_COLOR = Color.BLACK;

            @Override
            public void focusGained(FocusEvent e) {
                if (descriptionField.getText().equals(PLACEHOLDER)) {
                    descriptionField.setText("");
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (descriptionField.getText().isEmpty()) {
                    descriptionField.setText(PLACEHOLDER);
                    descriptionField.setForeground(PLACEHOLDER_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.PLAIN, 13));
                } else {
                    descriptionField.setForeground(TYPED_COLOR);
                    descriptionField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }
        });

        descriptionPanel.add(descriptionLabel);
        descriptionPanel.add(descriptionField);

        // --- ADD INCOME - Start of JCalendar Integration with Custom Button Styling
        // ---
        JPanel dateFieldPanel = new JPanel();
        dateFieldPanel.setLayout(new BoxLayout(dateFieldPanel, BoxLayout.Y_AXIS));
        dateFieldPanel.setOpaque(false);
        dateFieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateFieldPanel.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));

        JLabel dateLabel = new JLabel("Date");
        dateLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0)); // Padding below label

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd / MM / yyyy");
        dateChooser.setFont(new Font("DM Sans", Font.BOLD, 13));
        dateChooser.setForeground(Color.BLACK);
        dateChooser.setBackground(Color.WHITE); // Background of the JDateChooser component

        // Set initial date to today <-- THIS LINE ALREADY DOES IT!
        dateChooser.setDate(new Date()); // Sets the current date

        JCalendar calendarPanel = dateChooser.getJCalendar();

        if (calendarPanel != null) {
            // Set the preferred size for the actual calendar pop-up panel
            calendarPanel.setPreferredSize(new Dimension(270, 260));
            calendarPanel.setMinimumSize(new Dimension(270, 260));
            calendarPanel.setMaximumSize(new Dimension(270, 260));
            calendarPanel.setBackground(Color.WHITE);
        }

        // Access and customize the internal button of JDateChooser
        // Make them final as they are accessed from inner classes (MouseAdapter)
        final JButton calendarButton;
        final JTextField dateTextField;

        JButton foundCalendarButton = null;
        JTextField foundDateTextField = null;

        for (Component comp : dateChooser.getComponents()) {
            if (comp instanceof JButton) {
                foundCalendarButton = (JButton) comp;
            } else if (comp instanceof JTextField) {
                foundDateTextField = (JTextField) comp;
            }
        }
        calendarButton = foundCalendarButton; // Assign to final variable
        dateTextField = foundDateTextField; // Assign to final variable

        if (calendarButton != null) {
            calendarButton.setPreferredSize(new Dimension(30, 30)); // Smaller square button
            calendarButton.setMinimumSize(new Dimension(30, 30));
            calendarButton.setMaximumSize(new Dimension(30, 30));
            calendarButton.setFocusPainted(false);
            calendarButton.setContentAreaFilled(false); // Allow custom paint
            calendarButton.setBorderPainted(false); // Remove default border
            calendarButton.setOpaque(false); // Crucial for custom painting
            calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            calendarButton.setBackground(new Color(240, 240, 240)); // A light gray for the button background

            // Load and scale your custom calendar icon
            ImageIcon calendarIcon = new ImageIcon(getClass().getResource("/icons/calendar.jpg"));
            if (calendarIcon.getImageLoadStatus() == MediaTracker.ERRORED || calendarIcon.getImage() == null) {
                System.err.println("Error loading /icons/calendar.jpg. Check if file exists and path is correct.");
                calendarButton.setText("📅"); // Fallback to emoji
                calendarButton.setFont(new Font("Arial", Font.PLAIN, 20));
            } else {
                Image scaledCalendar = calendarIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                ImageIcon finalCalendarIcon = new ImageIcon(scaledCalendar);
                calendarButton.setIcon(finalCalendarIcon);
                calendarButton.setText(""); // No text if using icon
            }

            // Add MouseListener for hover effects
            calendarButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    calendarButton.setBackground(new Color(220, 220, 220));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    calendarButton.setBackground(new Color(240, 240, 240)); // Reset to default
                }
            });
        }

        if (dateTextField != null) {
            // Customize the text field part of JDateChooser
            dateTextField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0)); // Add left padding to text
            dateTextField.setOpaque(false); // Make transparent so JDateChooser's background shows through
        }

        // Wrap JDateChooser in a panel to apply the RoundedBorder around the whole date
        // input area
        JPanel dateInputContainer = new JPanel(new BorderLayout());
        dateInputContainer.add(dateChooser, BorderLayout.CENTER);
        dateInputContainer.setBorder(new RoundedBorder(10)); // Apply the rounded border
        dateInputContainer.setBackground(Color.WHITE); // Ensure consistent background
        dateInputContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); // Match height
        dateInputContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateFieldPanel.add(dateLabel);
        dateFieldPanel.add(dateInputContainer); // Add the container panel

        // --- End of JCalendar Integration with Custom Button Styling ---

        // Button - exact styling from screenshot
        RoundedButton submitBtn = new RoundedButton("Add Income", 15); // Make this button rounded too
        submitBtn.setFont(new Font("DM Sans", Font.PLAIN, 15)); // Slightly larger font for main button
        submitBtn.setBackground(new Color(40, 40, 40));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setMaximumSize(new Dimension(280, 40)); // Adjusted height to match screenshot
        submitBtn.setPreferredSize(new Dimension(280, 40));
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitBtn.setBorderPainted(false); // Remove border

        submitBtn.addActionListener(e -> {
            // Retrieve selected category
            String selectedCategory = (String) categoryCombo.getSelectedItem();

            // Handle custom category creation when "Other" is selected and user typed
            // something
            if (categoryCombo.isEditable()) {
                String customCategory = categoryCombo.getEditor().getItem().toString().trim();
                if (customCategory.isEmpty() || "Type new category...".equals(customCategory)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a category name.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                selectedCategory = customCategory;
            }

            if (selectedCategory != null && selectedCategory.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select a category.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Retrieve entered amount
            String amountText = amountField.getText();
            double amount = 0.0;
            if (amountText.equals("Please enter amount") || amountText.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter an amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Amount must be a positive number.", "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get the selected date from JDateChooser
            Date selectedDate = dateChooser.getDate();

            // Use flexible income date validation
            if (!validateIncomeDate(selectedDate, dialog)) {
                return;
            }

            // Get description (optional)
            String description = descriptionField.getText();
            if (description.equals("Add a note...")) {
                description = ""; // Empty string if placeholder is still there
            }

            // Create and add the new income
            com.budgetmate.models.Income newIncome = new com.budgetmate.models.Income(selectedCategory, amount,
                    selectedDate, description);

            // Save to database
            try {
                int incomeId = transactionDAO.saveIncome(newIncome, currentUserId);
                if (incomeId > 0) {
                    // Set the generated ID
                    newIncome.setId(incomeId);
                    newIncome.setUserId(currentUserId);

                    // Add to local list
                    incomes.add(newIncome);

                    // Refresh from database to ensure consistency
                    allTransactions = null; // Clear cache
                    loadTransactionsFromDatabase(currentUserId, false); // Not from expense action

                    JOptionPane.showMessageDialog(dialog,
                            "Income added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to save income to database.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error saving income: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                return;
            }

            dialog.dispose();
            glassPane.setVisible(false);
        });

        // Add components with exact spacing from screenshot
        roundedPanel.add(titlePanel);
        roundedPanel.add(categoryPanel);
        roundedPanel.add(amountPanel);
        roundedPanel.add(dateFieldPanel);
        // roundedPanel.add(Box.createVerticalGlue());
        // roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(descriptionPanel);
        roundedPanel.add(Box.createVerticalStrut(20));
        roundedPanel.add(submitBtn);

        dialog.setContentPane(roundedPanel);
        final Point[] offset = new Point[1];
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        roundedPanel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (offset[0] != null) {
                    Point location = dialog.getLocation();
                    dialog.setLocation(location.x + e.getX() - offset[0].x,
                            location.y + e.getY() - offset[0].y);
                }
            }
        });

        dialog.setVisible(true);
    }

    private JTable createTransactionTable() {
        try {
            String[] columnNames = { "Type", "Category", "Description", "Amount (MMK)", "Date", "Actions" };

            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 5; // Only Actions column is editable
                }

                @Override
                public Class<?> getColumnClass(int column) {
                    return column == 5 ? JPanel.class : Object.class;
                }
            };

            // Get all transactions in proper chronological order (newest first)
            String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();
            List<Transaction> allTransactions = getTransactionsForMonth(monthToUse);

            for (Transaction transaction : allTransactions) {
                try {
                    String type = (transaction instanceof Expense) ? "Expense" : "Income";
                    String category = transaction.getCategory();
                    String description = transaction.getDescription() != null && !transaction.getDescription().isEmpty()
                            ? transaction.getDescription()
                            : "-";
                    String amount = formatCurrency(transaction.getAmount());
                    String date = new SimpleDateFormat("dd/MM/yyyy").format(transaction.getDate());

                    // Check if the Actions column is the correct type before adding it
                    if (model.getColumnClass(5) == JPanel.class) {
                        model.addRow(
                                new Object[] { type, category, description, amount, date,
                                        createActionButtons(transaction) });
                    } else {
                        model.addRow(new Object[] { type, category, description, amount, date });
                    }
                } catch (Exception e) {
                    System.err.println("Error processing transaction: " + e.getMessage());
                    e.printStackTrace();
                    // Add error row
                    model.addRow(new Object[] { "Error", "Error", "Error", "Error", "Error", "Error" });
                }
            }

            JTable table = new JTable(model) {
                @Override
                public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                    Component c = super.prepareRenderer(renderer, row, column);

                    if (!isRowSelected(row)) {
                        c.setBackground(Color.WHITE); // All data rows have white background
                    } else {
                        c.setBackground(new Color(245, 245, 255)); // Selected row background
                    }

                    if (column == 0) {
                        // Type column - show only icon, no text
                        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                        panel.setOpaque(true);
                        panel.setBackground(c.getBackground());
                        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 0)); // Top padding to move down,
                                                                                        // left
                                                                                        // padding to align with header

                        String typeValue = (String) getValueAt(row, 0);
                        ImageIcon icon = null;

                        if ("Income".equals(typeValue)) {
                            icon = ImageUtils.loadHighResIcon("/icons/income_indicator.png", 35, 35);
                        } else if ("Expense".equals(typeValue)) {
                            icon = ImageUtils.loadHighResIcon("/icons/expense_indicator.png", 35, 35);
                        }

                        if (icon != null) {
                            JLabel iconLabel = new JLabel(icon);
                            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
                            panel.add(iconLabel);
                        }
                        return panel;
                    }
                    return c;
                }
            };

            table.setRowHeight(50);
            table.setFont(new Font("DM Sans", Font.PLAIN, 14));
            table.setSelectionBackground(new Color(0, 0, 0, 0));
            table.setSelectionForeground(Color.BLACK);
            table.setRowSelectionAllowed(true);

            // Add mouse listener to handle button clicks in the Actions column
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int row = table.rowAtPoint(e.getPoint());
                    int col = table.columnAtPoint(e.getPoint());

                    if (row >= 0 && col == 5) { // Actions column
                        Object value = table.getValueAt(row, col);
                        if (value instanceof JPanel) {
                            JPanel panel = (JPanel) value;
                            // Calculate relative position within the panel
                            Rectangle cellRect = table.getCellRect(row, col, false);
                            Point relativePoint = new Point(
                                    e.getPoint().x - cellRect.x,
                                    e.getPoint().y - cellRect.y);

                            // Try to find the button by iterating through components
                            Component clickedComponent = null;
                            for (Component comp : panel.getComponents()) {
                                if (comp instanceof JButton) {
                                    Rectangle buttonBounds = comp.getBounds();
                                    if (buttonBounds.contains(relativePoint)) {
                                        clickedComponent = comp;
                                        break;
                                    }
                                }
                            }

                            if (clickedComponent instanceof JButton) {
                                JButton button = (JButton) clickedComponent;
                                // Use SwingUtilities.invokeLater to ensure proper event handling
                                SwingUtilities.invokeLater(() -> button.doClick());
                            }
                        }

                    }
                }
            });

            JTableHeader header = table.getTableHeader();
            header.setFont(new Font("DM Sans", Font.BOLD, 14));
            header.setBackground(new Color(245, 245, 245));
            header.setForeground(Color.BLACK);
            header.setReorderingAllowed(false);
            header.setResizingAllowed(false);
            header.setPreferredSize(new Dimension(header.getWidth(), 50));

            DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                            column);
                    label.setBackground(new Color(245, 245, 245));
                    label.setForeground(Color.BLACK);
                    label.setFont(new Font("DM Sans", Font.BOLD, 14));

                    if (column == 0) {
                        // Type column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    } else if (column == 1) {
                        // Category column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        // label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    } else if (column == 2) {
                        // Description column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        // label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    } else if (column == 3) {
                        // Amount column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        // label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    } else if (column == 4) {
                        // Date column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        // label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    } else if (column == 5) {
                        // Actions column header - left aligned
                        label.setHorizontalAlignment(SwingConstants.LEFT);
                        label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    }
                    return label;
                }
            };

            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            }

            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));

            // Create custom cell renderers for proper alignment
            DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
            leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
            leftRenderer.setVerticalAlignment(SwingConstants.CENTER);
            leftRenderer.setFont(new Font("DM Sans", Font.PLAIN, 14));
            leftRenderer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
            centerRenderer.setVerticalAlignment(SwingConstants.CENTER);
            centerRenderer.setFont(new Font("DM Sans", Font.PLAIN, 14));
            centerRenderer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

            DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
            rightRenderer.setHorizontalAlignment(SwingConstants.LEFT);
            rightRenderer.setVerticalAlignment(SwingConstants.CENTER);
            rightRenderer.setFont(new Font("DM Sans", Font.PLAIN, 14));
            rightRenderer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

            for (int i = 0; i < table.getColumnCount(); i++) {
                TableColumn column = table.getColumnModel().getColumn(i);
                if (i == 0) {
                    // Type column - left aligned with top padding
                    DefaultTableCellRenderer typeRenderer = new DefaultTableCellRenderer();
                    typeRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                    typeRenderer.setVerticalAlignment(SwingConstants.CENTER);
                    typeRenderer.setFont(new Font("DM Sans", Font.PLAIN, 14));
                    typeRenderer.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 0)); // Top padding to move down
                    column.setCellRenderer(typeRenderer);
                } else if (i == 1) {
                    // Category column - left aligned
                    column.setCellRenderer(leftRenderer);
                } else if (i == 2) {
                    // Description column - left aligned
                    column.setCellRenderer(leftRenderer);
                } else if (i == 3) {
                    // Amount column - left aligned
                    column.setCellRenderer(leftRenderer);
                } else if (i == 4) {
                    // Date column - left aligned
                    column.setCellRenderer(leftRenderer);
                }
                // Column 5 (Actions) has its own custom renderer
            }

            table.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JPanel panel = (JPanel) value;
                    if (!isSelected) {
                        panel.setBackground(Color.WHITE); // All data rows have white background
                    } else {
                        panel.setBackground(new Color(245, 245, 255)); // Selected row background
                    }
                    // Center aligned, left padding only - no top padding
                    panel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                    return panel;
                }
            });

            // Calculate responsive column widths based on available space
            int totalWidth = getWidth() - 250; // Account for sidebar and margins
            int minTotalWidth = 800 - 250; // Minimum width for responsive design
            int effectiveWidth = Math.max(totalWidth, minTotalWidth);

            // Set minimum and preferred widths for responsive design
            table.getColumnModel().getColumn(0).setPreferredWidth(80); // Type column - icon only
            table.getColumnModel().getColumn(0).setMinWidth(60);

            table.getColumnModel().getColumn(1).setPreferredWidth(Math.max(120, effectiveWidth * 20 / 100)); // Category
                                                                                                             // column
            table.getColumnModel().getColumn(1).setMinWidth(120);

            table.getColumnModel().getColumn(2).setPreferredWidth(Math.max(150, effectiveWidth * 30 / 100)); // Description
                                                                                                             // column
            table.getColumnModel().getColumn(2).setMinWidth(150);

            table.getColumnModel().getColumn(3).setPreferredWidth(Math.max(100, effectiveWidth * 20 / 100)); // Amount
                                                                                                             // column
            table.getColumnModel().getColumn(3).setMinWidth(100);

            table.getColumnModel().getColumn(4).setPreferredWidth(Math.max(80, effectiveWidth * 15 / 100)); // Date
                                                                                                            // column
            table.getColumnModel().getColumn(4).setMinWidth(80);

            table.getColumnModel().getColumn(5).setPreferredWidth(Math.max(70, effectiveWidth * 15 / 100)); // Actions
                                                                                                            // column
            table.getColumnModel().getColumn(5).setMinWidth(70);

            return table;
        } catch (Exception e) {
            System.err.println("Error creating transaction table: " + e.getMessage());
            e.printStackTrace();

            // Return a simple table with error message
            String[] columnNames = { "Error" };
            DefaultTableModel errorModel = new DefaultTableModel(columnNames, 0);
            errorModel.addRow(new Object[] { "Error loading transactions: " + e.getMessage() });

            JTable errorTable = new JTable(errorModel);
            errorTable.setRowHeight(50);
            errorTable.setFont(new Font("DM Sans", Font.PLAIN, 14));
            return errorTable;
        }
    }

    /**
     * Updates the column widths of the transaction table for responsive design
     */
    private void updateTableColumnWidths() {
        try {
            // Find the transaction table in the current view
            Component[] components = mainContentPanel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) comp;
                    Component view = scrollPane.getViewport().getView();
                    if (view instanceof JTable) {
                        JTable table = (JTable) view;
                        if (table.getColumnCount() >= 6) { // Transaction table has 6 columns
                            // Calculate responsive column widths based on available space
                            int totalWidth = getWidth() - 250; // Account for sidebar and margins

                            // Update column widths dynamically with minimum constraints
                            int minTotalWidth = 800 - 250; // Minimum width for responsive design
                            int effectiveWidth = Math.max(totalWidth, minTotalWidth);

                            table.getColumnModel().getColumn(0).setPreferredWidth(80); // Type column
                            table.getColumnModel().getColumn(1)
                                    .setPreferredWidth(Math.max(120, effectiveWidth * 20 / 100)); // Category
                            table.getColumnModel().getColumn(2)
                                    .setPreferredWidth(Math.max(150, effectiveWidth * 30 / 100)); // Description
                            table.getColumnModel().getColumn(3)
                                    .setPreferredWidth(Math.max(100, effectiveWidth * 20 / 100)); // Amount
                            table.getColumnModel().getColumn(4)
                                    .setPreferredWidth(Math.max(80, effectiveWidth * 15 / 100)); // Date
                            table.getColumnModel().getColumn(5)
                                    .setPreferredWidth(Math.max(70, effectiveWidth * 15 / 100)); // Actions

                            // Force table to update layout
                            table.revalidate();
                            table.repaint();
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silently handle errors to avoid disrupting the UI
            System.err.println("Error updating table column widths: " + e.getMessage());
        }
    }

    /**
     * Filters the transaction table based on the selected type filter
     */
    private void filterTransactionTable(JComboBox<String> typeFilter, JComboBox<String> categoryFilter,
            JTextField searchField, JTable transactionTable) {
        String selectedType = (String) typeFilter.getSelectedItem();
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        DefaultTableModel model = (DefaultTableModel) transactionTable.getModel();

        // Clear the current table data
        model.setRowCount(0);

        // Get transactions based on filter type and current month
        List<Transaction> allTransactions = new ArrayList<>();
        String monthToUse = currentSelectedMonth != null ? currentSelectedMonth : getCurrentMonth();

        if ("All Types".equals(selectedType)) {
            // Show all transactions for current month
            allTransactions = getTransactionsForMonth(monthToUse);
        } else if ("Income".equals(selectedType)) {
            // Show only income transactions for current month
            allTransactions = getTransactionsForMonth(monthToUse).stream()
                    .filter(transaction -> transaction instanceof Income)
                    .collect(java.util.stream.Collectors.toList());
        } else if ("Expense".equals(selectedType)) {
            // Show only expense transactions for current month
            allTransactions = getTransactionsForMonth(monthToUse).stream()
                    .filter(transaction -> transaction instanceof Expense)
                    .collect(java.util.stream.Collectors.toList());
        }

        // Apply category filter if not "All Categories"
        if (!"All Categories".equals(selectedCategory)) {
            allTransactions = allTransactions.stream()
                    .filter(transaction -> selectedCategory.equals(transaction.getCategory()))
                    .collect(Collectors.toList());
        }

        // Apply search filter if search field has text (and not placeholder)
        String searchText = searchField.getText();
        if (searchText != null && !searchText.isEmpty() && !searchText.equals(SEARCH_PLACEHOLDER)) {
            final String searchLower = searchText.toLowerCase().trim();
            allTransactions = allTransactions.stream()
                    .filter(transaction -> {
                        // Search in category (case-insensitive)
                        boolean categoryMatch = transaction.getCategory() != null &&
                                transaction.getCategory().toLowerCase().contains(searchLower);

                        // Search in description (case-insensitive)
                        boolean descriptionMatch = transaction.getDescription() != null &&
                                transaction.getDescription().toLowerCase().contains(searchLower);

                        return categoryMatch || descriptionMatch;
                    })
                    .collect(Collectors.toList());
        }

        // Add filtered transactions to the table
        for (Transaction transaction : allTransactions) {
            String type = (transaction instanceof Expense) ? "Expense" : "Income";
            String category = transaction.getCategory();
            String description = transaction.getDescription() != null && !transaction.getDescription().isEmpty()
                    ? transaction.getDescription()
                    : "-";
            String amount = formatCurrency(transaction.getAmount());
            String date = new SimpleDateFormat("dd/MM/yyyy").format(transaction.getDate());

            // Check if the Actions column is the correct type before adding it
            if (model.getColumnClass(5) == JPanel.class) {
                model.addRow(
                        new Object[] { type, category, description, amount, date, createActionButtons(transaction) });
            } else {
                model.addRow(new Object[] { type, category, description, amount, date });
            }
        }
    }

    private JPanel createActionButtons(Transaction transaction) {
        // Use BoxLayout for more compact arrangement in minimum view
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0)); // Minimal padding for minimum view

        // Ensure the panel is centered vertically within the row
        panel.setAlignmentY(Component.CENTER_ALIGNMENT);

        // Make sure the panel can receive mouse events
        panel.setFocusable(false);
        panel.setRequestFocusEnabled(false);
        panel.setOpaque(true);

        JButton editBtn = new JButton();
        // Responsive icon size based on available space
        int iconSize = Math.max(16, Math.min(20, getWidth() / 50)); // Scale icon size based on screen width
        editBtn.setIcon(ImageUtils.loadHighResIcon("/icons/edit.png", iconSize, iconSize));
        editBtn.setBorderPainted(false);
        editBtn.setContentAreaFilled(false);
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editBtn.setFocusPainted(false);
        editBtn.setMargin(new Insets(0, 0, 0, 0));
        editBtn.setFocusable(false); // Prevent focus issues in table
        editBtn.setRequestFocusEnabled(false);
        editBtn.setOpaque(false);

        // Edit button action - opens edit dialog with existing values
        editBtn.addActionListener(e -> {
            if (transaction instanceof Expense) {
                showEditExpenseDialog((Expense) transaction);
            } else if (transaction instanceof Income) {
                showEditIncomeDialog((Income) transaction);
            }
        });

        // Add hover effects for better user experience
        editBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                editBtn.setBackground(new Color(200, 200, 255)); // Light blue on hover
                editBtn.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                editBtn.setBackground(null);
                editBtn.setOpaque(false);
            }
        });

        // Set preferred size for better touch interaction in minimum view
        editBtn.setPreferredSize(new Dimension(iconSize + 8, iconSize + 8));
        editBtn.setAlignmentY(Component.CENTER_ALIGNMENT);

        JButton deleteBtn = new JButton();
        // Use same responsive icon size as edit button
        deleteBtn.setIcon(ImageUtils.loadHighResIcon("/icons/delete.png", iconSize, iconSize));
        deleteBtn.setBorderPainted(false);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.setFocusPainted(false);
        deleteBtn.setMargin(new Insets(0, 0, 0, 0));
        deleteBtn.setFocusable(false); // Prevent focus issues in table
        deleteBtn.setRequestFocusEnabled(false);
        deleteBtn.setOpaque(false);

        // Delete button action
        deleteBtn.addActionListener(e -> deleteTransaction(transaction));

        // Add hover effects for better user experience
        deleteBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                deleteBtn.setBackground(new Color(255, 200, 200)); // Light red on hover
                deleteBtn.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                deleteBtn.setBackground(null);
                deleteBtn.setOpaque(false);
            }
        });

        // Set preferred size for better touch interaction in minimum view
        deleteBtn.setPreferredSize(new Dimension(iconSize + 8, iconSize + 8));
        deleteBtn.setAlignmentY(Component.CENTER_ALIGNMENT);

        panel.add(editBtn);
        panel.add(Box.createHorizontalStrut(4)); // Minimal spacing between buttons
        panel.add(deleteBtn);

        return panel;
    }

    /**
     * Deletes a transaction from the appropriate list and updates the UI
     */
    private void deleteTransaction(Transaction transaction) {
        // Show confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this " +
                        (transaction instanceof Expense ? "expense" : "income") +
                        " (" + transaction.getCategory() + " - " + formatCurrency(transaction.getAmount()) + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Delete from database directly
                int transactionId = (transaction instanceof Expense) ? ((Expense) transaction).getId()
                        : ((Income) transaction).getId();
                if (transactionDAO.deleteTransaction(transactionId)) {
                    // Remove from local lists
                    if (transaction instanceof Expense) {
                        expenses.remove((Expense) transaction);
                    } else if (transaction instanceof Income) {
                        incomes.remove((Income) transaction);
                    }

                    // Refresh from database
                    loadTransactionsFromDatabase(currentUserId);

                    // Refresh the transaction history display
                    showTransactionHistory();

                    // Show success message
                    JOptionPane.showMessageDialog(this,
                            "Transaction deleted successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete transaction from database.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error deleting transaction: " + e.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,##0");
        return formatter.format(amount) + " MMK";
    }

    private String formatBudget(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,##0");
        return formatter.format(amount);
    }

    // Method to show profile settings dialog
    public void showProfileSettings() {
        // Switch to profile settings top bar
        showProfileTopBar();

        // Clear the dynamic content panel
        dynamicContentPanel.removeAll();

        // Create profile settings panel from separate file
        ProfileSettings profileSettingsPanel = new ProfileSettings(this);

        // Add profile settings to dynamic content panel
        dynamicContentPanel.add(profileSettingsPanel);

        // Refresh the UI
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();
    }

    // Method to show budget goal UI
    public void showBudgetGoalUI() {
        // Show budget goal specific top bar
        showBudgetGoalTopBar();

        // Clear the dynamic content panel
        dynamicContentPanel.removeAll();

        // Create budget goal panel from separate file
        BudgetGoalUI budgetGoalPanel = new BudgetGoalUI(this);

        // Add budget goal to dynamic content panel
        dynamicContentPanel.add(budgetGoalPanel);

        // Refresh the UI
        dynamicContentPanel.revalidate();
        dynamicContentPanel.repaint();
    }

    // Method to handle logout
    public void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            // Unregister from monthly budget service
            MonthlyBudgetService.getInstance().unregisterUser(currentUserId);

            // Close current window
            this.dispose();

            // Show login window
            SwingUtilities.invokeLater(() -> {
                try {
                    new com.budgetmate.ui.Login().setVisible(true);
                } catch (Exception e) {
                    System.err.println("Error opening login window: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new BudgetMateUI(1000000); // 1,000,000 MMK budget
        });
    }

    /**
     * Load user's profile icon from database
     */
    private void loadUserProfileIcon() {
        try {
            if (userDAO != null && currentUserId > 0) {
                User user = userDAO.findById(currentUserId);
                if (user != null && user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().isEmpty()) {
                    String profileImagePath = user.getProfilePictureUrl();

                    // Try to load from file system first
                    java.io.File imageFile = new java.io.File(profileImagePath);
                    if (imageFile.exists()) {
                        // Load directly from file system using ImageIcon constructor
                        ImageIcon originalIcon = new ImageIcon(profileImagePath);
                        if (originalIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                            // Scale the image to 40x40
                            Image scaledImage = originalIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                            currentUserIcon = new ImageIcon(scaledImage);
                        } else {
                            currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);
                        }
                    } else {
                        // Try to load from classpath as fallback
                        try {
                            String classpathPath = profileImagePath.replace("src/main/resources", "");
                            if (!classpathPath.startsWith("/")) {
                                classpathPath = "/" + classpathPath;
                            }
                            currentUserIcon = ImageUtils.loadHighResIcon(classpathPath, 40, 40);
                        } catch (Exception e) {
                            currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);
                        }
                    }
                } else {
                    currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);
                }
            } else {
                currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);
            }
        } catch (Exception e) {
            currentUserIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 40, 40);
        }
    }

    /**
     * Update the profile icon in the top bar
     */
    public void updateProfileIcon() {
        loadUserProfileIcon();
        if (profileIconLabel != null) {
            profileIconLabel.repaint();
        }
    }

    /**
     * Set the current user ID and reload profile icon
     */
    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
        updateProfileIcon();
    }

    /**
     * Enhanced amount field container that holds both panel and text field
     */
    private static class EnhancedAmountField {
        private final JPanel panel;
        private final JTextField textField;

        public EnhancedAmountField(JPanel panel, JTextField textField) {
            this.panel = panel;
            this.textField = textField;
        }

        public JPanel getPanel() {
            return panel;
        }

        public JTextField getTextField() {
            return textField;
        }
    }

    /**
     * Create enhanced amount field with visual validation
     */
    private EnhancedAmountField createEnhancedAmountField(String label, String placeholder, String initialValue) {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(280, 50)); // Further reduced height
        container.setPreferredSize(new Dimension(280, 50)); // Further reduced height

        // Simple label without validation icon
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 1, 0)); // Minimal padding

        // Amount field
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("DM Sans", Font.PLAIN, 13));
        amountField.setForeground(new Color(120, 120, 120));
        amountField.setMaximumSize(new Dimension(280, 40)); // Fixed width to match dialog
        amountField.setPreferredSize(new Dimension(280, 40)); // Fixed width to match dialog
        amountField.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountField.setHorizontalAlignment(JTextField.LEFT);
        amountField.setBorder(new RoundedBorder(10));

        // Set initial value or placeholder
        if (initialValue != null && !initialValue.isEmpty()) {
            amountField.setText(initialValue);
            amountField.setForeground(Color.BLACK);
            amountField.setFont(new Font("DM Sans", Font.BOLD, 13));
        } else {
            amountField.setText(placeholder);
            amountField.setForeground(new Color(120, 120, 120));
        }

        // Validation message label
        JLabel validationMessage = new JLabel("Enter amount");
        validationMessage.setFont(new Font("DM Sans", Font.ITALIC, 9)); // Even smaller font
        validationMessage.setForeground(new Color(107, 114, 128));
        validationMessage.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // No padding
        validationMessage.setMaximumSize(new Dimension(280, 12)); // Even smaller height
        validationMessage.setPreferredSize(new Dimension(280, 12)); // Even smaller height

        // Apply enhanced validation filter
        ((javax.swing.text.PlainDocument) amountField.getDocument())
                .setDocumentFilter(
                        new EnhancedNumericDocumentFilter(2, amountField, null, validationMessage));

        // Enhanced focus listener
        amountField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (amountField.getText().equals(placeholder)) {
                    amountField.setText("");
                    amountField.setForeground(Color.BLACK);
                    amountField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (amountField.getText().isEmpty()) {
                    amountField.setText(placeholder);
                    amountField.setForeground(new Color(120, 120, 120));
                    amountField.setFont(new Font("DM Sans", Font.PLAIN, 13));
                } else {
                    amountField.setForeground(Color.BLACK);
                    amountField.setFont(new Font("DM Sans", Font.BOLD, 13));
                }
            }
        });

        container.add(fieldLabel, BorderLayout.NORTH);
        container.add(amountField, BorderLayout.CENTER);
        container.add(validationMessage, BorderLayout.SOUTH);

        return new EnhancedAmountField(container, amountField);
    }

    /**
     * Create enhanced amount field for add forms (with placeholder)
     */
    private EnhancedAmountField createEnhancedAmountFieldForAdd(String label, String placeholder) {
        return createEnhancedAmountField(label, placeholder, null);
    }

    /**
     * Create enhanced amount field for edit forms (with initial value)
     */
    private EnhancedAmountField createEnhancedAmountFieldForEdit(String label, double initialValue) {
        return createEnhancedAmountField(label, "Enter amount...", String.format("%.0f", initialValue));
    }
}

class RoundedButton extends JButton {
    private int radius;

    public RoundedButton(String text, int radius) {
        super(text);
        this.radius = radius;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        super.paintComponent(g2);
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        // Do not paint border
    }

    @Override
    public boolean contains(int x, int y) {
        if (getBorder() == null) {
            return super.contains(x, y);
        }
        int width = getWidth();
        int height = getHeight();
        // A more precise contains check for rounded rectangles
        return (x >= radius && x <= width - radius && y >= 0 && y <= height) ||
                (x >= 0 && x <= width && y >= radius && y <= height - radius) ||
                (new java.awt.geom.Ellipse2D.Float(0, 0, 2 * radius, 2 * radius).contains(x, y)) ||
                (new java.awt.geom.Ellipse2D.Float(width - 2 * radius, 0, 2 * radius, 2 * radius)
                        .contains(x - (width - 2 * radius), y))
                ||
                (new java.awt.geom.Ellipse2D.Float(0, height - 2 * radius, 2 * radius, 2 * radius).contains(x,
                        y - (height - 2 * radius)))
                ||
                (new java.awt.geom.Ellipse2D.Float(width - 2 * radius, height - 2 * radius, 2 * radius, 2 * radius)
                        .contains(x - (width - 2 * radius), y - (height - 2 * radius)));
    }
}

class RoundedPanel extends JPanel {
    private int cornerRadius = 15; // Default radius

    public RoundedPanel(int radius) {
        super();
        this.cornerRadius = radius;
        setOpaque(false); // Make sure the panel is not opaque so the rounded corners can be seen
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draws the rounded panel with fill
        graphics.setColor(getBackground()); // Use the background color set for the panel
        graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
    }
}

// Custom RoundedBorder class
class RoundedBorder extends AbstractBorder {
    private int radius;
    private Color borderColor = new Color(220, 220, 220); // Default border color

    RoundedBorder(int radius) {
        this.radius = radius;
    }

    RoundedBorder(int radius, Color borderColor) {
        this.radius = radius;
        this.borderColor = borderColor;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1));
        // Draw border with proper offset to ensure all sides are visible
        int offset = 1;
        g2.draw(new RoundRectangle2D.Double(x + offset, y + offset,
                width - 2 * offset, height - 2 * offset, radius, radius));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(this.radius / 2 + 1, this.radius / 2 + 1, this.radius / 2 + 1, this.radius / 2 + 1);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.right = insets.bottom = insets.top = this.radius / 2 + 1;
        return insets;
    }
}

class RoundedCornerBorder extends AbstractBorder {
    private final Color color;
    private final int thickness;
    private final int arc;

    public RoundedCornerBorder(Color color, int thickness, int arc) {
        this.color = color;
        this.thickness = thickness;
        this.arc = arc;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        // Draw a rounded rectangle with a stroke
        g2.draw(new RoundRectangle2D.Double(x, y, width - 1, height - 1, arc, arc));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, thickness, thickness, thickness);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.top = insets.right = insets.bottom = thickness;
        return insets;
    }
}

// Local Expense class removed - using com.budgetmate.models.Expense instead

// New class for an individual Expense Card UI
class ExpenseCardPanel extends RoundedPanel {
    private com.budgetmate.models.Expense expense;
    private BudgetMateUI parentUI; // Reference to the main UI to call methods like delete

    public ExpenseCardPanel(com.budgetmate.models.Expense expense, BudgetMateUI parentUI, int cornerRadius) {
        super(cornerRadius); // Radius for the expense card
        this.expense = expense;
        this.parentUI = parentUI;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Padding inside the card
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 90)); // Fixed height for
        // consistency
        setAlignmentX(Component.CENTER_ALIGNMENT); // Center alignment in its parent BoxLayout

        // Date Label (left aligned)
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        JLabel dateLabel = new JLabel(sdf.format(expense.getDate()));
        dateLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(153, 153, 153)); // Gray
        add(dateLabel, BorderLayout.NORTH);

        // Center Panel for Description, Amount, Percentage
        JPanel centerContentPanel = new JPanel();
        centerContentPanel.setOpaque(false);
        centerContentPanel.setLayout(new BoxLayout(centerContentPanel, BoxLayout.Y_AXIS));
        centerContentPanel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0)); //
        // Padding below date

        // Show category only
        String displayText = expense.getCategory();
        JLabel descriptionLabel = new JLabel(displayText);
        descriptionLabel.setFont(new Font("DM Sans", Font.PLAIN, 15));
        descriptionLabel.setForeground(new Color(153, 153, 153));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        centerContentPanel.add(descriptionLabel);

        DecimalFormat formatter = new DecimalFormat("#,##0");
        JLabel amountLabel = new JLabel(formatter.format(expense.getAmount()) + " MMK");
        amountLabel.setFont(new Font("DM Sans", Font.BOLD, 14));
        amountLabel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        amountLabel.setForeground(Color.BLACK);
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerContentPanel.add(amountLabel);

        // Create a new panel to hold the trend icon and the percentage label together
        JPanel trendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        trendPanel.setOpaque(false);
        trendPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        trendPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 5));

        // Use image icon instead of SVG to prevent crashes
        try {
            ImageIcon trendIcon = new ImageIcon(getClass().getResource("/icons/expense_indicator.png"));
            if (trendIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image scaledImage = trendIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                JLabel trendLabel = new JLabel(new ImageIcon(scaledImage));
                trendPanel.add(trendLabel);
            } else {
                // Fallback to text icon if image not found
                JLabel fallbackIcon = new JLabel("📊");
                fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 20));
                fallbackIcon.setForeground(new Color(100, 100, 100));
                trendPanel.add(fallbackIcon);
            }
        } catch (Exception e) {
            // Fallback to text icon if any error
            JLabel fallbackIcon = new JLabel("📊");
            fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 20));
            fallbackIcon.setForeground(new Color(100, 100, 100));
            trendPanel.add(fallbackIcon);
        }

        // Calculate enhanced percentage with visual indicators
        String monthToUse = parentUI.currentSelectedMonth != null ? parentUI.currentSelectedMonth
                : parentUI.getCurrentMonth();
        String percentageText = parentUI.getExpensePercentageDisplay(expense.getAmount(), monthToUse);

        JLabel percentageLabel = new JLabel(percentageText);
        percentageLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));

        // Dynamic color based on percentage value
        double percentage = parentUI.calculateExpensePercentage(expense.getAmount(), monthToUse);
        if (percentage >= 100) {
            percentageLabel.setForeground(new Color(220, 38, 38)); // Red - over budget
        } else if (percentage >= 80) {
            percentageLabel.setForeground(new Color(245, 158, 11)); // Orange - warning
        } else if (percentage >= 50) {
            percentageLabel.setForeground(new Color(59, 130, 246)); // Blue - moderate
        } else {
            percentageLabel.setForeground(new Color(34, 197, 94)); // Green - low
        }

        trendPanel.add(percentageLabel);
        centerContentPanel.add(trendPanel);

        // centerContentPanel.add(amountPercentPanel);

        add(centerContentPanel, BorderLayout.CENTER);

        // Edit/Delete buttons (right aligned)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); // Small horizontal gap
        buttonPanel.setOpaque(false);

        // Edit button icon
        ImageIcon editIcon = ImageUtils.loadHighResIcon("/icons/edit.png", 20, 20);
        JButton editButton = new JButton(editIcon);
        editButton.setFocusPainted(false);
        editButton.setBorderPainted(false);
        editButton.setContentAreaFilled(false);
        editButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editButton.addActionListener(e -> parentUI.showEditExpenseDialog(expense));
        buttonPanel.add(editButton);

        // Delete button icon
        ImageIcon deleteIcon = ImageUtils.loadHighResIcon("/icons/delete.png", 20, 20);
        JButton deleteButton = new JButton(deleteIcon);
        deleteButton.setFocusPainted(false);
        deleteButton.setBorderPainted(false);
        deleteButton.setContentAreaFilled(false);
        deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this expense?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                parentUI.deleteExpense(expense); // Call method on parent UI
            }
        });
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.EAST);
    }

}

// Local Income class removed - using com.budgetmate.models.Income instead

class IncomeCardPanel extends RoundedPanel {
    private com.budgetmate.models.Income income;
    private BudgetMateUI parentUI; // Reference to the main UI to call methods like delete

    public IncomeCardPanel(com.budgetmate.models.Income income, BudgetMateUI parentUI, int cornerRadius) {
        super(cornerRadius); // Radius for the expense card
        this.income = income;
        this.parentUI = parentUI;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Padding inside the card
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 90)); // Fixed height for
        // consistency
        setAlignmentX(Component.CENTER_ALIGNMENT); // Center alignment in its parent BoxLayout

        // Date Label (left aligned)
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        JLabel dateLabel = new JLabel(sdf.format(income.getDate()));
        dateLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(153, 153, 153)); // Gray
        add(dateLabel, BorderLayout.NORTH);

        // Center Panel for Description, Amount, Percentage
        JPanel centerContentPanel = new JPanel();
        centerContentPanel.setOpaque(false);
        centerContentPanel.setLayout(new BoxLayout(centerContentPanel, BoxLayout.Y_AXIS));
        centerContentPanel.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0)); //
        // Padding below date

        // Show category only
        String displayText = income.getCategory();
        JLabel descriptionLabel = new JLabel(displayText);
        descriptionLabel.setFont(new Font("DM Sans", Font.PLAIN, 15));
        descriptionLabel.setForeground(new Color(153, 153, 153));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        centerContentPanel.add(descriptionLabel);

        DecimalFormat formatter = new DecimalFormat("#,##0");
        JLabel amountLabel = new JLabel(formatter.format(income.getAmount()) + " MMK");
        amountLabel.setFont(new Font("DM Sans", Font.BOLD, 14));
        amountLabel.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
        amountLabel.setForeground(Color.BLACK);
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerContentPanel.add(amountLabel);

        // Create a new panel to hold the trend icon and the percentage label together
        JPanel trendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        trendPanel.setOpaque(false);
        trendPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        trendPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 5));

        // Use image icon instead of SVG to prevent crashes
        try {
            ImageIcon trendIcon = new ImageIcon(getClass().getResource("/icons/income_indicator.png"));
            if (trendIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image scaledImage = trendIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                JLabel trendLabel = new JLabel(new ImageIcon(scaledImage));
                trendPanel.add(trendLabel);
            } else {
                // Fallback to text icon if image not found
                JLabel fallbackIcon = new JLabel("💰");
                fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 20));
                fallbackIcon.setForeground(new Color(100, 100, 100));
                trendPanel.add(fallbackIcon);
            }
        } catch (Exception e) {
            // Fallback to text icon if any error
            JLabel fallbackIcon = new JLabel("💰");
            fallbackIcon.setFont(new Font("Arial", Font.PLAIN, 20));
            fallbackIcon.setForeground(new Color(100, 100, 100));
            trendPanel.add(fallbackIcon);
        }

        // Income cards don't show percentage - just amount and category
        // (Income distribution is less relevant for budgeting focus)
        centerContentPanel.add(trendPanel);

        // centerContentPanel.add(amountPercentPanel);

        add(centerContentPanel, BorderLayout.CENTER);

        // Edit/Delete buttons (right aligned)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); // Small horizontal gap
        buttonPanel.setOpaque(false);

        // Edit button icon
        ImageIcon editIcon = new ImageIcon(getClass().getResource("/icons/edit.png")); // Your edit icon
        Image scaledEdit = editIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        JButton editButton = new JButton(new ImageIcon(scaledEdit));
        editButton.setFocusPainted(false);
        editButton.setBorderPainted(false);
        editButton.setContentAreaFilled(false);
        editButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editButton.addActionListener(e -> parentUI.showEditIncomeDialog(income));
        buttonPanel.add(editButton);

        // Delete button icon
        ImageIcon deleteIcon = new ImageIcon(getClass().getResource("/icons/delete.png")); // Your delete icon
        Image scaledDelete = deleteIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        JButton deleteButton = new JButton(new ImageIcon(scaledDelete));
        deleteButton.setFocusPainted(false);
        deleteButton.setBorderPainted(false);
        deleteButton.setContentAreaFilled(false);
        deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this income?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                parentUI.deleteIncome(income); // Call method on parent UI
            }
        });
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.EAST);
    }

}