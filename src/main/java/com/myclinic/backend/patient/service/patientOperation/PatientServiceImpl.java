package com.myclinic.backend.patient.service.patientOperation;

import com.myclinic.backend.admin.exceptions.InvalidRequestExceptions;
import com.myclinic.backend.admin.util.ClinicUtil;
import com.myclinic.backend.billing.TransactionLog;
import com.myclinic.backend.billing.TransactionService;
import com.myclinic.backend.doctor.entity.DoctorDetails;
import com.myclinic.backend.patient.constants.PatientConstants;
import com.myclinic.backend.patient.entity.ConsultationSchedule;
import com.myclinic.backend.patient.entity.PatientDoctorConsultationDetail;
import com.myclinic.backend.patient.model.request.*;
import com.myclinic.backend.auth.core.ContextUtil;
import com.myclinic.backend.patient.entity.PatientDetails;
import com.myclinic.backend.patient.model.response.ConsultationQueueResponse;
import com.myclinic.backend.patient.model.response.PatientInfo;
import com.myclinic.backend.patient.model.response.PatientClinicRecordResponse;
import com.myclinic.backend.patient.model.response.QueuePatientResponse;
import com.myclinic.backend.patient.model.response.PatientConsultationSubmissionResponse;
import com.myclinic.backend.patient.service.rephandler.*;
import com.myclinic.backend.patient.transform.PatientMapper;
import com.myclinic.backend.patient.transform.PatientClinicalRecordMapper;
import com.myclinic.backend.patient.util.PatientValidator;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.myclinic.backend.patient.constants.PatientConstants.*;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientRepoHandler patientRepoHandler;
    private final PatientValidator patientValidator;
    private final ContextUtil contextUtil;
    private final ClinicUtil clinicUtil;
    private final PatientAllergyRepoHandler allergyRepoHandler;
    private final PatientMedicationRepoHandler medicationRepoHandler;
    private final PatientImmunizationRepoHandler immunizationRepoHandler;
    private final PatientDoctorConsultationDetailRepoHandler consultationRepoHandler;
    private final ConsultationScheduleRepoHandler consultationScheduleRepoHandler;
    private final PatientClinicalRecordHelper clinicalRecordHelper;
    private final TransactionService transactionService;


    public PatientServiceImpl(PatientRepoHandler patientRepoHandler, PatientValidator patientValidator, ContextUtil contextUtil, ClinicUtil clinicUtil,
                              PatientAllergyRepoHandler allergyRepoHandler, PatientMedicationRepoHandler medicationRepoHandler,
                              PatientImmunizationRepoHandler immunizationRepoHandler,
                              PatientDoctorConsultationDetailRepoHandler consultationRepoHandler, ConsultationScheduleRepoHandler consultationScheduleRepoHandler,
                              PatientClinicalRecordHelper clinicalRecordHelper, TransactionService transactionService) {
        this.patientRepoHandler = patientRepoHandler;
        this.patientValidator = patientValidator;
        this.contextUtil = contextUtil;
        this.clinicUtil = clinicUtil;
        this.allergyRepoHandler = allergyRepoHandler;
        this.medicationRepoHandler = medicationRepoHandler;
        this.immunizationRepoHandler = immunizationRepoHandler;
        this.consultationRepoHandler = consultationRepoHandler;
        this.consultationScheduleRepoHandler = consultationScheduleRepoHandler;
        this.clinicalRecordHelper = clinicalRecordHelper;
        this.transactionService = transactionService;
    }


    @Override
    public PatientClinicRecordResponse getPatientDetailsByClinicIdAndPatientId(String clinicId, Long patientId) {

        String userRole = contextUtil.getRoles().stream().findFirst().orElse("");
        if (clinicUtil.isInvalidDoctorInClinic(clinicId, contextUtil.getUserId())) {
            throw new InvalidRequestExceptions(DOCTOR_NOT_ASSOCIATED_WITH_CLINIC);
        }

        PatientDetails patient = patientRepoHandler.findPatientByClinicIdAndPatientId(clinicId, patientId)
                .orElseThrow(() -> new InvalidRequestExceptions(PATIENT_NOT_FOUND));

        PatientClinicRecordResponse response = new PatientClinicRecordResponse();
        response.setPatient(PatientMapper.constructPatientResponse(patient));

        response.setPreviousConsultations(consultationRepoHandler.findByClinicAndPatient(clinicId, patientId).stream()
                .map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()));

        response.setPreviousAllergies(allergyRepoHandler.findByClinicAndPatient(clinicId, patientId).stream()
                .map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()));

        response.setPreviousMedications(medicationRepoHandler.findByClinicAndPatient(clinicId, patientId).stream()
                .map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()));

        response.setPreviousImmunizations(immunizationRepoHandler.findByClinicAndPatient(clinicId, patientId).stream()
                .map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()));

        return response;
    }

    @Override
    public PatientInfo updatePatientInfo(PatientInfoRequest patientInfoRequest) {

        String clinicId = contextUtil.getTenantId();
        if (patientInfoRequest.getPatientId() == null || patientInfoRequest.getPatientId().isEmpty()) {
            throw new InvalidRequestExceptions(PATIENT_ID_REQUIRED);
        }
        Long patientId = Long.valueOf(patientInfoRequest.getPatientId());

        if (clinicUtil.isInvalidDoctorInClinic(clinicId, contextUtil.getUserId())) {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }

        // Fetch the existing patient details
        PatientDetails existingPatient = patientRepoHandler.findPatientByClinicIdAndPatientId(clinicId, patientId)
                .orElseThrow(() -> new InvalidRequestExceptions(PATIENT_NOT_FOUND));

        // Update the patient details
        existingPatient = patientValidator.checkTheUpdatePatientInfo(patientInfoRequest, existingPatient);

        // Save the updated patient details
        PatientDetails updatedPatient = patientRepoHandler.savePatientDetails(existingPatient);

        return PatientMapper.constructPatientResponse(updatedPatient);

    }

    
    @Override
    @Transactional
    public PatientConsultationSubmissionResponse saveConsultationDetails(PatientConsultationSubmissionRequest submissionRequest) {
        String doctorId = contextUtil.getUserId();
        String clinicId = contextUtil.getTenantId();
        DoctorDetails doctorInfo = clinicUtil.findTheDoctorByDoctorIdAndClinicId(doctorId, clinicId);;

        if ( doctorInfo == null) {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }

        if (submissionRequest.getPatientId() == null || submissionRequest.getPatientId().isBlank()) {
            throw new InvalidRequestExceptions(PATIENT_ID_REQUIRED);
        }

        //if there is a consultation id , it is an update else consultation save
        UUID consultationId = submissionRequest.getConsultationId() == null ? UUID.randomUUID() : submissionRequest.getConsultationId();
        Long patientId;
        try {
            patientId = Long.valueOf(submissionRequest.getPatientId());
        } catch (NumberFormatException exception) {
            throw new InvalidRequestExceptions(INVALID_PATIENT_ID);
        }

        patientRepoHandler.findPatientByClinicIdAndPatientId(clinicId, patientId)
                .orElseThrow(() -> new InvalidRequestExceptions(PATIENT_NOT_FOUND));

        PatientDoctorConsultationDetail consultation;
        if (submissionRequest.getConsultationId() == null) {
            consultation = new PatientDoctorConsultationDetail();
        } else {
            consultation = consultationRepoHandler
                    .findByClinicIdAndConsultationIdAndDoctorIdAndPatientId(consultationId, clinicId, doctorId, patientId)
                    .orElseThrow(() -> new InvalidRequestExceptions(CONSULTATION_NOT_FOUND));
        }

        TransactionLog log = new TransactionLog();
        log.setClinicId(clinicId);
        log.setClinicName(doctorInfo.getClinicName());
        log.setDoctorId(doctorId);
        log.setDoctorName(doctorInfo.getDoctorName());
        log.setPatientId(patientId.toString());

            try {
                // Save first so new consultations have their generated ID before clinical records reference it.
                consultation.setClinicId(clinicId);
                consultation.setDoctorId(doctorId);
                consultation.setPatientId(patientId);
                consultation.setConsultationDate(LocalDate.now());

                consultation.setDoctorDesignation(doctorInfo.getDesignation());
                consultation.setDoctorName(doctorInfo.getDoctorName());

                if (submissionRequest.getConsultation() != null) {
                    consultation.setConsultationTime(submissionRequest.getConsultation().getTimeTaken());
                    consultation.setConsultationNotes(submissionRequest.getConsultation().getConsultationNote());
                }

                //set session and token number
                if (submissionRequest.getSession() != null) {
                    consultation.setSession(submissionRequest.getSession());
                }
                if (submissionRequest.getTokenNumber() != null && submissionRequest.getTokenNumber() > 0) {
                    consultation.setTokenNumber(submissionRequest.getTokenNumber());
                }
                consultation.setStatus(PatientConstants.COMPLETED);
                consultation = consultationRepoHandler.save(consultation);
                consultationId = consultation.getConsultationId();

                clinicalRecordHelper.saveClinicalRecords(submissionRequest, clinicId, patientId, consultationId);

                log.setConsultationId(consultationId.toString());
                log.setConsultationDate(consultation.getConsultationDate().toString());
                log.setConsultationStatus(consultation.getStatus());
                log.setStatusCode(HttpStatus.OK.toString());
                transactionService.insertTransaction(log);

                return new PatientConsultationSubmissionResponse(
                        PatientClinicalRecordMapper.toResponse(consultation),
                        medicationRepoHandler.findByConsultationId(consultationId).stream().map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()),
                        allergyRepoHandler.findByConsultationId(consultationId).stream().map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList()),
                        immunizationRepoHandler.findByConsultationId(consultationId).stream().map(PatientClinicalRecordMapper::toResponse).collect(Collectors.toList())
                );
            }catch (Exception exception){
                log.setConsultationStatus(ERROR);
                log.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                log.setExceptionTrace(ExceptionUtils.getStackTrace(exception));
                transactionService.insertFailureTransaction(log);
                throw new InvalidRequestExceptions("Error saving consultation details: " + exception.getMessage());
            }

    }


    @Override
    public PatientInfo registerPatient(PatientRegistrationRequest patientRegistrationRequest) {
        //validate request
        patientValidator.validatePatientRegistrationRequest(patientRegistrationRequest);

        //validate the user
        String userRole = contextUtil.getRoles().stream().findFirst().orElse("");
        if (!clinicUtil.validateUserGeneralValidationInClinic(patientRegistrationRequest.getClinicId(), contextUtil.getUserId(), userRole)) {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }

        PatientDetails patientDetails = PatientMapper.constructPatientDetails(patientRegistrationRequest, contextUtil);
        PatientDetails registeredPatient = patientRepoHandler.savePatientDetails(patientDetails);
        return PatientMapper.constructPatientResponse(registeredPatient);
    }

    @Override
    public List<PatientInfo> searchPatient(SearchPatient searchPatient) {
        String clinicId = contextUtil.getTenantId();
        String userRole = contextUtil.getRoles().stream().findFirst().orElse("");
        if (!clinicUtil.validateUserGeneralValidationInClinic(clinicId, contextUtil.getUserId(), userRole)) {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }
        List<PatientDetails> patientDetailsList = patientRepoHandler.searchPatient(clinicId, searchPatient);
        if (patientDetailsList.isEmpty()) {
            return List.of();
        }
        return patientDetailsList.stream().map(PatientMapper::constructPatientResponse).collect(Collectors.toList());
    }


    @Override
    public ConsultationQueueResponse addToConsultationQueue(ConsultationScheduleRequest consultationScheduleRequest) {
        String doctorId = consultationScheduleRequest.getDoctorId();
        String clinicId = contextUtil.getTenantId();
        String userRole = contextUtil.getRoles().stream().findFirst().orElse("");
        String userId = contextUtil.getUserId();
        String session = consultationScheduleRequest.getSession();
        LocalDate consultationDate = consultationScheduleRequest.getConsultationDate();
        String patientId = consultationScheduleRequest.getPatientId();

        PatientDetails patientDetails = patientRepoHandler.findPatientByClinicIdAndPatientId(clinicId, Long.parseLong(patientId))
                .orElseThrow(() -> new InvalidRequestExceptions(PATIENT_NOT_FOUND));
        if (session == null || (!session.equals(PatientConstants.MORNING) && !session.equals(PatientConstants.AFTERNOON) && !session.equals(PatientConstants.EVENING))) {
            throw new InvalidRequestExceptions(INVALID_SESSION);
        }

        //check if the user is associated with the clinic and has the required role to add a patient to the consultation queue
        if (clinicUtil.validateUserGeneralValidationInClinic(contextUtil.getTenantId(), contextUtil.getUserId(),userRole)) {
            List<ConsultationSchedule> consultationList = consultationScheduleRepoHandler.findAllTokensByClinicIdAndDoctorIdAndConsultationDate(
                    clinicId, doctorId,consultationDate);


            //if patient already present in the queue for the same session, return the existing consultation details
            ConsultationSchedule consultationScheduleOfPatient =  consultationList.stream()
                    .filter(c -> c.getPatientId().equals(Long.parseLong(patientId)) && c.getSession().equals(session))
                    .findFirst()
                    .orElse(null);

            if (consultationScheduleOfPatient != null) {
               throw new InvalidRequestExceptions(PATIENT_ALREADY_IN_QUEUE);
            }

            consultationList.sort((c1, c2) -> Integer.compare(c2.getTokenNumber(), c1.getTokenNumber()));
            int nextTokenNumber = consultationList.isEmpty() ? 1 : consultationList.get(0).getTokenNumber() + 1;

            //adding the patient to the consultation queue
            ConsultationSchedule consultationSchedule = new ConsultationSchedule();
            consultationSchedule.setPatientId(Long.parseLong(patientId));
            consultationSchedule.setDoctorId(doctorId);
            consultationSchedule.setClinicId(clinicId);
            consultationSchedule.setConsultationDate(consultationDate);
            consultationSchedule.setSession(session);
            consultationSchedule.setTokenNumber(nextTokenNumber);
            consultationSchedule.setCreatedBy(userId);
            consultationSchedule.setPatientName(patientDetails.getFirstName() + " " + patientDetails.getLastName());
            consultationSchedule.setPatientContactNumber(patientDetails.getContactNumber());
            consultationSchedule.setStatus(PatientConstants.SCHEDULED);
            consultationSchedule.setConsultationNotes(consultationScheduleRequest.getConsultationNotes());

            consultationScheduleRepoHandler.saveConsultationSchedule(consultationSchedule);
            return new ConsultationQueueResponse(
                    consultationSchedule.getConsultationDate(),
                    consultationSchedule.getConsultationNotes(),
                    consultationSchedule.getDoctorId(),
                    consultationSchedule.getDoctorName(),
                    consultationSchedule.getDoctorDesignation(),
                    consultationSchedule.getSession(),
                    consultationSchedule.getTokenNumber(),
                    consultationSchedule.getStatus()
            );
        } else {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }
    }

    @Override
    public Page<QueuePatientResponse> getQueuePatients(LocalDate consultationDate, String session, Pageable pageable) {
        String clinicId = contextUtil.getTenantId();
        String doctorId = contextUtil.getUserId();
        String userRole = contextUtil.getRoles().stream().findFirst().orElse("");

        if (consultationDate == null) {
            throw new InvalidRequestExceptions(PatientConstants.CONSULTATION_DATE_REQUIRED);
        }
        if (session == null || (!session.equals(PatientConstants.MORNING)
                && !session.equals(PatientConstants.AFTERNOON) && !session.equals(PatientConstants.EVENING))) {
            throw new InvalidRequestExceptions(INVALID_SESSION);
        }

        if (!clinicUtil.validateUserGeneralValidationInClinic(clinicId, doctorId, userRole)) {
            throw new InvalidRequestExceptions(USER_NOT_ASSOCIATED_WITH_CLINIC);
        }

        return consultationScheduleRepoHandler.findQueuePatients(clinicId, doctorId, consultationDate, session, pageable)
                .map(schedule -> new QueuePatientResponse(schedule.getId(), schedule.getPatientId(),
                        schedule.getPatientName(), schedule.getPatientContactNumber(), schedule.getPatientAddress(),
                        schedule.getConsultationDate(), schedule.getSession(), schedule.getTokenNumber(),
                        schedule.getStatus(), schedule.getConsultationNotes()));
    }
}
