package com.festival.eventplanner.pattern.composite;

import com.festival.eventplanner.pattern.visitor.FestivalVisitor;

public interface FestivalComponent {
    String getName();
    double calculateCost();
    int calculateDuration();
    void accept(FestivalVisitor visitor);
}