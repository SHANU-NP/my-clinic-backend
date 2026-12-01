package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientMedicationRequest {

    private String medicationName;
    private String dosage;
    private String route;
    private String frequency;
    private String startDate;
    private String endDate;
    private String prescribedBy;
    private String status;
    private String instructions;
    private String notes;
}
