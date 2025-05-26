package com.example.hrtool.repository;

import com.example.hrtool.model.EmployeeProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, Long> {

    @Query("SELECT e FROM EmployeeProfile e WHERE (:status IS NULL OR e.status = :status) " +
            "AND (:role IS NULL OR e.createdBy.role = :role) " +
            "AND (:name IS NULL OR LOWER(CONCAT(e.firstName, ' ', e.lastName)) LIKE LOWER(CONCAT('%', :name, '%')))")
    List<EmployeeProfile> filter(@Param("status") String status,
                                 @Param("role") String role,
                                 @Param("name") String name);

    Optional<EmployeeProfile> findEmployeeProfileById(Long id);
}

