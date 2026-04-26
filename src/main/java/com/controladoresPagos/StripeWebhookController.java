package com.controladoresPagos;

import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.model.StripeEventEntity;
import com.repository.StripeEventRepository;
import com.service.UsuarioService;

import java.util.stream.Collectors;

@RestController
public class StripeWebhookController {

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    private final UsuarioService usuarioService;
    private final StripeEventRepository stripeEventRepository;

    public StripeWebhookController(UsuarioService usuarioService,
                                   StripeEventRepository stripeEventRepository) {
        this.usuarioService = usuarioService;
        this.stripeEventRepository = stripeEventRepository;
    }

    @PostMapping("/stripe/webhook")
    public ResponseEntity<String> handleStripeEvent(HttpServletRequest request) {

        String payload;
        try {
            payload = request.getReader().lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error leyendo payload");
        }

        String sigHeader = request.getHeader("Stripe-Signature");

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Firma inválida");
        }

        String eventId = event.getId();

     // 🔥 IDMPOTENCIA REAL (a prueba de concurrencia)
        try {
            stripeEventRepository.save(new StripeEventEntity(eventId));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.ok("Evento duplicado ignorado");
        }

        try {
            if ("payment_intent.succeeded".equals(event.getType())) {

                PaymentIntent intent = (PaymentIntent)
                    event.getDataObjectDeserializer().deserializeUnsafe();

                String userId = intent.getMetadata().get("userId");
                String productoId = intent.getMetadata().get("productoId");

                if (userId != null && productoId != null) {
                    usuarioService.actualizarPlanDespuesDePago(userId, productoId);
                    System.out.println("✅ Pago confirmado - usuario " + userId);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error interno");
        }

        return ResponseEntity.ok("OK");
    }
}