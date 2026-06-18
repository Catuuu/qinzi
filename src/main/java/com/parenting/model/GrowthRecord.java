package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;

/**
 * 成长记录 — 身高、体重等身体发育数据
 */
public class GrowthRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;

    @NotBlank(message = "孩子名字不能为空")
    private String childName;
    private double heightCm;         // 身高（厘米）
    private double weightKg;         // 体重（公斤）
    private double headCircumferenceCm; // 头围（厘米，可选）

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String notes;

    public GrowthRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }
    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    public double getHeadCircumferenceCm() { return headCircumferenceCm; }
    public void setHeadCircumferenceCm(double headCircumferenceCm) { this.headCircumferenceCm = headCircumferenceCm; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
