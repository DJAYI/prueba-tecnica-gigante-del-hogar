package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.http;

import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.dtos.SubscribeToLenderDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.dtos.SubscribedLender;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.services.SubscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscribe")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<Void> subscribe(@RequestBody SubscribeToLenderDto subscribe) {
        subscriptionService.subscribeToLender(subscribe);

        return ResponseEntity.ok(null);
    }

    @GetMapping("/list")
    public ResponseEntity<List<SubscribedLender>> retrieveSubscriptions() {
        return ResponseEntity.ok(subscriptionService.retrieveSubscribed());
    }
}
