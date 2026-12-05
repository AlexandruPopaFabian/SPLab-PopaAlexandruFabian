package com.festival.eventplanner.service;

import com.festival.eventplanner.dto.*;
import com.festival.eventplanner.model.*;
import com.festival.eventplanner.pattern.chain.*;
import com.festival.eventplanner.pattern.observer.TreeUpdatedEvent;
import com.festival.eventplanner.pattern.visitor.SummaryVisitor;
import com.festival.eventplanner.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class EventTreeService {

    private final EventRepository eventRepository;
    private final StageRepository stageRepository;
    private final SlotRepository slotRepository;
    private final LeafItemRepository leafItemRepository;
    private final LeafValidationHandler validationChain;
    private final ApplicationEventPublisher eventPublisher;

    public EventTreeService(EventRepository eventRepository,
                            StageRepository stageRepository,
                            SlotRepository slotRepository,
                            LeafItemRepository leafItemRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.eventRepository = eventRepository;
        this.stageRepository = stageRepository;
        this.slotRepository = slotRepository;
        this.leafItemRepository = leafItemRepository;
        this.eventPublisher = eventPublisher;

        this.validationChain = new RequiredValueHandler();
        this.validationChain
                .setNext(new PositiveNumericHandler())
                .setNext(new DurationLimitHandler());
    }


    private LocalTime parseTime(String timeStr) {
        if (timeStr == null || timeStr.isBlank()) {
            throw new IllegalArgumentException("Ora de inceput (startTime) este obligatorie (format HH:mm).");
        }
        try {
            return LocalTime.parse(timeStr.trim()); // accepta format HH:mm, ex. "09:30" sau "21:00"
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format invalid pentru ora '" + timeStr + "'. Foloseste HH:mm (ex. 20:30).");
        }
    }

    private void checkStageOverlap(Stage stage, Long targetSlotId, LocalTime newStart, int newDurationMinutes) {
        // Daca slotul nu are inca durata setata, ii consideram un punct de start (1 minut)
        LocalTime newEnd = newStart.plusMinutes(Math.max(newDurationMinutes, 1));

        for (Slot existing : stage.getSlots()) {
            if (targetSlotId != null && existing.getId().equals(targetSlotId)) {
                continue; // nu comparam slotul cu el insusi
            }
            if (existing.getStartTime() == null || existing.getStartTime().isBlank()) {
                continue;
            }

            LocalTime existingStart = LocalTime.parse(existing.getStartTime().trim());
            LocalTime existingEnd = existingStart.plusMinutes(Math.max(existing.calculateDuration(), 1));

            // Conditia clasica de suprapunere a doua intervale: [A_start < B_end] SI [B_start < A_end]
            boolean overlaps = newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd);
            if (overlaps) {
                throw new IllegalArgumentException(
                        "Suprapunere pe scena '" + stage.getName() + "' cu slotul '" + existing.getName() +
                                "' (" + existingStart + " - " + existingEnd + ")."
                );
            }
        }
    }

    @Transactional
    public Event addEvent(CreateEventRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele evenimentului este obligatoriu.");
        }
        if (request.startDate() == null) {
            throw new IllegalArgumentException("Data evenimentului este obligatorie.");
        }

        eventRepository.findFirstByStartDate(request.startDate()).ifPresent(existing -> {
            throw new IllegalArgumentException(
                    "Exista deja un eveniment programat pe data de " + request.startDate() +
                            " ('" + existing.getName() + "')."
            );
        });

        Event event = new Event(request.name(), request.location(), request.startDate());

        Event saved = eventRepository.save(event);
        eventPublisher.publishEvent(new TreeUpdatedEvent("ADD_EVENT", saved.getId(), "Eveniment nou: " + saved.getName()));
        return saved;
    }

    @Transactional
    public Stage addStage(Long eventId, CreateStageRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele scenei este obligatoriu.");
        }
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Evenimentul cu ID " + eventId + " nu exista."));

        Stage stage = new Stage(request.name(), request.capacity(), event);

        Stage saved = stageRepository.save(stage);
        eventPublisher.publishEvent(new TreeUpdatedEvent("ADD_STAGE", eventId, "Scena noua: " + saved.getName()));
        return saved;
    }

    @Transactional
    public Slot addSlot(Long stageId, CreateSlotRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Numele slotului este obligatoriu.");
        }
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new IllegalArgumentException("Scena cu ID " + stageId + " nu exista."));

        Slot slot = new Slot(request.name(), request.startTime(), stage);

        LocalTime start = parseTime(request.startTime());
        checkStageOverlap(stage, null, start, 0);

        Slot saved = slotRepository.save(slot);
        eventPublisher.publishEvent(new TreeUpdatedEvent("ADD_SLOT", stage.getEvent().getId(), "Slot nou: " + saved.getName()));
        return saved;
    }

    @Transactional
    public LeafItem addLeafItem(Long slotId, CreateLeafItemRequest request) {
        // Rulam lantul de validare inainte de a accesa baza de date
        validationChain.validate(request);

        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slotul cu ID " + slotId + " nu exista."));

        if (request.type() == LeafType.DURATION) {
            LocalTime slotStart = parseTime(slot.getStartTime());
            int updatedDuration = slot.calculateDuration() + request.numericValue().intValue();
            checkStageOverlap(slot.getStage(), slot.getId(), slotStart, updatedDuration);
        }

        LeafItem item = new LeafItem(
                request.type(),
                request.label(),
                request.textValue(),
                request.numericValue(),
                slot
        );

        LeafItem saved = leafItemRepository.save(item);
        eventPublisher.publishEvent(new TreeUpdatedEvent("ADD_LEAF", slot.getStage().getEvent().getId(), "Detaliu nou: " + saved.getLabel()));
        return saved;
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