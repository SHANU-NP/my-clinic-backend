package com.myclinic.backend.patient.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.myclinic.backend.admin.entity.DBTimeStamp;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "patient_medication", indexes = {
        @Index(name = "idx_patient_medication_clinic_patient", columnList = "clinic_id, patient_id")
})
public class PatientMedication extends DBTimeStamp {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "clinic_id", nullable = false, length = 36)
    private String clinicId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "consultation_id", nullable = false)
    private UUID consultationId;

    @Column(name = "medication_name", nullable = false)
    private String medicationName;

    /**
     * The dosage of the medication
     */
    private String dosage;
    /**
     * The route of administration for the medication
     */
    private String route;
    /**
     * The frequency of medication intake
     */
    private String frequency;
    /**
     * The start date of the medication course
     */
    private String startDate;
    /**
     * The end date of the medication course
     */
    private String endDate;
    /**
     * The healthcare provider who prescribed the medication
     */
    private String prescribedBy;
    /**
     * The status of the medication
     */
    private String status;
    /**
     * Instructions for taking the medication
     */
    private String instructions;
    /**
     * Additional notes about the medication
     */
    private String notes;
}
