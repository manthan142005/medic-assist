package com.mediassist.prescription.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Request payload for creating a new prescription.
 * Prescriptions are exclusively authored and confirmed by an authenticated licensed doctor.
 * The system does not auto-generate or suggest medications.
 */
public class PrescriptionCreateRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate prescriptionDate;

    @Size(max = 2000, message = "General instructions cannot exceed 2000 characters")
    private String generalInstructions;

    @Min(value = 1, message = "Validity days must be at least 1")
    @Max(value = 365, message = "Validity days cannot exceed 365")
    private Integer validityDays = 30;

    @NotNull(message = "Prescription items are required")
    @NotEmpty(message = "At least one prescription item is required")
    @Valid
    private List<PrescriptionItemRequest> items;

    public PrescriptionCreateRequest() {
    }

    public PrescriptionCreateRequest(LocalDate prescriptionDate, String generalInstructions,
                                      Integer validityDays, List<PrescriptionItemRequest> items) {
        this.prescriptionDate = prescriptionDate;
        this.generalInstructions = generalInstructions;
        this.validityDays = validityDays != null ? validityDays : 30;
        this.items = items;
    }

    public static PrescriptionCreateRequestBuilder builder() {
        return new PrescriptionCreateRequestBuilder();
    }

    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }

    public String getGeneralInstructions() { return generalInstructions; }
    public void setGeneralInstructions(String generalInstructions) { this.generalInstructions = generalInstructions; }

    public Integer getValidityDays() { return validityDays; }
    public void setValidityDays(Integer validityDays) { this.validityDays = validityDays; }

    public List<PrescriptionItemRequest> getItems() { return items; }
    public void setItems(List<PrescriptionItemRequest> items) { this.items = items; }

    public static class PrescriptionCreateRequestBuilder {
        private LocalDate prescriptionDate;
        private String generalInstructions;
        private Integer validityDays = 30;
        private List<PrescriptionItemRequest> items;

        public PrescriptionCreateRequestBuilder prescriptionDate(LocalDate prescriptionDate) {
            this.prescriptionDate = prescriptionDate;
            return this;
        }

        public PrescriptionCreateRequestBuilder generalInstructions(String generalInstructions) {
            this.generalInstructions = generalInstructions;
            return this;
        }

        public PrescriptionCreateRequestBuilder validityDays(Integer validityDays) {
            this.validityDays = validityDays;
            return this;
        }

        public PrescriptionCreateRequestBuilder items(List<PrescriptionItemRequest> items) {
            this.items = items;
            return this;
        }

        public PrescriptionCreateRequest build() {
            return new PrescriptionCreateRequest(prescriptionDate, generalInstructions, validityDays, items);
        }
    }
}
