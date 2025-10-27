package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.ProgramEvent;
import com.example.sumera.sumera.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramEventRepository extends JpaRepository<ProgramEvent, Long> {
    List<ProgramEvent> findByCreatedBy(User user);
}
