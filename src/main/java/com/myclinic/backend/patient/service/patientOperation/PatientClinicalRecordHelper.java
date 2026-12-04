package com.myclinic.backend.patient.service.patientOperation;

import com.myclinic.backend.patient.entity.PatientAllergy;
import com.myclinic.backend.patient.entity.PatientImmunization;
import com.myclinic.backend.patient.entity.PatientMedication;
import com.myclinic.backend.patient.model.request.PatientConsultationSubmissionRequest;
import com.myclinic.backend.patient.service.rephandler.PatientAllergyRepoHandler;
import com.myclinic.backend.patient.service.rephandler.PatientImmunizationRepoHandler;
import com.myclinic.backend.patient.service.rephandler.PatientMedicationRepoHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class PatientClinicalRecordHelper {
    private final PatientMedicationRepoHandler medicationRepoHandler;
    private final PatientAllergyRepoHandler allergyRepoHandler;
    private final PatientImmunizationRepoHandler immunizationRepoHandler;

    public PatientClinicalRecordHelper(PatientMedicationRepoHandler medicationRepoHandler,
                                       PatientAllergyRepoHandler allergyRepoHandler,
                                       PatientImmunizationRepoHandler immunizationRepoHandler) {
        this.medicationRepoHandler = medicationRepoHandler;
        this.allergyRepoHandler = allergyRepoHandler;
        this.immunizationRepoHandler = immunizationRepoHandler;
    }

    public void saveClinicalRecords(PatientConsultationSubmissionRequest request, String clinicId,
                                    Long patientId, UUID consultationId) {
        saveMedications(request, clinicId, patientId, consultationId);
        saveAllergies(request, clinicId, patientId, consultationId);
        saveImmunizations(request, clinicId, patientId, consultationId);
    }

    private void saveMedications(PatientConsultationSubmissionRequest request, String clinicId,
                                 Long patientId, UUID consultationId) {
        if (request.getMedications() == null) return;

        List<PatientMedication> existingMedications = medicationRepoHandler.findByConsultationId(consultationId);
        request.getMedications().forEach(medicationRequest -> {
            PatientMedication medication = existingMedications.stream()
                    .filter(existing -> Objects.equals(existing.getMedicationName(), medicationRequest.getMedicationName()))
                    .findFirst().orElseGet(PatientMedication::new);
            medication.setConsultationId(consultationId);
            medication.setClinicId(clinicId);
            medication.setPatientId(patientId);
            medication.setMedicationName(medicationRequest.getMedicationName());
            medication.setDosage(medicationRequest.getDosage());
            medication.setFrequency(medicationRequest.getFrequency());
            medication.setRoute(medicationRequest.getRoute());
            medication.setStartDate(medicationRequest.getStartDate());
            medication.setEndDate(medicationRequest.getEndDate());
            medication.setPrescribedBy(medicationRequest.getPrescribedBy());
            medication.setStatus(medicationRequest.getStatus());
            medication.setInstructions(medicationRequest.getInstructions());
            medication.setNotes(medicationRequest.getNotes());
            medicationRepoHandler.save(medication);
        });
    }

    private void saveAllergies(PatientConsultationSubmissionRequest request, String clinicId,
                               Long patientId, UUID consultationId) {
        if (request.getAllergies() == null) return;

        List<PatientAllergy> existingAllergies = allergyRepoHandler.findByConsultationId(consultationId);
        request.getAllergies().forEach(allergyRequest -> {
            PatientAllergy allergy = existingAllergies.stream()
                    .filter(existing -> Objects.equals(existing.getAllergen(), allergyRequest.getAllergen()))
                    .findFirst().orElseGet(PatientAllergy::new);
            allergy.setConsultationId(consultationId);
            allergy.setClinicId(clinicId);
            allergy.setPatientId(patientId);
            allergy.setAllergen(allergyRequest.getAllergen());
            allergy.setReaction(allergyRequest.getReaction());
            allergy.setSeverity(allergyRequest.getSeverity());
            allergy.setOnsetDate(allergyRequest.getOnsetDate() == null ? null : allergyRequest.getOnsetDate().toString());
            allergy.setStatus(allergyRequest.getStatus());
            allergy.setNotes(allergyRequest.getNotes());
            allergyRepoHandler.save(allergy);
        });
    }

    private void saveImmunizations(PatientConsultationSubmissionRequest request, String clinicId,
                                   Long patientId, UUID consultationId) {
        if (request.getImmunizations() == null) return;

        List<PatientImmunization> existingImmunizations = immunizationRepoHandler.findByConsultationId(consultationId);
        request.getImmunizations().forEach(immunizationRequest -> {
            PatientImmunization immunization = existingImmunizations.stream()
                    .filter(existing -> Objects.equals(existing.getVaccineName(), immunizationRequest.getVaccineName()))
                    .findFirst().orElseGet(PatientImmunization::new);
            immunization.setConsultationId(consultationId);
            immunization.setClinicId(clinicId);
            immunization.setPatientId(patientId);
            immunization.setVaccineName(immunizationRequest.getVaccineName());
            immunization.setDose(immunizationRequest.getDose());
            immunization.setAdministeredDate(immunizationRequest.getAdministeredDate());
            immunization.setNextDueDate(immunizationRequest.getNextDueDate());
            immunization.setAdministeredBy(immunizationRequest.getAdministeredBy());
            immunization.setLotNumber(immunizationRequest.getLotNumber());
            immunization.setNotes(immunizationRequest.getNotes());
            immunizationRepoHandler.save(immunization);
        });
    }
}
