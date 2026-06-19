package com.parenting.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.parenting.model.*;
import com.parenting.repository.JsonFileRepository;
import com.parenting.repository.JsonFileRepository.IdGetter;
import com.parenting.repository.JsonFileRepository.IdSetter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * 统一跟踪服务 — 管理所有记录类型的增删改查
 */
@Service
public class TrackingService {

    private final JsonFileRepository<ActivityRecord> activityRepo;
    private final JsonFileRepository<DietRecord> dietRepo;
    private final JsonFileRepository<MilkTeaRecord> milkTeaRepo;
    private final JsonFileRepository<SleepRecord> sleepRepo;
    private final JsonFileRepository<GrowthRecord> growthRepo;
    private final JsonFileRepository<MilestoneRecord> milestoneRepo;

    private final String dbPath;

    public TrackingService(@Value("${app.data-dir}") String dbPath) {
        this.dbPath = dbPath;
        IdGetter<ActivityRecord>  activityId  = ActivityRecord::getId;
        IdSetter<ActivityRecord>  activitySet = (a, id) -> a.setId(id);
        IdGetter<DietRecord>      dietId      = DietRecord::getId;
        IdSetter<DietRecord>      dietSet     = (d, id) -> d.setId(id);
        IdGetter<MilkTeaRecord>   teaId       = MilkTeaRecord::getId;
        IdSetter<MilkTeaRecord>   teaSet      = (t, id) -> t.setId(id);
        IdGetter<SleepRecord>     sleepId     = SleepRecord::getId;
        IdSetter<SleepRecord>     sleepSet    = (s, id) -> s.setId(id);
        IdGetter<GrowthRecord>    growthId    = GrowthRecord::getId;
        IdSetter<GrowthRecord>    growthSet   = (g, id) -> g.setId(id);
        IdGetter<MilestoneRecord> milestoneId = MilestoneRecord::getId;
        IdSetter<MilestoneRecord> milestoneSet= (m, id) -> m.setId(id);

        this.activityRepo  = new JsonFileRepository<>(dbPath + "/activities.json", new TypeReference<List<ActivityRecord>>(){});
        this.dietRepo      = new JsonFileRepository<>(dbPath + "/diets.json", new TypeReference<List<DietRecord>>(){});
        this.milkTeaRepo   = new JsonFileRepository<>(dbPath + "/milkteas.json", new TypeReference<List<MilkTeaRecord>>(){});
        this.sleepRepo     = new JsonFileRepository<>(dbPath + "/sleeps.json", new TypeReference<List<SleepRecord>>(){});
        this.growthRepo    = new JsonFileRepository<>(dbPath + "/growths.json", new TypeReference<List<GrowthRecord>>(){});
        this.milestoneRepo = new JsonFileRepository<>(dbPath + "/milestones.json", new TypeReference<List<MilestoneRecord>>(){});

        // 启动时修复历史脏数据
        repairData();
    }

    // ==================== Activity ====================
    public List<ActivityRecord> findAllActivities() { return activityRepo.findAll(); }
    public ActivityRecord addActivity(ActivityRecord a) {
        validateActivityTypeCategory(a);
        return activityRepo.add(a, ActivityRecord::setId);
    }
    public ActivityRecord updateActivity(String id, ActivityRecord a) {
        validateActivityTypeCategory(a);
        ActivityRecord r = activityRepo.update(id, a, ActivityRecord::getId, ActivityRecord::setId);
        if (r == null) throw new NoSuchElementException("活动记录不存在: " + id);
        return r;
    }
    public boolean deleteActivity(String id) { return activityRepo.delete(id, ActivityRecord::getId); }
    public List<ActivityRecord> findActivitiesByChild(String name) {
        return activityRepo.findAll().stream().filter(a -> name.equals(a.getChildName())).collect(Collectors.toList());
    }

    // ==================== Diet ====================
    public List<DietRecord> findAllDiets() { return dietRepo.findAll(); }
    public DietRecord addDiet(DietRecord d) { return dietRepo.add(d, DietRecord::setId); }
    public DietRecord updateDiet(String id, DietRecord d) {
        DietRecord r = dietRepo.update(id, d, DietRecord::getId, DietRecord::setId);
        if (r == null) throw new NoSuchElementException("饮食记录不存在: " + id);
        return r;
    }
    public boolean deleteDiet(String id) { return dietRepo.delete(id, DietRecord::getId); }
    public List<DietRecord> findDietsByChild(String name) {
        return dietRepo.findAll().stream().filter(d -> name.equals(d.getChildName())).collect(Collectors.toList());
    }

    // ==================== MilkTea ====================
    public List<MilkTeaRecord> findAllMilkTeas() { return milkTeaRepo.findAll(); }
    public MilkTeaRecord addMilkTea(MilkTeaRecord m) { return milkTeaRepo.add(m, MilkTeaRecord::setId); }
    public MilkTeaRecord updateMilkTea(String id, MilkTeaRecord m) {
        MilkTeaRecord r = milkTeaRepo.update(id, m, MilkTeaRecord::getId, MilkTeaRecord::setId);
        if (r == null) throw new NoSuchElementException("奶茶记录不存在: " + id);
        return r;
    }
    public boolean deleteMilkTea(String id) { return milkTeaRepo.delete(id, MilkTeaRecord::getId); }

