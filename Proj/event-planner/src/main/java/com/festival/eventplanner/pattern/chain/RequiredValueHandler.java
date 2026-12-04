package com.festival.eventplanner.pattern.chain;

import com.festival.eventplanner.dto.CreateLeafItemRequest;
import com.festival.eventplanner.model.LeafType;

public class RequiredValueHandler extends LeafValidationHandler {

    @Override
    protected void check(CreateLeafItemRequest request) {
        if (request.type() == null) {
            throw new IllegalArgumentException("Tipul elementului (type) este obligatoriu.");
        }
        if (request.label() == null || request.label().isBlank()) {
            throw new IllegalArgumentException("Titlul (label) este obligatoriu.");
        }

        boolean isTextType = (request.type() == LeafType.TECH_NOTE || request.type() == LeafType.STAGE_PHOTO);
        if (isTextType && (request.textValue() == null || request.textValue().isBlank())) {
            throw new IllegalArgumentException("Pentru " + request.type() + " trebuie completat textValue.");
        }
        if (!isTextType && request.numericValue() == null) {
            throw new IllegalArgumentException("Pentru " + request.type() + " trebuie completat numericValue.");
        }
    }
}