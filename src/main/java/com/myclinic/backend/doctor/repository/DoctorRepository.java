package com.myclinic.backend.doctor.repository;

import com.myclinic.backend.doctor.entity.DoctorDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.lang.ScopedValue;
import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorRepository extends JpaRepository<DoctorDetails, UUID> {
    List<DoctorDetails> findAllByClinicId(String clinicId);

    boolean existsByIdAndClinicId(UUID id, String clinicId);

    DoctorDetails findByIdAndClinicId(UUID doctorUuid, String clinicId);
}
