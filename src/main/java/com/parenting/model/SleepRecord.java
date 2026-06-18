package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 睡眠记录 — 记录小孩的睡眠时间段
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SleepRecord {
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
    private LocalDateTime createdAt = LocalDateTime.now();

    private String notes;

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

}
