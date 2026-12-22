package com.example.stand_up_app.security;

import com.example.stand_up_app.repository.UtilizatorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** La pornire creeaza contul "admin" cu parola din ADMIN_PASSWORD, doar daca nu exista niciun admin. */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilizatorRepository utilizatorRepo;
    private final String parolaAdmin;

    public AdminInitializer(UtilizatorRepository utilizatorRepo, @Value("${ADMIN_PASSWORD:}") String parolaAdmin) {
        this.utilizatorRepo = utilizatorRepo;
        this.parolaAdmin = parolaAdmin;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilizatorRepo.existaAdmin()) {
            return;
        }
        if (parolaAdmin.isBlank()) {
            log.warn("Nu exista niciun admin. Seteaza ADMIN_PASSWORD in .env si reporneste aplicatia.");
            return;
        }
        if (utilizatorRepo.gasesteDupaUsername("admin") != null) {
            log.warn("Username-ul 'admin' apartine unui client. Contul de administrator nu a fost creat.");
            return;
        }
        utilizatorRepo.creeazaAdmin("admin", "admin@localhost", parolaAdmin);
        log.info("Contul de administrator a fost creat.");
    }
}
