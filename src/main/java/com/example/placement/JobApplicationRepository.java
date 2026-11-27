package com.example.placement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findAllByOrderByAppliedAtDesc();
    long countByStatus(String status);
    List<JobApplication> findTop5ByOrderByAppliedAtDesc();
    List<JobApplication> findByStudentNameContainingIgnoreCaseOrderByAppliedAtDesc(String name);
}
