package com.budgetmate.services;

import com.budgetmate.dao.MonthlyBudgetDAO;
import com.budgetmate.ui.MonthlyGoalUI;
import com.budgetmate.ui.BudgetMateUI;

import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service to handle automatic monthly budget requests when a new month begins
 */
public class MonthlyBudgetService {

    private static MonthlyBudgetService instance;
    private final MonthlyBudgetDAO budgetDAO;
    private final ScheduledExecutorService scheduler;
    private final Map<Integer, String> userLastMonth; // Track last month for each user
    private final Map<Integer, BudgetMateUI> activeUIs; // Track active UI instances

    private MonthlyBudgetService() {
        this.budgetDAO = new MonthlyBudgetDAO();
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.userLastMonth = new HashMap<>();
        this.activeUIs = new HashMap<>();

        // Start the monthly check scheduler
        startMonthlyCheck();
    }

    public static MonthlyBudgetService getInstance() {
        if (instance == null) {
            instance = new MonthlyBudgetService();
        }
        return instance;
    }

    /**
     * Register a user's current month and UI instance
     */
    public void registerUser(int userId, BudgetMateUI ui) {
        String currentMonth = getCurrentMonthYear();
        userLastMonth.put(userId, currentMonth);
        activeUIs.put(userId, ui);

        // Check if user needs a new budget for current month
        checkAndRequestBudget(userId);
    }

    /**
     * Unregister a user when they log out
     */
    public void unregisterUser(int userId) {
        userLastMonth.remove(userId);
        activeUIs.remove(userId);
    }

    /**
     * Check if user needs a new budget and request it if necessary
     */
    public void checkAndRequestBudget(int userId) {
        String currentMonth = getCurrentMonthYear();
        String lastMonth = userLastMonth.get(userId);

        // If this is a new month and user doesn't have a budget for current month
        if (!currentMonth.equals(lastMonth) && !budgetDAO.hasCurrentMonthBudget(userId)) {
            // Update the last month for this user
            userLastMonth.put(userId, currentMonth);

            // Show budget request dialog
            SwingUtilities.invokeLater(() -> {
                showBudgetRequestDialog(userId);
            });
        }
    }

    /**
     * Show the budget request dialog for a user
     */
    private void showBudgetRequestDialog(int userId) {
        BudgetMateUI currentUI = activeUIs.get(userId);

        if (currentUI != null) {
            // Show a dialog asking if user wants to set a new budget
            int choice = JOptionPane.showConfirmDialog(
                    currentUI,
                    "A new month has begun! Would you like to set a new monthly budget?",
                    "New Month Budget",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                // Open MonthlyGoalUI for budget setting
                currentUI.setVisible(false); // Hide current UI temporarily
                MonthlyGoalUI monthlyGoalUI = new MonthlyGoalUI(userId, true, currentUI);
                monthlyGoalUI.setVisible(true);
            }
        }
    }

    /**
     * Start the monthly check scheduler
     */
    private void startMonthlyCheck() {
        // Check every hour for month changes
        scheduler.scheduleAtFixedRate(() -> {
            try {
                String currentMonth = getCurrentMonthYear();

                // Check all registered users
                for (Map.Entry<Integer, String> entry : userLastMonth.entrySet()) {
                    int userId = entry.getKey();
                    String lastMonth = entry.getValue();

                    // If month has changed, check if user needs new budget
                    if (!currentMonth.equals(lastMonth)) {
                        userLastMonth.put(userId, currentMonth);

                        if (!budgetDAO.hasCurrentMonthBudget(userId)) {
                            SwingUtilities.invokeLater(() -> {
                                showBudgetRequestDialog(userId);
                            });
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error in monthly budget check: " + e.getMessage());
                e.printStackTrace();
            }
        }, 1, 1, TimeUnit.HOURS);
    }

    /**
     * Get current month-year in YYYY-MM format
     */
    private String getCurrentMonthYear() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    /**
     * Shutdown the service
     */
    public void shutdown() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}
