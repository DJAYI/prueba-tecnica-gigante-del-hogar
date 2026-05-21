package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.services;

import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.dtos.SubscribeToLenderDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.dtos.SubscribedLender;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.persistance.JpaSubscriptionsEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.persistance.JpaSubscriptionsRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubscriptionService {

    private final JpaApplicantRepository applicantRepository;
    private final JpaLenderRepository lenderRepository;
    private final JpaSubscriptionsRepository subscriptionsRepository;

    public SubscriptionService(
            JpaApplicantRepository applicantRepository,
            JpaLenderRepository lenderRepository,
            JpaSubscriptionsRepository subscriptionsRepository
    ) {
        this.applicantRepository = applicantRepository;
        this.lenderRepository = lenderRepository;
        this.subscriptionsRepository = subscriptionsRepository;
    }

    public void subscribeToLender(SubscribeToLenderDto subscribe) {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null) {
            throw new RuntimeException("Usuario no autenticado");
        }

        var applicant = applicantRepository
                .findByUser_Username(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Solicitante no encontrado"));

        var lender = lenderRepository
                .findById(subscribe.lenderId())
                .orElseThrow(() ->
                        new RuntimeException("Prestador no encontrado"));

        boolean alreadySubscribed =
                subscriptionsRepository
                        .existsByApplicantAndLender(applicant,lender);

        if (alreadySubscribed) {
            throw new RuntimeException(
                    "Ya estás suscrito a este prestador"
            );
        }

        var subscription = JpaSubscriptionsEntity.builder()
                .applicant(applicant)
                .lender(lender)
                .build();

        subscriptionsRepository.save(subscription);
    }

    public List<SubscribedLender> retrieveSubscribed() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }

        var applicant = applicantRepository
                .findByUser_Username(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Solicitante no encontrado"));

        return subscriptionsRepository
                .findAllByApplicant_Id(applicant.getId())
                .stream()
                .map(JpaSubscriptionsEntity::getLender)
                .map(lender -> new SubscribedLender(
                        lender.getId(),
                        lender.getUser().getSocialReason()
                ))
                .toList();
    }
}