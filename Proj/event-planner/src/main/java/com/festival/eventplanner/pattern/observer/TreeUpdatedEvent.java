package com.festival.eventplanner.pattern.observer;

public record TreeUpdatedEvent(
        String action,
        Long eventId,
        String message
) {}