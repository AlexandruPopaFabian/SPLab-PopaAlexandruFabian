package com.festival.eventplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.festival.eventplanner.pattern.composite.FestivalComponent;
import com.festival.eventplanner.pattern.visitor.FestivalVisitor;
import jakarta.persistence.*;

@Entity
@Table(name = "leaf_items")
public class LeafItem implements FestivalComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeafType type;

    @Column(nullable = false)
    private String label; // titlu scurt, ex: "Inchirieri boxe" sau "Schema scena"

    private String textValue;    // folosit pentru TECH_NOTE si STAGE_PHOTO
    private Double numericValue; // folosit pentru PRODUCTION_COST ($) si DURATION (mins)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id", nullable = false)
    @JsonIgnore
    private Slot slot;

    public LeafItem() {}

    public LeafItem(LeafType type, String label, String textValue, Double numericValue, Slot slot) {
        this.type = type;
        this.label = label;
        this.textValue = textValue;
        this.numericValue = numericValue;
        this.slot = slot;
    }

    @Override
    public String getName() {
        return label;
    }

    @Override
    public double calculateCost() {
        return (type == LeafType.PRODUCTION_COST && numericValue != null) ? numericValue : 0.0;
    }

    @Override
    public int calculateDuration() {
        return (type == LeafType.DURATION && numericValue != null) ? numericValue.intValue() : 0;
    }

    @Override
    public void accept(FestivalVisitor visitor) {
        visitor.visitLeafItem(this);
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LeafType getType() { return type; }
    public void setType(LeafType type) { this.type = type; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getTextValue() { return textValue; }
    public void setTextValue(String textValue) { this.textValue = textValue; }

    public Double getNumericValue() { return numericValue; }
    public void setNumericValue(Double numericValue) { this.numericValue = numericValue; }

    public Slot getSlot() { return slot; }
    public void setSlot(Slot slot) { this.slot = slot; }
}