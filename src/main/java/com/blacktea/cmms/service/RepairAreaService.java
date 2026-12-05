package com.blacktea.cmms.service;

import com.blacktea.cmms.entity.RepairArea;
import com.blacktea.cmms.repository.RepairAreaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RepairAreaService {

    private final RepairAreaRepository repairAreaRepository;

    public List<RepairArea> getAllArea() {
        return repairAreaRepository.findAll();
    }
}
