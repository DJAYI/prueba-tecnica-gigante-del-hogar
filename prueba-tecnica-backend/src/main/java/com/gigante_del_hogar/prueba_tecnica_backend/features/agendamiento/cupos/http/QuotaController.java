package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.http;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.services.QuotaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quotas")
public class QuotaController {

    private final QuotaService quotaService;

    public QuotaController(QuotaService quotaService) {
        this.quotaService = quotaService;
    }

    @PreAuthorize("hasRole('APPLICANT')")
    @PostMapping("/{appointmentId}")
    public ResponseEntity<Void> register(@PathVariable Long appointmentId) {
        quotaService.registerQuota(appointmentId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
