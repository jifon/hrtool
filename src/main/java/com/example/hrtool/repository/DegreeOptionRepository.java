package com.example.hrtool.repository;

import com.example.hrtool.model.options.DegreeOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DegreeOptionRepository extends JpaRepository<DegreeOption, Long> {
    Optional<DegreeOption> findDegreeOptionById(Long id);
}
