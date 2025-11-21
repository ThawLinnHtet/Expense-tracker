package com.budgetmate.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import java.awt.image.BufferedImage;
import java.awt.MediaTracker;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.budgetmate.dao.UserDAO;
import com.budgetmate.dao.BannerDAO;
import com.budgetmate.models.User;
import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.utils.ImageUtils;

public class ProfileSettings extends JPanel {
    private BudgetMateUI parentUI;
    private java.awt.Image currentBannerImage;
    private java.awt.Image originalBannerImage; // Store original image for dynamic scaling
    private java.awt.Image currentProfileIcon;
    private JPanel bannerCard;
    private BannerDAO bannerDAO;
    private UserDAO userDAO;
    private JLabel fileNameLabel;
    private JLabel profilePictureLabel; // Store reference to profile picture label
    private JLabel usernameValueLabel; // Store reference to username value label

    public ProfileSettings(BudgetMateUI parentUI) {
        this.parentUI = parentUI;
        this.bannerDAO = new BannerDAO();
        this.userDAO = new UserDAO();
        initializeUI();
        loadCurrentUserData();
        loadBannerFromDatabase();
        loadProfileIconFromDatabase();
        cleanupOldProfileImages(); // Clean up any orphaned profile image files
    }

    private void initializeUI() {
        // Remove fixed dimensions for responsive design
        setBackground(new Color(248, 250, 252)); // Light grey background

        // Use responsive layout
        setLayout(new BorderLayout());

        // Banner Image Section - responsive
        JPanel bannerPanel = new JPanel();
        bannerPanel.setLayout(new BoxLayout(bannerPanel, BoxLayout.Y_AXIS));
        bannerPanel.setOpaque(false);
        bannerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        bannerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Banner card with gradient background
        bannerCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                int cornerRadius = 20;

                // Create rounded rectangle clip for the entire banner
                g2d.setClip(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));

