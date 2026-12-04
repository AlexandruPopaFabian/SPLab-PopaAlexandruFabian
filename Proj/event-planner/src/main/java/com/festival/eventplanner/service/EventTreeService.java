package com.festival.eventplanner.service;

import com.festival.eventplanner.dto.*;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.pattern.chain.*;
import com.festival.eventplanner.pattern.visitor.SummaryVisitor;
import com.festival.eventplanner.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventTreeService {

    private final EventRepository eventRepository;
    private final StageRepository stageRepository;
    private final SlotRepository slotRepository;
    private final LeafItemRepository leafItemRepository;
    private final LeafValidationHandler validationChain;

    public EventTreeService(EventRepository eventRepository,
                            StageRepository stageRepository,
                            SlotRepository slotRepository,
                            LeafItemRepository leafItemRepository) {
        this.eventRepository = eventRepository;
        this.stageRepository = stageRepository;
        this.slotRepository = slotRepository;
        this.leafItemRepository = leafItemRepository;

        // Construirea lantului Chain of Responsibility
        this.validationChain = new RequiredValueHandler();
        this.validationChain
                .setNext(new PositiveNumericHandler())
                .setNext(new DurationLimitHandler());
    }

    @Transactional
    public Event addEvent(CreateEventRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele evenimentului este obligatoriu.");
        }
        Event event = new Event(request.name(), request.location(), request.startDate());
        return eventRepository.save(event);
    }

    @Transactional
    public Stage addStage(Long eventId, CreateStageRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele scenei este obligatoriu.");
        }
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Evenimentul cu ID " + eventId + " nu exista."));

        Stage stage = new Stage(request.name(), request.capacity(), event);
        return stageRepository.save(stage);
    }

    @Transactional
    public Slot addSlot(Long stageId, CreateSlotRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele slotului este obligatoriu.");
        }
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new IllegalArgumentException("Scena cu ID " + stageId + " nu exista."));

        Slot slot = new Slot(request.name(), request.startTime(), stage);
        return slotRepository.save(slot);
    }

    @Transactional
    public LeafItem addLeafItem(Long slotId, CreateLeafItemRequest request) {
        // Rulam lantul de validare inainte de a accesa baza de date
        validationChain.validate(request);

        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slotul cu ID " + slotId + " nu exista."));

        LeafItem item = new LeafItem(
                request.type(),
                request.label(),
                request.textValue(),
                request.numericValue(),
                slot
        );
        return leafItemRepository.save(item);
    }

    // ==================== <VIEW> ====================

    @Transactional(readOnly = true)
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Event getEventTree(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Evenimentul cu ID " + eventId + " nu exista."));
    }

    @Transactional(readOnly = true)
    public Stage getStageSubtree(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new IllegalArgumentException("Scena cu ID " + stageId + " nu exista."));
    }

    @Transactional(readOnly = true)
    public Slot getSlotSubtree(Long slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slotul cu ID " + slotId + " nu exista."));
    }

    // ==================== <SUMMARY> (Visitor Pattern) ====================

    @Transactional(readOnly = true)
    public TreeSummaryResponse getEventSummary(Long eventId) {
        Event event = getEventTree(eventId);
        SummaryVisitor visitor = new SummaryVisitor();
        event.accept(visitor);
        return visitor.buildSummary("EVENT", event.getId(), event.getName());
    }

    @Transactional(readOnly = true)
    public TreeSummaryResponse getStageSummary(Long stageId) {
        Stage stage = getStageSubtree(stageId);
        SummaryVisitor visitor = new SummaryVisitor();
        stage.accept(visitor);
        return visitor.buildSummary("STAGE", stage.getId(), stage.getName());
    }

    @Transactional(readOnly = true)
    public TreeSummaryResponse getSlotSummary(Long slotId) {
        Slot slot = getSlotSubtree(slotId);
        SummaryVisitor visitor = new SummaryVisitor();
        slot.accept(visitor);
        return visitor.buildSummary("SLOT", slot.getId(), slot.getName());
    }
}