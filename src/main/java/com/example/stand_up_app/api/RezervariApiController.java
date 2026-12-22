package com.example.stand_up_app.api;

import com.example.stand_up_app.model.Utilizator;
import com.example.stand_up_app.repository.RezervareRepository;
import com.example.stand_up_app.repository.ShowRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;
import java.util.List;

/** Fiecare client vede si creeaza doar rezervarile lui; clientul vine din autentificare, nu din cerere. */
@RestController
@RequestMapping("/api/rezervari")
public class RezervariApiController {

    private final RezervareRepository rezervareRepo;
    private final ShowRepository showRepo;
    private final UtilizatorRepository utilizatorRepo;

    public RezervariApiController(RezervareRepository rezervareRepo, ShowRepository showRepo,
                                  UtilizatorRepository utilizatorRepo) {
        this.rezervareRepo = rezervareRepo;
        this.showRepo = showRepo;
        this.utilizatorRepo = utilizatorRepo;
    }

    @GetMapping
    public List<RezervareRaspuns> lista(Principal principal) {
        return rezervarile(clientId(principal));
    }

    @GetMapping("/{id}")
    public RezervareRaspuns detalii(@PathVariable int id, Principal principal) {
        return gaseste(id, clientId(principal));
    }

    @PostMapping
    public ResponseEntity<RezervareRaspuns> creeaza(@Valid @RequestBody CerereRezervare cerere, Principal principal) {
        if (showRepo.findById(cerere.showId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Spectacolul nu exista.");
        }

        int clientId = clientId(principal);
        int id = rezervareRepo.creeazaRezervare(clientId, cerere.showId(), cerere.nrBilete())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Nu mai sunt destule bilete."));

        return ResponseEntity.created(URI.create("/api/rezervari/" + id)).body(gaseste(id, clientId));
    }

    private RezervareRaspuns gaseste(int id, int clientId) {
        return rezervarile(clientId).stream()
                .filter(rezervare -> rezervare.id() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervarea nu exista."));
    }

    private List<RezervareRaspuns> rezervarile(int clientId) {
        return rezervareRepo.getBileteleMele(clientId).stream().map(RezervareRaspuns::din).toList();
    }

    private int clientId(Principal principal) {
        Utilizator utilizator = utilizatorRepo.gasesteDupaUsername(principal.getName());
        if (utilizator == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Contul nu mai exista.");
        }
        return utilizator.getClientId();
    }
}
