package com.myclinic.backend.patient.repository;

import com.myclinic.backend.patient.entity.PatientDoctorConsultationDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientDoctorConsultationDetailRepository
        extends JpaRepository<PatientDoctorConsultationDetail, UUID> {

    List<PatientDoctorConsultationDetail> findAllByClinicIdAndPatientIdOrderByConsultationDateDescConsultationTimeDesc(
            String clinicId, Long patientId);

    Optional<PatientDoctorConsultationDetail> findByConsultationIdAndClinicIdAndDoctorIdAndPatientId(UUID consultationId, String clinicId, String doctorId, Long patientId);
}
