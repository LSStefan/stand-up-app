package com.example.stand_up_app.api;

import com.example.stand_up_app.repository.ShowRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/spectacole")
public class SpectacoleApiController {

    private final ShowRepository showRepo;

    public SpectacoleApiController(ShowRepository showRepo) {
        this.showRepo = showRepo;
    }

    @GetMapping
    public List<SpectacolRaspuns> lista() {
        return showRepo.findAll().stream().map(SpectacolRaspuns::din).toList();
    }

    @GetMapping("/{id}")
    public SpectacolRaspuns detalii(@PathVariable int id) {
        return showRepo.findById(id)
                .map(SpectacolRaspuns::din)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Spectacolul nu exista."));
    }
}
