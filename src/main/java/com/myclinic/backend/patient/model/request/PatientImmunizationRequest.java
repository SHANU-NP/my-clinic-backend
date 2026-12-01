package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientImmunizationRequest {

    private String vaccineName;
    private String dose;
    private String administeredDate;
    private String nextDueDate;
    private String administeredBy;
    private String lotNumber;
    private String notes;
    //what is the meaning of each ?

}
