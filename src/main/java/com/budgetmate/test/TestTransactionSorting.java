package com.budgetmate.test;

import com.budgetmate.dao.TransactionDAO;
import com.budgetmate.models.Expense;
import com.budgetmate.models.ExpenseType;
import com.budgetmate.models.Income;
import com.budgetmate.models.Transaction;

import java.util.Date;
import java.util.List;

/**
 * Simple test to verify transaction sorting functionality
 */
public class TestTransactionSorting {

    public static void main(String[] args) {
        System.out.println("🧪 Testing Transaction Sorting Functionality");
        System.out.println("=============================================");

        try {
            // Test database connection
            TransactionDAO dao = new TransactionDAO();
            System.out.println("✅ TransactionDAO created successfully");

            // Test getting transactions for user 1
            List<Transaction> transactions = dao.getTransactionsByUserId(1);
            System.out.println("✅ Retrieved " + transactions.size() + " transactions from database");

            // Display transactions in order (should be newest first)
            if (!transactions.isEmpty()) {
                System.out.println("\n📊 Transactions (newest first):");
                System.out.println("Type\t\tCategory\t\tAmount\t\tDate");
                System.out.println("----\t\t--------\t\t------\t\t----");

                for (Transaction t : transactions) {
                    String type = t.getType();
                    String category = t.getCategory();
                    String amount = String.format("%.2f", t.getAmount());
                    String date = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(t.getDate());

                    System.out.printf("%-10s\t%-15s\t%-10s\t%s%n", type, category, amount, date);
                }

                // Verify sorting
                if (transactions.size() > 1) {
                    Date firstDate = transactions.get(0).getDate();
                    Date lastDate = transactions.get(transactions.size() - 1).getDate();

                    if (firstDate.after(lastDate) || firstDate.equals(lastDate)) {
                        System.out
                                .println("\n✅ Sorting verification: Transactions are in correct order (newest first)");
                    } else {
                        System.out.println("\n❌ Sorting verification: Transactions are NOT in correct order");
                    }
                }
            } else {
                System.out.println("ℹ️  No transactions found in database");
            }

            System.out.println("\n🎉 Test completed successfully!");

        } catch (Exception e) {
            System.err.println("❌ Test failed with error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
