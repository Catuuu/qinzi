package com.parenting.controller;

import com.parenting.model.*;
import com.parenting.service.StatisticsService;
import com.parenting.service.TrackingService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST API — 提供所有数据的增删改查和统计接口
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final TrackingService trackingService;
    private final StatisticsService statisticsService;

    public ApiController(TrackingService trackingService, StatisticsService statisticsService) {
        this.trackingService = trackingService;
        this.statisticsService = statisticsService;
    }

    // ==================== 统计 ====================
    @GetMapping("/overview")
    public Map<String, Object> overview() { return statisticsService.getOverview(); }

    @GetMapping("/stats/activities")
    public Map<String, Long> activityStats() { return statisticsService.getActivityCategoryStats(); }

    @GetMapping("/stats/activities/type")
    public Map<String, Long> activityTypeStats() { return statisticsService.getActivityTypeStats(); }

    @GetMapping("/stats/diets")
    public Map<String, Long> dietStats() { return statisticsService.getDietTypeStats(); }

    @GetMapping("/stats/sleeps")
    public Map<String, Object> sleepStats() { return statisticsService.getSleepStats(); }

    @GetMapping("/stats/growth")
    public Map<String, List<Map<String, Object>>> growthTrend() { return statisticsService.getGrowthTrend(); }

    @GetMapping("/recent")
    public List<Map<String, Object>> recent(@RequestParam(required = false) String child) {
        return statisticsService.getRecentRecords(child);
    }

    // ==================== 活动 ====================
    @GetMapping("/activities")
    public List<ActivityRecord> getActivities(@RequestParam(required = false) String child) {
        if (child != null) return trackingService.findActivitiesByChild(child);
        return trackingService.findAllActivities();
    }

    @PostMapping("/activities")
    public ActivityRecord addActivity(@Valid @RequestBody ActivityRecord a) {
        calcDuration(a);
        return trackingService.addActivity(a);
    }

    @PutMapping("/activities/{id}")
    public ActivityRecord updateActivity(@PathVariable String id, @Valid @RequestBody ActivityRecord a) {
        calcDuration(a);
        return trackingService.updateActivity(id, a);
    }

    private void calcDuration(ActivityRecord a) {
        if (a.getStartTime() != null && a.getEndTime() != null) {
            a.setDurationMinutes((int) ChronoUnit.MINUTES.between(a.getStartTime(), a.getEndTime()));
        }
    }

    @DeleteMapping("/activities/{id}")
    public Map<String, String> deleteActivity(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteActivity(id) ? "deleted" : "not found");
    }

    // ==================== 饮食 ====================
    @GetMapping("/diets")
    public List<DietRecord> getDiets(@RequestParam(required = false) String child) {
        if (child != null) return trackingService.findDietsByChild(child);
        return trackingService.findAllDiets();
    }

    @PostMapping("/diets")
    public DietRecord addDiet(@Valid @RequestBody DietRecord d) { return trackingService.addDiet(d); }

    @PutMapping("/diets/{id}")
    public DietRecord updateDiet(@PathVariable String id, @Valid @RequestBody DietRecord d) {
        return trackingService.updateDiet(id, d);
    }

    @DeleteMapping("/diets/{id}")
    public Map<String, String> deleteDiet(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteDiet(id) ? "deleted" : "not found");
    }

    // ==================== 奶茶 ====================
    @GetMapping("/milkteas")
    public List<MilkTeaRecord> getMilkTeas() { return trackingService.findAllMilkTeas(); }

    @PostMapping("/milkteas")
    public MilkTeaRecord addMilkTea(@Valid @RequestBody MilkTeaRecord m) { return trackingService.addMilkTea(m); }

    @PutMapping("/milkteas/{id}")
    public MilkTeaRecord updateMilkTea(@PathVariable String id, @Valid @RequestBody MilkTeaRecord m) {
        return trackingService.updateMilkTea(id, m);
    }

    @DeleteMapping("/milkteas/{id}")
    public Map<String, String> deleteMilkTea(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteMilkTea(id) ? "deleted" : "not found");
    }

    // ==================== 睡眠 ====================
    @GetMapping("/sleeps")
    public List<SleepRecord> getSleeps(@RequestParam(required = false) String child) {
        if (child != null) return trackingService.findSleepsByChild(child);
        return trackingService.findAllSleeps();
    }

    @PostMapping("/sleeps")
    public SleepRecord addSleep(@Valid @RequestBody SleepRecord s) { return trackingService.addSleep(s); }

    @PutMapping("/sleeps/{id}")
    public SleepRecord updateSleep(@PathVariable String id, @Valid @RequestBody SleepRecord s) {
        return trackingService.updateSleep(id, s);
    }

    @DeleteMapping("/sleeps/{id}")
    public Map<String, String> deleteSleep(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteSleep(id) ? "deleted" : "not found");
    }

    // ==================== 成长 ====================
    @GetMapping("/growths")
    public List<GrowthRecord> getGrowths(@RequestParam(required = false) String child) {
        if (child != null) return trackingService.findGrowthsByChild(child);
        return trackingService.findAllGrowths();
    }

    @PostMapping("/growths")
    public GrowthRecord addGrowth(@Valid @RequestBody GrowthRecord g) { return trackingService.addGrowth(g); }

    @PutMapping("/growths/{id}")
    public GrowthRecord updateGrowth(@PathVariable String id, @Valid @RequestBody GrowthRecord g) {
        return trackingService.updateGrowth(id, g);
    }

    @DeleteMapping("/growths/{id}")
    public Map<String, String> deleteGrowth(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteGrowth(id) ? "deleted" : "not found");
    }

    // ==================== 里程碑 ====================
    @GetMapping("/milestones")
    public List<MilestoneRecord> getMilestones(@RequestParam(required = false) String child) {
        if (child != null) return trackingService.findMilestonesByChild(child);
        return trackingService.findAllMilestones();
    }

    @PostMapping("/milestones")
    public MilestoneRecord addMilestone(@Valid @RequestBody MilestoneRecord m) { return trackingService.addMilestone(m); }

    @PutMapping("/milestones/{id}")
    public MilestoneRecord updateMilestone(@PathVariable String id, @Valid @RequestBody MilestoneRecord m) {
        return trackingService.updateMilestone(id, m);
    }

    @DeleteMapping("/milestones/{id}")
    public Map<String, String> deleteMilestone(@PathVariable String id) {
        return Collections.singletonMap("status", trackingService.deleteMilestone(id) ? "deleted" : "not found");
    }
}
