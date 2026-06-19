package com.parenting.service;

import com.parenting.model.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计服务 — 提供各类聚合统计分析
 */
@Service
public class StatisticsService {

    private final TrackingService trackingService;

    public StatisticsService(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    /** 获取所有孩子的名字列表 */
    public Set<String> getAllChildNames() {
        Set<String> names = new LinkedHashSet<>();
        trackingService.findAllActivities().forEach(a -> { if (a.getChildName() != null) names.add(a.getChildName()); });
        trackingService.findAllDiets().forEach(d -> { if (d.getChildName() != null) names.add(d.getChildName()); });
        trackingService.findAllMilkTeas().forEach(t -> { if (t.getChildName() != null) names.add(t.getChildName()); });
        trackingService.findAllSleeps().forEach(s -> { if (s.getChildName() != null) names.add(s.getChildName()); });
        trackingService.findAllGrowths().forEach(g -> { if (g.getChildName() != null) names.add(g.getChildName()); });
        trackingService.findAllMilestones().forEach(m -> { if (m.getChildName() != null) names.add(m.getChildName()); });
        return names;
    }

    /** 总览统计 */
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalActivities", trackingService.findAllActivities().size());
        overview.put("totalDiets", trackingService.findAllDiets().size());
        overview.put("totalMilkTeas", trackingService.findAllMilkTeas().size());
        overview.put("totalSleeps", trackingService.findAllSleeps().size());
        overview.put("totalGrowths", trackingService.findAllGrowths().size());
        overview.put("totalMilestones", trackingService.findAllMilestones().size());
        overview.put("children", getAllChildNames());

        // 奶茶总花费
        double totalTeaCost = trackingService.findAllMilkTeas().stream()
                .mapToDouble(MilkTeaRecord::getPrice).sum();
        overview.put("totalMilkTeaCost", String.format("%.2f", totalTeaCost));

        // 本周活动数
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        long thisWeekActivities = trackingService.findAllActivities().stream()
                .filter(a -> a.getStartTime() != null && a.getStartTime().toLocalDate().isAfter(weekAgo))
                .count();
        overview.put("thisWeekActivities", thisWeekActivities);

        return overview;
    }

