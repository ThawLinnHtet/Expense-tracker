package com.budgetmate.models;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Represents an expense transaction
 */
public class Expense implements Transaction {
    private int id;
    private String category;
    private double amount;
    private Date date;
    private ExpenseType type;
    private int userId;
    private String description;

    /**
     * Constructor for Expense
     * 
     * @param category the expense category
     * @param amount   the expense amount
     * @param date     the expense date
     * @param type     the expense type
     */
    public Expense(String category, double amount, Date date, ExpenseType type) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.description = "";
    }

    /**
     * Constructor for Expense with ID (for database operations)
     * 
     * @param id       the expense ID
     * @param category the expense category
     * @param amount   the expense amount
     * @param date     the expense date
     * @param type     the expense type
     * @param userId   the user ID
     */
    public Expense(int id, String category, double amount, Date date, ExpenseType type, int userId) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.userId = userId;
        this.description = "";
    }

    /**
     * Constructor for Expense with description
     * 
     * @param category    the expense category
     * @param amount      the expense amount
     * @param date        the expense date
     * @param type        the expense type
     * @param description the expense description
     */
    public Expense(String category, double amount, Date date, ExpenseType type, String description) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.description = description != null ? description : "";
    }

    /**
     * Constructor for Expense with ID, description and userId (for database
     * operations)
     * 
     * @param id          the expense ID
     * @param category    the expense category
     * @param amount      the expense amount
     * @param date        the expense date
     * @param type        the expense type
     * @param userId      the user ID
     * @param description the expense description
     */
    public Expense(int id, String category, double amount, Date date, ExpenseType type, int userId,
            String description) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.userId = userId;
        this.description = description != null ? description : "";
    }

    /**
     * Get the expense ID
     * 
     * @return the ID
     */
    public int getId() {
        return id;
    }

    /**
     * Set the expense ID
     * 
     * @param id the ID to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Get the user ID
     * 
     * @return the user ID
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Set the user ID
     * 
     * @param userId the user ID to set
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Set the expense amount
     * 
     * @param amount the amount to set
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Set the expense date
     * 
     * @param date the date to set
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Set the expense category
     * 
     * @param category the category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get the expense category
     * 
     * @return the category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Get the expense amount
     * 
     * @return the amount
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Get the expense date
     * 
     * @return the date
     */
    public Date getDate() {
        return date;
    }

    /**
     * Get the expense type
     * 
     * @return the type
     */
    public ExpenseType getExpenseType() {
        return type;
    }

    @Override
    public String getType() {
        return "Expense";
    }

    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Set the expense description
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return String.format("Category: %s, Amount: %.2f, Date: %s, Type: %s",
                category, amount, sdf.format(date), type);
    }
}
