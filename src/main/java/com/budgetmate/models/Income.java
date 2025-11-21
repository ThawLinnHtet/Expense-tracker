package com.budgetmate.models;

import java.util.Date;

/**
 * Represents an income transaction
 */
public class Income implements Transaction {
    private int id;
    private String category;
    private double amount;
    private Date date;
    private int userId;
    private String description;

    /**
     * Constructor for Income
     * 
     * @param category the income category
     * @param amount   the income amount
     * @param date     the income date
     */
    public Income(String category, double amount, Date date) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = "";
    }

    /**
     * Constructor for Income with ID (for database operations)
     * 
     * @param category the income category
     * @param amount   the income amount
     * @param date     the income date
     * @param userId   the user ID
     */
    public Income(int id, String category, double amount, Date date, int userId) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.userId = userId;
        this.description = "";
    }

    /**
     * Constructor for Income with description
     * 
     * @param category    the income category
     * @param amount      the income amount
     * @param date        the income date
     * @param description the income description
     */
    public Income(String category, double amount, Date date, String description) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = description != null ? description : "";
    }

    /**
     * Constructor for Income with ID, description and userId (for database
     * operations)
     * 
     * @param id          the income ID
     * @param category    the income category
     * @param amount      the income amount
     * @param date        the income date
     * @param userId      the user ID
     * @param description the income description
     */
    public Income(int id, String category, double amount, Date date, int userId, String description) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.userId = userId;
        this.description = description != null ? description : "";
    }

    /**
     * Get the income ID
     * 
     * @return the ID
     */
    public int getId() {
        return id;
    }

    /**
     * Set the income ID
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
     * Set the income amount
     * 
     * @param amount the amount to set
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Set the income date
     * 
     * @param date the date to set
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Set the income category
     * 
     * @param category the category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get the income category
     * 
     * @return the category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Get the income amount
     * 
     * @return the amount
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Get the income date
     * 
     * @return the date
     */
    public Date getDate() {
        return date;
    }

    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Set the income description
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String getType() {
        return "Income";
    }
}
