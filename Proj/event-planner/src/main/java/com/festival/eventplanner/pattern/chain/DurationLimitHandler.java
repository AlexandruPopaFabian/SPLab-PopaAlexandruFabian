package com.festival.eventplanner.pattern.chain;

import com.festival.eventplanner.dto.CreateLeafItemRequest;
import com.festival.eventplanner.model.LeafType;

public class DurationLimitHandler extends LeafValidationHandler {

    @Override
    protected void check(CreateLeafItemRequest request) {
        if (request.type() == LeafType.DURATION && request.numericValue() > 600) {
            throw new IllegalArgumentException("Durata unui singur element nu poate depasi 600 de minute (10 ore).");
        }
    }
}