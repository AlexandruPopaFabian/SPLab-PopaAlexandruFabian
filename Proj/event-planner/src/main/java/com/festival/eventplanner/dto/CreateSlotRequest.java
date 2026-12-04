package com.festival.eventplanner.dto;

public record CreateSlotRequest(
        String name,
        String startTime
) {}
