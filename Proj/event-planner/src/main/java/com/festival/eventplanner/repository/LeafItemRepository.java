package com.festival.eventplanner.repository;

import com.festival.eventplanner.model.LeafItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeafItemRepository extends JpaRepository<LeafItem, Long> {}