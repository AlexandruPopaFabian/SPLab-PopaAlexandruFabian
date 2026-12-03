package com.festival.eventplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.festival.eventplanner.pattern.composite.FestivalComponent;
import com.festival.eventplanner.pattern.visitor.FestivalVisitor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stages")
public class Stage implements FestivalComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    @JsonIgnore
    private Event event;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Slot> slots = new ArrayList<>();

    public Stage() {}

    public Stage(String name, Integer capacity, Event event) {
        this.name = name;
        this.capacity = capacity;
        this.event = event;
    }

    @Override
    public double calculateCost() {
        return slots.stream().mapToDouble(Slot::calculateCost).sum();
    }

    @Override
    public int calculateDuration() {
        return slots.stream().mapToInt(Slot::calculateDuration).sum();
    }

    @Override
    public void accept(FestivalVisitor visitor) {
        visitor.visitStage(this);
        for (Slot slot : slots) {
            slot.accept(visitor);
        }
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @Override
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }

    public List<Slot> getSlots() { return slots; }
    public void setSlots(List<Slot> slots) { this.slots = slots; }
}