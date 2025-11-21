package com.budgetmate.models;

import java.util.Date;

/**
 * Represents a budget category with spending limits
 */
public class Budget {
    private int id;
    private int userId;
    private String category;
    private double limit;
    private double spent;
    private String period; // Monthly, Weekly, Yearly
    private Date startDate;
    private Date endDate;
    private boolean isActive;
    private Date createdAt;

    /**
     * Default constructor
     */
    public Budget() {
        this.createdAt = new Date();
        this.isActive = true;
        this.spent = 0.0;
    }

    /**
     * Constructor with basic budget information
     * 
     * @param userId   the user ID
     * @param category the budget category
     * @param limit    the budget limit
     * @param period   the budget period
     */
    public Budget(int userId, String category, double limit, String period) {
        this();
        this.userId = userId;
        this.category = category;
        this.limit = limit;
        this.period = period;
    }

    /**
     * Full constructor
     * 
     * @param id        the budget ID
     * @param userId    the user ID
     * @param category  the budget category
     * @param limit     the budget limit
     * @param spent     the amount spent
     * @param period    the budget period
     * @param startDate the start date
     * @param endDate   the end date
     */
    public Budget(int id, int userId, String category, double limit, double spent,
            String period, Date startDate, Date endDate) {
        this(userId, category, limit, period);
        this.id = id;
        this.spent = spent;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getLimit() {
        return limit;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    public double getSpent() {
        return spent;
    }

    public void setSpent(double spent) {
        this.spent = spent;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Get the remaining budget amount
     * 
     * @return the remaining amount
     */
    public double getRemaining() {
        return limit - spent;
    }

    /**
     * Get the percentage of budget used
     * 
     * @return the percentage (0.0 to 1.0)
     */
    public double getUsagePercentage() {
        if (limit == 0)
            return 0.0;
        return spent / limit;
    }

    /**
     * Check if budget is exceeded
     * 
     * @return true if budget is exceeded
     */
    public boolean isExceeded() {
        return spent > limit;
    }

    /**
     * Check if budget is close to being exceeded (80% or more used)
     * 
     * @return true if budget is close to being exceeded
     */
    public boolean isCloseToExceeded() {
        return getUsagePercentage() >= 0.8;
    }

    /**
     * Add amount to spent
     * 
     * @param amount the amount to add
     */
    public void addSpent(double amount) {
        this.spent += amount;
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", limit=" + limit +
                ", spent=" + spent +
                ", period='" + period + '\'' +
                ", remaining=" + getRemaining() +
                ", usage=" + String.format("%.1f%%", getUsagePercentage() * 100) +
                '}';
    }
}
