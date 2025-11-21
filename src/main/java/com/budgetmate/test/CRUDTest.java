package com.budgetmate.test;

import com.budgetmate.dao.TransactionDAO;
import com.budgetmate.models.Expense;
import com.budgetmate.models.Income;
import com.budgetmate.models.ExpenseType;
import java.util.Date;
import java.util.List;

/**
 * Simple test class to verify CRUD operations
 */
public class CRUDTest {

    public static void main(String[] args) {
        System.out.println("=== CRUD Operations Test ===\n");

        try {
            TransactionDAO dao = new TransactionDAO();
            int userId = 1; // Test user ID

            System.out.println("1. Testing Expense CRUD...");

            // Create expense
            Expense expense = new Expense("Test Food", 5000.0, new Date(), ExpenseType.EXPENSE);
            int expenseId = dao.saveExpense(expense, userId);
            System.out.println("✅ Expense created with ID: " + expenseId);

            // Read expenses
            List<Expense> expenses = dao.getExpensesByUserId(userId);
            System.out.println("✅ Found " + expenses.size() + " expenses");

            // Update expense
            if (expenseId > 0) {
                expense.setId(expenseId);
                expense.setUserId(userId);
                expense.setAmount(6000.0);
                boolean updated = dao.updateExpense(expense);
                System.out.println("✅ Expense updated: " + updated);
            }

            System.out.println("\n2. Testing Income CRUD...");

            // Create income
            Income income = new Income("Test Salary", 100000.0, new Date());
            int incomeId = dao.saveIncome(income, userId);
            System.out.println("✅ Income created with ID: " + incomeId);

            // Read incomes
            List<Income> incomes = dao.getIncomesByUserId(userId);
            System.out.println("✅ Found " + incomes.size() + " incomes");

            // Update income
            if (incomeId > 0) {
                income.setId(incomeId);
                income.setUserId(userId);
                income.setAmount(120000.0);
                boolean updated = dao.updateIncome(income);
                System.out.println("✅ Income updated: " + updated);
            }

            System.out.println("\n3. Testing Totals...");
            double totalExpenses = dao.getTotalExpenses(userId);
            double totalIncome = dao.getTotalIncome(userId);
            System.out.println("✅ Total Expenses: " + totalExpenses);
            System.out.println("✅ Total Income: " + totalIncome);
            System.out.println("✅ Balance: " + (totalIncome - totalExpenses));

            System.out.println("\n4. Testing Delete...");
            if (expenseId > 0) {
                boolean deleted = dao.deleteTransaction(expenseId);
                System.out.println("✅ Expense deleted: " + deleted);
            }
            if (incomeId > 0) {
                boolean deleted = dao.deleteTransaction(incomeId);
                System.out.println("✅ Income deleted: " + deleted);
            }

            System.out.println("\n=== CRUD Test Completed Successfully! ===");

        } catch (Exception e) {
            System.err.println("❌ CRUD test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
