package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.services;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.dtos.AppointmentDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.dtos.RegisterNewAppointmentDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance.JpaAppointmentEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance.JpaAppointmentRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final JpaAppointmentRepository appointmentRepository;
    private final JpaLenderRepository lenderRepository;

    public AppointmentService(JpaAppointmentRepository appointmentRepository, JpaLenderRepository lenderRepository) {
        this.appointmentRepository = appointmentRepository;
        this.lenderRepository = lenderRepository;
    }

    public void registerNewAppointment(RegisterNewAppointmentDto registerNew) {
        Authentication authenticated = SecurityContextHolder.getContext().getAuthentication();

        assert authenticated != null;
        JpaLenderEntity lender = lenderRepository.findByUser_Username(authenticated.getName()).orElseThrow(() -> new RuntimeException("Prestador no encontrado para el usuario autenticado"));

        var appointment = appointmentRepository.save(
                JpaAppointmentEntity.builder()
                        .description(registerNew.description())
                        .availableQuotas(registerNew.totalQuotas())
                        .totalQuotas(registerNew.totalQuotas())
                        .lender(lender)
                        .build()
        );
    }

    public void reserveAvailableQuota(Long appointmentId) {


        var appointment = appointmentRepository.findById(appointmentId).orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        appointment.setAvailableQuotas(appointment.getAvailableQuotas() - 1);
    }

    public List<AppointmentDto> getAppointmentsByLenderId(Long lenderId) {
        return appointmentRepository.findByLender_Id(lenderId)
                .stream()
                .map(a -> new AppointmentDto(
                        a.getId(),
                        a.getDescription(),
                        a.getTotalQuotas(),
                        a.getAvailableQuotas()
                ))
                .toList();
    }
}
