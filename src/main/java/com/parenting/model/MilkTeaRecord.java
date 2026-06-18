package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 奶茶记录 — 记录奶茶消费
 */
public class MilkTeaRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;

    @NotNull(message = "奶茶类型不能为空")
    private MilkTeaType type;         // SHOP / HOMEMADE
    private String shopName;          // 奶茶店名
    private String teaName;           // 奶茶名称/口味
    private double price;             // 价格
    private int sugarLevel;           // 糖度 0-100
    private int rating;               // 评分 1-5
    @NotBlank(message = "奶茶名称不能为空")
    private String teaName;

    private String childName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime drinkTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String photos;
    private String notes;

    public MilkTeaRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public enum MilkTeaType {
        SHOP("奶茶店"), HOMEMADE("自制");
        private final String label;
        MilkTeaType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public MilkTeaType getType() { return type; }
    public void setType(MilkTeaType type) { this.type = type; }
    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }
    public String getTeaName() { return teaName; }
    public void setTeaName(String teaName) { this.teaName = teaName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getSugarLevel() { return sugarLevel; }
    public void setSugarLevel(int sugarLevel) { this.sugarLevel = sugarLevel; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
    public LocalDateTime getDrinkTime() { return drinkTime; }
    public void setDrinkTime(LocalDateTime drinkTime) { this.drinkTime = drinkTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
