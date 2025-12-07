package com.gymbuddies.service;

import com.gymbuddies.entity.Machine;
import com.gymbuddies.repository.MachineRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MachineService {
    private final MachineRepository machineRepository;
    public MachineService(MachineRepository machineRepository) { this.machineRepository = machineRepository; }
    public List<Machine> listAll() { return machineRepository.findAll(); }
    public Optional<Machine> findById(Long id) { return machineRepository.findById(id); }
    public Machine create(Machine m) { if (m.getStatus() == null) m.setStatus(Machine.Status.FREE); return machineRepository.save(m); }
}
