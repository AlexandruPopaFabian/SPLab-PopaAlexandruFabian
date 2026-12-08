package com.festival.eventplanner.repository;

import com.festival.eventplanner.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}