package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 成长记录 — 身高、体重等身体发育数据
 */
@Data
@NoArgsConstructor
public class GrowthRecord {
    private String id;

    @NotBlank(message = "孩子名字不能为空")
    private String childName;
    private double heightCm;         // 身高（厘米）
    private double weightKg;         // 体重（公斤）
    private double headCircumferenceCm; // 头围（厘米，可选）

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    private String notes;

}
