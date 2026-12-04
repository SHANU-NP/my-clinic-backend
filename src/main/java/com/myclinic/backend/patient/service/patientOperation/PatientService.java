package com.myclinic.backend.patient.service.patientOperation;

import com.myclinic.backend.patient.model.request.ConsultationScheduleRequest;
import com.myclinic.backend.patient.model.request.PatientConsultationSubmissionRequest;
import com.myclinic.backend.patient.model.request.PatientInfoRequest;
import com.myclinic.backend.patient.model.request.PatientRegistrationRequest;
import com.myclinic.backend.patient.model.response.ConsultationQueueResponse;
import com.myclinic.backend.patient.model.response.PatientInfo;
import com.myclinic.backend.patient.model.response.PatientClinicRecordResponse;
import com.myclinic.backend.patient.model.response.QueuePatientResponse;
import com.myclinic.backend.patient.model.response.PatientConsultationSubmissionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface PatientService {

    PatientInfo registerPatient(PatientRegistrationRequest patientRegistrationRequest);
    ConsultationQueueResponse addToConsultationQueue(ConsultationScheduleRequest consultationScheduleRequest);
    Page<QueuePatientResponse> getQueuePatients(LocalDate consultationDate, String session, Pageable pageable);
    PatientClinicRecordResponse getPatientDetailsByClinicIdAndPatientId(String clinicId, Long patientId);
    PatientInfo updatePatientInfo(PatientInfoRequest patientInfoRequest);

    PatientConsultationSubmissionResponse saveConsultationDetails(PatientConsultationSubmissionRequest patientConsultationSubmissionRequest);





}
