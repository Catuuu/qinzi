package com.parenting.controller;

import com.parenting.model.ActivityRecord;
import com.parenting.model.DietRecord;
import com.parenting.service.StatisticsService;
import com.parenting.service.TrackingService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Web 页面控制器 — 前端页面渲染
 */
@Controller
public class WebController {

    private final TrackingService trackingService;
    private final StatisticsService statisticsService;

    public WebController(TrackingService trackingService, StatisticsService statisticsService) {
        this.trackingService = trackingService;
        this.statisticsService = statisticsService;
    }

    /** 首页 — 总览仪表盘 */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("overview", statisticsService.getOverview());
        model.addAttribute("activityTypeStats", statisticsService.getActivityTypeStats());
        model.addAttribute("activityStats", statisticsService.getActivityCategoryStats());
        model.addAttribute("dietStats", statisticsService.getDietTypeStats());
        model.addAttribute("sleepStats", statisticsService.getSleepStats());
        model.addAttribute("milkTeaStats", statisticsService.getMilkTeaStats());
        model.addAttribute("growthTrend", statisticsService.getGrowthTrend());
        model.addAttribute("recent", statisticsService.getRecentRecords(null));

        // 中文标签 → 枚举名 映射（供图表点击用）
        Map<String,String> catCodeMap = new java.util.LinkedHashMap<>();
        for (ActivityRecord.ActivityCategory ac : ActivityRecord.ActivityCategory.values()) {
            catCodeMap.put(ac.getLabel(), ac.name());
        }
        model.addAttribute("catCodeMap", catCodeMap);

        // 预计算 donut 图数据
        Map<String, Long> ats = statisticsService.getActivityTypeStats();
        long atIndoor = ats.getOrDefault("室内", 0L);
        long atOutdoor = ats.getOrDefault("户外", 0L);
        long atTotal = atIndoor + atOutdoor;
        model.addAttribute("atIndoorDeg", atTotal > 0 ? Math.round(atIndoor * 360.0 / atTotal) : 180);
        model.addAttribute("atOutdoorDeg", atTotal > 0 ? Math.round(atOutdoor * 360.0 / atTotal) : 180);
        model.addAttribute("atIndoor", atIndoor);
        model.addAttribute("atOutdoor", atOutdoor);

        Map<String, Long> ds = statisticsService.getDietTypeStats();
        long dHome = ds.getOrDefault("在家", 0L);
        long dOut = ds.getOrDefault("外出", 0L);
        long dTotal = dHome + dOut;
        model.addAttribute("dHomeDeg", dTotal > 0 ? Math.round(dHome * 360.0 / dTotal) : 180);
        model.addAttribute("dOutDeg", dTotal > 0 ? Math.round(dOut * 360.0 / dTotal) : 180);
        model.addAttribute("dHome", dHome);
        model.addAttribute("dOut", dOut);

        return "index";
    }

    /** 活动记录页 */
    @GetMapping("/activities")
    public String activities(Model model, @RequestParam(required = false) String child,
                             @RequestParam(required = false) String type,
                             @RequestParam(required = false) String cat) {
        model.addAttribute("children", statisticsService.getAllChildNames());
        List<ActivityRecord> list = trackingService.findAllActivities();
        if (child != null) list = list.stream().filter(a -> child.equals(a.getChildName())).collect(java.util.stream.Collectors.toList());
        if (type != null) list = list.stream().filter(a -> a.getType() != null && a.getType().name().equalsIgnoreCase(type)).collect(java.util.stream.Collectors.toList());
        if (cat != null) list = list.stream().filter(a -> a.getCategory() != null && a.getCategory().name().equalsIgnoreCase(cat)).collect(java.util.stream.Collectors.toList());
        model.addAttribute("activities", list);
        model.addAttribute("selectedChild", child);
        model.addAttribute("filterType", type);
        model.addAttribute("filterCat", cat);
        // 中文标签
        if ("INDOOR".equals(type)) model.addAttribute("filterTypeLabel", "🏠 室内");
        else if ("OUTDOOR".equals(type)) model.addAttribute("filterTypeLabel", "🌳 户外");
        if (cat != null) {
            try { model.addAttribute("filterCatLabel", "🏷️ " + ActivityRecord.ActivityCategory.valueOf(cat).getLabel()); }
            catch (Exception e) { model.addAttribute("filterCatLabel", cat); }
        }
        return "activities";
    }

    /** 饮食记录页 */
    @GetMapping("/diets")
    public String diets(Model model, @RequestParam(required = false) String child,
                        @RequestParam(required = false) String type) {
        model.addAttribute("children", statisticsService.getAllChildNames());
        List<DietRecord> list = trackingService.findAllDiets();
        if (child != null) list = list.stream().filter(d -> child.equals(d.getChildName())).collect(java.util.stream.Collectors.toList());
        if (type != null) list = list.stream().filter(d -> d.getType() != null && d.getType().name().equalsIgnoreCase(type)).collect(java.util.stream.Collectors.toList());
        model.addAttribute("diets", list);
        model.addAttribute("selectedChild", child);
        model.addAttribute("filterType", type);
        if ("AT_HOME".equals(type)) model.addAttribute("filterTypeLabel", "🏠 在家");
        else if ("OUTSIDE".equals(type)) model.addAttribute("filterTypeLabel", "🍴 外出");
        return "diets";
    }

    /** 奶茶记录页 */
    @GetMapping("/milkteas")
    public String milkTeas(Model model, @RequestParam(required = false) String child) {
        model.addAttribute("children", statisticsService.getAllChildNames());
        List<com.parenting.model.MilkTeaRecord> list = trackingService.findAllMilkTeas();
        if (child != null) list = list.stream().filter(m -> child.equals(m.getChildName())).collect(Collectors.toList());
        model.addAttribute("milkteas", list);
        model.addAttribute("selectedChild", child);
        return "milkteas";
    }

    /** 睡眠记录页 */
    @GetMapping("/sleeps")
    public String sleeps(Model model, @RequestParam(required = false) String child) {
        model.addAttribute("children", statisticsService.getAllChildNames());
        model.addAttribute("sleeps", child != null ?
                trackingService.findSleepsByChild(child) : trackingService.findAllSleeps());
        model.addAttribute("sleepStats", statisticsService.getSleepStats());
        model.addAttribute("selectedChild", child);
        return "sleeps";
    }

    /** 成长记录页 */
    @GetMapping("/growths")
    public String growths(Model model) {
        model.addAttribute("growthTrend", statisticsService.getGrowthTrend());
        return "growths";
    }

    /** 里程碑页 */
    @GetMapping("/milestones")
    public String milestones(Model model, @RequestParam(required = false) String child) {
        model.addAttribute("children", statisticsService.getAllChildNames());
        model.addAttribute("milestones", child != null ?
                trackingService.findMilestonesByChild(child) : trackingService.findAllMilestones());
        model.addAttribute("selectedChild", child);
        return "milestones";
    }
}