    /** 活动分类统计 */
    public Map<String, Long> getActivityCategoryStats() {
        return trackingService.findAllActivities().stream()
                .filter(a -> a.getCategory() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getCategory().getLabel(),
                        LinkedHashMap::new,
                        Collectors.counting()));
    }

    /** 活动类型统计（室内/户外） */
    public Map<String, Long> getActivityTypeStats() {
        return trackingService.findAllActivities().stream()
                .filter(a -> a.getType() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getType().getLabel(),
                        LinkedHashMap::new,
                        Collectors.counting()));
    }

    /** 饮食类型统计 */
    public Map<String, Long> getDietTypeStats() {
        return trackingService.findAllDiets().stream()
                .filter(d -> d.getType() != null)
                .collect(Collectors.groupingBy(
                        d -> d.getType().getLabel(),
                        LinkedHashMap::new,
                        Collectors.counting()));
    }

    /** 睡眠统计 */
    public Map<String, Object> getSleepStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<SleepRecord> sleeps = trackingService.findAllSleeps();

        double avgMinutes = sleeps.stream()
                .filter(s -> s.getDurationMinutes() > 0)
                .mapToInt(SleepRecord::getDurationMinutes)
                .average().orElse(0);
        stats.put("averageDurationMinutes", Math.round(avgMinutes));
        stats.put("totalRecords", sleeps.size());

        long napCount = sleeps.stream().filter(SleepRecord::isNap).count();
        stats.put("napCount", napCount);

        return stats;
    }

    /** 成长趋势（按孩子） */
    public Map<String, List<Map<String, Object>>> getGrowthTrend() {
        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        List<GrowthRecord> growths = new ArrayList<>(trackingService.findAllGrowths());
        growths.sort(Comparator.comparing(
                g -> g.getRecordDate() != null ? g.getRecordDate() : java.time.LocalDate.MIN,
                Comparator.nullsFirst(Comparator.naturalOrder())));

        Map<String, List<GrowthRecord>> byChild = growths.stream()
                .collect(Collectors.groupingBy(g -> g.getChildName() != null ? g.getChildName() : "未知"));

        for (Map.Entry<String, List<GrowthRecord>> entry : byChild.entrySet()) {
            List<Map<String, Object>> records = new ArrayList<>();
            for (GrowthRecord g : entry.getValue()) {
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("date", g.getRecordDate() != null ? g.getRecordDate().toString() : "");
                point.put("heightCm", g.getHeightCm());
                point.put("weightKg", g.getWeightKg());
                records.add(point);
            }
            result.put(entry.getKey(), records);
        }
        return result;
    }

    /** 奶茶统计 */
    public Map<String, Object> getMilkTeaStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<MilkTeaRecord> teas = trackingService.findAllMilkTeas();

        // 消费者分布：按消费者统计杯数
        Map<String, Long> consumerStats = teas.stream()
                .filter(t -> t.getChildName() != null && !t.getChildName().isEmpty())
                .collect(Collectors.groupingBy(
                        MilkTeaRecord::getChildName,
                        LinkedHashMap::new,
                        Collectors.counting()));
        stats.put("consumerStats", consumerStats);

        // 店铺消费排行 TOP 8（按消费总额降序）
        Map<String, Double> shopSpending = teas.stream()
                .filter(t -> t.getType() == MilkTeaRecord.MilkTeaType.SHOP
                        && t.getShopName() != null && !t.getShopName().isEmpty())
                .collect(Collectors.groupingBy(
                        MilkTeaRecord::getShopName,
                        LinkedHashMap::new,
                        Collectors.summingDouble(MilkTeaRecord::getPrice)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(8)
                .collect(Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
        stats.put("shopSpending", shopSpending);

        // 总花费 & 均价
        double totalCost = teas.stream().mapToDouble(MilkTeaRecord::getPrice).sum();
        stats.put("totalCost", totalCost);
        stats.put("avgPrice", teas.isEmpty() ? 0 : totalCost / teas.size());

        // 月度消费趋势（按消费者分组）
        Set<String> allMonths = new TreeSet<>();
        Map<String, Map<String, Double>> consumerMonthCost = new LinkedHashMap<>(); // consumer → month → cost
        Map<String, Map<String, Integer>> consumerMonthCount = new LinkedHashMap<>(); // consumer → month → count
        for (MilkTeaRecord t : teas) {
            if (t.getDrinkTime() == null) continue;
            String month = t.getDrinkTime().toLocalDate().toString().substring(0, 7);
            String consumer = t.getChildName() != null ? t.getChildName() : "未知";
            allMonths.add(month);
            consumerMonthCost.computeIfAbsent(consumer, k -> new LinkedHashMap<>())
                    .merge(month, t.getPrice(), Double::sum);
            consumerMonthCount.computeIfAbsent(consumer, k -> new LinkedHashMap<>())
                    .merge(month, 1, Integer::sum);
        }
        List<String> monthlyLabels = new ArrayList<>(allMonths);
        List<String> consumerNames = new ArrayList<>(consumerMonthCost.keySet());
        Map<String, List<Double>> consumerCosts = new LinkedHashMap<>();
        Map<String, List<Integer>> consumerCounts = new LinkedHashMap<>();
        for (String consumer : consumerNames) {
            List<Double> costs = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            for (String month : monthlyLabels) {
                Map<String, Double> cm = consumerMonthCost.get(consumer);
                costs.add(cm != null && cm.containsKey(month) ? Math.round(cm.get(month) * 100.0) / 100.0 : 0.0);
                Map<String, Integer> cmc = consumerMonthCount.get(consumer);
                counts.add(cmc != null && cmc.containsKey(month) ? cmc.get(month) : 0);
            }
            consumerCosts.put(consumer, costs);
            consumerCounts.put(consumer, counts);
        }
        stats.put("monthlyLabels", monthlyLabels);
        stats.put("consumerNames", consumerNames);
        stats.put("consumerCosts", consumerCosts);
        stats.put("consumerCounts", consumerCounts);

        return stats;
    }

    /** 近期记录（最近10条，按时间倒序） */
    public List<Map<String, Object>> getRecentRecords(String childName) {
        List<Map<String, Object>> recent = new ArrayList<>();

        trackingService.findAllActivities().stream()
                .filter(a -> childName == null || childName.equals(a.getChildName()))
                .filter(a -> a.getStartTime() != null)
                .sorted((a, b) -> b.getStartTime().compareTo(a.getStartTime()))
                .limit(5)
                .forEach(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("page", "activity");
                    m.put("type", "🏃 活动");
                    m.put("link", "/activities#" + a.getId());
                    m.put("id", a.getId());
                    m.put("time", a.getStartTime().toString().replace("T", " "));
                    m.put("category", a.getCategory() != null ? a.getCategory().getLabel() : "");
                    m.put("description", a.getDescription() != null ? a.getDescription() : "");
                    m.put("detail", a.getCategory() != null ? a.getCategory().getLabel() : "");
                    m.put("child", a.getChildName());
                    m.put("location", a.getLocation() != null ? a.getLocation() : "");
                    m.put("durationMinutes", a.getDurationMinutes());
                    m.put("endTime", a.getEndTime() != null ? a.getEndTime().toString().replace("T", " ") : "");
                    m.put("mood", a.getMood() != null ? a.getMood() : "");
                    m.put("notes", a.getNotes() != null ? a.getNotes() : "");
                    m.put("typeLabel", a.getType() != null ? a.getType().getLabel() : "");
                    recent.add(m);
                });

        trackingService.findAllDiets().stream()
                .filter(d -> childName == null || childName.equals(d.getChildName()))
                .filter(d -> d.getMealTime() != null)
                .sorted((a, b) -> b.getMealTime().compareTo(a.getMealTime()))
                .limit(5)
                .forEach(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("page", "diet");
                    m.put("type", "🍽️ 饮食");
                    m.put("link", "/diets#" + d.getId());
                    m.put("id", d.getId());
                    m.put("time", d.getMealTime().toString().replace("T", " "));
                    m.put("category", d.getCategory() != null ? d.getCategory().getLabel() : "");
                    m.put("description", d.getFoodItems() != null ? d.getFoodItems() : "");
                    m.put("detail", d.getCategory() != null ? d.getCategory().getLabel() : "");
                    m.put("child", d.getChildName());
                    m.put("foodItems", d.getFoodItems() != null ? d.getFoodItems() : "");
                    m.put("restaurantName", d.getRestaurantName() != null ? d.getRestaurantName() : "");
                    m.put("appetiteLevel", d.getAppetiteLevel());
                    m.put("mood", d.getMood() != null ? d.getMood() : "");
                    m.put("notes", d.getNotes() != null ? d.getNotes() : "");
                    m.put("typeLabel", d.getType() != null ? d.getType().getLabel() : "");
                    recent.add(m);
                });

        trackingService.findAllSleeps().stream()
                .filter(s -> childName == null || childName.equals(s.getChildName()))
                .filter(s -> s.getSleepTime() != null)
                .sorted((a, b) -> b.getSleepTime().compareTo(a.getSleepTime()))
                .limit(5)
                .forEach(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("page", "sleep");
                    m.put("type", "😴 睡眠");
                    m.put("link", "/sleeps#" + s.getId());
                    m.put("id", s.getId());
                    m.put("time", s.getSleepTime().toString().replace("T", " "));
                    m.put("detail", (s.getDurationMinutes() / 60) + "小时" + (s.getDurationMinutes() % 60) + "分钟");
                    m.put("child", s.getChildName());
                    m.put("wakeTime", s.getWakeTime() != null ? s.getWakeTime().toString().replace("T", " ") : "");
                    m.put("quality", s.getQuality() != null ? s.getQuality().getLabel() : "");
                    m.put("nap", s.isNap());
                    m.put("interruptions", s.getInterruptions());
                    m.put("notes", s.getNotes() != null ? s.getNotes() : "");
                    recent.add(m);
                });

        recent.sort((a, b) -> ((String) b.get("time")).compareTo((String) a.get("time")));
        return recent.size() > 20 ? recent.subList(0, 20) : recent;
    }
}
