package com.festival.eventplanner.repository;

import com.festival.eventplanner.model.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageRepository extends JpaRepository<Stage, Long> {}