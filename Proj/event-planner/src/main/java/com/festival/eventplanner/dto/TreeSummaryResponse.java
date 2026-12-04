package com.festival.eventplanner.dto;

public record TreeSummaryResponse(
        String level,
        Long id,
        String name,
        int stagesCount,
        int slotsCount,
        int leafItemsCount,
        double totalCost,
        int totalDurationMinutes,
        int techNotesCount,
        int photosCount
) {}