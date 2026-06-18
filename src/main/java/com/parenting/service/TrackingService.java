package com.parenting.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.parenting.model.*;
import com.parenting.repository.JsonFileRepository;
import com.parenting.repository.JsonFileRepository.IdGetter;
import com.parenting.repository.JsonFileRepository.IdSetter;
import org.springframework.stereotype.Service;

import java.util.List;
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

    private static final String DB_PATH = "D:/code/DB";

    public TrackingService() {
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

        this.activityRepo  = new JsonFileRepository<>(DB_PATH + "/activities.json", new TypeReference<List<ActivityRecord>>(){});
        this.dietRepo      = new JsonFileRepository<>(DB_PATH + "/diets.json", new TypeReference<List<DietRecord>>(){});
        this.milkTeaRepo   = new JsonFileRepository<>(DB_PATH + "/milkteas.json", new TypeReference<List<MilkTeaRecord>>(){});
        this.sleepRepo     = new JsonFileRepository<>(DB_PATH + "/sleeps.json", new TypeReference<List<SleepRecord>>(){});
        this.growthRepo    = new JsonFileRepository<>(DB_PATH + "/growths.json", new TypeReference<List<GrowthRecord>>(){});
        this.milestoneRepo = new JsonFileRepository<>(DB_PATH + "/milestones.json", new TypeReference<List<MilestoneRecord>>(){});
    }

    // ==================== Activity ====================
    public List<ActivityRecord> findAllActivities() { return activityRepo.findAll(); }
    public ActivityRecord addActivity(ActivityRecord a) { return activityRepo.add(a, ActivityRecord::setId); }
    public ActivityRecord updateActivity(String id, ActivityRecord a) { return activityRepo.update(id, a, ActivityRecord::getId); }
    public boolean deleteActivity(String id) { return activityRepo.delete(id, ActivityRecord::getId); }
    public List<ActivityRecord> findActivitiesByChild(String name) {
        return activityRepo.findAll().stream().filter(a -> name.equals(a.getChildName())).collect(Collectors.toList());
    }

    // ==================== Diet ====================
    public List<DietRecord> findAllDiets() { return dietRepo.findAll(); }
    public DietRecord addDiet(DietRecord d) { return dietRepo.add(d, DietRecord::setId); }
    public DietRecord updateDiet(String id, DietRecord d) { return dietRepo.update(id, d, DietRecord::getId); }
    public boolean deleteDiet(String id) { return dietRepo.delete(id, DietRecord::getId); }
    public List<DietRecord> findDietsByChild(String name) {
        return dietRepo.findAll().stream().filter(d -> name.equals(d.getChildName())).collect(Collectors.toList());
    }

    // ==================== MilkTea ====================
    public List<MilkTeaRecord> findAllMilkTeas() { return milkTeaRepo.findAll(); }
    public MilkTeaRecord addMilkTea(MilkTeaRecord m) { return milkTeaRepo.add(m, MilkTeaRecord::setId); }
    public MilkTeaRecord updateMilkTea(String id, MilkTeaRecord m) { return milkTeaRepo.update(id, m, MilkTeaRecord::getId); }
    public boolean deleteMilkTea(String id) { return milkTeaRepo.delete(id, MilkTeaRecord::getId); }

    // ==================== Sleep ====================
    public List<SleepRecord> findAllSleeps() { return sleepRepo.findAll(); }
    public SleepRecord addSleep(SleepRecord s) { return sleepRepo.add(s, SleepRecord::setId); }
    public SleepRecord updateSleep(String id, SleepRecord s) { return sleepRepo.update(id, s, SleepRecord::getId); }
    public boolean deleteSleep(String id) { return sleepRepo.delete(id, SleepRecord::getId); }
    public List<SleepRecord> findSleepsByChild(String name) {
        return sleepRepo.findAll().stream().filter(s -> name.equals(s.getChildName())).collect(Collectors.toList());
    }

    // ==================== Growth ====================
    public List<GrowthRecord> findAllGrowths() { return growthRepo.findAll(); }
    public GrowthRecord addGrowth(GrowthRecord g) { return growthRepo.add(g, GrowthRecord::setId); }
    public GrowthRecord updateGrowth(String id, GrowthRecord g) { return growthRepo.update(id, g, GrowthRecord::getId); }
    public boolean deleteGrowth(String id) { return growthRepo.delete(id, GrowthRecord::getId); }
    public List<GrowthRecord> findGrowthsByChild(String name) {
        return growthRepo.findAll().stream().filter(g -> name.equals(g.getChildName())).collect(Collectors.toList());
    }

    // ==================== Milestone ====================
    public List<MilestoneRecord> findAllMilestones() { return milestoneRepo.findAll(); }
    public MilestoneRecord addMilestone(MilestoneRecord m) { return milestoneRepo.add(m, MilestoneRecord::setId); }
    public MilestoneRecord updateMilestone(String id, MilestoneRecord m) { return milestoneRepo.update(id, m, MilestoneRecord::getId); }
    public boolean deleteMilestone(String id) { return milestoneRepo.delete(id, MilestoneRecord::getId); }
    public List<MilestoneRecord> findMilestonesByChild(String name) {
        return milestoneRepo.findAll().stream().filter(m -> name.equals(m.getChildName())).collect(Collectors.toList());
    }
}
