package com.myclinic.backend.admin.util;

import com.myclinic.backend.doctor.entity.DoctorDetails;
import com.myclinic.backend.doctor.repository.DoctorRepository;
import com.myclinic.backend.pharmacy.repository.PharmacistRepository;
import com.myclinic.backend.receptionist.repository.ReceptionistRepository;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.UUID;

@Component
public class ClinicUtil {

    private final DoctorRepository doctorRepository;
    private final ReceptionistRepository receptionistRepository;
    private final PharmacistRepository pharmacistRepository;

    public ClinicUtil(DoctorRepository doctorRepository, ReceptionistRepository receptionistRepository,
                      PharmacistRepository pharmacistRepository) {
        this.doctorRepository = doctorRepository;
        this.receptionistRepository = receptionistRepository;
        this.pharmacistRepository = pharmacistRepository;
    }

    public boolean validateUserGeneralValidationInClinic(String clinicId, String userId, String role) {

        if (clinicId == null || clinicId.isBlank() || userId == null || userId.isBlank() || role == null || role.isBlank()) {
            return false;
        }

        UUID userUuid;
        try {
            userUuid = UUID.fromString(userId);
        } catch (IllegalArgumentException exception) {
            return false;
        }

        return switch (role.trim().toUpperCase(Locale.ROOT)) {

            case "DOCTOR" -> doctorRepository.existsByIdAndClinicId(userUuid, clinicId);

            case "RECEPTIONIST" -> receptionistRepository.existsByIdAndClinicId(userUuid, clinicId);

            case "PHARMACIST" -> pharmacistRepository.existsByIdAndClinicId(userUuid, clinicId);

            default -> false;
        };
    }

    public boolean isInvalidDoctorInClinic(String clinicId, String doctorId) {
        if (clinicId == null || clinicId.isBlank() || doctorId == null || doctorId.isBlank()) {
            return true;
        }

        UUID doctorUuid;
        try {
            doctorUuid = UUID.fromString(doctorId);
        } catch (IllegalArgumentException exception) {
            return true;
        }

        return !doctorRepository.existsByIdAndClinicId(doctorUuid, clinicId);
    }

    public DoctorDetails findTheDoctorByDoctorIdAndClinicId(String doctorId, String clinicId) {
        if (clinicId == null || clinicId.isBlank() || doctorId == null || doctorId.isBlank()) {
            return null;
        }

        UUID doctorUuid;
        try {
            doctorUuid = UUID.fromString(doctorId);
        } catch (IllegalArgumentException exception) {
            return null;
        }

        return doctorRepository.findByIdAndClinicId(doctorUuid, clinicId);
    }
}
