package com.budgetmate.models;

import java.util.Date;

/**
 * Interface defining the contract for financial transactions
 */
public interface Transaction {
    /**
     * Get the date of the transaction
     * 
     * @return the transaction date
     */
    Date getDate();

    /**
     * Get the description of the transaction
     * 
     * @return the transaction description
     */
    String getDescription();

    /**
     * Get the amount of the transaction
     * 
     * @return the transaction amount
     */
    double getAmount();

    /**
     * Get the type of the transaction
     * 
     * @return "Expense" or "Income"
     */
    String getType();

    /**
     * Get the category of the transaction
     * 
     * @return the transaction category
     */
    String getCategory();
}
