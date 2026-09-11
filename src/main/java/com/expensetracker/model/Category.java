package com.expensetracker.model;

/**
 * Represents an expense or income category with an icon descriptor and HEX color tag.
 */
public class Category {
    private int id;
    private String name;
    private String iconName; // e.g., "utensils", "car", "home", "shopping", "film", "heart", "wallet"
    private String colorHex;
    private boolean isDefault;
    private String type;     // "EXPENSE" or "INCOME"

    public Category() {}

    public Category(int id, String name, String iconName, String colorHex, boolean isDefault, String type) {
        this.id = id;
        this.name = name;
        this.iconName = iconName;
        this.colorHex = colorHex;
        this.isDefault = isDefault;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return name;
    }
}
