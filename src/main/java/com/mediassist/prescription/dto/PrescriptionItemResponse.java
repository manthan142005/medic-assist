package com.mediassist.prescription.dto;

import com.mediassist.prescription.PrescriptionItem;

import java.time.LocalDateTime;

/**
 * Read-only response DTO for a single prescription item (one medicine line).
 */
public class PrescriptionItemResponse {

    private Long id;
    private String medicineName;
    private String dosage;
    private String frequency;
    private String duration;
    private String route;
    private String instructions;
    private Integer quantity;
    private LocalDateTime createdAt;

    public PrescriptionItemResponse() {
    }

    public PrescriptionItemResponse(Long id, String medicineName, String dosage, String frequency,
                                     String duration, String route, String instructions,
                                     Integer quantity, LocalDateTime createdAt) {
        this.id = id;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.route = route;
        this.instructions = instructions;
        this.quantity = quantity;
        this.createdAt = createdAt;
    }

    public static PrescriptionItemResponse fromEntity(PrescriptionItem item) {
        return new PrescriptionItemResponse(
                item.getId(),
                item.getMedicineName(),
                item.getDosage(),
                item.getFrequency(),
                item.getDuration(),
                item.getRoute(),
                item.getInstructions(),
                item.getQuantity(),
                item.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
