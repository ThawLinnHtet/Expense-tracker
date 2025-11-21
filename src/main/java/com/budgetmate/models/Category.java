package com.budgetmate.models;

import java.awt.Color;
import java.util.Date;

/**
 * Represents a transaction category
 */
public class Category {
    private int id;
    private String name;
    private String description;
    private String iconPath;
    private Color color;
    private String type; // "EXPENSE" or "INCOME"
    private boolean isDefault;
    private boolean isActive;
    private Date createdAt;
    private int userId; // 0 for system-wide categories

    /**
     * Default constructor
     */
    public Category() {
        this.createdAt = new Date();
        this.isActive = true;
        this.isDefault = false;
        this.color = Color.GRAY;
    }

    /**
     * Constructor with basic category information
     * 
     * @param name the category name
     * @param type the category type
     */
    public Category(String name, String type) {
        this();
        this.name = name;
        this.type = type;
    }

    /**
     * Full constructor
     * 
     * @param id          the category ID
     * @param name        the category name
     * @param description the category description
     * @param iconPath    the icon path
     * @param color       the category color
     * @param type        the category type
     * @param isDefault   whether it's a default category
     * @param userId      the user ID (0 for system-wide)
     */
    public Category(int id, String name, String description, String iconPath,
            Color color, String type, boolean isDefault, int userId) {
        this(name, type);
        this.id = id;
        this.description = description;
        this.iconPath = iconPath;
        this.color = color;
        this.isDefault = isDefault;
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconPath() {
        return iconPath;
    }

    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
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

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Check if this is a system-wide category
     * 
     * @return true if it's a system-wide category
     */
    public boolean isSystemCategory() {
        return userId == 0;
    }

    /**
     * Check if this is an expense category
     * 
     * @return true if it's an expense category
     */
    public boolean isExpenseCategory() {
        return "EXPENSE".equalsIgnoreCase(type);
    }

    /**
     * Check if this is an income category
     * 
     * @return true if it's an income category
     */
    public boolean isIncomeCategory() {
        return "INCOME".equalsIgnoreCase(type);
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", isDefault=" + isDefault +
                ", isSystem=" + isSystemCategory() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Category category = (Category) obj;
        return id == category.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
