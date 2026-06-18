package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 奶茶记录 — 记录奶茶消费
 */
@Data
@NoArgsConstructor
public class MilkTeaRecord {
    private String id;

    @NotNull(message = "奶茶类型不能为空")
    private MilkTeaType type;         // SHOP / HOMEMADE
    private String shopName;          // 奶茶店名
    @NotBlank(message = "奶茶名称不能为空")
    private String teaName;           // 奶茶名称/口味
    private double price;             // 价格
    private int sugarLevel;           // 糖度 0-100
    private int rating;               // 评分 1-5

    private String childName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime drinkTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    private String photos;
    private String notes;

    public enum MilkTeaType {
        SHOP("奶茶店"), HOMEMADE("自制");
        private final String label;
        MilkTeaType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

}
