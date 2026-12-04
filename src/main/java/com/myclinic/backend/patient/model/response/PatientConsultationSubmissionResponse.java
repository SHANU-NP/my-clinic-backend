package com.myclinic.backend.patient.model.response;

import java.util.List;

public record PatientConsultationSubmissionResponse(
        PatientConsultationResponse consultation,
        List<PatientMedicationResponse> medications,
        List<PatientAllergyResponse> allergies,
        List<PatientImmunizationResponse> immunizations
) {}
