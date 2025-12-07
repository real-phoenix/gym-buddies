package com.gymbuddies.controller;

import com.gymbuddies.entity.Machine;
import com.gymbuddies.service.MachineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/machines")
public class MachineController {
    private final MachineService machineService;
    public MachineController(MachineService machineService) { this.machineService = machineService; }

    @GetMapping
    public ResponseEntity<List<Machine>> listAll() {
        return ResponseEntity.ok(machineService.listAll());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Machine m) { return ResponseEntity.ok(machineService.create(m)); }
}
