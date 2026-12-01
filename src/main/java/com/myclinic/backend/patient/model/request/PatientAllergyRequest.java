package com.myclinic.backend.patient.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientAllergyRequest {


    private String allergen;
    private String reaction;
    private String severity;
    //what is the default format of LocalDate ?
    // The default format for LocalDate is yyyy-MM-dd
    private LocalDate onsetDate;
    private String status;
    private String notes;

    //what is the meaning of each ?
    // allergen: the substance that causes the allergic reaction
    // reaction: the type of allergic reaction
    // severity: the intensity of the allergic reaction
    // onsetDate: the date when the allergy first appeared
    // status: the current status of the allergy
    // notes: any additional information about the allergy
}
