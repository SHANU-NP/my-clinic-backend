package com.myclinic.backend.billing;

import com.myclinic.backend.admin.entity.DBTimeStamp;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "transaction_log")
@AllArgsConstructor
@NoArgsConstructor
public class TransactionLog extends DBTimeStamp {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_log_seq")
    @SequenceGenerator(name = "transaction_log_seq", sequenceName = "transaction_log_seq", allocationSize = 1)
    private Long serialNum;

    @Column(name = "clinic_id", nullable = false)
    private String clinicId;

    @Column(name = "clinic_name", nullable = false)
    private String clinicName;

    @Column(name = "doctor_id", nullable = false)
    private String doctorId;

    @Column(name = "doctor_name", nullable = false)
    private String doctorName;

    @Column(name = "patient_id", nullable = false)
    private String patientId;

    @Column(name = "consultation_id", nullable = true)
    private String consultationId;

    @Column(name = "consultation_date", nullable = true)
    private String consultationDate;

    @Column(name = "consultation_status", nullable = false)
    private String consultationStatus;

    @Column(name = "status_code", nullable = false)
    private String statusCode;

    @Column(name = "exception_trace", columnDefinition = "TEXT")
    private String exceptionTrace;



}
