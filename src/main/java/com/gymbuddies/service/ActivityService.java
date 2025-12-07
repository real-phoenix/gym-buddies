package com.gymbuddies.service;

import com.gymbuddies.entity.Activity;
import com.gymbuddies.entity.Machine;
import com.gymbuddies.entity.User;
import com.gymbuddies.repository.ActivityRepository;
import com.gymbuddies.repository.MachineRepository;
import com.gymbuddies.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final MachineRepository machineRepository;

    public ActivityService(ActivityRepository activityRepository, UserRepository userRepository, MachineRepository machineRepository) {
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.machineRepository = machineRepository;
    }

    @Transactional
    public Activity logActivity(Long userId, Long machineId, int sets, int reps, double weight, String notes) {
        User user = userRepository.findById(userId).orElseThrow();
        Machine machine = machineRepository.findById(machineId).orElseThrow();
        Activity a = new Activity();
        a.setUser(user);
        a.setMachine(machine);
        a.setSetsCount(sets);
        a.setRepsCount(reps);
        a.setWeight(weight);
        a.setNotes(notes);
        a.setPerformedAt(Instant.now());
        return activityRepository.save(a);
    }

    public List<Activity> historyForUser(Long userId) { return activityRepository.findByUserIdOrderByPerformedAtDesc(userId); }

    public List<Activity> lastActivityForUserMachine(Long userId, Long machineId) {
        return activityRepository.findByUserIdAndMachineIdOrderByPerformedAtDesc(userId, machineId);
    }
}
