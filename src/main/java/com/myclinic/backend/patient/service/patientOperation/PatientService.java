package com.myclinic.backend.patient.service.patientOperation;

import com.myclinic.backend.patient.model.request.*;
import com.myclinic.backend.patient.model.response.ConsultationQueueResponse;
import com.myclinic.backend.patient.model.response.PatientInfo;
import com.myclinic.backend.patient.model.response.PatientClinicRecordResponse;
import com.myclinic.backend.patient.model.response.QueuePatientResponse;
import com.myclinic.backend.patient.model.response.PatientConsultationSubmissionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PatientService {

    PatientInfo registerPatient(PatientRegistrationRequest patientRegistrationRequest);
    List<PatientInfo> searchPatient(SearchPatient searchPatient);
    ConsultationQueueResponse addToConsultationQueue(ConsultationScheduleRequest consultationScheduleRequest);
    Page<QueuePatientResponse> getQueuePatients(LocalDate consultationDate, String session, Pageable pageable);
    PatientClinicRecordResponse getPatientDetailsByClinicIdAndPatientId(String clinicId, Long patientId);
    PatientInfo updatePatientInfo(PatientInfoRequest patientInfoRequest);
    PatientConsultationSubmissionResponse saveConsultationDetails(PatientConsultationSubmissionRequest patientConsultationSubmissionRequest);






}
