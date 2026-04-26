package com.controladoresPagos;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.model.Producto;
import com.model.Usuario;
import com.repository.ProductoRepository;
import com.service.CustomUserDetails;
import com.service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;


@Controller
public class CheckoutController {

    private final PaymentService paymentService;
    private final ProductoRepository productoRepository;

    @Value("${stripe.public.key}")
    private String stripePublicKey;

    public CheckoutController(PaymentService paymentService,
                              ProductoRepository productoRepository) {
        this.paymentService = paymentService;
        this.productoRepository = productoRepository;
    }

    @PostMapping("/create-payment-intent")
    public ResponseEntity<?> createPaymentIntent(@RequestBody Map<String, Long> body,
                                                 Authentication authentication) throws Exception {

        Long productoId = body.get("productoId");

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUsuario().getId();

        PaymentIntent intent = paymentService.createPaymentIntent(productoId, userId);

        return ResponseEntity.ok(Map.of(
                "clientSecret", intent.getClientSecret()
        ));
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam Long productoId,
                           Model model,
                           Authentication authentication) {

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return "redirect:/login";
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Usuario usuario = userDetails.getUsuario();

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        model.addAttribute("producto", producto);
        model.addAttribute("productoId", productoId);
        model.addAttribute("usuario", usuario);
        model.addAttribute("stripePublicKey", stripePublicKey);

        return "checkout";
    }
}