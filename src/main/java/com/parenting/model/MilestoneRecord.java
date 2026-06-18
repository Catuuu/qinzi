package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 里程碑记录 — 记录孩子的"第一次"重要时刻
 */
@Data
@NoArgsConstructor
public class MilestoneRecord {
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
    private LocalDateTime createdAt = LocalDateTime.now();

    private String photos;
    private String notes;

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

}
