package com.festival.eventplanner.pattern.visitor;

import com.festival.eventplanner.dto.TreeSummaryResponse;
import com.festival.eventplanner.model.*;

public class SummaryVisitor implements FestivalVisitor {

    private int stagesCount = 0;
    private int slotsCount = 0;
    private int leafItemsCount = 0;
    private double totalCost = 0.0;
    private int totalDurationMinutes = 0;
    private int techNotesCount = 0;
    private int photosCount = 0;

    @Override
    public void visitEvent(Event event) {
        // Nodul radacina; coboara automat in stages prin accept()
    }

    @Override
    public void visitStage(Stage stage) {
        stagesCount++;
    }

    @Override
    public void visitSlot(Slot slot) {
        slotsCount++;
    }

    @Override
    public void visitLeafItem(LeafItem leafItem) {
        leafItemsCount++;
        totalCost += leafItem.calculateCost();
        totalDurationMinutes += leafItem.calculateDuration();

        if (leafItem.getType() == LeafType.TECH_NOTE) {
            techNotesCount++;
        } else if (leafItem.getType() == LeafType.STAGE_PHOTO) {
            photosCount++;
        }
    }

    public TreeSummaryResponse buildSummary(String level, Long id, String name) {
        return new TreeSummaryResponse(
                level,
                id,
                name,
                stagesCount,
                slotsCount,
                leafItemsCount,
                totalCost,
                totalDurationMinutes,
                techNotesCount,
                photosCount
        );
    }
}