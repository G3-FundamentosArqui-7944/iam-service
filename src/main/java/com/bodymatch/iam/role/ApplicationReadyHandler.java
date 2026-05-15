package com.bodymatch.iam.role;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationReadyHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationReadyHandler.class);

    private final RoleService roleService;

    public ApplicationReadyHandler(RoleService roleService) {
        this.roleService = roleService;
    }

    @EventListener
    public void on(ApplicationReadyEvent event) {
        LOGGER.info("Seeding roles for {}", event.getApplicationContext().getId());
        roleService.seedRoles();
        LOGGER.info("Role seeding done.");
    }
}
