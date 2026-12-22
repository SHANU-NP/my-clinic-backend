package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SearchPatient {

    private String patientId;
    private String patientName;
    private String patientContactNumber;


}