                if (originalBannerImage != null) {
                    // Scale the original image dynamically to fit current banner card size
                    g2d.drawImage(originalBannerImage, 0, 0, width, height, null);
                } else {
                    // Draw default gradient background matching your design
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(147, 197, 253), width, height,
                            new Color(251, 191, 36));
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);
                }

                g2d.dispose();
            }
        };
        // Responsive banner sizing - increased dimensions to better fit banner images
        bannerCard.setPreferredSize(new Dimension(600, 150));
        bannerCard.setMinimumSize(new Dimension(500, 140)); // Added bottom padding for minimum size
        bannerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        bannerCard.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // Added bottom padding
        bannerCard.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Edit Image button positioned on top-right of banner - responsive
        JButton editImageButton = new JButton("Edit Image");
        ImageIcon editIcon = com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/white_edit.png", 16, 16);
        if (editIcon != null) {
            editImageButton.setIcon(editIcon);
        }
        editImageButton.setFont(new Font("DM Sans", Font.PLAIN, 12));
        editImageButton.setForeground(Color.WHITE);
        editImageButton.setOpaque(false); // Make button transparent
        editImageButton.setContentAreaFilled(false); // Remove content area fill
        editImageButton.setBorderPainted(false); // Remove border
        editImageButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        editImageButton.setFocusPainted(false);
        editImageButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editImageButton.addActionListener(e -> editBannerImage());

        // Create a panel to position the button in the top-right corner with margins
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonContainer.setOpaque(false);
        buttonContainer.add(editImageButton);

        // Position edit button on top-right corner of banner
        bannerCard.setLayout(new BorderLayout());
        bannerCard.add(buttonContainer, BorderLayout.NORTH);

        bannerPanel.add(bannerCard);

        // Profile Picture Section - responsive
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.X_AXIS));
        profilePanel.setOpaque(false);
        profilePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        profilePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // profilePanel.setBorder(new RoundedBorder(15, new Color(229, 231, 235))); //
        // Removed rounded border

        // Profile picture on the left
        profilePictureLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int diameter = Math.min(getWidth(), getHeight());
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;

                // Create circular clip for the entire profile picture
                g2d.setClip(new java.awt.geom.Ellipse2D.Double(x, y, diameter, diameter));

                // Draw the profile image if available
                try {
                    if (currentProfileIcon != null) {
                        // Draw the uploaded profile icon
                        g2d.drawImage(currentProfileIcon, x, y, diameter, diameter, null);
                    } else {
                        // Draw default profile icon
                        ImageIcon profileIcon = com.budgetmate.utils.ImageUtils
                                .loadHighResIcon("/profiles/default-profile.jpg", diameter, diameter);
                        if (profileIcon != null && profileIcon.getImage() != null) {
                            g2d.drawImage(profileIcon.getImage(), x, y, diameter, diameter, null);
                        } else {
                            // Fallback to text if image not available
                            g2d.setColor(new Color(156, 163, 175));
                            g2d.setFont(new Font("Arial", Font.PLAIN, diameter / 2));
                            String text = "👤";
                            FontMetrics fm = g2d.getFontMetrics();
                            int textX = x + (diameter - fm.stringWidth(text)) / 2;
                            int textY = y + (diameter + fm.getAscent()) / 2;
                            g2d.drawString(text, textX, textY);
                        }
                    }
                } catch (Exception e) {
                    // Fallback to text if any error
                    g2d.setColor(new Color(156, 163, 175));
                    g2d.setFont(new Font("Arial", Font.PLAIN, diameter / 2));
                    String text = "👤";
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = x + (diameter - fm.stringWidth(text)) / 2;
                    int textY = y + (diameter + fm.getAscent()) / 2;
                    g2d.drawString(text, textX, textY);
                }

                // Reset clip and draw circular border
                g2d.setClip(null);
                g2d.setColor(Color.BLACK); // Black border
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(x, y, diameter, diameter);

                g2d.dispose();
            }
        };
        profilePictureLabel.setPreferredSize(new Dimension(50, 50));
        profilePictureLabel.setMinimumSize(new Dimension(50, 50));
        profilePictureLabel.setMaximumSize(new Dimension(50, 50));
        profilePictureLabel.setOpaque(false);

        // File name label - will be set dynamically
        fileNameLabel = new JLabel("default-profile.jpg");
        fileNameLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        fileNameLabel.setForeground(new Color(107, 114, 128)); // Light grey

        // Replace button
        RoundedButton replaceButton = new RoundedButton("Replace", 15);
        replaceButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        replaceButton.setForeground(Color.WHITE);
        replaceButton.setBackground(Color.BLACK);
        replaceButton.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));
        replaceButton.setFocusPainted(false);
        replaceButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        replaceButton.addActionListener(e -> replaceProfilePicture());

        // Set preferred size to prevent expansion
        replaceButton.setPreferredSize(new Dimension(110, 40));
        replaceButton.setMaximumSize(new Dimension(110, 40));

        // Add components to profile panel using BoxLayout
        profilePanel.add(profilePictureLabel);
        profilePanel.add(Box.createHorizontalStrut(15)); // Space between icon and filename
        profilePanel.add(fileNameLabel);
        profilePanel.add(Box.createHorizontalGlue()); // Push button to the right
        profilePanel.add(replaceButton);

        // Create Content Panel to hold all the main content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(true);
        contentPanel.setBackground(new Color(248, 250, 252)); // Light gray background (main panel background)
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20), // Main panel border
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(20, new Color(220, 220, 220)), // Light gray border
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)))); // Internal padding
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add Banner Panel to Content Panel
        contentPanel.add(bannerPanel);
        contentPanel.add(Box.createVerticalStrut(20)); // Reduced gap for minimum view

        // Add Profile Panel to Content Panel
        contentPanel.add(profilePanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Add separator after profile panel
        JSeparator profileSeparator = new JSeparator(JSeparator.HORIZONTAL);
        profileSeparator.setForeground(new Color(220, 220, 220)); // Light gray separator
        contentPanel.add(profileSeparator);
        contentPanel.add(Box.createVerticalStrut(20));

        // User Information Fields - responsive
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username field
        createInfoField(infoPanel, "Username", getCurrentUsername());
        infoPanel.add(Box.createVerticalStrut(15));

        // Add separator between username and email
        JSeparator usernameSeparator = new JSeparator(JSeparator.HORIZONTAL);
        usernameSeparator.setForeground(new Color(220, 220, 220)); // Light gray separator
        infoPanel.add(usernameSeparator);
        infoPanel.add(Box.createVerticalStrut(15));

        // Email field
        createInfoField(infoPanel, "Email Address", getCurrentEmail());

        // Add Info Panel to Content Panel
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Add separator after info panel
        JSeparator infoSeparator = new JSeparator(JSeparator.HORIZONTAL);
        infoSeparator.setForeground(new Color(220, 220, 220)); // Light gray separator
        contentPanel.add(infoSeparator);
        contentPanel.add(Box.createVerticalStrut(20));

        // Budget Goal Section - responsive
        JPanel budgetPanel = new JPanel(new BorderLayout());
        budgetPanel.setOpaque(false);
        budgetPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        budgetPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left side with Budget Goal label and value (vertical layout) - same as info
        // fields
        JPanel leftBudgetPanel = new JPanel();
        leftBudgetPanel.setLayout(new BoxLayout(leftBudgetPanel, BoxLayout.Y_AXIS));
        leftBudgetPanel.setOpaque(false);

        // Top row: Budget Goal label and month tag side by side
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Budget goal label
        JLabel budgetLabel = new JLabel("Budget Goal");
        budgetLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        budgetLabel.setForeground(new Color(107, 114, 128)); // Light grey
        topRow.add(budgetLabel);

        // Add gap between Budget Goal and month tag
        topRow.add(Box.createHorizontalStrut(10));

        // Month tag beside Budget Goal label - using custom rounded panel
        JPanel monthTagPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded background
                g2d.setColor(new Color(243, 244, 246)); // Very light grey
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Draw black border
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                g2d.dispose();
            }
        };
        monthTagPanel.setLayout(new BorderLayout()); // Use BorderLayout for perfect centering
        monthTagPanel.setOpaque(false);
        monthTagPanel.setPreferredSize(new Dimension(55, 25)); // Reduced height from 30 to 25
        monthTagPanel.setMaximumSize(new Dimension(55, 25)); // Reduced height from 30 to 25

        // Add the month text label to the rounded panel
        JLabel monthTag = new JLabel(getCurrentMonthName());
        monthTag.setFont(new Font("DM Sans", Font.PLAIN, 12));
        monthTag.setForeground(new Color(55, 65, 81)); // Dark grey
        monthTag.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // No padding, let the panel handle centering
        monthTag.setHorizontalAlignment(SwingConstants.CENTER); // Center the text horizontally
        monthTag.setVerticalAlignment(SwingConstants.CENTER); // Center the text vertically
        monthTagPanel.add(monthTag);
        topRow.add(monthTagPanel);

        leftBudgetPanel.add(topRow);

        // Add small spacing between label and value
        leftBudgetPanel.add(Box.createVerticalStrut(5));

        // Budget value directly under Budget Goal label
        JLabel budgetValue = new JLabel(getCurrentMonthlyBudget());
        budgetValue.setFont(new Font("DM Sans", Font.BOLD, 18));
        budgetValue.setForeground(new Color(55, 65, 81)); // Dark grey
        budgetValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftBudgetPanel.add(budgetValue);

        // Right arrow button
        JButton rightArrowButton = new JButton();
        rightArrowButton.setIcon(com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/right_arrow.png", 20, 20));
        rightArrowButton.setFont(new Font("DM Sans", Font.PLAIN, 12));
        rightArrowButton.setForeground(new Color(107, 114, 128)); // Light grey
        rightArrowButton.setBackground(new Color(248, 250, 252));
        rightArrowButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        rightArrowButton.setFocusPainted(false);
        rightArrowButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rightArrowButton.addActionListener(e -> handleBudgetGoalClick());

        // Add components to budget panel
        budgetPanel.add(leftBudgetPanel, BorderLayout.WEST);
        budgetPanel.add(rightArrowButton, BorderLayout.EAST);

        // Add Budget Panel to Content Panel
        contentPanel.add(budgetPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Password & Authentication Section - only show for password login method
        if (!isGoogleLoginMethod()) {
            JPanel passwordPanel = new JPanel(new BorderLayout());
            passwordPanel.setOpaque(false);
            passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            passwordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Left side: Password & Authentication text (blue)
            JLabel passwordLabel = new JLabel("Password & Authentication");
            passwordLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
            passwordLabel.setForeground(new Color(59, 130, 246)); // Blue color
            passwordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Make it look clickable

            // Right side: Change Password button - using custom rounded panel
            JPanel changePasswordButtonPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Draw rounded black background
                    g2d.setColor(Color.BLACK);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                    g2d.dispose();
                }

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(140, 40); // Always return fixed size
                }

                @Override
                public Dimension getMinimumSize() {
                    return new Dimension(140, 40); // Always return fixed size
                }

                @Override
                public Dimension getMaximumSize() {
                    return new Dimension(140, 40); // Always return fixed size
                }
            };
            changePasswordButtonPanel.setLayout(new BorderLayout()); // Use BorderLayout for perfect centering like
                                                                     // Replace button
            changePasswordButtonPanel.setOpaque(false);
            changePasswordButtonPanel.setPreferredSize(new Dimension(140, 40));
            changePasswordButtonPanel.setMinimumSize(new Dimension(140, 40)); // Add minimum size to prevent shrinking
            changePasswordButtonPanel.setMaximumSize(new Dimension(140, 40));
            changePasswordButtonPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Add the button text to the rounded panel
            JLabel changePasswordLabel = new JLabel("Change Password");
            changePasswordLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
            changePasswordLabel.setForeground(Color.WHITE);
            changePasswordLabel.setHorizontalAlignment(SwingConstants.CENTER); // Center text horizontally
            changePasswordLabel.setVerticalAlignment(SwingConstants.CENTER); // Center text vertically
            changePasswordLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // Remove any default borders
            changePasswordButtonPanel.add(changePasswordLabel, BorderLayout.CENTER); // Center in the panel like Replace
                                                                                     // button

            // Add click listener to the entire rounded panel
            changePasswordButtonPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    handleChangePassword();
                }
            });

            // Add component listener to prevent button expansion
            changePasswordButtonPanel.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    changePasswordButtonPanel.setPreferredSize(new Dimension(140, 40));
                    changePasswordButtonPanel.setMinimumSize(new Dimension(140, 40));
                    changePasswordButtonPanel.setMaximumSize(new Dimension(140, 40));
                }
            });

            // Add components to password panel
            passwordPanel.add(passwordLabel, BorderLayout.WEST);
            passwordPanel.add(changePasswordButtonPanel, BorderLayout.EAST);

            // Add Password Panel to Content Panel
            contentPanel.add(passwordPanel);
        }

        // Add content panel directly to avoid double scroll bars
        add(contentPanel, BorderLayout.CENTER);

        // Add component listener for responsive banner resizing
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (currentBannerImage != null && bannerCard != null) {
                    // Recalculate banner dimensions when window is resized
                    int newWidth = Math.max(500, getWidth() - 80); // Use most of available width
                    int newHeight = Math.max(140, Math.min(200, newWidth / 4)); // Maintain minimum height with padding

                    // Update banner card size
                    bannerCard.setPreferredSize(new Dimension(newWidth, newHeight));
                    bannerCard.setMinimumSize(new Dimension(500, 140)); // Maintain bottom padding
                    bannerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

                    // Trigger repaint
                    bannerCard.revalidate();
                    bannerCard.repaint();
                }
            }
        });
    }

    private void createInfoField(JPanel parent, String label, String value) {
        JPanel fieldPanel = new JPanel(new BorderLayout());
        fieldPanel.setOpaque(false);
        fieldPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left side with label and value (vertical layout)
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        // Label
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("DM Sans", Font.PLAIN, 14));
        labelComponent.setForeground(new Color(107, 114, 128)); // Light grey
        labelComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(labelComponent);

        // Add small spacing between label and value
        leftPanel.add(Box.createVerticalStrut(5));

        // Value
        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("DM Sans", Font.BOLD, 18));
        valueComponent.setForeground(new Color(55, 65, 81)); // Dark grey
        valueComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(valueComponent);

        // Store reference to username value label for updating
        if (label.equals("Username")) {
            this.usernameValueLabel = valueComponent;
        }

        // Edit button with icon and text on the right
        JButton editButton = new JButton("Edit");
        editButton.setIcon(com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/edit.png", 16, 16));
        editButton.setFont(new Font("DM Sans", Font.BOLD, 12));
        editButton.setForeground(Color.BLACK);
        editButton.setBackground((new Color(248, 250, 252)));
        editButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        editButton.setFocusPainted(false);
        editButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editButton.addActionListener(e -> handleEdit(label));

        // Add components to field panel
        fieldPanel.add(leftPanel, BorderLayout.WEST);
        fieldPanel.add(editButton, BorderLayout.EAST);
        parent.add(fieldPanel);
    }

    private void handleEdit(String fieldType) {
        // Handle edit functionality for username/email
        if (fieldType.equals("Username")) {
            showEditUsernameDialog();
        } else if (fieldType.equals("Email Address")) {
            showEditEmailDialog();
        }
    }

    private void showEditUsernameDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

        // Create glass pane for dimmed background with click-to-close functionality
        JComponent glassPane = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                // Draw semi-transparent dark overlay
                g2d.setColor(new Color(0, 0, 0, 120)); // 120/255 opacity
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);

        // Make sure glass pane can receive mouse events
        glassPane.setVisible(true);

        // Store original glass pane to restore later
        Component originalGlassPane = parentFrame.getGlassPane();

        // Create a custom dialog first (non-modal to allow glass pane events)
        JDialog dialog = new JDialog(parentFrame, "Edit Username", false);

        // Create key event dispatcher first (needed for glass pane click listener)
        KeyEventDispatcher escKeyDispatcher = new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && e.getID() == KeyEvent.KEY_PRESSED) {
                    // Close dialog and restore glass pane
                    dialog.dispose();
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    // Remove this key event dispatcher
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(this);
                    return true; // Consume the event
                }
                return false; // Don't consume other events
            }
        };

        // Add click listener to glass pane to close dialog when clicking outside
        glassPane.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                // Get dialog bounds on screen
                Rectangle dialogBounds = dialog.getBounds();
                Point clickPoint = e.getLocationOnScreen();

                // Check if click is outside dialog bounds
                if (!dialogBounds.contains(clickPoint)) {
                    // Close dialog and restore glass pane when clicking outside dialog
                    dialog.dispose();
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    // Remove key event dispatcher
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
                }
            }
        });

        // Add mouse motion listener to ensure glass pane intercepts all mouse events
        glassPane.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            // Empty listener to ensure glass pane intercepts mouse motion events
        });

        // Set and show the dimming glass pane
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);
        dialog.setLayout(new BorderLayout());
        dialog.setUndecorated(true); // Remove default window decorations

        // Set dialog size - reduced width for more compact appearance
        dialog.setSize(320, 280);

        // Center dialog on screen (both vertically and horizontally)
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - dialog.getWidth()) / 2;
        int y = (screenSize.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);

        // Make dialog background transparent to show rounded corners
        dialog.setBackground(new Color(0, 0, 0, 0));

        // Set rounded shape for the dialog
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 12, 12));

        // Make dialog always on top to simulate modal behavior
        dialog.setAlwaysOnTop(true);

        // Add the key event dispatcher to listen for Esc key
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(escKeyDispatcher);

        // Create main panel with rounded corners and clean white background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw clean white background with rounded corners
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Draw subtle border
                g2d.setColor(new Color(229, 231, 235));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header panel with close button only (positioned top-right)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        // Close button (X) - custom drawn to avoid font issues
        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the X symbol manually
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(1.5f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 3;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw two diagonal lines to form an X
                g2d.drawLine(centerX - margin / 2, centerY - margin / 2, centerX + margin / 2, centerY + margin / 2);
                g2d.drawLine(centerX + margin / 2, centerY - margin / 2, centerX - margin / 2, centerY + margin / 2);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175)); // Light grey
        closeButton.setOpaque(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(24, 24));
        closeButton.setHorizontalAlignment(SwingConstants.CENTER);
        closeButton.setVerticalAlignment(SwingConstants.CENTER);

        // Add hover effect for close button
        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(107, 114, 128)); // Darker on hover
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(156, 163, 175)); // Original color
            }
        });

        closeButton.addActionListener(e -> {
            dialog.dispose();
            // Restore original glass pane
            parentFrame.setGlassPane(originalGlassPane);
            originalGlassPane.setVisible(false);
            // Remove key event dispatcher
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
        });

        // Add close button to the right side of header
        headerPanel.add(closeButton, BorderLayout.EAST);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Add spacing after header
        contentPanel.add(Box.createVerticalStrut(8));

        // Title label - positioned in content area
        JLabel titleLabel = new JLabel("Edit Username");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(new Color(17, 24, 39)); // Very dark grey/black
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);

        // Add spacing after title
        contentPanel.add(Box.createVerticalStrut(20));

        // Username label
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("DM Sans", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(55, 65, 81)); // Dark grey
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(usernameLabel);

        // Add spacing between label and input
        contentPanel.add(Box.createVerticalStrut(8));

        // Username input field with rounded corners
        JTextField usernameField = new JTextField(getCurrentUsername()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                g2d.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded border with consistent gray color regardless of focus
                g2d.setColor(new Color(209, 213, 219)); // Light grey border always
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);

                g2d.dispose();
            }
        };
        usernameField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        usernameField.setForeground(Color.BLACK); // Changed to black text for better visibility
        usernameField.setBackground(Color.WHITE);
        usernameField.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14)); // Just padding, no border
        usernameField.setPreferredSize(new Dimension(280, 42));
        usernameField.setMaximumSize(new Dimension(280, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setOpaque(false); // Let custom painting handle the background

        contentPanel.add(usernameField);

        // Add spacing between field and validation info
        contentPanel.add(Box.createVerticalStrut(8));

        // Create validation info panel (error message and character counter)
        JPanel validationPanel = new JPanel(new BorderLayout());
        validationPanel.setOpaque(false);
        validationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        validationPanel.setMaximumSize(new Dimension(280, 20));

        // Username error label
        JLabel usernameErrorLabel = new JLabel("");
        usernameErrorLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        usernameErrorLabel.setForeground(new Color(220, 53, 69)); // Red for errors
        usernameErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Character counter label
        JLabel characterCountLabel = new JLabel("0/20");
        characterCountLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        characterCountLabel.setForeground(new Color(107, 114, 128)); // Gray
        characterCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        validationPanel.add(usernameErrorLabel, BorderLayout.WEST);
        validationPanel.add(characterCountLabel, BorderLayout.EAST);
        contentPanel.add(validationPanel);

        // Initialize character counter
        updateUsernameCharacterCounter(characterCountLabel, usernameField.getText().length());

        // Add real-time validation listener
        usernameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private javax.swing.Timer validationTimer = new javax.swing.Timer(300, null);

            {
                validationTimer.setRepeats(false);
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                scheduleValidation();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                scheduleValidation();
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                scheduleValidation();
            }

            private void scheduleValidation() {
                validationTimer.stop();
                validationTimer.addActionListener(evt -> {
                    SwingUtilities.invokeLater(() -> {
                        String currentUsername = getCurrentUsername();
                        validateUsernameForEdit(usernameField.getText(), currentUsername, usernameErrorLabel,
                                characterCountLabel);
                    });
                });
                validationTimer.start();
            }
        });

        // Add spacing before save button
        contentPanel.add(Box.createVerticalStrut(20));

        // Save button - full width black rounded button
        JButton saveButton = new JButton("Save") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded black background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Draw text
                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);

                g2d.dispose();
            }
        };
        saveButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(Color.BLACK); // Pure black background
        saveButton.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveButton.setPreferredSize(new Dimension(280, 42));
        saveButton.setMaximumSize(new Dimension(280, 42));
        saveButton.setOpaque(false); // Let custom painting handle the background

        // Add hover effect for save button
        saveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                saveButton.setBackground(new Color(55, 65, 81)); // Lighter on hover
                saveButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                saveButton.setBackground(Color.BLACK); // Original black color
                saveButton.repaint();
            }
        });

        // Add action listener for save button
        saveButton.addActionListener(e -> {
            String newUsername = usernameField.getText().trim();
            String currentUsername = getCurrentUsername();

            // Comprehensive validation before saving
            String validationError = validateUsernameForSave(newUsername, currentUsername);
            if (validationError != null) {
                JOptionPane.showMessageDialog(dialog, validationError, "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update username in database
            if (updateUsername(newUsername)) {
                // Refresh the UI to show new username
                refreshUsernameDisplay(newUsername);
                dialog.dispose();
                // Restore original glass pane
                parentFrame.setGlassPane(originalGlassPane);
                originalGlassPane.setVisible(false);
                // Remove key event dispatcher
                KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);

                // Create and center the success message dialog
                JOptionPane successPane = new JOptionPane("Username updated successfully!",
                        JOptionPane.INFORMATION_MESSAGE);
                JDialog successDialog = successPane.createDialog(null, "Success");

                // Center the dialog on screen
                Dimension successScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
                int successX = (successScreenSize.width - successDialog.getWidth()) / 2;
                int successY = (successScreenSize.height - successDialog.getHeight()) / 2;
                successDialog.setLocation(successX, successY);

                successDialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update username. Please try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        contentPanel.add(saveButton);

        // Add panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Add main panel to dialog
        dialog.add(mainPanel);

        // Add keyboard support for Enter key (Esc is handled globally)
        usernameField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    saveButton.doClick(); // Trigger save button click
                }
            }
        });

        // Make dialog visible
        dialog.setVisible(true);

        // No auto-focus - let user click to focus the field when needed
    }

    private void showEditEmailDialog() {
        showVerifyEmailDialog();
    }

    private void showVerifyEmailDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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
        JDialog dialog = new JDialog(parentFrame, "Verify Email Address", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions
        dialog.setSize(360, 260);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        roundedPanel.setBackground(Color.WHITE);

        // Header panel with close button at top-right
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the X symbol manually
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.0f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw two diagonal lines to form an X
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(107, 114, 128));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.setMinimumSize(new Dimension(30, 30));
        closeButton.setMaximumSize(new Dimension(30, 30));

        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(headerPanel);
        roundedPanel.add(Box.createVerticalStrut(8));

        // Title label - left aligned
        JLabel titleLabel = new JLabel("Verify Email Address");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setAlignmentX(0.0f); // Force left alignment in BoxLayout

        roundedPanel.add(titleLabel);
        roundedPanel.add(Box.createVerticalStrut(12));

        // Verification message
        String currentEmail = getCurrentEmail();

        // Create the message text with embedded email
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setOpaque(false);
        messagePanel.setAlignmentX(0.0f); // Keep message panel left-aligned

        // Single HTML formatted message
        JLabel htmlMessage = new JLabel("<html><div style='width: 240px;'>" +
                "To change your email, we first need to verify your old address: " +
                "<span style='color: #3B82F6;'>" + currentEmail + "</span>. " +
                "If you can't access it, please contact your email provider to recover it." +
                "</div></html>");
        htmlMessage.setFont(new Font("DM Sans", Font.PLAIN, 14));
        htmlMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
        htmlMessage.setHorizontalAlignment(SwingConstants.CENTER);

        messagePanel.add(htmlMessage);

        roundedPanel.add(messagePanel);
        roundedPanel.add(Box.createVerticalStrut(15));

        // Send Verification Code button with custom rounded painting
        JButton sendCodeButton = new JButton("Send Verification Code") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Paint text
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        sendCodeButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        sendCodeButton.setPreferredSize(new Dimension(280, 45));
        sendCodeButton.setMaximumSize(new Dimension(280, 45));
        sendCodeButton.setBackground(Color.BLACK); // Dark background
        sendCodeButton.setForeground(Color.WHITE);
        sendCodeButton.setBorderPainted(false);
        sendCodeButton.setFocusPainted(false);
        sendCodeButton.setContentAreaFilled(false);
        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // sendCodeButton.setAlignmentX(0.0f); // Left align the button

        sendCodeButton.addActionListener(e -> {
            // Disable button and show loading state
            sendCodeButton.setEnabled(false);
            sendCodeButton.setText("Sending...");
            sendCodeButton.setCursor(new Cursor(Cursor.WAIT_CURSOR));

            // Generate OTP
            String otpCode = generateOTP();

            // Use SwingWorker to send email in background
            SwingWorker<Boolean, Void> emailWorker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    // Send OTP in background thread
                    return sendOTPToEmail(currentEmail, otpCode);
                }

                @Override
                protected void done() {
                    try {
                        boolean emailSent = get();

                        // Re-enable button
                        sendCodeButton.setEnabled(true);
                        sendCodeButton.setText("Send Verification Code");
                        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                        if (emailSent) {
                            // Close current dialog and show OTP verification
                            dialog.dispose();
                            glassPane.setVisible(false);
                            showOTPVerificationDialog(currentEmail, otpCode);
                        } else {
                            // Show error message but keep dialog open
                            JOptionPane.showMessageDialog(dialog,
                                    "Failed to send verification code. Please try again.",
                                    "Email Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        // Re-enable button on error
                        sendCodeButton.setEnabled(true);
                        sendCodeButton.setText("Send Verification Code");
                        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                        JOptionPane.showMessageDialog(dialog,
                                "An error occurred while sending verification code: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };

            emailWorker.execute();
        });

        roundedPanel.add(sendCodeButton);

        dialog.add(roundedPanel);
        dialog.setVisible(true);
    }

    private void showActualEditEmailDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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
        JDialog dialog = new JDialog(parentFrame, "Edit Email Address", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions
        dialog.setSize(360, 400);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        roundedPanel.setBackground(Color.WHITE);

        // Title with close button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Edit Email Address");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the X symbol manually
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.0f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw two diagonal lines to form an X
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(107, 114, 128));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(32, 32));
        closeButton.setMinimumSize(new Dimension(32, 32));
        closeButton.setMaximumSize(new Dimension(32, 32));

        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        titlePanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(titlePanel);
        roundedPanel.add(Box.createVerticalStrut(20));

        // Current email display
        String currentEmail = getCurrentEmail();
        JLabel currentEmailLabel = new JLabel("Current Email:");
        currentEmailLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        currentEmailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emailValueLabel = new JLabel(currentEmail);
        emailValueLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        emailValueLabel.setForeground(new Color(59, 130, 246));
        emailValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        roundedPanel.add(currentEmailLabel);
        roundedPanel.add(Box.createVerticalStrut(5));
        roundedPanel.add(emailValueLabel);
        roundedPanel.add(Box.createVerticalStrut(20));

        // New email input
        JLabel newEmailLabel = new JLabel("New Email Address:");
        newEmailLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        newEmailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField newEmailField = new JTextField(20);
        newEmailField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        newEmailField.setMaximumSize(new Dimension(280, 40));
        newEmailField.setPreferredSize(new Dimension(280, 40));
        newEmailField.setAlignmentX(Component.CENTER_ALIGNMENT);
        newEmailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        roundedPanel.add(newEmailLabel);
        roundedPanel.add(Box.createVerticalStrut(8));
        roundedPanel.add(newEmailField);
        roundedPanel.add(Box.createVerticalStrut(20));

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Cancel button
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.setBackground(new Color(243, 244, 246));
        cancelButton.setForeground(new Color(75, 85, 99));
        cancelButton.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cancelButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        // Update button
        JButton updateButton = new JButton("Update Email");
        updateButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        updateButton.setPreferredSize(new Dimension(120, 40));
        updateButton.setBackground(new Color(59, 130, 246));
        updateButton.setForeground(Color.WHITE);
        updateButton.setBorderPainted(false);
        updateButton.setFocusPainted(false);
        updateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        updateButton.addActionListener(e -> {
            String newEmail = newEmailField.getText().trim();
            if (newEmail.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Email cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidEmail(newEmail)) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Here you would implement email update logic
            JOptionPane.showMessageDialog(dialog, "Email update functionality would be implemented here", "Info",
                    JOptionPane.INFORMATION_MESSAGE);

            dialog.dispose();
            glassPane.setVisible(false);
        });

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(updateButton);
        roundedPanel.add(buttonsPanel);

        dialog.add(roundedPanel);
        dialog.setVisible(true);
    }

    private boolean isValidEmail(String email) {
        // Simple email validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private String validateEmailForUpdate(String newEmail, String currentEmail) {
        // Simple essential email validation

        // 1. Check if email is empty or null
        if (newEmail == null || newEmail.trim().isEmpty()) {
            return "Email address cannot be empty.";
        }

        newEmail = newEmail.trim().toLowerCase();

        // 2. Check if it's the same as current email
        if (newEmail.equals(currentEmail.toLowerCase())) {
            return "New email address must be different from your current email.";
        }

        // 3. Basic format validation
        if (!isValidEmail(newEmail)) {
            return "Please enter a valid email address.";
        }

        // 4. Length validation (reasonable limits)
        if (newEmail.length() > 254) {
            return "Email address is too long.";
        }

        if (newEmail.length() < 5) {
            return "Email address is too short.";
        }

        // If all validations pass
        return null; // null means valid
    }

    private boolean isEmailAlreadyRegistered(String email) {
        // Check if email already exists in the database
        try {
            com.budgetmate.dao.UserDAO userDAO = new com.budgetmate.dao.UserDAO();
            com.budgetmate.models.User existingUser = userDAO.findByEmail(email.toLowerCase().trim());
            return existingUser != null;
        } catch (Exception e) {
            System.err.println("Error checking email existence: " + e.getMessage());
            // If we can't check, assume it might exist to be safe
            return true;
        }
    }

    private boolean sendOTPToEmail(String email, String otpCode) {
        try {
            // Import the EmailService
            com.budgetmate.services.EmailService emailService = new com.budgetmate.services.EmailService();

            // Send the OTP email
            boolean emailSent = emailService.sendOTPEmail(email, otpCode);

            if (emailSent) {
                System.out.println("✅ OTP " + otpCode + " sent successfully to " + email);
                return true;
            } else {
                System.err.println("❌ Failed to send OTP email to " + email);
                // Fallback: show OTP in console for development/testing
                System.out.println("🔧 Development fallback - OTP code: " + otpCode);
                return false;
            }
        } catch (Exception e) {
            System.err.println("❌ Error sending OTP email: " + e.getMessage());
            // Fallback: show OTP in console for development/testing
            System.out.println("🔧 Development fallback - OTP code: " + otpCode);
            return false;
        }
    }

    private void showOTPVerificationDialog(String email, String correctOTP) {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "Verify Code", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions - slightly wider for better spacing
        dialog.setSize(400, 300);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 20, 20));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(20);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        roundedPanel.setBackground(Color.WHITE);

        // Header panel with close button at top-right
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the X symbol manually
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.2f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw two diagonal lines to form an X
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175)); // Lighter gray
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(32, 32));
        closeButton.setMinimumSize(new Dimension(32, 32));
        closeButton.setMaximumSize(new Dimension(32, 32));

        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(headerPanel);
        roundedPanel.add(Box.createVerticalStrut(6));

        // Title label - left aligned using explicit panel
        JLabel titleLabel = new JLabel("Verify Code");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(Color.BLACK);

        // Create a container panel that forces left alignment
        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(null); // Use null layout for absolute positioning
        titleContainer.setOpaque(false);
        titleContainer.setPreferredSize(new Dimension(350, 25));
        titleContainer.setMaximumSize(new Dimension(350, 25));

        // Position the label at x=0 (left edge)
        titleLabel.setBounds(0, 0, titleLabel.getPreferredSize().width, titleLabel.getPreferredSize().height);
        titleContainer.add(titleLabel);

        roundedPanel.add(titleContainer);
        roundedPanel.add(Box.createVerticalStrut(12));

        // Message panel - centered
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setOpaque(false);
        messagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel htmlMessage = new JLabel("<html><div style='text-align: center; width: 280px;'>" +
                "We've sent a one-time password (OTP) to<br>" +
                "<span style='color: #3B82F6; font-weight: bold;'>" + email + "</span>. " +
                "Please check your<br>inbox and enter the code here to continue." +
                "</div></html>");
        htmlMessage.setFont(new Font("DM Sans", Font.PLAIN, 14));
        htmlMessage.setForeground(Color.BLACK); // Medium gray
        htmlMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
        htmlMessage.setHorizontalAlignment(SwingConstants.CENTER);

        messagePanel.add(htmlMessage);
        roundedPanel.add(messagePanel);
        roundedPanel.add(Box.createVerticalStrut(18));

        // OTP input fields - 4 separate rounded fields with better spacing
        JPanel otpPanel = new JPanel();
        otpPanel.setLayout(new BoxLayout(otpPanel, BoxLayout.X_AXIS));
        otpPanel.setOpaque(false);
        otpPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        otpPanel.setMaximumSize(new Dimension(220, 40));

        JTextField[] otpFields = new JTextField[4];

        for (int i = 0; i < 4; i++) {
            final int index = i;

            otpFields[i] = new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Paint rounded background
                    g2d.setColor(getBackground());
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                    // Paint border with focus state
                    Boolean focused = (Boolean) getClientProperty("focused");
                    if (focused != null && focused) {
                        g2d.setColor(new Color(59, 130, 246)); // Blue focus border
                        g2d.setStroke(new BasicStroke(2.0f));
                    } else {
                        g2d.setColor(new Color(229, 231, 235)); // Light gray border
                        g2d.setStroke(new BasicStroke(1.5f));
                    }
                    g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

                    super.paintComponent(g2d);
                    g2d.dispose();
                }

                @Override
                protected void paintBorder(Graphics g) {
                    // Don't paint the default border
                }
            };

            otpFields[i].setFont(new Font("Inter", Font.BOLD, 16));
            otpFields[i].setPreferredSize(new Dimension(40, 40));
            otpFields[i].setMaximumSize(new Dimension(40, 40));
            otpFields[i].setMinimumSize(new Dimension(40, 40));
            otpFields[i].setHorizontalAlignment(JTextField.CENTER);
            otpFields[i].setOpaque(false);
            otpFields[i].setBackground(Color.WHITE);
            otpFields[i].setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            otpFields[i].setForeground(new Color(31, 41, 55)); // Dark text

            // Add focus listeners for border styling
            otpFields[i].addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    JTextField field = (JTextField) e.getSource();
                    field.putClientProperty("focused", true);
                    field.repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    JTextField field = (JTextField) e.getSource();
                    field.putClientProperty("focused", false);
                    field.repaint();
                }
            });

            // Limit to single digit and auto-focus next field
            otpFields[i].setDocument(new javax.swing.text.PlainDocument() {
                @Override
                public void insertString(int offs, String str, javax.swing.text.AttributeSet a)
                        throws javax.swing.text.BadLocationException {
                    if (str == null || !str.matches("\\d"))
                        return;
                    if (getLength() == 0) {
                        super.insertString(offs, str, a);
                        // Auto-focus next field
                        SwingUtilities.invokeLater(() -> {
                            if (index < 3) {
                                otpFields[index + 1].requestFocus();
                            }
                        });
                    }
                }
            });

            // Handle backspace to move to previous field
            otpFields[i].addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(java.awt.event.KeyEvent e) {
                    if (e.getKeyCode() == java.awt.event.KeyEvent.VK_BACK_SPACE) {
                        if (otpFields[index].getText().isEmpty() && index > 0) {
                            otpFields[index - 1].requestFocus();
                            otpFields[index - 1].setText("");
                        }
                    }
                }
            });

            otpPanel.add(otpFields[i]);

            // Add spacing between fields (except after last field)
            if (i < 3) {
                otpPanel.add(Box.createHorizontalStrut(12));
            }
        }

        // Focus first field initially
        SwingUtilities.invokeLater(() -> otpFields[0].requestFocus());

        roundedPanel.add(otpPanel);
        roundedPanel.add(Box.createVerticalStrut(25));

        // Confirm Code button with improved styling
        JButton confirmButton = new JButton("Confirm Code") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Paint text
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        confirmButton.setFont(new Font("DM Sans", Font.BOLD, 15));
        confirmButton.setPreferredSize(new Dimension(320, 48));
        confirmButton.setMaximumSize(new Dimension(320, 48));
        confirmButton.setBackground(Color.BLACK); // Dark gray/black
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setBorderPainted(false);
        confirmButton.setFocusPainted(false);
        confirmButton.setContentAreaFilled(false);
        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add hover effect
        confirmButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                confirmButton.setBackground(new Color(55, 65, 81)); // Lighter on hover
                confirmButton.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                confirmButton.setBackground(Color.BLACK); // Original color
                confirmButton.repaint();
            }
        });

        confirmButton.addActionListener(e -> {
            // Collect OTP from all 4 fields
            StringBuilder enteredOTP = new StringBuilder();
            for (JTextField field : otpFields) {
                enteredOTP.append(field.getText().trim());
            }

            if (enteredOTP.toString().equals(correctOTP)) {
                dialog.dispose();
                glassPane.setVisible(false);
                // Show email update dialog
                showEmailUpdateDialog(email);
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid code. Please try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                // Clear all fields and focus first one
                for (JTextField field : otpFields) {
                    field.setText("");
                }
                otpFields[0].requestFocus();
            }
        });

        roundedPanel.add(confirmButton);

        dialog.add(roundedPanel);
        dialog.setVisible(true);
    }

    private void showEmailUpdateDialog(String currentEmail) {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "Update Email Address", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions
        dialog.setSize(380, 360);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        roundedPanel.setBackground(Color.WHITE);

        // Header panel with close button at top-right
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the X symbol manually
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.0f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw two diagonal lines to form an X
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(107, 114, 128));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(32, 32));
        closeButton.setMinimumSize(new Dimension(32, 32));
        closeButton.setMaximumSize(new Dimension(32, 32));

        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(headerPanel);
        roundedPanel.add(Box.createVerticalStrut(10));

        // Title label - left aligned
        JLabel titleLabel = new JLabel("Update Email Address");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setAlignmentX(0.0f);

        roundedPanel.add(titleLabel);
        roundedPanel.add(Box.createVerticalStrut(15));

        // Previous email display
        JLabel previousEmailLabel = new JLabel("Previous Email Address");
        previousEmailLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        previousEmailLabel.setAlignmentX(0.0f);

        // Create rounded input field for current email (read-only)
        JTextField currentEmailField = new JTextField(currentEmail) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Paint border
                g2d.setColor(new Color(209, 213, 219));
                g2d.setStroke(new BasicStroke(1.0f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                super.paintComponent(g2d);
                g2d.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                // Don't paint the default border
            }
        };
        currentEmailField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        currentEmailField.setMaximumSize(new Dimension(300, 40));
        currentEmailField.setPreferredSize(new Dimension(300, 40));
        currentEmailField.setAlignmentX(0.0f);
        currentEmailField.setEditable(false);
        currentEmailField.setOpaque(false);
        currentEmailField.setBackground(Color.WHITE);
        currentEmailField.setForeground(Color.GRAY);
        currentEmailField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        roundedPanel.add(previousEmailLabel);
        roundedPanel.add(Box.createVerticalStrut(8));
        roundedPanel.add(currentEmailField);
        roundedPanel.add(Box.createVerticalStrut(15));

        // New email input
        JLabel newEmailLabel = new JLabel("New Email Address");
        newEmailLabel.setFont(new Font("DM Sans", Font.BOLD, 13));
        newEmailLabel.setAlignmentX(0.0f);

        JTextField newEmailField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Paint border
                g2d.setColor(new Color(209, 213, 219));
                g2d.setStroke(new BasicStroke(1.0f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                super.paintComponent(g2d);
                g2d.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                // Don't paint the default border
            }
        };
        newEmailField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        newEmailField.setMaximumSize(new Dimension(300, 40));
        newEmailField.setPreferredSize(new Dimension(300, 40));
        newEmailField.setAlignmentX(0.0f);
        newEmailField.setOpaque(false);
        newEmailField.setBackground(Color.WHITE);
        newEmailField.setForeground(Color.GRAY);
        newEmailField.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        roundedPanel.add(newEmailLabel);
        roundedPanel.add(Box.createVerticalStrut(8));
        roundedPanel.add(newEmailField);
        roundedPanel.add(Box.createVerticalStrut(20));

        // Confirm button
        JButton confirmButton = new JButton("Confirm") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Paint text
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        confirmButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        confirmButton.setPreferredSize(new Dimension(300, 45));
        confirmButton.setMaximumSize(new Dimension(300, 45));
        confirmButton.setBackground(Color.BLACK);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setBorderPainted(false);
        confirmButton.setFocusPainted(false);
        confirmButton.setContentAreaFilled(false);
        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmButton.setAlignmentX(0.0f);

        confirmButton.addActionListener(e -> {
            String newEmail = newEmailField.getText().trim();

            // Comprehensive validation using new method
            String validationError = validateEmailForUpdate(newEmail, currentEmail);
            if (validationError != null) {
                JOptionPane.showMessageDialog(dialog, validationError, "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Set loading state
            confirmButton.setEnabled(false);
            confirmButton.setText("Updating...");
            confirmButton.setCursor(new Cursor(Cursor.WAIT_CURSOR));
            newEmailField.setEditable(false);

            // Use SwingWorker for background processing
            SwingWorker<Boolean, Void> updateWorker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    // Simulate additional validation checks (e.g., database uniqueness check)
                    Thread.sleep(500); // Brief delay for user feedback

                    // Check if email already exists in database
                    if (isEmailAlreadyRegistered(newEmail)) {
                        throw new Exception("Email address is already registered by another user.");
                    }

                    // Perform the actual email update in database
                    return updateUserEmail(getCurrentUserId(), newEmail);
                }

                @Override
                protected void done() {
                    try {
                        boolean updateSuccess = get();

                        // Restore button state
                        confirmButton.setEnabled(true);
                        confirmButton.setText("Confirm");
                        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        newEmailField.setEditable(true);

                        if (updateSuccess) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Email address updated successfully!\nPlease log in with your new email address.",
                                    "Success",
                                    JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            glassPane.setVisible(false);

                            // Refresh the profile settings to show new email
                            refreshProfileSettings();
                        } else {
                            JOptionPane.showMessageDialog(dialog,
                                    "Failed to update email address in database. Please try again.",
                                    "Database Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        // Restore button state on error
                        confirmButton.setEnabled(true);
                        confirmButton.setText("Confirm");
                        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        newEmailField.setEditable(true);

                        JOptionPane.showMessageDialog(dialog,
                                ex.getMessage(),
                                "Update Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };

            updateWorker.execute();
        });

        roundedPanel.add(confirmButton);

        dialog.add(roundedPanel);
        dialog.setVisible(true);

        // Focus on new email field
        SwingUtilities.invokeLater(() -> newEmailField.requestFocus());
    }

    private boolean updateUserEmail(int userId, String newEmail) {
        try {
            UserDAO userDAO = new UserDAO();
            return userDAO.updateEmail(userId, newEmail);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void refreshProfileSettings() {
        // Refresh the current profile settings display
        // This would typically involve reloading the data and updating the UI
        SwingUtilities.invokeLater(() -> {
            // You might want to refresh the parent UI or just the email display
            parentUI.showProfileSettings(); // Assuming parentUI has this method
        });
    }

    private boolean updateUsername(String newUsername) {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                UserDAO userDAO = new UserDAO();
                return userDAO.updateUsername(currentUserId, newUsername);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Comprehensive username validation for editing (returns error string or null
     * if valid)
     */
    private String validateUsernameForSave(String newUsername, String currentUsername) {
        // 1. Check if username is empty
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return "Username cannot be empty.";
        }

        String trimmed = newUsername.trim();

        // 2. Check if it's the same as current username
        if (trimmed.equals(currentUsername)) {
            return "New username must be different from your current username.";
        }

        // 3. Length validation
        if (trimmed.length() < 3) {
            return "Username must be at least 3 characters long.";
        }

        if (trimmed.length() > 20) {
            return "Username must be 20 characters or less.";
        }

        // 4. Character validation
        if (!trimmed.matches("^[a-zA-Z0-9_]+$")) {
            return "Username can only contain letters, numbers, and underscores.";
        }

        // 5. Advanced rules
        if (trimmed.contains("__")) {
            return "Username cannot contain consecutive underscores.";
        }

        if (trimmed.startsWith("_")) {
            return "Username cannot start with an underscore.";
        }

        if (trimmed.endsWith("_")) {
            return "Username cannot end with an underscore.";
        }

        // 6. Database availability check
        if (!isUsernameAvailableForEdit(trimmed)) {
            return "Username is already taken. Please choose a different username.";
        }

        return null; // Valid username
    }

    /**
     * Real-time username validation for edit dialog
     */
    private boolean validateUsernameForEdit(String username, String currentUsername, JLabel errorLabel,
            JLabel counterLabel) {
        if (username == null || username.trim().isEmpty()) {
            setUsernameEditError("Username is required", errorLabel);
            updateUsernameCharacterCounter(counterLabel, 0);
            return false;
        }

        String trimmed = username.trim();
        updateUsernameCharacterCounter(counterLabel, trimmed.length());

        // Check if same as current username
        if (trimmed.equals(currentUsername)) {
            setUsernameEditError("Username unchanged", errorLabel);
            return false;
        }

        // Progressive validation
        if (trimmed.length() < 3) {
            if (trimmed.length() == 1) {
                setUsernameEditError("Keep typing... (minimum 3 characters)", errorLabel);
            } else {
                setUsernameEditError("Almost there! Need " + (3 - trimmed.length()) + " more", errorLabel);
            }
            return false;
        }

        if (trimmed.length() > 20) {
            setUsernameEditError("Too long! Maximum 20 characters", errorLabel);
            return false;
        }

        // Character validation with specific feedback
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                setUsernameEditError("'" + c + "' is not allowed. Use letters, numbers, or _", errorLabel);
                return false;
            }
        }

        // Advanced rules
        if (trimmed.contains("__")) {
            setUsernameEditError("Avoid consecutive underscores", errorLabel);
            return false;
        }

        if (trimmed.startsWith("_")) {
            setUsernameEditError("Cannot start with underscore", errorLabel);
            return false;
        }

        if (trimmed.endsWith("_")) {
            setUsernameEditError("Cannot end with underscore", errorLabel);
            return false;
        }

        // Database availability check
        if (isUsernameAvailableForEdit(trimmed)) {
            setUsernameEditError("✓ Available!", errorLabel);
            return true;
        } else {
            setUsernameEditError("Username already taken", errorLabel);
            return false;
        }
    }

    /**
     * Set username error message for edit dialog
     */
    private void setUsernameEditError(String message, JLabel errorLabel) {
        errorLabel.setText(message);
        if (message.startsWith("✓")) {
            errorLabel.setForeground(new Color(34, 197, 94)); // Green for success
        } else if (!message.isEmpty()) {
            errorLabel.setForeground(new Color(220, 53, 69)); // Red for errors
        } else {
            errorLabel.setForeground(new Color(107, 114, 128)); // Gray for neutral
        }
    }

    /**
     * Update character counter for username edit
     */
    private void updateUsernameCharacterCounter(JLabel counterLabel, int count) {
        counterLabel.setText(count + "/20");
        // Keep consistent gray color (no color coding as requested)
        counterLabel.setForeground(new Color(107, 114, 128));
    }

    /**
     * Check if username is available for editing
     */
    private boolean isUsernameAvailableForEdit(String username) {
        try {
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
            System.err.println("Error checking username availability for edit: " + e.getMessage());
            return true; // Assume available on error for better UX
        }
    }

    private void refreshUsernameDisplay(String newUsername) {
        // Update the username label directly if we have a reference
        if (usernameValueLabel != null) {
            usernameValueLabel.setText(newUsername);
            usernameValueLabel.revalidate();
            usernameValueLabel.repaint();
        }

        // Also refresh the entire panel to ensure all components are updated
        revalidate();
        repaint();
    }

    private void handleBudgetGoalClick() {
        // Show BudgetGoalUI when right arrow button is clicked
        if (parentUI != null) {
            // Reset scroll position to top BEFORE removing the panel
            resetScrollPositionToTop();

            // Force the ProfileSettings panel to be removed from its parent container
            Container parent = this.getParent();
            if (parent != null) {
                parent.remove(this);
                parent.revalidate();
                parent.repaint();
            }

            // Also make this panel invisible as a backup
            this.setVisible(false);

            // Now show the BudgetGoalUI
            parentUI.showBudgetGoalUI();
        }
    }

    private void resetScrollPositionToTop() {
        // Find the scroll pane that contains this panel and reset its position
        Container parent = this.getParent();
        while (parent != null) {
            if (parent instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) parent;
                // Reset scroll position to top
                scrollPane.getVerticalScrollBar().setValue(0);
                // Also reset the viewport position
                scrollPane.getViewport().setViewPosition(new Point(0, 0));
                break;
            }
            parent = parent.getParent();
        }
    }

    private void handleChangePassword() {
        showEditPasswordDialog();
    }

    private boolean isGoogleLoginMethod() {
        // Check if current user logged in via Google by checking login method in
        // database
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                UserDAO userDAO = new UserDAO();
                User user = userDAO.findById(currentUserId);
                if (user != null) {
                    String loginMethod = user.getLoginMethod();
                    return "google".equalsIgnoreCase(loginMethod);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; // Default to password method if unable to determine
    }

    private void editBannerImage() {
        // Check if user already has a banner
        if (originalBannerImage != null) {
            showBannerOptionsDialog();
        } else {
            showBannerUploadDialog();
        }
    }

    private void showBannerOptionsDialog() {
        String[] options = { "Update Image", "Delete Image", "Cancel" };
        int choice = showCenteredOptionDialog(
                "What would you like to do with your banner image?",
                "Banner Options",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                options,
                options[0] // Default to "Update Image"
        );

        switch (choice) {
            case 0: // Update Image
                showBannerUploadDialog();
                break;
            case 1: // Delete Image
                deleteBannerImage();
                break;
            case 2: // Cancel
            default:
                // Do nothing - user cancelled
                break;
        }
    }

    private void deleteBannerImage() {
        // Confirm deletion with user
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete your banner image?\nThis action cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int currentUserId = getCurrentUserId();
                if (currentUserId > 0) {
                    // Get current active banner ID
                    int activeBannerId = bannerDAO.getActiveBannerId(currentUserId);

                    if (activeBannerId > 0) {
                        // Get banner path for file deletion
                        String bannerPath = bannerDAO.getActiveBanner(currentUserId);

                        // Delete from database
                        if (bannerDAO.deleteBanner(activeBannerId)) {
                            // Delete the banner file from filesystem
                            if (bannerPath != null && !bannerPath.isEmpty()) {
                                bannerDAO.deleteBannerFile(bannerPath);
                            }

                            // Clear the current banner image
                            originalBannerImage = null;
                            currentBannerImage = null;

                            // Update the banner display
                            if (bannerCard != null) {
                                bannerCard.repaint();
                            }

                            // Show success message
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Banner image deleted successfully!",
                                    "Success",
                                    JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Failed to delete banner image from database.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "No banner image found to delete.",
                                "Info",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error deleting banner image: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void showBannerUploadDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

        // Create glass pane for dimmed background
        JComponent glassPane = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                // Draw semi-transparent dark overlay
                g2d.setColor(new Color(0, 0, 0, 120)); // 120/255 opacity
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        glassPane.setOpaque(false);
        glassPane.setVisible(true);

        // Store original glass pane to restore later
        Component originalGlassPane = parentFrame.getGlassPane();

        // Create a custom dialog first (non-modal to allow glass pane events)
        JDialog dialog = new JDialog(parentFrame, "Upload Banner Image", false);

        // Create key event dispatcher for Esc key
        KeyEventDispatcher escKeyDispatcher = new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && e.getID() == KeyEvent.KEY_PRESSED) {
                    dialog.dispose();
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(this);
                    return true;
                }
                return false;
            }
        };

        // Add click listener to glass pane to close dialog when clicking outside
        glassPane.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                Rectangle dialogBounds = dialog.getBounds();
                Point clickPoint = e.getLocationOnScreen();

                if (!dialogBounds.contains(clickPoint)) {
                    dialog.dispose();
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
                }
            }
        });

        // Add mouse motion listener to ensure glass pane intercepts all mouse events
        glassPane.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            // Empty listener to ensure glass pane intercepts mouse motion events
        });

        // Set and show the dimming glass pane
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);
        dialog.setLayout(new BorderLayout());
        dialog.setUndecorated(true);

        // Set dialog size
        dialog.setSize(400, 300);

        // Center dialog on screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - dialog.getWidth()) / 2;
        int y = (screenSize.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);

        // Make dialog background transparent
        dialog.setBackground(new Color(0, 0, 0, 0));

        // Set rounded shape for the dialog
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 12, 12));

        // Make dialog always on top
        dialog.setAlwaysOnTop(true);

        // Add the key event dispatcher
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(escKeyDispatcher);

        // Create main panel with rounded corners and white background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw clean white background with rounded corners
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Draw subtle border
                g2d.setColor(new Color(229, 231, 235));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        // Header panel with close button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        // Close button (X)
        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(1.5f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 3;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                g2d.drawLine(centerX - margin / 2, centerY - margin / 2, centerX + margin / 2, centerY + margin / 2);
                g2d.drawLine(centerX + margin / 2, centerY - margin / 2, centerX - margin / 2, centerY + margin / 2);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175));
        closeButton.setOpaque(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(24, 24));

        // Add hover effect for close button
        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(107, 114, 128));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(156, 163, 175));
            }
        });

        closeButton.addActionListener(e -> {
            dialog.dispose();
            parentFrame.setGlassPane(originalGlassPane);
            originalGlassPane.setVisible(false);
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Add spacing after header
        contentPanel.add(Box.createVerticalStrut(12));

        // Drag and drop area
        JPanel dropArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw dashed border
                g2d.setColor(Color.BLACK);
                g2d.setStroke(
                        new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 8 }, 0));
                g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 12, 12);

                g2d.dispose();
            }
        };
        dropArea.setLayout(new BorderLayout());
        dropArea.setOpaque(false);
        dropArea.setPreferredSize(new Dimension(340, 160));
        dropArea.setMaximumSize(new Dimension(340, 160));
        dropArea.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Drop area content
        JPanel dropContent = new JPanel();
        dropContent.setLayout(new BoxLayout(dropContent, BoxLayout.Y_AXIS));
        dropContent.setOpaque(false);

        // Upload icon using upload.png
        JLabel uploadIcon = new JLabel();
        ImageIcon uploadIconImage = com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/upload.png", 32, 32);
        if (uploadIconImage != null) {
            uploadIcon.setIcon(uploadIconImage);
        }
        uploadIcon.setPreferredSize(new Dimension(40, 40));
        uploadIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadIcon.setHorizontalAlignment(SwingConstants.CENTER);
        uploadIcon.setVerticalAlignment(SwingConstants.CENTER);

        // Main text
        JLabel mainText = new JLabel("Select your image or drag and drop");
        mainText.setFont(new Font("DM Sans", Font.PLAIN, 14));
        mainText.setForeground(Color.GRAY);
        mainText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Sub text
        JLabel subText = new JLabel("You can upload PNG, JPG, JPEG files");
        subText.setFont(new Font("DM Sans", Font.PLAIN, 10));
        subText.setForeground(Color.GRAY);
        subText.setAlignmentX(Component.CENTER_ALIGNMENT);

        dropContent.add(uploadIcon);
        dropContent.add(Box.createVerticalStrut(6));
        dropContent.add(mainText);
        dropContent.add(Box.createVerticalStrut(6));
        dropContent.add(subText);

        dropArea.add(dropContent, BorderLayout.CENTER);
        contentPanel.add(dropArea);
        contentPanel.add(Box.createVerticalStrut(16));

        // Browse Files button
        JButton browseButton = new JButton("Browse Files") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded black background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Draw text
                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);

                g2d.dispose();
            }
        };
        browseButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        browseButton.setForeground(Color.WHITE);
        browseButton.setBackground(Color.BLACK);
        browseButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        browseButton.setFocusPainted(false);
        browseButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        browseButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        browseButton.setPreferredSize(new Dimension(340, 42));
        browseButton.setMaximumSize(new Dimension(340, 42));
        browseButton.setOpaque(false);

        // Add hover effect for browse button
        browseButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                browseButton.setBackground(new Color(55, 65, 81));
                browseButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                browseButton.setBackground(Color.BLACK);
                browseButton.repaint();
            }
        });

        // Browse button action
        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png"));

            int result = fileChooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                // Don't dispose dialog yet - pass it to preview dialog to handle
                showImagePreviewDialog(selectedFile, parentFrame, originalGlassPane, dialog, escKeyDispatcher);
            }
        });

        // Add click listener to drop area for file selection
        dropArea.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                browseButton.doClick(); // Trigger the same action as browse button
            }
        });
        dropArea.setCursor(new Cursor(Cursor.HAND_CURSOR));

        contentPanel.add(browseButton);

        // Add panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Add main panel to dialog
        dialog.add(mainPanel);

        // Make dialog visible
        dialog.setVisible(true);
    }

    private void showImagePreviewDialog(File selectedFile, JFrame parentFrame, Component originalGlassPane,
            JDialog uploadDialog, KeyEventDispatcher uploadEscDispatcher) {
        // First, hide the upload dialog but keep glass pane
        uploadDialog.setVisible(false);

        // Remove the upload dialog's key dispatcher
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(uploadEscDispatcher);

        // Get the current glass pane (which should still be the dimming one) and reuse
        // it
        JComponent glassPane = (JComponent) parentFrame.getGlassPane();

        // Make sure it stays visible and maintains the dimming effect
        glassPane.setVisible(true);
        parentFrame.repaint();

        // Create preview dialog
        JDialog previewDialog = new JDialog(parentFrame, "Image Preview", false);

        // Create key event dispatcher for Esc key
        KeyEventDispatcher escKeyDispatcher = new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && e.getID() == KeyEvent.KEY_PRESSED) {
                    previewDialog.dispose();
                    uploadDialog.dispose(); // Also dispose upload dialog
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(this);
                    return true;
                }
                return false;
            }
        };

        // Add click listener to glass pane
        glassPane.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                Rectangle dialogBounds = previewDialog.getBounds();
                Point clickPoint = e.getLocationOnScreen();

                if (!dialogBounds.contains(clickPoint)) {
                    previewDialog.dispose();
                    uploadDialog.dispose(); // Also dispose upload dialog
                    parentFrame.setGlassPane(originalGlassPane);
                    originalGlassPane.setVisible(false);
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
                }
            }
        });

        glassPane.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
        });

        previewDialog.setLayout(new BorderLayout());
        previewDialog.setUndecorated(true);
        previewDialog.setSize(400, 300);

        // Center dialog
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - previewDialog.getWidth()) / 2;
        int y = (screenSize.height - previewDialog.getHeight()) / 2;
        previewDialog.setLocation(x, y);

        previewDialog.setBackground(new Color(0, 0, 0, 0));
        previewDialog.setShape(
                new RoundRectangle2D.Double(0, 0, previewDialog.getWidth(), previewDialog.getHeight(), 12, 12));
        previewDialog.setAlwaysOnTop(true);

        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(escKeyDispatcher);

        // Create main panel
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2d.setColor(new Color(229, 231, 235));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2d.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Header with close button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(1.5f));

                int size = Math.min(getWidth(), getHeight());
                int margin = size / 3;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                g2d.drawLine(centerX - margin / 2, centerY - margin / 2, centerX + margin / 2, centerY + margin / 2);
                g2d.drawLine(centerX + margin / 2, centerY - margin / 2, centerX - margin / 2, centerY + margin / 2);

                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175));
        closeButton.setOpaque(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(24, 24));

        closeButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(107, 114, 128));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                closeButton.setForeground(new Color(156, 163, 175));
            }
        });

        closeButton.addActionListener(e -> {
            previewDialog.dispose();
            uploadDialog.dispose(); // Also dispose upload dialog
            parentFrame.setGlassPane(originalGlassPane);
            originalGlassPane.setVisible(false);
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Image preview area with rounded corners
        JPanel imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }

            @Override
            public void paint(Graphics g) {
                super.paint(g);

                // Draw the border AFTER everything else is painted
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded border (black outline) - on top of everything including children
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

                g2d.dispose();
            }
        };
        imagePanel.setLayout(new BorderLayout());
        imagePanel.setOpaque(true);
        imagePanel.setBackground(Color.WHITE);
        imagePanel.setPreferredSize(new Dimension(340, 160));
        imagePanel.setMaximumSize(new Dimension(340, 160));

        // Load and display the selected image with rounded corners and delete icon
        try {
            ImageIcon originalIcon = new ImageIcon(selectedFile.getPath());
            Image originalImage = originalIcon.getImage();

            // Wait for image to load completely
            if (originalImage.getWidth(null) == -1 || originalImage.getHeight(null) == -1) {
                // Image not loaded yet, wait
                MediaTracker tracker = new MediaTracker(new JLabel());
                tracker.addImage(originalImage, 0);
                tracker.waitForAll();
            }

            int originalWidth = originalImage.getWidth(null);
            int originalHeight = originalImage.getHeight(null);

            if (originalWidth <= 0 || originalHeight <= 0) {
                throw new Exception("Invalid image dimensions");
            }

            // Use imagePanel dimensions but leave space for the 2px border
            int panelWidth = 340;
            int panelHeight = 160;
            int borderWidth = 2;

            // Image area should be smaller to leave room for border
            int imageWidth = panelWidth - (borderWidth * 2); // 336px
            int imageHeight = panelHeight - (borderWidth * 2); // 156px

            // Create the final image using the smaller image area dimensions
            BufferedImage finalImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = finalImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            // Create rounded corners for the image (12px radius to match dialog)
            int cornerRadius = 12;

            // Fill with white background (rounded)
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, imageWidth, imageHeight, cornerRadius, cornerRadius);

            // Set rounded clip for the image
            g2d.setClip(new RoundRectangle2D.Double(0, 0, imageWidth, imageHeight, cornerRadius, cornerRadius));

            // Scale the image to fill the image area (may crop to maintain aspect ratio)
            double imageAspect_ratio = (double) imageWidth / imageHeight;
            double imageAspect = (double) originalWidth / originalHeight;

            int scaledWidth, scaledHeight;
            int drawX, drawY;

            if (imageAspect > imageAspect_ratio) {
                // Image is wider than image area - scale to image height and crop width
                scaledHeight = imageHeight;
                scaledWidth = (int) (imageHeight * imageAspect);
                drawX = (imageWidth - scaledWidth) / 2;
                drawY = 0;
            } else {
                // Image is taller than image area - scale to image width and crop height
                scaledWidth = imageWidth;
                scaledHeight = (int) (imageWidth / imageAspect);
                drawX = 0;
                drawY = (imageHeight - scaledHeight) / 2;
            }

            // Draw the scaled image to fill the panel (will be clipped to rounded shape)
            g2d.drawImage(originalImage, drawX, drawY, scaledWidth, scaledHeight, null);

            // Remove clip for drawing the delete icon (so it appears on top)
            g2d.setClip(null);

            // Draw delete icon (larger with rounded gray background)
            int iconSize = 28; // Increased from 20 to 28
            int iconX = imageWidth - iconSize - 8;
            int iconY = 8;

            // Draw circular light gray background
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillOval(iconX, iconY, iconSize, iconSize);

            // Load and draw the delete icon (with moderate padding inside circle)
            int padding = 4; // Padding for larger circle
            int actualIconSize = iconSize - (padding * 2); // 20px icon in 28px circle
            ImageIcon deleteIcon = com.budgetmate.utils.ImageUtils.loadHighResIcon("/icons/delete.png", actualIconSize,
                    actualIconSize);
            if (deleteIcon != null) {
                // Center the icon within the circular background with padding
                int iconCenterX = iconX + padding;
                int iconCenterY = iconY + padding;
                g2d.drawImage(deleteIcon.getImage(), iconCenterX, iconCenterY, actualIconSize, actualIconSize, null);
            } else {
                // Fallback: draw white X on gray circle with padding
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(1.5f));
                int margin = padding + 1; // 5px margin for X
                g2d.drawLine(iconX + margin, iconY + margin, iconX + iconSize - margin, iconY + iconSize - margin);
                g2d.drawLine(iconX + iconSize - margin, iconY + margin, iconX + margin, iconY + iconSize - margin);
            }

            g2d.dispose();

            ImageIcon finalIcon = new ImageIcon(finalImage);

            // Create a simple JLabel with border insets
            JLabel imageLabel = new JLabel(finalIcon);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setVerticalAlignment(SwingConstants.CENTER);
            imageLabel.setBorder(BorderFactory.createEmptyBorder(borderWidth, borderWidth, borderWidth, borderWidth));

            // Add mouse listener for delete icon click
            imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    // Check if click is within delete icon area (accounting for border)
                    int clickX = e.getX() - borderWidth; // Account for border inset
                    int clickY = e.getY() - borderWidth; // Account for border inset

                    int iconX = imageWidth - 28 - 8; // Updated for larger icon size
                    int iconY = 8;

                    if (clickX >= iconX && clickX <= iconX + 28 && clickY >= iconY && clickY <= iconY + 28) {
                        // Delete icon clicked - close preview dialog and return to upload dialog
                        previewDialog.dispose();
                        uploadDialog.setVisible(true); // Show upload dialog again
                    }
                }
            });

            imageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            imagePanel.add(imageLabel, BorderLayout.CENTER);

        } catch (Exception e) {
            JLabel errorLabel = new JLabel("Could not load image");
            errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            errorLabel.setVerticalAlignment(SwingConstants.CENTER);
            errorLabel.setForeground(Color.GRAY);
            imagePanel.add(errorLabel, BorderLayout.CENTER);
        }

        contentPanel.add(imagePanel);
        contentPanel.add(Box.createVerticalStrut(16));

        // Upload button
        JButton uploadButton = new JButton("Upload") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);

                g2d.dispose();
            }
        };
        uploadButton.setFont(new Font("DM Sans", Font.PLAIN, 14));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setBackground(Color.BLACK);
        uploadButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        uploadButton.setFocusPainted(false);
        uploadButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        uploadButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadButton.setPreferredSize(new Dimension(340, 42));
        uploadButton.setMaximumSize(new Dimension(340, 42));
        uploadButton.setOpaque(false);

        uploadButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                uploadButton.setBackground(new Color(55, 65, 81));
                uploadButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                uploadButton.setBackground(Color.BLACK);
                uploadButton.repaint();
            }
        });

        uploadButton.addActionListener(e -> {
            previewDialog.dispose();
            uploadDialog.dispose(); // Also dispose upload dialog
            parentFrame.setGlassPane(originalGlassPane);
            originalGlassPane.setVisible(false);
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escKeyDispatcher);
            processBannerImage(selectedFile);
        });

        contentPanel.add(uploadButton);

        // Add panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        previewDialog.add(mainPanel);

        // Ensure glass pane is properly rendered before showing dialog
        SwingUtilities.invokeLater(() -> {
            previewDialog.setVisible(true);
        });
    }

    private void processBannerImage(File imageFile) {
        try {
            // Validate file type
            String fileName = imageFile.getName().toLowerCase();
            if (!fileName.endsWith(".png") && !fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg")) {
                JOptionPane.showMessageDialog(this, "Please select a valid image file (PNG, JPG, or JPEG).",
                        "Invalid File Type", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate file size (max 5MB for banners)
            double fileSizeInMB = (double) imageFile.length() / (1024 * 1024);
            if (fileSizeInMB > 5.0) {
                JOptionPane.showMessageDialog(this, "Banner file size must be less than 5MB.",
                        "File Too Large", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Load and validate the image
            java.awt.Image image = javax.imageio.ImageIO.read(imageFile);
            if (image == null) {
                JOptionPane.showMessageDialog(this, "Unable to read the selected image file.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check minimum dimensions
            int width = image.getWidth(null);
            int height = image.getHeight(null);
            if (width < 400 || height < 100) {
                int result = JOptionPane.showConfirmDialog(this,
                        "The selected image is quite small (" + width + "x" + height + ").\n" +
                                "For best results, use an image with dimensions at least 800x200 pixels.\n\n" +
                                "Do you want to continue anyway?",
                        "Small Image Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Confirm and save banner
            confirmBannerImage(imageFile, width, height, fileSizeInMB);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error processing image: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmBannerImage(File imageFile, int width, int height, double fileSizeInMB) {
        try {
            // Load the original image from file
            ImageIcon imageIcon = new ImageIcon(imageFile.getAbsolutePath());
            originalBannerImage = imageIcon.getImage();

            // Keep the original image for dynamic scaling
            // The banner card will scale it automatically in paintComponent

            // Save banner to database
            saveBannerToDatabase(imageFile, width, height, fileSizeInMB);

            // Update the banner display
            if (bannerCard != null) {
                bannerCard.repaint();
            }

            // Show success message centered on screen
            showCenteredMessage(
                    "Banner image uploaded successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading banner image: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveBannerToDatabase(java.io.File imageFile, int width, int height, double fileSizeInMB) {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                // Get the old active banner before saving the new one
                int oldBannerId = bannerDAO.getActiveBannerId(currentUserId);
                String oldBannerPath = null;

                if (oldBannerId > 0) {
                    // Get the old banner path for file deletion
                    try (java.sql.ResultSet rs = bannerDAO.getUserBanners(currentUserId)) {
                        if (rs != null) {
                            while (rs.next()) {
                                if (rs.getInt("id") == oldBannerId) {
                                    oldBannerPath = rs.getString("banner_path");
                                    break;
                                }
                            }
                        }
                    }
                }

                // Copy image to resources/banners folder and get relative path
                String relativePath = copyImageToResources(imageFile);

                if (relativePath != null) {
                    String bannerName = imageFile.getName();
                    long fileSize = imageFile.length();
                    String dimensions = width + "x" + height;

                    // Save to database with relative path
                    int bannerId = bannerDAO.saveBanner(currentUserId, relativePath, bannerName, fileSize, dimensions);

                    if (bannerId > 0) {
                        // Set this banner as active
                        bannerDAO.setActiveBanner(currentUserId, bannerId);

                        // Delete the old banner from database and filesystem
                        if (oldBannerId > 0) {
                            // Delete from database
                            if (bannerDAO.deleteBanner(oldBannerId)) {
                                // Delete the old banner file from filesystem
                                if (oldBannerPath != null) {
                                    bannerDAO.deleteBannerFile(oldBannerPath);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
    }

    private String copyImageToResources(java.io.File imageFile) {
        try {
            // Create resources/banners directory if it doesn't exist
            java.io.File resourcesDir = new java.io.File("src/main/resources/banners");
            if (!resourcesDir.exists()) {
                resourcesDir.mkdirs();
            }

            // Generate unique filename with timestamp
            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String originalName = imageFile.getName();
            String extension = "";
            int lastDotIndex = originalName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                extension = originalName.substring(lastDotIndex);
            }

            String newFileName = "banner_" + timestamp + extension;
            java.io.File destinationFile = new java.io.File(resourcesDir, newFileName);

            // Copy the file
            java.nio.file.Files.copy(imageFile.toPath(), destinationFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Return relative path from project root
            return "src/main/resources/banners/" + newFileName;

        } catch (Exception e) {
            return null;
        }
    }

    private void loadBannerFromDatabase() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                String bannerPath = bannerDAO.getActiveBanner(currentUserId);
                if (bannerPath != null && !bannerPath.isEmpty()) {
                    // Convert relative path to absolute path for loading
                    java.io.File bannerFile = new java.io.File(bannerPath);
                    if (bannerFile.exists()) {
                        // Load the original banner image
                        ImageIcon imageIcon = new ImageIcon(bannerPath);
                        originalBannerImage = imageIcon.getImage();

                        // Store original image for dynamic scaling

                        // Update the display
                        if (bannerCard != null) {
                            bannerCard.repaint();
                        }
                    } else {
                        // Try to load from classpath as fallback
                        try {
                            String classpathPath = bannerPath.replace("src/main/resources/", "");
                            java.net.URL imageUrl = getClass().getClassLoader().getResource(classpathPath);
                            if (imageUrl != null) {
                                ImageIcon imageIcon = new ImageIcon(imageUrl);
                                originalBannerImage = imageIcon.getImage();

                                // Store original image for dynamic scaling

                                if (bannerCard != null) {
                                    bannerCard.repaint();
                                }
                            }
                        } catch (Exception fallbackEx) {
                            // Silent fallback - no need to log this
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
    }

    private void replaceProfilePicture() {
        // Check if user already has a custom profile image
        if (hasCustomProfileImage()) {
            showProfileImageOptionsDialog();
        } else {
            // No custom image, directly open file chooser
            showProfileImageFileChooser();
        }
    }

    /**
     * Check if user has a custom profile image (not default)
     */
    private boolean hasCustomProfileImage() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                User user = userDAO.findById(currentUserId);
                return user != null && user.getProfilePictureUrl() != null &&
                        !user.getProfilePictureUrl().isEmpty() &&
                        !user.getProfilePictureUrl().contains("default-profile.jpg");
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Show options dialog for existing profile image
     */
    private void showProfileImageOptionsDialog() {
        Object[] options = { "Replace Image", "Delete Image", "Cancel" };

        int choice = showCenteredOptionDialog(
                "You already have a profile image. What would you like to do?",
                "Profile Image Options",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                options,
                options[0]);

        switch (choice) {
            case 0: // Replace Image
                showProfileImageFileChooser();
                break;
            case 1: // Delete Image
                deleteProfileImage();
                break;
            case 2: // Cancel
            default:
                // Do nothing
                break;
        }
    }

    /**
     * Show file chooser for selecting new profile image
     */
    private void showProfileImageFileChooser() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            processProfileImage(selectedFile);
        }
    }

    /**
     * Delete the current profile image
     */
    private void deleteProfileImage() {
        int confirm = showCenteredOptionDialog(
                "Are you sure you want to delete your profile image?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                new Object[] { "Delete", "Cancel" },
                "Cancel");

        if (confirm == 0) { // Delete confirmed
            try {
                int currentUserId = getCurrentUserId();
                if (currentUserId > 0) {
                    // Get current profile image path
                    User user = userDAO.findById(currentUserId);
                    String oldProfileImagePath = user != null ? user.getProfilePictureUrl() : null;

                    // Update database to remove profile image
                    boolean success = userDAO.updateProfileImage(currentUserId, null);

                    if (success) {
                        // Delete old file from filesystem
                        if (oldProfileImagePath != null && !oldProfileImagePath.isEmpty()) {
                            deleteOldProfileImage(oldProfileImagePath);
                        }

                        // Reset to default image
                        ImageIcon defaultIcon = ImageUtils.loadHighResIcon("/profiles/default-profile.jpg", 60, 60);
                        currentProfileIcon = defaultIcon.getImage();
                        fileNameLabel.setText("default-profile.jpg");
                        profilePictureLabel.repaint();

                        // Update top bar profile icon
                        if (parentUI != null) {
                            parentUI.updateProfileIcon();
                        }

                        showCenteredMessage("Profile image deleted successfully!", "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        showCenteredMessage("Failed to delete profile image.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    showCenteredMessage("User not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                showCenteredMessage("Error deleting profile image: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void processProfileImage(File imageFile) {
        try {
            // Validate file type
            String fileName = imageFile.getName().toLowerCase();
            if (!fileName.endsWith(".png") && !fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg")) {
                JOptionPane.showMessageDialog(this, "Please select a valid image file (PNG, JPG, or JPEG).",
                        "Invalid File Type", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate file size (max 2MB for profile pictures)
            double fileSizeInMB = (double) imageFile.length() / (1024 * 1024);
            if (fileSizeInMB > 2.0) {
                JOptionPane.showMessageDialog(this, "Profile image file size must be less than 2MB.",
                        "File Too Large", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Load and validate the image
            java.awt.Image image = javax.imageio.ImageIO.read(imageFile);
            if (image == null) {
                JOptionPane.showMessageDialog(this, "Unable to read the selected image file.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check minimum dimensions
            int width = image.getWidth(null);
            int height = image.getHeight(null);
            if (width < 50 || height < 50) {
                int result = JOptionPane.showConfirmDialog(this,
                        "The selected image is quite small (" + width + "x" + height + ").\n" +
                                "For best results, use an image with dimensions at least 100x100 pixels.\n\n" +
                                "Do you want to continue anyway?",
                        "Small Image Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Save profile image
            saveProfileImageToDatabase(imageFile, width, height, fileSizeInMB);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error processing image: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveProfileImageToDatabase(File imageFile, int width, int height, double fileSizeInMB) {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                // Get the old profile image path before updating
                String oldProfileImagePath = null;
                try {
                    User user = userDAO.findById(currentUserId);
                    if (user != null && user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().isEmpty()) {
                        oldProfileImagePath = user.getProfilePictureUrl();
                    }
                } catch (Exception e) {
                    // Silent error handling
                }

                // Copy new image to resources/profiles folder and get relative path
                String relativePath = copyProfileImageToResources(imageFile);

                if (relativePath != null) {
                    // Load the new profile image
                    ImageIcon imageIcon = new ImageIcon(imageFile.getAbsolutePath());
                    currentProfileIcon = imageIcon.getImage();

                    // Update the filename label
                    fileNameLabel.setText(imageFile.getName());

                    // Repaint the profile picture to show the new image
                    if (profilePictureLabel != null) {
                        profilePictureLabel.repaint();
                    }

                    // Save to database
                    boolean savedToDatabase = userDAO.updateProfileImage(currentUserId, relativePath);

                    if (savedToDatabase) {
                        // Delete the old profile image file if it exists and is different from new one
                        if (oldProfileImagePath != null && !oldProfileImagePath.equals(relativePath)) {
                            deleteOldProfileImage(oldProfileImagePath);
                        }

                        // Update the top bar profile icon if parent UI is available
                        if (parentUI != null) {
                            parentUI.updateProfileIcon();
                        }

                        // Show success message
                        showCenteredMessage(
                                "Profile image updated successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Profile image was saved locally but failed to update in database.",
                                "Warning", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving profile image: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String copyProfileImageToResources(File sourceFile) {
        try {
            // Create profiles directory if it doesn't exist
            File profilesDir = new File("src/main/resources/profiles");
            if (!profilesDir.exists()) {
                profilesDir.mkdirs();
            }

            // Generate unique filename with timestamp
            String originalName = sourceFile.getName();
            String extension = originalName.substring(originalName.lastIndexOf('.'));
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String newFileName = "profile_" + timestamp + extension;

            // Copy file to resources/profiles
            File destFile = new File(profilesDir, newFileName);
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            // Return relative path
            return "src/main/resources/profiles/" + newFileName;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error copying profile image: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return null;
        }
    }

    private void deleteOldProfileImage(String oldProfileImagePath) {
        try {
            if (oldProfileImagePath != null && !oldProfileImagePath.isEmpty()) {
                File oldImageFile = new File(oldProfileImagePath);
                if (oldImageFile.exists()) {
                    oldImageFile.delete();
                }
            }
        } catch (Exception e) {
            // Silent error handling for file deletion
        }
    }

    private void cleanupOldProfileImages() {
        try {
            // Get current user's profile image path from database
            int currentUserId = getCurrentUserId();
            String currentProfileImagePath = null;

            if (currentUserId > 0) {
                User user = userDAO.findById(currentUserId);
                if (user != null && user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().isEmpty()) {
                    currentProfileImagePath = user.getProfilePictureUrl();
                }
            }

            // Check profiles directory for orphaned files
            File profilesDir = new File("src/main/resources/profiles");
            if (profilesDir.exists() && profilesDir.isDirectory()) {
                File[] profileFiles = profilesDir.listFiles((dir, name) -> name.startsWith("profile_")
                        && (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")));

                if (profileFiles != null) {
                    for (File file : profileFiles) {
                        String filePath = "src/main/resources/profiles/" + file.getName();
                        // Delete file if it's not the current user's profile image
                        if (!filePath.equals(currentProfileImagePath)) {
                            boolean deleted = file.delete();
                            // File cleaned up silently
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silent error handling for cleanup
        }
    }

    private void loadCurrentUserData() {
        // This will be called after UI creation to populate fields
        if (fileNameLabel != null) {
            String currentFileName = getCurrentProfileImageFileName();
            fileNameLabel.setText(currentFileName);
            fileNameLabel.repaint();
        }
    }

    /**
     * Get current profile image filename from database
     */
    private String getCurrentProfileImageFileName() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                User user = userDAO.findById(currentUserId);
                if (user != null && user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().isEmpty()) {
                    String profileImagePath = user.getProfilePictureUrl();
                    // Extract filename from path
                    File file = new File(profileImagePath);
                    return file.getName();
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting profile image filename: " + e.getMessage());
        }
        return "default-profile.jpg"; // Default fallback
    }

    // Get current username from database
    private String getCurrentUsername() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                UserDAO userDAO = new UserDAO();
                User currentUser = userDAO.findById(currentUserId);
                if (currentUser != null && currentUser.getUsername() != null) {
                    return currentUser.getUsername();
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
        return "Kaung Htike San"; // Fallback matching your design
    }

    // Get current email from database
    private String getCurrentEmail() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                UserDAO userDAO = new UserDAO();
                User currentUser = userDAO.findById(currentUserId);
                if (currentUser != null && currentUser.getEmail() != null) {
                    return currentUser.getEmail();
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
        return "samplemail@gmail.com"; // Fallback matching your design
    }

    // Get current user ID from parent UI
    private int getCurrentUserId() {
        try {
            // Use reflection to access the currentUserId field from BudgetMateUI
            java.lang.reflect.Field userIdField = parentUI.getClass().getDeclaredField("currentUserId");
            userIdField.setAccessible(true);
            return (Integer) userIdField.get(parentUI);
        } catch (Exception e) {
            // Fallback to default user ID if reflection fails
            return 1;
        }
    }

    private void showEditPasswordDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "Edit Password", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with balanced height for optimal spacing
        dialog.setSize(380, 370);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 16, 16));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        createPasswordDialogUI(dialog, glassPane);
        dialog.setVisible(true);
    }

    private void createPasswordDialogUI(JDialog dialog, JPanel glassPane) {
        // Main panel with rounded corners
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header with close button
        JPanel headerPanel = createPasswordDialogHeader(dialog, glassPane);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Title
        JLabel titleLabel = new JLabel("Edit Password");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(new Color(31, 41, 55));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Current Password
        contentPanel.add(createPasswordFieldSection("Current Password"));
        JPasswordField currentPasswordField = createPasswordField();
        contentPanel.add(currentPasswordField);
        contentPanel.add(Box.createVerticalStrut(16));

        // New Password
        contentPanel.add(createPasswordFieldSection("New Password"));
        JPasswordField newPasswordField = createPasswordField();
        contentPanel.add(newPasswordField);
        contentPanel.add(Box.createVerticalStrut(8));

        // Password requirements hint
        JLabel passwordHintLabel = new JLabel(
                "<html><small>Password must be 6-50 characters with at least one letter and number</small></html>");
        passwordHintLabel.setFont(new Font("DM Sans", Font.PLAIN, 11));
        passwordHintLabel.setForeground(new Color(107, 114, 128)); // Gray color
        passwordHintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(passwordHintLabel);
        contentPanel.add(Box.createVerticalStrut(8));

        // Forgot Password link
        JLabel forgotPasswordLabel = new JLabel("<html><u>Forgot Password?</u></html>");
        forgotPasswordLabel.setFont(new Font("DM Sans", Font.PLAIN, 12));
        forgotPasswordLabel.setForeground(new Color(59, 130, 246));
        forgotPasswordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        forgotPasswordLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showForgotPasswordFlow(dialog, glassPane);
            }
        });
        contentPanel.add(forgotPasswordLabel);
        contentPanel.add(Box.createVerticalStrut(24));

        // Update button
        JButton updateButton = createPasswordUpdateButton(dialog, glassPane, currentPasswordField, newPasswordField);
        contentPanel.add(updateButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        dialog.add(mainPanel);

        SwingUtilities.invokeLater(() -> currentPasswordField.requestFocus());
    }

    private JPanel createPasswordDialogHeader(JDialog dialog, JPanel glassPane) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.0f));
                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);
                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(24, 24));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        return headerPanel;
    }

    private JLabel createPasswordFieldSection(String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("DM Sans", Font.BOLD, 14));
        label.setForeground(new Color(55, 65, 81));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPasswordField createPasswordField() {
        // Create a custom password field with built-in eye icon
        return new PasswordFieldWithEye();
    }

    /**
     * Custom JPasswordField with built-in eye icon for password visibility toggle
     */
    private static class PasswordFieldWithEye extends JPasswordField {
        private final JButton showPasswordBtn;
        private boolean passwordVisible = false;

        public PasswordFieldWithEye() {
            super();

            setFont(new Font("DM Sans", Font.PLAIN, 14));
            setForeground(new Color(31, 41, 55));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 40)); // Extra right padding for button
            setPreferredSize(new Dimension(320, 44));
            setMaximumSize(new Dimension(320, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setOpaque(false);

            // Load and scale eye icons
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
            showPasswordBtn.setPreferredSize(new Dimension(30, 44));
            showPasswordBtn.setBounds(getWidth() - 35, 7, 30, 30);

            showPasswordBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    passwordVisible = !passwordVisible;
                    if (passwordVisible) {
                        setEchoChar((char) 0);
                        showPasswordBtn.setIcon(finalOpenIcon);
                    } else {
                        setEchoChar('*');
                        showPasswordBtn.setIcon(finalClosedIcon);
                    }
                }
            });

            // Add the button to this password field
            setLayout(null); // Use absolute positioning
            add(showPasswordBtn);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            super.paintComponent(g2d);
            g2d.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(209, 213, 219));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
            g2d.dispose();
        }

        @Override
        public void doLayout() {
            super.doLayout();
            // Position the eye button on the right side
            if (showPasswordBtn != null) {
                showPasswordBtn.setBounds(getWidth() - 35, 7, 30, 30);
            }
        }
    }

    private JButton createPasswordUpdateButton(JDialog dialog, JPanel glassPane,
            JPasswordField currentPasswordField, JPasswordField newPasswordField) {
        JButton updateButton = new JButton("Update") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };

        updateButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        updateButton.setPreferredSize(new Dimension(320, 44));
        updateButton.setMaximumSize(new Dimension(320, 44));
        updateButton.setBackground(Color.BLACK);
        updateButton.setForeground(Color.WHITE);
        updateButton.setBorderPainted(false);
        updateButton.setFocusPainted(false);
        updateButton.setContentAreaFilled(false);
        updateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Hover effect
        updateButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                updateButton.setBackground(new Color(55, 65, 81));
                updateButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                updateButton.setBackground(new Color(31, 41, 55));
                updateButton.repaint();
            }
        });

        updateButton.addActionListener(
                e -> handlePasswordUpdate(dialog, glassPane, currentPasswordField, newPasswordField));

        return updateButton;
    }

    private void handlePasswordUpdate(JDialog dialog, JPanel glassPane,
            JPasswordField currentPasswordField, JPasswordField newPasswordField) {
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());

        // Validate passwords
        String validationError = validatePasswordChange(currentPassword, newPassword);
        if (validationError != null) {
            JOptionPane.showMessageDialog(dialog, validationError, "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Show loading state
        final JButton updateButton = findUpdateButtonInDialog(dialog);
        if (updateButton != null) {
            updateButton.setText("Updating...");
            updateButton.setEnabled(false);
        }

        // Use SwingWorker for background processing
        SwingWorker<Boolean, Void> updateWorker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                // Small delay for user feedback
                Thread.sleep(300);
                return updateUserPassword(currentPassword, newPassword);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();

                    // Restore button state
                    if (updateButton != null) {
                        updateButton.setText("Update");
                        updateButton.setEnabled(true);
                    }

                    if (success) {
                        JOptionPane.showMessageDialog(dialog,
                                "Password updated successfully!\nYour new password is now active.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);

                        // Clear password fields for security
                        currentPasswordField.setText("");
                        newPasswordField.setText("");

                        dialog.dispose();
                        glassPane.setVisible(false);
                    } else {
                        // Check if it's a verification issue or database issue
                        try {
                            int currentUserId = getCurrentUserId();
                            UserDAO userDAO = new UserDAO();
                            if (!userDAO.verifyPassword(currentUserId, currentPassword)) {
                                JOptionPane.showMessageDialog(dialog,
                                        "Current password is incorrect. Please enter your correct current password.",
                                        "Authentication Error", JOptionPane.ERROR_MESSAGE);
                                currentPasswordField.selectAll();
                                currentPasswordField.requestFocus();
                            } else {
                                JOptionPane.showMessageDialog(dialog,
                                        "Failed to update password due to a database error. Please try again.",
                                        "Database Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(dialog,
                                    "An unexpected error occurred. Please try again.",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (Exception ex) {
                    // Restore button state
                    if (updateButton != null) {
                        updateButton.setText("Update");
                        updateButton.setEnabled(true);
                    }

                    JOptionPane.showMessageDialog(dialog,
                            "An error occurred while updating password: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        updateWorker.execute();
    }

    private JButton findUpdateButtonInDialog(JDialog dialog) {
        for (Component component : dialog.getContentPane().getComponents()) {
            if (component instanceof JPanel) {
                JPanel panel = (JPanel) component;
                JButton found = findUpdateButton(panel);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private JButton findUpdateButton(JPanel panel) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                if ("Update".equals(button.getText()) || "Updating...".equals(button.getText())) {
                    return button;
                }
            } else if (component instanceof JPanel) {
                JButton found = findUpdateButton((JPanel) component);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private String validatePasswordChange(String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return "Current password is required.";
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            return "New password is required.";
        }

        // Match signup password validation rules exactly
        if (newPassword.length() < 6) {
            return "Password must be at least 6 characters";
        }

        if (newPassword.length() > 50) {
            return "Password must be less than 50 characters";
        }

        // Check for at least one letter and one number (more user-friendly)
        if (!newPassword.matches(".*[A-Za-z].*")) {
            return "Password must contain at least one letter";
        }

        // Check for at least one number
        if (!newPassword.matches(".*\\d.*")) {
            return "Password must contain at least one number";
        }

        if (currentPassword.equals(newPassword)) {
            return "New password must be different from current password.";
        }

        return null; // Valid
    }

    /**
     * Validate forgot password form inputs
     * 
     * @param newPassword     The new password to validate
     * @param confirmPassword The confirmation password to validate
     * @return Validation error message or null if valid
     */
    private String validateForgotPasswordForm(String newPassword, String confirmPassword) {
        // Check if new password is provided
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return "New password is required.";
        }

        // Check if confirm password is provided
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Please confirm your new password.";
        }

        // Validate new password strength
        if (newPassword.length() < 6) {
            return "Password must be at least 6 characters";
        }

        if (newPassword.length() > 50) {
            return "Password must be less than 50 characters";
        }

        // Check for at least one letter
        if (!newPassword.matches(".*[A-Za-z].*")) {
            return "Password must contain at least one letter";
        }

        // Check for at least one number
        if (!newPassword.matches(".*\\d.*")) {
            return "Password must contain at least one number";
        }

        // Check if passwords match
        if (!newPassword.equals(confirmPassword)) {
            return "Passwords do not match.";
        }

        return null; // Valid
    }

    private boolean updateUserPassword(String currentPassword, String newPassword) {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                UserDAO userDAO = new UserDAO();

                // First, verify the current password
                if (!userDAO.verifyPassword(currentUserId, currentPassword)) {
                    return false; // Current password is incorrect
                }

                // If current password is correct, update to new password
                return userDAO.updatePassword(currentUserId, newPassword);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get current monthly budget from database
    private String getCurrentMonthlyBudget() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                double currentBudget = budgetDAO.getCurrentMonthBudget(currentUserId);
                if (currentBudget > 0) {
                    return String.format("%,.0f MMK", currentBudget);
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
        return "500,000 MMK"; // Fallback matching your design
    }

    // Get current month name for display
    private String getCurrentMonthName() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();
                // Get the month from the database if budget exists, otherwise use current month
                if (budgetDAO.hasCurrentMonthBudget(currentUserId)) {
                    // Get the month from the stored budget record
                    String monthYear = java.time.LocalDate.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
                    // Extract month and format it
                    String month = monthYear.substring(5, 7); // Get MM part
                    return getMonthAbbreviation(Integer.parseInt(month));
                }
            }
        } catch (Exception e) {
            // Silent error handling
        }
        // Fallback to current month
        return getMonthAbbreviation(java.time.LocalDate.now().getMonthValue());
    }

    // Convert month number to abbreviated month name
    private String getMonthAbbreviation(int month) {
        String[] monthNames = { "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        if (month >= 1 && month <= 12) {
            return monthNames[month - 1];
        }
        return "Aug"; // Default fallback matching your design
    }

    private void loadProfileIconFromDatabase() {
        try {
            int currentUserId = getCurrentUserId();
            if (currentUserId > 0) {
                User user = userDAO.findById(currentUserId);
                if (user != null && user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().isEmpty()) {
                    String profileImagePath = user.getProfilePictureUrl();

                    // Try to load the image from the stored path
                    java.io.File imageFile = new java.io.File(profileImagePath);
                    if (imageFile.exists()) {
                        // Load the profile image
                        ImageIcon imageIcon = new ImageIcon(profileImagePath);
                        currentProfileIcon = imageIcon.getImage();

                        // Update the filename label
                        if (fileNameLabel != null) {
                            fileNameLabel.setText(imageFile.getName());
                        }

                        // Repaint the profile picture
                        if (profilePictureLabel != null) {
                            profilePictureLabel.repaint();
                        }
                    } else {
                        // Try to load from classpath as fallback
                        try {
                            String classpathPath = profileImagePath.replace("src/main/resources/", "");
                            java.net.URL imageUrl = getClass().getClassLoader().getResource(classpathPath);
                            if (imageUrl != null) {
                                ImageIcon imageIcon = new ImageIcon(imageUrl);
                                currentProfileIcon = imageIcon.getImage();

                                if (fileNameLabel != null) {
                                    fileNameLabel.setText(new java.io.File(profileImagePath).getName());
                                }

                                if (profilePictureLabel != null) {
                                    profilePictureLabel.repaint();
                                }
                            }
                        } catch (Exception e) {
                            // Silent error handling for classpath loading
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silent error handling for database loading
        }
    }

    private void showCenteredMessage(String message, String title, int messageType) {
        // Create a custom JOptionPane
        JOptionPane optionPane = new JOptionPane(message, messageType);
        JDialog dialog = optionPane.createDialog(title);

        // Center the dialog on screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - dialog.getWidth()) / 2;
        int y = (screenSize.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);

        // Show the dialog
        dialog.setVisible(true);
    }

    private int showCenteredOptionDialog(String message, String title, int optionType,
            int messageType, Object[] options, Object initialValue) {
        // Create a custom JOptionPane
        JOptionPane optionPane = new JOptionPane(message, messageType, optionType, null, options, initialValue);
        JDialog dialog = optionPane.createDialog(title);

        // Center the dialog on screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - dialog.getWidth()) / 2;
        int y = (screenSize.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);

        // Show the dialog and get the result
        dialog.setVisible(true);

        // Get the selected value
        Object selectedValue = optionPane.getValue();
        if (selectedValue == null) {
            return JOptionPane.CLOSED_OPTION;
        }

        // Find the index of the selected option
        if (options == null) {
            if (selectedValue instanceof Integer) {
                return ((Integer) selectedValue).intValue();
            }
            return JOptionPane.CLOSED_OPTION;
        }

        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(selectedValue)) {
                return i;
            }
        }

        return JOptionPane.CLOSED_OPTION;
    }

    /**
     * Main entry point for forgot password flow
     */
    private void showForgotPasswordFlow(JDialog currentDialog, JPanel currentGlassPane) {
        // Close current password dialog
        currentDialog.dispose();
        currentGlassPane.setVisible(false);

        // Start with email verification
        showForgotPasswordEmailDialog();
    }

    /**
     * Step 1: Verify email address for forgot password
     */
    private void showForgotPasswordEmailDialog() {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "Verify Email Address", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions
        dialog.setSize(360, 280);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 15, 15));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(15);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        roundedPanel.setBackground(Color.WHITE);

        // Header panel with close button at top-right
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.0f));
                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);
                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(107, 114, 128));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.setMinimumSize(new Dimension(30, 30));
        closeButton.setMaximumSize(new Dimension(30, 30));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(headerPanel);
        roundedPanel.add(Box.createVerticalStrut(10));

        // Title
        JLabel titleLabel = new JLabel("Verify Email Address");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roundedPanel.add(titleLabel);
        roundedPanel.add(Box.createVerticalStrut(15));

        // Instructions
        String currentEmail = getCurrentEmail();
        JLabel instructionLabel = new JLabel("<html><div style='text-align: left;'>" +
                "To change your password, we first need to verify your email address:" +
                "<span style='color: #3B82F6;'>" + currentEmail + "</span>" +
                " If you can't access it, please contact your email provider to recover it.</div></html>");
        instructionLabel.setFont(new Font("DM Sans", Font.PLAIN, 13));
        instructionLabel.setForeground(new Color(55, 65, 81));
        instructionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roundedPanel.add(instructionLabel);
        roundedPanel.add(Box.createVerticalStrut(25));

        // Send Verification Code button
        JButton sendCodeButton = new JButton("Send Verification Code") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        sendCodeButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        sendCodeButton.setPreferredSize(new Dimension(280, 40));
        sendCodeButton.setMaximumSize(new Dimension(280, 40));
        sendCodeButton.setBackground(Color.BLACK);
        sendCodeButton.setForeground(Color.WHITE);
        sendCodeButton.setBorderPainted(false);
        sendCodeButton.setFocusPainted(false);
        sendCodeButton.setContentAreaFilled(false);
        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendCodeButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        sendCodeButton.addActionListener(e -> {
            // Disable button and show loading state
            sendCodeButton.setEnabled(false);
            sendCodeButton.setText("Sending...");
            sendCodeButton.setCursor(new Cursor(Cursor.WAIT_CURSOR));

            // Generate OTP
            String otpCode = generateOTP();

            // Use SwingWorker to send email in background
            SwingWorker<Boolean, Void> emailWorker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    // Send OTP in background thread
                    return sendOTPToEmail(currentEmail, otpCode);
                }

                @Override
                protected void done() {
                    try {
                        boolean emailSent = get();

                        // Re-enable button
                        sendCodeButton.setEnabled(true);
                        sendCodeButton.setText("Send Verification Code");
                        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                        if (emailSent) {
                            // Close current dialog and show OTP verification
                            dialog.dispose();
                            glassPane.setVisible(false);
                            showForgotPasswordOTPDialog(currentEmail, otpCode);
                        } else {
                            // Show error message but keep dialog open
                            JOptionPane.showMessageDialog(dialog,
                                    "Failed to send verification code. Please try again.",
                                    "Email Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        // Re-enable button on error
                        sendCodeButton.setEnabled(true);
                        sendCodeButton.setText("Send Verification Code");
                        sendCodeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                        JOptionPane.showMessageDialog(dialog,
                                "An error occurred while sending verification code: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };

            emailWorker.execute();
        });

        roundedPanel.add(sendCodeButton);
        roundedPanel.add(Box.createVerticalStrut(10));

        dialog.add(roundedPanel);
        dialog.setVisible(true);
    }

    /**
     * Step 2: OTP verification for forgot password
     */
    private void showForgotPasswordOTPDialog(String email, String correctOTP) {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "Verify Code", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with exact dimensions - slightly wider for better spacing
        dialog.setSize(400, 300);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 20, 20));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Create rounded panel
        ProfileSettingsRoundedPanel roundedPanel = new ProfileSettingsRoundedPanel(20);
        roundedPanel.setLayout(new BoxLayout(roundedPanel, BoxLayout.Y_AXIS));
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        roundedPanel.setBackground(Color.WHITE);

        // Header panel with close button at top-right
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JButton closeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(2.2f));
                int size = Math.min(getWidth(), getHeight());
                int margin = size / 4;
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                g2d.drawLine(centerX - margin, centerY - margin, centerX + margin, centerY + margin);
                g2d.drawLine(centerX + margin, centerY - margin, centerX - margin, centerY + margin);
                g2d.dispose();
            }
        };
        closeButton.setForeground(new Color(156, 163, 175));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(32, 32));
        closeButton.setMinimumSize(new Dimension(32, 32));
        closeButton.setMaximumSize(new Dimension(32, 32));
        closeButton.addActionListener(e -> {
            dialog.dispose();
            glassPane.setVisible(false);
        });

        headerPanel.add(closeButton, BorderLayout.EAST);
        roundedPanel.add(headerPanel);
        roundedPanel.add(Box.createVerticalStrut(6));

        // Title label - left aligned using explicit panel
        JLabel titleLabel = new JLabel("Verify Code");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(Color.BLACK);

        // Create a container panel that forces left alignment
        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(null); // Use null layout for absolute positioning
        titleContainer.setOpaque(false);
        titleContainer.setPreferredSize(new Dimension(350, 25));
        titleContainer.setMaximumSize(new Dimension(350, 25));

        // Position the label at x=0 (left edge)
        titleLabel.setBounds(0, 0, titleLabel.getPreferredSize().width, titleLabel.getPreferredSize().height);
        titleContainer.add(titleLabel);

        roundedPanel.add(titleContainer);
        roundedPanel.add(Box.createVerticalStrut(12));

        // Message panel - centered
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setOpaque(false);
        messagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel htmlMessage = new JLabel("<html><div style='text-align: center; width: 280px;'>" +
                "We've sent a one-time password (OTP) to<br>" +
                "<span style='color: #3B82F6; font-weight: bold;'>" + email + "</span>. " +
                "Please check your<br>inbox and enter the code here to continue." +
                "</div></html>");
        htmlMessage.setFont(new Font("DM Sans", Font.PLAIN, 14));
        htmlMessage.setForeground(Color.BLACK); // Medium gray
        htmlMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
        htmlMessage.setHorizontalAlignment(SwingConstants.CENTER);

        messagePanel.add(htmlMessage);
        roundedPanel.add(messagePanel);
        roundedPanel.add(Box.createVerticalStrut(18));

        // OTP input fields - 4 separate rounded fields with better spacing
        JPanel otpPanel = new JPanel();
        otpPanel.setLayout(new BoxLayout(otpPanel, BoxLayout.X_AXIS));
        otpPanel.setOpaque(false);
        otpPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        otpPanel.setMaximumSize(new Dimension(220, 40));

        JTextField[] otpFields = new JTextField[4];

        for (int i = 0; i < 4; i++) {
            final int index = i;

            otpFields[i] = new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Paint rounded background
                    g2d.setColor(getBackground());
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                    // Paint border with focus state
                    Boolean focused = (Boolean) getClientProperty("focused");
                    if (focused != null && focused) {
                        g2d.setColor(new Color(59, 130, 246)); // Blue focus border
                        g2d.setStroke(new BasicStroke(2.0f));
                    } else {
                        g2d.setColor(new Color(229, 231, 235)); // Light gray border
                        g2d.setStroke(new BasicStroke(1.5f));
                    }
                    g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

                    super.paintComponent(g2d);
                    g2d.dispose();
                }

                @Override
                protected void paintBorder(Graphics g) {
                    // Don't paint the default border
                }
            };

            otpFields[i].setFont(new Font("Inter", Font.BOLD, 16));
            otpFields[i].setPreferredSize(new Dimension(40, 40));
            otpFields[i].setMaximumSize(new Dimension(40, 40));
            otpFields[i].setMinimumSize(new Dimension(40, 40));
            otpFields[i].setHorizontalAlignment(JTextField.CENTER);
            otpFields[i].setOpaque(false);
            otpFields[i].setBackground(Color.WHITE);
            otpFields[i].setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            otpFields[i].setForeground(new Color(31, 41, 55)); // Dark text

            // Add focus listeners for border styling
            otpFields[i].addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    JTextField field = (JTextField) e.getSource();
                    field.putClientProperty("focused", true);
                    field.repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    JTextField field = (JTextField) e.getSource();
                    field.putClientProperty("focused", false);
                    field.repaint();
                }
            });

            // Limit to single digit and auto-focus next field
            otpFields[i].setDocument(new javax.swing.text.PlainDocument() {
                @Override
                public void insertString(int offs, String str, javax.swing.text.AttributeSet a)
                        throws javax.swing.text.BadLocationException {
                    if (str == null || !str.matches("\\d"))
                        return;
                    if (getLength() == 0) {
                        super.insertString(offs, str, a);
                        // Auto-focus next field
                        SwingUtilities.invokeLater(() -> {
                            if (index < 3) {
                                otpFields[index + 1].requestFocus();
                            }
                        });
                    }
                }
            });

            // Handle backspace to move to previous field
            otpFields[i].addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(java.awt.event.KeyEvent e) {
                    if (e.getKeyCode() == java.awt.event.KeyEvent.VK_BACK_SPACE) {
                        if (otpFields[index].getText().isEmpty() && index > 0) {
                            otpFields[index - 1].requestFocus();
                            otpFields[index - 1].setText("");
                        }
                    }
                }
            });

            otpPanel.add(otpFields[i]);

            // Add spacing between fields (except after last field)
            if (i < 3) {
                otpPanel.add(Box.createHorizontalStrut(12));
            }
        }

        // Focus first field initially
        SwingUtilities.invokeLater(() -> otpFields[0].requestFocus());
        roundedPanel.add(otpPanel);
        roundedPanel.add(Box.createVerticalStrut(25));

        // Confirm Code button with improved styling
        JButton confirmButton = new JButton("Confirm Code") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Paint rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Paint text
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        confirmButton.setFont(new Font("DM Sans", Font.BOLD, 15));
        confirmButton.setPreferredSize(new Dimension(320, 48));
        confirmButton.setMaximumSize(new Dimension(320, 48));
        confirmButton.setBackground(Color.BLACK); // Dark gray/black
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setBorderPainted(false);
        confirmButton.setFocusPainted(false);
        confirmButton.setContentAreaFilled(false);
        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add hover effect
        confirmButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                confirmButton.setBackground(new Color(55, 65, 81)); // Lighter on hover
                confirmButton.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                confirmButton.setBackground(Color.BLACK); // Back to original color
                confirmButton.repaint();
            }
        });

        confirmButton.addActionListener(e -> {
            // Get OTP from fields
            StringBuilder enteredOTP = new StringBuilder();
            for (JTextField field : otpFields) {
                enteredOTP.append(field.getText());
            }

            if (enteredOTP.toString().equals(correctOTP)) {
                // OTP is correct, show new password dialog
                dialog.dispose();
                glassPane.setVisible(false);
                showForgotPasswordNewPasswordDialog(email);
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid code. Please try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        roundedPanel.add(confirmButton);

        dialog.add(roundedPanel);
        dialog.setVisible(true);
    }

    /**
     * Step 3: New password dialog for forgot password
     */
    private void showForgotPasswordNewPasswordDialog(String email) {
        // Get the root frame for glass pane
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        if (!(parentWindow instanceof JFrame))
            return;

        JFrame parentFrame = (JFrame) parentWindow;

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

        // Create dialog
        JDialog dialog = new JDialog(parentFrame, "New Password", false);
        glassPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        });
        parentFrame.setGlassPane(glassPane);
        glassPane.setVisible(true);

        // Create dialog with reduced height for fewer fields
        dialog.setSize(380, 320);
        dialog.setUndecorated(true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 16, 16));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                glassPane.setVisible(false);
            }
        });

        // Close on ESC key
        KeyStroke escKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false);
        Action escAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                glassPane.setVisible(false);
            }
        };
        dialog.getRootPane().registerKeyboardAction(escAction, "ESCAPE", escKeyStroke,
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        createForgotPasswordDialogUI(dialog, glassPane, email);
        dialog.setVisible(true);
    }

    private void createForgotPasswordDialogUI(JDialog dialog, JPanel glassPane, String email) {
        // Main panel with rounded corners
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header with close button
        JPanel headerPanel = createPasswordDialogHeader(dialog, glassPane);

        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Title
        JLabel titleLabel = new JLabel("New Password");
        titleLabel.setFont(new Font("DM Sans", Font.BOLD, 18));
        titleLabel.setForeground(new Color(31, 41, 55));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        // New Password
        contentPanel.add(createPasswordFieldSection("New Password"));
        JPasswordField newPasswordField = createPasswordField();
        contentPanel.add(newPasswordField);
        contentPanel.add(Box.createVerticalStrut(16));

        // Confirm Password
        contentPanel.add(createPasswordFieldSection("Confirm New Password"));
        JPasswordField confirmPasswordField = createPasswordField();
        contentPanel.add(confirmPasswordField);
        contentPanel.add(Box.createVerticalStrut(24));

        // Update button
        JButton updateButton = createForgotPasswordUpdateButton(dialog, glassPane, newPasswordField,
                confirmPasswordField, email);
        contentPanel.add(updateButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        dialog.add(mainPanel);

        SwingUtilities.invokeLater(() -> newPasswordField.requestFocus());
    }

    private JButton createForgotPasswordUpdateButton(JDialog dialog, JPanel glassPane,
            JPasswordField newPasswordField, JPasswordField confirmPasswordField, String email) {
        JButton updateButton = new JButton("Update") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };

        updateButton.setFont(new Font("DM Sans", Font.BOLD, 14));
        updateButton.setPreferredSize(new Dimension(320, 44));
        updateButton.setMaximumSize(new Dimension(320, 44));
        updateButton.setBackground(Color.BLACK);
        updateButton.setForeground(Color.WHITE);
        updateButton.setBorderPainted(false);
        updateButton.setFocusPainted(false);
        updateButton.setContentAreaFilled(false);
        updateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Hover effect
        updateButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                updateButton.setBackground(new Color(55, 65, 81));
                updateButton.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                updateButton.setBackground(Color.BLACK);
                updateButton.repaint();
            }
        });

        updateButton.addActionListener(e -> {
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validate form inputs using dedicated validation method
            String validationError = validateForgotPasswordForm(newPassword, confirmPassword);
            if (validationError != null) {
                JOptionPane.showMessageDialog(dialog, validationError, "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update password in database
            if (updateUserPasswordForgot(email, newPassword)) {
                JOptionPane.showMessageDialog(dialog,
                        "Password updated successfully!\nYou can now log in with your new password.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                // Clear password fields for security
                newPasswordField.setText("");
                confirmPasswordField.setText("");

                dialog.dispose();
                glassPane.setVisible(false);
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Failed to update password. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return updateButton;
    }

    /**
     * Create a styled password field with modern appearance
     */
    private JPasswordField createStyledPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("DM Sans", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(new Color(31, 41, 55));
        passwordField.setPreferredSize(new Dimension(320, 40));
        passwordField.setMaximumSize(new Dimension(320, 40));

        // Add focus listener for better UX
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(59, 130, 246), 2),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
        });

        return passwordField;
    }

    /**
     * Create a password field with eye icon toggle for password visibility
     */
    private JPanel createPasswordFieldWithEyeIcon() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(320, 40));

        // Use the existing PasswordFieldWithEye class for consistency
        PasswordFieldWithEye passwordField = new PasswordFieldWithEye();
        passwordField.setPreferredSize(new Dimension(280, 40));
        passwordField.setMaximumSize(new Dimension(280, 40));

        // Add components to panel
        panel.add(passwordField, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Update user password for forgot password flow (without current password
     * verification)
     */
    private boolean updateUserPasswordForgot(String email, String newPassword) {
        try {
            // Find user by email
            UserDAO userDAO = new UserDAO();
            User user = userDAO.findByEmail(email);

            if (user != null) {
                // Update password directly without current password verification
                return userDAO.updatePassword(user.getId(), newPassword);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Generate a 4-digit OTP code
     */
    private String generateOTP() {
        return String.format("%04d", new Random().nextInt(10000));
    }
}

// Custom RoundedPanel class for ProfileSettings
class ProfileSettingsRoundedPanel extends JPanel {
    private int cornerRadius = 15; // Default radius

    public ProfileSettingsRoundedPanel() {
        super();
        setOpaque(false);
    }

    public ProfileSettingsRoundedPanel(int radius) {
        super();
        this.cornerRadius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draws the rounded panel with borders.
        if (getBackground() != null) {
            graphics.setColor(getBackground());
            graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
        }
    }
}

// Custom RoundedBorder class for ProfileSettings
class ProfileSettingsRoundedBorder extends javax.swing.border.AbstractBorder {
    private int radius;
    private Color color;
    private int thickness;

    public ProfileSettingsRoundedBorder(int radius, Color color) {
        this.radius = radius;
        this.color = color;
        this.thickness = 3;
    }

    public ProfileSettingsRoundedBorder(int radius, Color color, int thickness) {
        this.radius = radius;
        this.color = color;
        this.thickness = thickness;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setStroke(new BasicStroke(thickness));
        g2d.setColor(color);

        // Draw the rounded rectangle border
        g2d.drawRoundRect(x + thickness / 2, y + thickness / 2,
                width - thickness, height - thickness, radius, radius);

        g2d.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, thickness, thickness, thickness);
    }
}
