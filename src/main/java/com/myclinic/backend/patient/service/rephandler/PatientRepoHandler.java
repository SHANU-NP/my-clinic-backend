package com.myclinic.backend.patient.service.rephandler;

import com.myclinic.backend.admin.exceptions.InvalidRequestExceptions;
import com.myclinic.backend.patient.entity.PatientDetails;
import com.myclinic.backend.patient.model.request.SearchPatient;
import com.myclinic.backend.patient.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.myclinic.backend.patient.constants.PatientConstants.INVALID_PATIENT_ID;

@Service
public class PatientRepoHandler {

    private final PatientRepository patientRepository;

    public PatientRepoHandler(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientDetails savePatientDetails(PatientDetails patient) {
      return patientRepository.save(patient);
    }

    public Optional<PatientDetails> findPatientByClinicIdAndPatientId(String clinicId, Long patientId) {
        return patientRepository.findByClinicIdAndId(clinicId, patientId);
    }

    public List<PatientDetails> searchPatient(String clinicId, SearchPatient searchPatient) {

        String patientId = searchPatient.getPatientId();
        String patientName = searchPatient.getPatientName();
        String patientContactNumber = searchPatient.getPatientContactNumber();

        if (patientId == null && patientName == null && patientContactNumber == null) {
            return List.of();
        } else if (patientId != null) {
            try {
                return patientRepository.findByClinicIdAndId(clinicId, Long.parseLong(patientId)).map(List::of).orElse(List.of());
            } catch (NumberFormatException e) {
                throw new InvalidRequestExceptions(INVALID_PATIENT_ID);
            }
        } else if (patientName != null) {
            return patientRepository.findByClinicIdAndFirstNameContainingIgnoreCase(clinicId, patientName);
        } else {
            return patientRepository.findByClinicIdAndContactNumberContainingIgnoreCase(clinicId, patientContactNumber);
        }
    }
}
