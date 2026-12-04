package com.festival.eventplanner.pattern.visitor;

import com.festival.eventplanner.model.Event;
import com.festival.eventplanner.model.LeafItem;
import com.festival.eventplanner.model.Slot;
import com.festival.eventplanner.model.Stage;

public interface FestivalVisitor {
    void visitEvent(Event event);
    void visitStage(Stage stage);
    void visitSlot(Slot slot);
    void visitLeafItem(LeafItem leafItem);
}