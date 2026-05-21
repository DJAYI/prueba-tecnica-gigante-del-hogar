package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.http;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.dtos.RegisterNewAppointmentDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.services.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PreAuthorize("hasRole('LENDER')")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody RegisterNewAppointmentDto dto) {
        appointmentService.registerNewAppointment(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
