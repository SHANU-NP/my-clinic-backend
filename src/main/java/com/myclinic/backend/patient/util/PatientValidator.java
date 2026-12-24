package com.myclinic.backend.patient.util;

import com.myclinic.backend.admin.exceptions.InvalidRequestExceptions;
import com.myclinic.backend.patient.entity.PatientDetails;
import com.myclinic.backend.patient.model.request.PatientInfoRequest;
import com.myclinic.backend.patient.model.request.PatientRegistrationRequest;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;

import static com.myclinic.backend.patient.constants.PatientConstants.DOB_VALIDATION_ERROR;

@Component
public class PatientValidator {




    public void validatePatientRegistrationRequest(PatientRegistrationRequest patientRegistrationRequest) {
        validateNotBlank("firstName", patientRegistrationRequest.getFirstName());
        validateNotBlank("lastName", patientRegistrationRequest.getLastName());
        if (patientRegistrationRequest.getDob() != null && !patientRegistrationRequest.getDob().isBlank()) {
            ValidateDOB(patientRegistrationRequest.getDob());
        }
        validateNotBlank("gender", patientRegistrationRequest.getGender());
        validateNotBlank("contactNumber", patientRegistrationRequest.getContactNumber());

    }


    private void validateNotBlank(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestExceptions(String.format("%s can not be blank", fieldName));
        }
    }

    private void ValidateDOB(String dob){
        // Implement DOB validation logic here
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try {
            sdf.parse(dob);
        } catch (Exception e) {
            throw new InvalidRequestExceptions(DOB_VALIDATION_ERROR);
        }
    }



    public PatientDetails checkTheUpdatePatientInfo(PatientInfoRequest patientInfoRequest,PatientDetails existingPatient){
        if (patientInfoRequest != null){
            if (patientInfoRequest.getAge() != null) {
                existingPatient.setAge(patientInfoRequest.getAge());
            }
            if (patientInfoRequest.getFirstName() != null) {
                // Update first name
                existingPatient.setFirstName(patientInfoRequest.getFirstName());
            }
            if (patientInfoRequest.getLastName() != null) {
                // Update last name
                existingPatient.setLastName(patientInfoRequest.getLastName());
            }
            if (patientInfoRequest.getContactNumber() != null) {
                // Update contact number
                existingPatient.setContactNumber(patientInfoRequest.getContactNumber());
            }
            if (patientInfoRequest.getDob() != null) {
                // Update date of birth
                existingPatient.setDob(patientInfoRequest.getDob());
            }
            if (patientInfoRequest.getGender() != null) {
                // Update gender
                existingPatient.setGender(patientInfoRequest.getGender());
            }
            if (patientInfoRequest.getAddress() != null) {
                // Update address
                existingPatient.setAddress(patientInfoRequest.getAddress());
            }
            if (patientInfoRequest.getContactNumber() != null) {
                // Update contact number
                existingPatient.setContactNumber(patientInfoRequest.getContactNumber());
            }
            if (patientInfoRequest.getEmail() != null) {
                // Update email
                existingPatient.setEmail(patientInfoRequest.getEmail());
            }
            if (patientInfoRequest.getBloodGroup() != null) {
                // Update blood group
                existingPatient.setBloodGroup(patientInfoRequest.getBloodGroup());
            }
            if (patientInfoRequest.getEmergencyContactName() != null) {
                // Update emergency contact name
                existingPatient.setEmergencyContactName(patientInfoRequest.getEmergencyContactName());
            }
            if (patientInfoRequest.getEmergencyContactNumber() != null) {
                // Update emergency contact number
                existingPatient.setEmergencyContactNumber(patientInfoRequest.getEmergencyContactNumber());
            }
        }

        return existingPatient;
    }
}