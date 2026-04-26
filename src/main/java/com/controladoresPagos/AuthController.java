package com.controladoresPagos;

import com.DTOs.RegistroDTO;
import com.DTOs.EliminarDTO;
import com.DTOs.ModificarDTO;
import com.model.TipoPlan;
import com.model.Usuario;
import com.repository.ProductoRepository;
import com.repository.UsuarioRepository;
import com.service.CustomUserDetails;
import com.service.UsuarioService;
import jakarta.servlet.http.HttpSession;

import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
public class AuthController {

    private final UsuarioService usuarioService;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public AuthController(UsuarioService usuarioService,
                          ProductoRepository productoRepository,
                          UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // 🔹 HOME
    @GetMapping("/")
    public String home() {
        return "redirect:/registro-login";
    }

    // 🔹 LOGIN + REGISTER (MISMA VISTA)
    @GetMapping("/registro-login")
    public String showLoginForm(
            @RequestParam(value = "error", required = false) String error,
            Model model,
            HttpSession session) {

        if (!model.containsAttribute("registroDTO")) {
            model.addAttribute("registroDTO", new RegistroDTO());
        }

        Object usuarioNombre = session.getAttribute("usuarioNombre");
        model.addAttribute("usuarioNombre", usuarioNombre);

        if (error != null) {
            model.addAttribute("errorDeAcceso", "Usuario o contraseña incorrectos");
        }
        
        Date fecha1 = new Date(); // ← aquí tu fecha real
        LocalDate fecha2 = LocalDate.now();

        long dias = ChronoUnit.DAYS.between(
            fecha1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
            fecha2
        );

        model.addAttribute("dias", dias);

        return "registro-login";
    }

    @PostMapping("/guardar")
    public String registerUser(@ModelAttribute RegistroDTO registroDTO,
                               RedirectAttributes redirectAttributes,
                               Model model,
                               HttpSession session) {

        try {
            usuarioService.registrar(registroDTO);

            redirectAttributes.addFlashAttribute(
                "mensajeRegistro",
                "Usuario registrado correctamente 🚀"
            );

            return "redirect:/registro-login";

        } catch (RuntimeException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("registroDTO", registroDTO);

            // 🔥 ESTA LÍNEA ES LA CLAVE
            model.addAttribute("showRegister", true);

            Object usuarioNombre = session.getAttribute("usuarioNombre");
            model.addAttribute("usuarioNombre", usuarioNombre);
            
            Date fecha1 = new Date(); // ← aquí tu fecha real
            LocalDate fecha2 = LocalDate.now();

            long dias = ChronoUnit.DAYS.between(
                fecha1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                fecha2
            );

            model.addAttribute("dias", dias);

            return "registro-login";
        }
    }

    @GetMapping("/pagPrincipalJuego")
    public String pagPrincipalJuego(Model model, Authentication auth) {

        String username = auth.getName();

        Usuario usuario = usuarioService.findByUsername(username);

        model.addAttribute("usuario", usuario);

        return "pagPrincipalJuego";
    }
    
    // 🔹 LOGIN SUCCESS
    @PostMapping("/login-success")
    public String loginSuccess() {
        return "redirect:/pagPrincipalJuego";
    }

    // 🔹 PLANES
    @GetMapping("/planes")
    public String mostrarPlanes(Model model) {

        model.addAttribute("planNormalId",
                productoRepository.findByTipoPlan(TipoPlan.NORMAL)
                        .orElseThrow()
                        .getId());

        model.addAttribute("planPremiumId",
                productoRepository.findByTipoPlan(TipoPlan.PREMIUM)
                        .orElseThrow()
                        .getId());

        return "planes";
    }

    // 🔹 RESET PASSWORD (GET)
    @GetMapping("/reset-password")
    public String mostrarFormularioReset(@RequestParam("token") String token, Model model) {

        if (token.contains("token=")) {
            token = token.substring(token.indexOf("token=") + 6);
        }

        model.addAttribute("token", token);
        return "reset-password";
    }

    // 🔹 RESET PASSWORD (POST)
    @PostMapping("/reset-password")
    public String procesarReset(@RequestParam("token") String token,
                               @RequestParam("password") String password,
                               @RequestParam("password2") String password2,
                               RedirectAttributes redirectAttributes) {

        if (token.contains("token=")) {
            token = token.substring(token.indexOf("token=") + 6);
        }

        try {
            if (!password.equals(password2)) {
                redirectAttributes.addFlashAttribute("errorReset", "Las contraseñas no coinciden.");
                return "redirect:/reset-password?token=" + token;
            }

            usuarioService.restablecerContrasena(token, password);

            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Contraseña actualizada correctamente");

            return "redirect:/registro-login";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorReset", e.getMessage());
            return "redirect:/reset-password?token=" + token;
        }
    }

    // 🔹 FORGOT PASSWORD
    @GetMapping("/forgot-password")
    public String mostrarFormularioForgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam("correo") String correo,
                                RedirectAttributes redirectAttributes) {

        try {
            usuarioService.enviarCorreoRecuperacion(correo);

            redirectAttributes.addFlashAttribute("mensajeCorreo",
                    "Revisa tu email 📩");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorCorreo", e.getMessage());
        }

        return "redirect:/registro-login";
    }
    
    @GetMapping("/pago-exitoso")
    public String pagoExitoso() {
        return "pago-exitoso";
    }
    
    @GetMapping("/api/check-plan")
    @ResponseBody
    public String checkPlan(Authentication auth) {
        Usuario usuario = usuarioService.findByUsername(auth.getName());
        return usuario.getTipoPlan().toString();
    }

    // 🔹 ADMIN
    @GetMapping("/admin/subir-producto")
    public String subirProducto() {
        return "admin/subir-producto";
    }
}