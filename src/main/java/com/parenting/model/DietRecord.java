package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 饮食记录 — 记录小孩的饮食情况
 */
@Data
@NoArgsConstructor
public class DietRecord {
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
    private LocalDateTime createdAt = LocalDateTime.now();

    private String photos;
    private String notes;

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

}
