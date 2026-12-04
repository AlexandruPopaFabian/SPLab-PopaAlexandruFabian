package com.festival.eventplanner.pattern.chain;

import com.festival.eventplanner.dto.CreateLeafItemRequest;

public abstract class LeafValidationHandler {
    private LeafValidationHandler next;

    public LeafValidationHandler setNext(LeafValidationHandler next) {
        this.next = next;
        return next;
    }

    public final void validate(CreateLeafItemRequest request) {
        check(request);
        if (next != null) {
            next.validate(request);
        }
    }

    protected abstract void check(CreateLeafItemRequest request);
}