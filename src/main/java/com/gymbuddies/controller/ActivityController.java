package com.gymbuddies.controller;

import com.gymbuddies.dto.ActivityDto;
import com.gymbuddies.entity.Activity;
import com.gymbuddies.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {
    
    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<String> logActivity(@RequestBody ActivityDto dto) {
        // Extract userId from JWT context (set by JwtFilter)
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        Activity activity = activityService.logActivity(
            userId, 
            dto.getMachineId(), 
            dto.getSetsCount(), 
            dto.getRepsCount(), 
            dto.getWeight(), 
            dto.getNotes()
        );
        return ResponseEntity.ok("Activity logged: " + activity.getId());
    }

    @GetMapping("/me")
    public ResponseEntity<List<Activity>> getMyActivities() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(activityService.historyForUser(userId));
    }
}
