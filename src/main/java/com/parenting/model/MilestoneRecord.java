package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;

/**
 * 里程碑记录 — 记录孩子的"第一次"重要时刻
 */
public class MilestoneRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;

    @NotBlank(message = "孩子名字不能为空")
    private String childName;

    @NotBlank(message = "里程碑标题不能为空")
    private String title;             // 里程碑标题
    private String description;       // 详细描述
    private MilestoneCategory category;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate milestoneDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String photos;
    private String notes;

    public MilestoneRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public enum MilestoneCategory {
        FIRST_WORD("第一次说话"), FIRST_WALK("第一次走路"),
        FIRST_SCHOOL("第一天上学"), FIRST_BIKE("第一次骑车"),
        FIRST_SWIM("第一次游泳"), LOST_TOOTH("掉第一颗牙"),
        BIRTHDAY("生日"), AWARD("获奖"),
        OTHER("其他");

        private final String label;
        MilestoneCategory(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public MilestoneCategory getCategory() { return category; }
    public void setCategory(MilestoneCategory category) { this.category = category; }
    public LocalDate getMilestoneDate() { return milestoneDate; }
    public void setMilestoneDate(LocalDate milestoneDate) { this.milestoneDate = milestoneDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