    // ==================== Sleep ====================
    public List<SleepRecord> findAllSleeps() { return sleepRepo.findAll(); }
    public SleepRecord addSleep(SleepRecord s) { return sleepRepo.add(s, SleepRecord::setId); }
    public SleepRecord updateSleep(String id, SleepRecord s) {
        SleepRecord r = sleepRepo.update(id, s, SleepRecord::getId, SleepRecord::setId);
        if (r == null) throw new NoSuchElementException("睡眠记录不存在: " + id);
        return r;
    }
    public boolean deleteSleep(String id) { return sleepRepo.delete(id, SleepRecord::getId); }
    public List<SleepRecord> findSleepsByChild(String name) {
        return sleepRepo.findAll().stream().filter(s -> name.equals(s.getChildName())).collect(Collectors.toList());
    }

    // ==================== Growth ====================
    public List<GrowthRecord> findAllGrowths() { return growthRepo.findAll(); }
    public GrowthRecord addGrowth(GrowthRecord g) { return growthRepo.add(g, GrowthRecord::setId); }
    public GrowthRecord updateGrowth(String id, GrowthRecord g) {
        GrowthRecord r = growthRepo.update(id, g, GrowthRecord::getId, GrowthRecord::setId);
        if (r == null) throw new NoSuchElementException("成长记录不存在: " + id);
        return r;
    }
    public boolean deleteGrowth(String id) { return growthRepo.delete(id, GrowthRecord::getId); }
    public List<GrowthRecord> findGrowthsByChild(String name) {
        return growthRepo.findAll().stream().filter(g -> name.equals(g.getChildName())).collect(Collectors.toList());
    }

    // ==================== Milestone ====================
    public List<MilestoneRecord> findAllMilestones() { return milestoneRepo.findAll(); }
    public MilestoneRecord addMilestone(MilestoneRecord m) { return milestoneRepo.add(m, MilestoneRecord::setId); }
    public MilestoneRecord updateMilestone(String id, MilestoneRecord m) {
        MilestoneRecord r = milestoneRepo.update(id, m, MilestoneRecord::getId, MilestoneRecord::setId);
        if (r == null) throw new NoSuchElementException("里程碑记录不存在: " + id);
        return r;
    }
    public boolean deleteMilestone(String id) { return milestoneRepo.delete(id, MilestoneRecord::getId); }
    public List<MilestoneRecord> findMilestonesByChild(String name) {
        return milestoneRepo.findAll().stream().filter(m -> name.equals(m.getChildName())).collect(Collectors.toList());
    }

    /**
     * 校验活动类型与分类的一致性：INDOOR 类型只能用 INDOOR_* 分类，OUTDOOR 同理
     */
    private void validateActivityTypeCategory(ActivityRecord a) {
        if (a.getType() == null || a.getCategory() == null) return;
        String catName = a.getCategory().name();
        if (a.getType() == ActivityRecord.ActivityType.INDOOR) {
            if (!catName.startsWith("INDOOR_")) {
                throw new IllegalArgumentException(
                    "室内活动不能选择户外分类：「" + a.getCategory().getLabel() + "」");
            }
        } else if (a.getType() == ActivityRecord.ActivityType.OUTDOOR) {
            if (!catName.startsWith("OUTDOOR_")) {
                throw new IllegalArgumentException(
                    "户外活动不能选择室内分类：「" + a.getCategory().getLabel() + "」");
            }
        }
    }

    /**
     * 启动时修复历史脏数据：
     * 1. 为 id=null 的记录补发 ID
     * 2. 修复 type-category 不匹配的记录（根据分类修正类型）
     */
    public void repairData() {
        boolean repaired = false;

        for (ActivityRecord a : activityRepo.findAll()) {
            if (a.getId() == null || a.getId().isEmpty()) {
                String newId = java.util.UUID.randomUUID().toString().substring(0, 8);
                a.setId(newId);
                repaired = true;
            }
            // 修复 type-category 不匹配
            if (a.getType() != null && a.getCategory() != null) {
                String catName = a.getCategory().name();
                if (a.getType() == ActivityRecord.ActivityType.INDOOR && !catName.startsWith("INDOOR_")) {
                    a.setType(ActivityRecord.ActivityType.INDOOR);
                    repaired = true;
                } else if (a.getType() == ActivityRecord.ActivityType.OUTDOOR && !catName.startsWith("OUTDOOR_")) {
                    a.setType(ActivityRecord.ActivityType.OUTDOOR);
                    repaired = true;
                }
            }
        }

        if (repaired) {
            activityRepo.save();
        }
    }
}
