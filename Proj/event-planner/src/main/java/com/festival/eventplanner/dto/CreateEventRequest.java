package com.festival.eventplanner.dto;

import java.time.LocalDate;

public record CreateEventRequest(
        String name,
        String location,
        LocalDate startDate
) {}
