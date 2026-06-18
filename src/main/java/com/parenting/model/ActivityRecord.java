package com.parenting.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 活动记录 — 记录小孩的户外/室内活动
 */
@Data
@NoArgsConstructor
public class ActivityRecord {
    private String id;

    @NotNull(message = "活动类型不能为空")
    private ActivityType type;          // INDOOR / OUTDOOR

    @NotNull(message = "活动分类不能为空")
    private ActivityCategory category;  // 具体分类
    private String description;         // 活动描述
    private String location;            // 地点
    private int durationMinutes;        // 时长（分钟）
    @NotBlank(message = "孩子名字不能为空")
    private String childName;           // 小孩名字（多孩家庭）
    private String mood;                // 心情 😊😐😢

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    private String photos;              // 照片路径，逗号分隔
    private String notes;               // 备注

    // === 枚举 ===

    public enum ActivityType {
        INDOOR("室内"), OUTDOOR("户外");

        private final String label;
        ActivityType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ActivityCategory {
        // 户外
        OUTDOOR_PARK("公园"),
        OUTDOOR_PLAYGROUND("游乐场"),
        OUTDOOR_ZOO("动物园/水族馆"),
        OUTDOOR_PICNIC("郊游/野餐"),
        OUTDOOR_SWIMMING("游泳/水上活动"),
        OUTDOOR_CYCLING("骑行"),
        OUTDOOR_HIKING("爬山/徒步"),
        OUTDOOR_CAMPING("露营"),
        OUTDOOR_BEACH("沙滩/玩沙"),
        OUTDOOR_FARM("农场体验"),
        OUTDOOR_SPORTS("户外运动/球类"),
        OUTDOOR_EDUCATION("教育培训"),
        OUTDOOR_AMUSEMENT("游乐园/主题乐园"),
        OUTDOOR_OTHER("其他户外"),

        // 室内
        INDOOR_PLAYGROUND("室内游乐场"),
        INDOOR_ARCADE("电玩城"),
        INDOOR_LIBRARY("图书馆/书店"),
        INDOOR_MUSEUM("博物馆/展览馆"),
        INDOOR_CRAFT("手工/绘画"),
        INDOOR_MUSIC("音乐/舞蹈"),
        INDOOR_HOME("在家玩耍"),
        INDOOR_READING("亲子阅读"),
        INDOOR_LEGO("乐高/积木"),
        INDOOR_BOARDGAME("桌游/棋类"),
        INDOOR_BAKING("烘焙/烹饪"),
        INDOOR_CINEMA("电影院"),
        INDOOR_SHOPPING("商场逛街"),
        INDOOR_OTHER("其他室内");

        private final String label;
        ActivityCategory(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

}
