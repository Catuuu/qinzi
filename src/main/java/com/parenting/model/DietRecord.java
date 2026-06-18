package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 饮食记录 — 记录小孩的饮食情况
 */
public class DietRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;

    @NotNull(message = "饮食类型不能为空")
    private DietType type;            // AT_HOME / OUTSIDE
    private DietCategory category;    // 具体分类
    private String foodItems;         // 食物内容，逗号分隔
    private String restaurantName;    // 餐馆名称（外出时）
    @NotBlank(message = "孩子名字不能为空")
    private String childName;
    private String mood;              // 吃完后的心情
    private int appetiteLevel;        // 食欲 1-5

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime mealTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String photos;
    private String notes;

    public DietRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public enum DietType {
        AT_HOME("在家"), OUTSIDE("外出");
        private final String label;
        DietType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum DietCategory {
        HOME_COOKING("做饭"), HOME_TAKEOUT("外卖"),
        OUT_RESTAURANT("餐馆"), OUT_OTHER("其他");
        private final String label;
        DietCategory(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public DietType getType() { return type; }
    public void setType(DietType type) { this.type = type; }
    public DietCategory getCategory() { return category; }
    public void setCategory(DietCategory category) { this.category = category; }
    public String getFoodItems() { return foodItems; }
    public void setFoodItems(String foodItems) { this.foodItems = foodItems; }
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }
    public int getAppetiteLevel() { return appetiteLevel; }
    public void setAppetiteLevel(int appetiteLevel) { this.appetiteLevel = appetiteLevel; }
    public LocalDateTime getMealTime() { return mealTime; }
    public void setMealTime(LocalDateTime mealTime) { this.mealTime = mealTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
