package com.festival.eventplanner;

import com.festival.eventplanner.dto.TreeSummaryResponse;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.pattern.visitor.SummaryVisitor;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompositeAndVisitorTest {

    @Test
    void summaryVisitorAggregatesFullTreeCorrectly() {
        Event event = new Event("Summer Fest", "Parcul Rozelor", LocalDate.of(2026, 7, 15));
        Stage stage = new Stage("Main Stage", 5000, event);
        Slot slot = new Slot("Headliner", "21:00", stage);

        LeafItem cost1 = new LeafItem(LeafType.PRODUCTION_COST, "Sunet", null, 2000.0, slot);
        LeafItem cost2 = new LeafItem(LeafType.PRODUCTION_COST, "Lumini", null, 1500.0, slot);
        LeafItem duration = new LeafItem(LeafType.DURATION, "Set principal", null, 90.0, slot);
        LeafItem note = new LeafItem(LeafType.TECH_NOTE, "Rider", "4 monitoare", null, slot);
        LeafItem photo = new LeafItem(LeafType.STAGE_PHOTO, "Scena", "https://example.com/scena.png", null, slot);

        if (!event.getStages().contains(stage)) event.getStages().add(stage);
        if (!stage.getSlots().contains(slot)) stage.getSlots().add(slot);
        if (!slot.getItems().contains(cost1)) slot.getItems().add(cost1);
        if (!slot.getItems().contains(cost2)) slot.getItems().add(cost2);
        if (!slot.getItems().contains(duration)) slot.getItems().add(duration);
        if (!slot.getItems().contains(note)) slot.getItems().add(note);
        if (!slot.getItems().contains(photo)) slot.getItems().add(photo);

        SummaryVisitor visitor = new SummaryVisitor();
        event.accept(visitor);
        TreeSummaryResponse summary = visitor.buildSummary("EVENT", 1L, event.getName());

        assertEquals(1, summary.stagesCount());
        assertEquals(1, summary.slotsCount());
        assertEquals(5, summary.leafItemsCount());
        assertEquals(3500.0, summary.totalCost(), 0.001);
        assertEquals(90, summary.totalDurationMinutes());
        assertEquals(1, summary.techNotesCount());
        assertEquals(1, summary.photosCount());
    }
}