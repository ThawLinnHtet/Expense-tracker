package com.budgetmate.test;

import com.budgetmate.services.MonthlyBudgetService;
import com.budgetmate.dao.MonthlyBudgetDAO;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Test class for MonthlyBudgetService
 */
public class MonthlyBudgetServiceTest {

    public static void main(String[] args) {
        System.out.println("Testing MonthlyBudgetService...");

        // Test the service
        MonthlyBudgetService service = MonthlyBudgetService.getInstance();

        // Test current month detection
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        System.out.println("Current month: " + currentMonth);

        // Test budget DAO
        MonthlyBudgetDAO budgetDAO = new MonthlyBudgetDAO();

        // Test with a sample user ID
        int testUserId = 1;
        boolean hasBudget = budgetDAO.hasCurrentMonthBudget(testUserId);
        System.out.println("User " + testUserId + " has budget for current month: " + hasBudget);

        if (!hasBudget) {
            System.out.println("User needs to set a budget for the current month");
        } else {
            double budget = budgetDAO.getCurrentMonthBudget(testUserId);
            System.out.println("User's current month budget: " + budget);
        }

        System.out.println("MonthlyBudgetService test completed.");
        System.out.println("The service will automatically check for month changes every hour.");
        System.out.println("When a new month is detected and user doesn't have a budget, it will prompt for one.");
    }
}
