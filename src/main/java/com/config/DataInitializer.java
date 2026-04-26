package com.config;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.model.ERole;
import com.model.Producto;
import com.model.Role;
import com.model.TipoPlan;
import com.repository.ProductoRepository;
import com.repository.RoleRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final ProductoRepository productoRepository;

    @Autowired
    public DataInitializer(RoleRepository roleRepository,
                           ProductoRepository productoRepository) {
        this.roleRepository = roleRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) throws Exception {

    	if (roleRepository.findByName(ERole.USER).isEmpty()) {
            roleRepository.save(new Role(null, ERole.USER));
        }

        // 🔥 PLAN NORMAL
        if (productoRepository.findByTipoPlan(TipoPlan.NORMAL).isEmpty()) {

            Producto normal = new Producto();
            normal.setNombre("Plan Normal");
            normal.setDescripcion("Acceso básico");
            normal.setPrecio(new BigDecimal("4.99"));
            normal.setCurrency("eur");
            normal.setDisponible(true);
            normal.setTipoPlan(TipoPlan.NORMAL);

            productoRepository.save(normal);
        }

        // 🔥 PLAN PREMIUM
        if (productoRepository.findByTipoPlan(TipoPlan.PREMIUM).isEmpty()) {

            Producto premium = new Producto();
            premium.setNombre("Plan Premium");
            premium.setDescripcion("Acceso completo");
            premium.setPrecio(new BigDecimal("9.99"));
            premium.setCurrency("eur");
            premium.setDisponible(true);
            premium.setTipoPlan(TipoPlan.PREMIUM);

            productoRepository.save(premium);
        }
    }
}