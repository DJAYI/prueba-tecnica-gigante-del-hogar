package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.http;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.dtos.AppointmentDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.services.AppointmentService;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.dtos.LenderDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/lenders")
public class LenderController {

    private final AppointmentService appointmentService;
    private final JpaLenderRepository lenderRepository;

    public LenderController(AppointmentService appointmentService, JpaLenderRepository lenderRepository) {
        this.appointmentService = appointmentService;
        this.lenderRepository = lenderRepository;
    }

    @PreAuthorize("hasRole('APPLICANT')")
    @GetMapping
    public ResponseEntity<List<LenderDto>> listAll() {
        var lenders = lenderRepository.findAll()
                .stream()
                .map(l -> new LenderDto(l.getId(), l.getUser().getSocialReason()))
                .toList();
        return ResponseEntity.ok(lenders);
    }

    @PreAuthorize("hasRole('APPLICANT')")
    @GetMapping("/{lenderId}/appointments")
    public ResponseEntity<List<AppointmentDto>> getAppointments(@PathVariable Long lenderId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByLenderId(lenderId));
    }
}
