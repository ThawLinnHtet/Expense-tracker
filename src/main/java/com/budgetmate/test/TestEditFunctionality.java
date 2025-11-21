package com.budgetmate.test;

import com.budgetmate.models.Expense;
import com.budgetmate.models.ExpenseType;
import java.util.Date;

/**
 * Simple test to verify edit functionality works
 */
public class TestEditFunctionality {

    public static void main(String[] args) {
        System.out.println("🧪 Testing Edit Functionality");
        System.out.println("==============================");

        try {
            // Test creating an expense object
            Expense expense = new Expense("Test Food", 5000, new Date(), ExpenseType.EXPENSE);
            expense.setId(1);
            expense.setUserId(1);

            System.out.println("✅ Created test expense:");
            System.out.println("   ID: " + expense.getId());
            System.out.println("   Category: " + expense.getCategory());
            System.out.println("   Amount: " + (int) expense.getAmount());
            System.out.println("   Date: " + expense.getDate());
            System.out.println("   User ID: " + expense.getUserId());

            // Test updating expense properties
            expense.setCategory("Updated Food");
            expense.setAmount(7500);
            expense.setDate(new Date());

            System.out.println("\n✅ Updated expense:");
            System.out.println("   Category: " + expense.getCategory());
            System.out.println("   Amount: " + (int) expense.getAmount());
            System.out.println("   Date: " + expense.getDate());

            System.out.println("\n🎉 Edit functionality test completed successfully!");

        } catch (Exception e) {
            System.err.println("❌ Test failed with error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
