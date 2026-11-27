package com.mediassist.prescription;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entity representing an individual medicine item prescribed within a prescription.
 */
@Entity
@Table(name = "prescription_items")
public class PrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @Column(name = "medicine_name", nullable = false, length = 200)
    private String medicineName;

    @Column(name = "dosage", nullable = false, length = 100)
    private String dosage;

    @Column(name = "frequency", nullable = false, length = 100)
    private String frequency;

    @Column(name = "duration", nullable = false, length = 100)
    private String duration;

    @Column(name = "route", nullable = true, length = 50)
    private String route;

    @Column(name = "instructions", nullable = true, length = 500)
    private String instructions;

    @Column(name = "quantity", nullable = true)
    private Integer quantity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PrescriptionItem() {
    }

    public PrescriptionItem(Long id, Prescription prescription, String medicineName,
                            String dosage, String frequency, String duration,
                            String route, String instructions, Integer quantity,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.prescription = prescription;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.route = route;
        this.instructions = instructions;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PrescriptionItemBuilder builder() {
        return new PrescriptionItemBuilder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class PrescriptionItemBuilder {
        private Long id;
        private Prescription prescription;
        private String medicineName;
        private String dosage;
        private String frequency;
        private String duration;
        private String route;
        private String instructions;
        private Integer quantity;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public PrescriptionItemBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PrescriptionItemBuilder prescription(Prescription prescription) {
            this.prescription = prescription;
            return this;
        }

        public PrescriptionItemBuilder medicineName(String medicineName) {
            this.medicineName = medicineName;
            return this;
        }

        public PrescriptionItemBuilder dosage(String dosage) {
            this.dosage = dosage;
            return this;
        }

        public PrescriptionItemBuilder frequency(String frequency) {
            this.frequency = frequency;
            return this;
        }

        public PrescriptionItemBuilder duration(String duration) {
            this.duration = duration;
            return this;
        }

        public PrescriptionItemBuilder route(String route) {
            this.route = route;
            return this;
        }

        public PrescriptionItemBuilder instructions(String instructions) {
            this.instructions = instructions;
            return this;
        }

        public PrescriptionItemBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public PrescriptionItemBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PrescriptionItemBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public PrescriptionItem build() {
            return new PrescriptionItem(id, prescription, medicineName, dosage, frequency,
                    duration, route, instructions, quantity, createdAt, updatedAt);
        }
    }
}

