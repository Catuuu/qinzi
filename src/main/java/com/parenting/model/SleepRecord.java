package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 睡眠记录 — 记录小孩的睡眠时间段
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SleepRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;

    @NotBlank(message = "孩子名字不能为空")
    private String childName;

    @NotNull(message = "睡眠质量不能为空")
    private SleepQuality quality;     // 睡眠质量

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sleepTime;  // 入睡时间

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime wakeTime;   // 醒来时间

    private boolean nap;              // 是否为午睡
    private int interruptions;        // 中断次数

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private String notes;

    public SleepRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public enum SleepQuality {
        EXCELLENT("很好"), GOOD("好"), FAIR("一般"), POOR("差");
        private final String label;
        SleepQuality(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    /** 计算睡眠时长（分钟） */
    @JsonIgnore
    public int getDurationMinutes() {
        if (sleepTime != null && wakeTime != null) {
            return (int) java.time.Duration.between(sleepTime, wakeTime).toMinutes();
        }
        return 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }
    public SleepQuality getQuality() { return quality; }
    public void setQuality(SleepQuality quality) { this.quality = quality; }
    public LocalDateTime getSleepTime() { return sleepTime; }
    public void setSleepTime(LocalDateTime sleepTime) { this.sleepTime = sleepTime; }
    public LocalDateTime getWakeTime() { return wakeTime; }
    public void setWakeTime(LocalDateTime wakeTime) { this.wakeTime = wakeTime; }
    public boolean isNap() { return nap; }
    public void setNap(boolean nap) { this.nap = nap; }
    public int getInterruptions() { return interruptions; }
    public void setInterruptions(int interruptions) { this.interruptions = interruptions; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
