package com.festival.eventplanner.dto;

public record CreateStageRequest(
        String name,
        Integer capacity
) {}