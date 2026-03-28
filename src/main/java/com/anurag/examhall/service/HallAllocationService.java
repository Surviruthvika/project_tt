package com.anurag.examhall.service;

import com.anurag.examhall.dto.HallAllocationDTO;
import com.anurag.examhall.model.HallAllocation;
import com.anurag.examhall.model.Student;
import com.anurag.examhall.repository.HallAllocationRepository;
import com.anurag.examhall.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HallAllocationService {

    @Autowired private HallAllocationRepository hallRepo;
    @Autowired private StudentRepository studentRepo;

    public HallAllocation createAllocation(HallAllocationDTO dto) {
        HallAllocation h = HallAllocation.builder()
            .branch(dto.getBranch())
            .section(dto.getSection())
            .rollNumberStart(dto.getRollNumberStart())
            .rollNumberEnd(dto.getRollNumberEnd())
            .hallName(dto.getHallName())
            .roomNumber(dto.getRoomNumber())
            .subject(dto.getSubject())
            .examDate(dto.getExamDate())
            .examTime(dto.getExamTime())
            .build();
        return hallRepo.save(h);
    }

    public List<HallAllocation> getAllAllocations() {
        return hallRepo.findAll();
    }

    public List<HallAllocation> getByBranch(Student.Branch branch) {
        return hallRepo.findByBranch(branch);
    }

    public void deleteAllocation(Long id) {
        hallRepo.deleteById(id);
    }

    public List<HallAllocation> getAllocationsForStudent(String rollNumber) {
        Student s = studentRepo.findByRollNumber(rollNumber)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        List<HallAllocation> all = hallRepo.findByBranchAndSection(s.getBranch(), s.getSection());
        return all.stream()
            .filter(h -> isRollInRange(rollNumber, h.getRollNumberStart(), h.getRollNumberEnd()))
            .toList();
    }

    private boolean isRollInRange(String roll, String start, String end) {
        try {
            String numPart = roll.replaceAll("[^0-9]", "");
            String startNum = start.replaceAll("[^0-9]", "");
            String endNum = end.replaceAll("[^0-9]", "");
            int r = Integer.parseInt(numPart);
            int s = Integer.parseInt(startNum);
            int e = Integer.parseInt(endNum);
            return r >= s && r <= e;
        } catch (NumberFormatException ex) {
            return roll.compareTo(start) >= 0 && roll.compareTo(end) <= 0;
        }
    }
}
