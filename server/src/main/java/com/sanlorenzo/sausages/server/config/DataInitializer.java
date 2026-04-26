package com.sanlorenzo.sausages.server.config;

import com.sanlorenzo.sausages.server.domain.AppUser;
import com.sanlorenzo.sausages.server.domain.SausageProduct;
import com.sanlorenzo.sausages.server.domain.UserRole;
import com.sanlorenzo.sausages.server.repo.AppUserRepository;
import com.sanlorenzo.sausages.server.repo.SausageProductRepository;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedUsersAndCatalog(
            AppUserRepository users, SausageProductRepository products, PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                log.info("Seeding demo users (change passwords in production)");
                users.save(user(encoder, "admin", "admin123", UserRole.ADMIN, "System Administrator"));
                users.save(user(encoder, "inventory", "inventory123", UserRole.INVENTORY_MANAGER, "Inventory Lead"));
                users.save(user(encoder, "sales", "sales123", UserRole.SALES_CLERK, "Front Counter"));
                users.save(user(encoder, "reports", "reports123", UserRole.REPORT_VIEWER, "Owner Read-only"));
            }
            if (products.count() == 0) {
                log.info("Seeding sample sausage catalog");
                products.save(product("Chorizo Picante", "CHG-PIC-500", new BigDecimal("12.50"), 120, 20));
                products.save(product("Salame Milano", "SAL-MIL-300", new BigDecimal("9.90"), 45, 15));
                products.save(product("Morcilla Premium", "MOR-PRM-400", new BigDecimal("8.25"), 8, 10));
                products.save(product("Longaniza Casera", "LON-CAS-600", new BigDecimal("11.00"), 60, 12));
            }
        };
    }

    private static AppUser user(
            PasswordEncoder encoder, String username, String rawPassword, UserRole role, String fullName) {
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole(role);
        u.setFullName(fullName);
        u.setEnabled(true);
        return u;
    }

    private static SausageProduct product(String name, String sku, BigDecimal price, int qty, int reorder) {
        SausageProduct p = new SausageProduct();
        p.setName(name);
        p.setSku(sku);
        p.setUnitPrice(price);
        p.setQuantityOnHand(qty);
        p.setReorderLevel(reorder);
        p.setDescription("Demo article");
        return p;
    }
}
