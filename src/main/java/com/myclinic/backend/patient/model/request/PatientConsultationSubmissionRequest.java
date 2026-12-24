package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientConsultationSubmissionRequest {

    private UUID consultationId;
    private String patientId;
    private String session; // MORNING, AFTERNOON, EVENING
    private Integer tokenNumber;

    private PatientConsultationRequest consultation;
    private List<PatientMedicationRequest> medications;
    private List<PatientAllergyRequest> allergies;
    private List<PatientImmunizationRequest> immunizations;




}
