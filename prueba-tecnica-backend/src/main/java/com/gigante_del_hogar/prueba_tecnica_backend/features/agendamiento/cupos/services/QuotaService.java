package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.services;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance.JpaAppointmentRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.services.AppointmentService;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.persistance.JpaQuotaEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.persistance.JpaQuotaRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuotaService {

    private final JpaQuotaRepository quotaRepository;
    private final JpaApplicantRepository applicantRepository;
    private final AppointmentService appointmentService;
    private final JpaAppointmentRepository appointmentRepository;

    public QuotaService(
            JpaQuotaRepository quotaRepository,
            JpaApplicantRepository applicantRepository,
            AppointmentService appointmentService,
            JpaAppointmentRepository appointmentRepository
    ) {
        this.quotaRepository = quotaRepository;
        this.applicantRepository = applicantRepository;
        this.appointmentService = appointmentService;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public void registerQuota(Long appointmentId) {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }

        var applicant = applicantRepository
                .findByUser_Username(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Solicitante no encontrado para el usuario autenticado"
                        )
                );

        var appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Cita no encontrada")
                );

        boolean alreadyRegistered = quotaRepository
                .existsByAppointment_IdAndApplicant_Id(
                        appointmentId,
                        applicant.getId()
                );

        if (alreadyRegistered) {
            throw new RuntimeException(
                    "Ya has realizado un cupo para esta cita"
            );
        }

        quotaRepository.save(
                JpaQuotaEntity.builder()
                        .applicant(applicant)
                        .appointment(appointment)
                        .build()
        );

        appointmentService.reserveAvailableQuota(appointmentId);
    }
}