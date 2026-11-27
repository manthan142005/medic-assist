package com.mediassist.prescription.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for a single prescription item (one medicine line).
 * All required clinical fields must be provided by the prescribing doctor.
 */
public class PrescriptionItemRequest {

    @NotBlank(message = "Medicine name is required")
    @Size(max = 200, message = "Medicine name cannot exceed 200 characters")
    private String medicineName;

    @NotBlank(message = "Dosage is required")
    @Size(max = 100, message = "Dosage cannot exceed 100 characters")
    private String dosage;

    @NotBlank(message = "Frequency is required")
    @Size(max = 100, message = "Frequency cannot exceed 100 characters")
    private String frequency;

    @NotBlank(message = "Duration is required")
    @Size(max = 100, message = "Duration cannot exceed 100 characters")
    private String duration;

    @Size(max = 50, message = "Route cannot exceed 50 characters")
    private String route;

    @Size(max = 500, message = "Instructions cannot exceed 500 characters")
    private String instructions;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public PrescriptionItemRequest() {
    }

    public PrescriptionItemRequest(String medicineName, String dosage, String frequency,
                                    String duration, String route, String instructions,
                                    Integer quantity) {
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.route = route;
        this.instructions = instructions;
        this.quantity = quantity;
    }

    public static PrescriptionItemRequestBuilder builder() {
        return new PrescriptionItemRequestBuilder();
    }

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

    public static class PrescriptionItemRequestBuilder {
        private String medicineName;
        private String dosage;
        private String frequency;
        private String duration;
        private String route;
        private String instructions;
        private Integer quantity;

        public PrescriptionItemRequestBuilder medicineName(String medicineName) {
            this.medicineName = medicineName;
            return this;
        }

        public PrescriptionItemRequestBuilder dosage(String dosage) {
            this.dosage = dosage;
            return this;
        }

        public PrescriptionItemRequestBuilder frequency(String frequency) {
            this.frequency = frequency;
            return this;
        }

        public PrescriptionItemRequestBuilder duration(String duration) {
            this.duration = duration;
            return this;
        }

        public PrescriptionItemRequestBuilder route(String route) {
            this.route = route;
            return this;
        }

        public PrescriptionItemRequestBuilder instructions(String instructions) {
            this.instructions = instructions;
            return this;
        }

        public PrescriptionItemRequestBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public PrescriptionItemRequest build() {
            return new PrescriptionItemRequest(medicineName, dosage, frequency, duration,
                    route, instructions, quantity);
        }
    }
}
