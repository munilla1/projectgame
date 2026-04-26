package com.controladoresPagos;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.model.TipoPlan;
import com.model.Usuario;
import com.service.CustomUserDetails;

@ControllerAdvice
public class GlobalControllerAdvice {

	@ModelAttribute
	public void addUsuarioToModel(Model model) {

	    Authentication auth = SecurityContextHolder.getContext().getAuthentication();

	    if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {

	        Usuario usuario = userDetails.getUsuario();
	        model.addAttribute("usuario", usuario);

	        // 🔥 CALCULAR DÍAS DE TRIAL
	        if (usuario.getTipoPlan() == TipoPlan.TRIAL &&
	            usuario.getFechaFinTrial() != null) {

	            long dias = ChronoUnit.DAYS.between(
	                LocalDate.now(),
	                usuario.getFechaFinTrial()
	            );

	            if (dias < 0) dias = 0;

	            model.addAttribute("dias", dias);
	        }
	    }
	}
}