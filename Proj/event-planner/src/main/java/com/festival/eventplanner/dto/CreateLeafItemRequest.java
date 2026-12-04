package com.festival.eventplanner.dto;

import com.festival.eventplanner.model.LeafType;

public record CreateLeafItemRequest(
        LeafType type,
        String label,
        String textValue,
        Double numericValue
) {}
