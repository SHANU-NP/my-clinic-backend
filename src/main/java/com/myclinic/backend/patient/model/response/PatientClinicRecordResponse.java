package com.myclinic.backend.patient.model.response;

import lombok.Data;

import java.util.List;

@Data
public class PatientClinicRecordResponse {

    private PatientInfo patient;
    private ConsultationQueueResponse currentConsultation;

    private List<PatientConsultationResponse> previousConsultations;
    private List<PatientAllergyResponse> previousAllergies;
    private List<PatientMedicationResponse> previousMedications;
    private List<PatientImmunizationResponse> previousImmunizations;
}
