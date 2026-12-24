package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientInfoRequest {

    private String clinicId;
    private String patientId;
    private String firstName;
    private String lastName;
    private LocalDate dob;
    private Integer age;
    private String gender;
    private String contactNumber;
    private String email;
    private String address;
    private String bloodGroup;
    private String emergencyContactName;
    private String emergencyContactNumber;
}
