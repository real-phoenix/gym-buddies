package com.gymbuddies.repository;

import com.gymbuddies.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByUserIdOrderByPerformedAtDesc(Long userId);
    List<Activity> findByUserIdAndMachineIdOrderByPerformedAtDesc(Long userId, Long machineId);
}
