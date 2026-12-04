package com.festival.eventplanner.pattern.chain;

import com.festival.eventplanner.dto.CreateLeafItemRequest;
import com.festival.eventplanner.model.LeafType;

public class PositiveNumericHandler extends LeafValidationHandler {

    @Override
    protected void check(CreateLeafItemRequest request) {
        if (request.type() == LeafType.PRODUCTION_COST && request.numericValue() < 0) {
            throw new IllegalArgumentException("Costul de productie nu poate fi negativ.");
        }
        if (request.type() == LeafType.DURATION && request.numericValue() <= 0) {
            throw new IllegalArgumentException("Durata trebuie sa fie mai mare decat 0 minute.");
        }
    }
}
