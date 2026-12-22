package com.example.stand_up_app.api;

import com.example.stand_up_app.repository.UtilizatorRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/register")
public class InregistrareApiController {

    private final UtilizatorRepository utilizatorRepo;

    public InregistrareApiController(UtilizatorRepository utilizatorRepo) {
        this.utilizatorRepo = utilizatorRepo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> inregistreaza(@Valid @RequestBody CerereInregistrare cerere) {
        try {
            utilizatorRepo.salveazaUtilizator(cerere.nume(), cerere.prenume(), cerere.email(),
                    cerere.telefon(), cerere.username(), cerere.parola());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username-ul sau emailul este deja folosit.");
        }
        return Map.of("username", cerere.username());
    }
}
