package com.myclinic.backend.receptionist.controller;

import com.myclinic.backend.auth.model.request.LoginReq;
import com.myclinic.backend.auth.model.response.LoginResponse;
import com.myclinic.backend.doctor.model.response.DoctorResponse;
import com.myclinic.backend.receptionist.service.ReceptionistService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/reception")
public class ReceptionController {

    private final ReceptionistService receptionistService;

    public ReceptionController(ReceptionistService receptionistService) {
        this.receptionistService = receptionistService;
    }

    @GetMapping("/greet")
    public String helloReceptionist(){
        return "Hello receptionist!...";
    }


    @PostMapping("/login")
    @SecurityRequirements
    public LoginResponse login(@RequestBody LoginReq loginReq){
        return receptionistService.login(loginReq);
    }

    @GetMapping("/doctors")
    public DoctorResponse getDoctors() {
        return receptionistService.getDoctors();
    }

}
