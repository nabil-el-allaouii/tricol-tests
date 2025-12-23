package com.tricol.inventory_management.config;

import com.tricol.inventory_management.model.Permission;
import com.tricol.inventory_management.model.Role;
import com.tricol.inventory_management.model.User;
import com.tricol.inventory_management.repository.PermissionRepository;
import com.tricol.inventory_management.repository.RoleRepository;
import com.tricol.inventory_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting data seeding...");
        
        seedPermissions();
        seedRoles();
        seedRolePermissions();
        seedAdminUser();
        
        log.info("Data seeding completed successfully!");
    }

    private void seedPermissions() {
        log.info("Seeding permissions...");
        
        String[] permissions = {
            // Product permissions
            "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE", "PRODUCT_DELETE",
            
            // Supplier permissions
            "SUPPLIER_READ", "SUPPLIER_CREATE", "SUPPLIER_UPDATE", "SUPPLIER_DELETE",
            
            // Supplier Order permissions
            "SUPPLIER_ORDER_READ", "SUPPLIER_ORDER_CREATE", "SUPPLIER_ORDER_UPDATE", 
            "SUPPLIER_ORDER_DELETE", "SUPPLIER_ORDER_VALIDATE", "SUPPLIER_ORDER_RECEIVE",
            
            // Supplier Order Item permissions
            "SUPPLIER_ORDER_ITEM_READ", "SUPPLIER_ORDER_ITEM_CREATE", 
            "SUPPLIER_ORDER_ITEM_UPDATE", "SUPPLIER_ORDER_ITEM_DELETE",
            
            // Exit Slip permissions
            "EXIT_SLIP_READ", "EXIT_SLIP_CREATE", "EXIT_SLIP_UPDATE", 
            "EXIT_SLIP_VALIDATE", "EXIT_SLIP_CANCEL",
            
            // Stock permissions
            "STOCK_MOVEMENT_READ", "STOCK_VALUATION_READ",
            
            // User management permissions
            "USER_CREATE", "USER_READ", "USER_UPDATE", "USER_DELETE",
            
            // Role management permissions
            "ROLE_CREATE", "ROLE_READ", "ROLE_UPDATE", "ROLE_DELETE",
            
            // Permission management permissions
            "PERMISSION_CREATE", "PERMISSION_READ", "PERMISSION_UPDATE", "PERMISSION_DELETE"
        };

        for (String permName : permissions) {
            if (permissionRepository.findByName(permName).isEmpty()) {
                Permission permission = new Permission();
                permission.setName(permName);
                permissionRepository.save(permission);
                log.debug("Created permission: {}", permName);
            }
        }
        
        log.info("Permissions seeded: {} total", permissions.length);
    }

    private void seedRoles() {
        log.info("Seeding roles...");
        
        String[] roles = {"ADMIN", "RESPONSABLE_ACHATS", "MAGASINIER", "CHEF_ATELIER"};
        
        for (String roleName : roles) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                role.setPermissions(new HashSet<>());
                roleRepository.save(role);
                log.debug("Created role: {}", roleName);
            }
        }
        
        log.info("Roles seeded: {} total", roles.length);
    }

    private void seedRolePermissions() {
        log.info("Seeding role-permission mappings...");
        
        // ADMIN - All permissions
        assignPermissionsToRole("ADMIN", Arrays.asList(
            "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE", "PRODUCT_DELETE",
            "SUPPLIER_READ", "SUPPLIER_CREATE", "SUPPLIER_UPDATE", "SUPPLIER_DELETE",
            "SUPPLIER_ORDER_READ", "SUPPLIER_ORDER_CREATE", "SUPPLIER_ORDER_UPDATE", 
            "SUPPLIER_ORDER_DELETE", "SUPPLIER_ORDER_VALIDATE", "SUPPLIER_ORDER_RECEIVE",
            "SUPPLIER_ORDER_ITEM_READ", "SUPPLIER_ORDER_ITEM_CREATE", 
            "SUPPLIER_ORDER_ITEM_UPDATE", "SUPPLIER_ORDER_ITEM_DELETE",
            "EXIT_SLIP_READ", "EXIT_SLIP_CREATE", "EXIT_SLIP_UPDATE", 
            "EXIT_SLIP_VALIDATE", "EXIT_SLIP_CANCEL",
            "STOCK_MOVEMENT_READ", "STOCK_VALUATION_READ",
            "USER_CREATE", "USER_READ", "USER_UPDATE", "USER_DELETE",
            "ROLE_CREATE", "ROLE_READ", "ROLE_UPDATE", "ROLE_DELETE",
            "PERMISSION_CREATE", "PERMISSION_READ", "PERMISSION_UPDATE", "PERMISSION_DELETE"
        ));

        // RESPONSABLE_ACHATS - Purchase Manager
        assignPermissionsToRole("RESPONSABLE_ACHATS", Arrays.asList(
            "PRODUCT_READ",
            "SUPPLIER_READ", "SUPPLIER_CREATE", "SUPPLIER_UPDATE",
            "SUPPLIER_ORDER_READ", "SUPPLIER_ORDER_CREATE", "SUPPLIER_ORDER_UPDATE", 
            "SUPPLIER_ORDER_VALIDATE", "SUPPLIER_ORDER_RECEIVE",
            "SUPPLIER_ORDER_ITEM_READ", "SUPPLIER_ORDER_ITEM_CREATE", 
            "SUPPLIER_ORDER_ITEM_UPDATE", "SUPPLIER_ORDER_ITEM_DELETE",
            "STOCK_MOVEMENT_READ", "STOCK_VALUATION_READ"
        ));

        // MAGASINIER - Warehouse Manager
        assignPermissionsToRole("MAGASINIER", Arrays.asList(
            "PRODUCT_READ",
            "SUPPLIER_READ",
            "SUPPLIER_ORDER_READ", "SUPPLIER_ORDER_RECEIVE",
            "SUPPLIER_ORDER_ITEM_READ",
            "EXIT_SLIP_READ", "EXIT_SLIP_CREATE", "EXIT_SLIP_UPDATE", "EXIT_SLIP_VALIDATE",
            "STOCK_MOVEMENT_READ", "STOCK_VALUATION_READ"
        ));

        // CHEF_ATELIER - Workshop Manager
        assignPermissionsToRole("CHEF_ATELIER", Arrays.asList(
            "PRODUCT_READ",
            "EXIT_SLIP_READ", "EXIT_SLIP_CREATE",
            "STOCK_MOVEMENT_READ"
        ));
        
        log.info("Role-permission mappings completed");
    }

    private void assignPermissionsToRole(String roleName, List<String> permissionNames) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
        
        Set<Permission> permissions = new HashSet<>();
        for (String permName : permissionNames) {
            Permission permission = permissionRepository.findByName(permName)
                    .orElseThrow(() -> new RuntimeException("Permission not found: " + permName));
            permissions.add(permission);
        }
        
        role.setPermissions(permissions);
        roleRepository.save(role);
        log.debug("Assigned {} permissions to role: {}", permissions.size(), roleName);
    }

    private void seedAdminUser() {
        log.info("Seeding admin user...");
        
        String adminUsername = "admin";
        
        if (userRepository.findByUsername(adminUsername).isEmpty()) {
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
            
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            admin.setPermissions(new HashSet<>());
            
            userRepository.save(admin);
            log.info("Admin user created - Username: {}, Password: admin123", adminUsername);
        } else {
            log.info("Admin user already exists");
        }
    }
}
