package com.example.stand_up_app.controller;

import com.example.stand_up_app.model.Comediant;
import com.example.stand_up_app.model.Show;
import com.example.stand_up_app.model.Utilizator;
import com.example.stand_up_app.repository.AdminRepository;
import com.example.stand_up_app.repository.ComediantRepository;
import com.example.stand_up_app.repository.ShowRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** * Controller pentru gestionarea panoului de administrare.
 * Permite managementul artiștilor, spectacolelor și vizualizarea utilizatorilor.
 * Accesul la /admin/** este permis doar rolului ADMIN, prin SecurityConfig.
 * @author Stefanita Lican
 * @version 10 Ianuarie 2026
 */

@Controller
@RequestMapping("/admin") //toate rutele vor incepe cu /admin
public class AdminController {

    @Autowired
    private ComediantRepository comediantRepo;

    @Autowired
    private ShowRepository showRepo;

    @Autowired
    private UtilizatorRepository utilizatorRepo;

    @Autowired
    private AdminRepository adminRepo;



    // Ruta: /admin
    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("totalArtisti", comediantRepo.findAll().size());
        model.addAttribute("totalSpectacole", showRepo.findAll().size());

        model.addAttribute("topArtisti", adminRepo.getTopArtisti());
        model.addAttribute("clientiPremium", adminRepo.getClientiPremium());
        model.addAttribute("showuriGoale", adminRepo.getShowuriFaraVanzari());
        model.addAttribute("jurnalVanzari", adminRepo.getJurnalCompletVanzari());
        model.addAttribute("ocupare", adminRepo.getGradOcupare());


        model.addAttribute("listaComedianti", comediantRepo.findAll());
        model.addAttribute("listaShowuri", showRepo.findAll());

        return "admin";
    }

    // Ruta: /admin/spectacole
    @GetMapping("/spectacole")
    public String gestionareSpectacole(@RequestParam(required = false) String sort, Model model) {
        List<Show> spectacole = showRepo.findAll();

        // Sortare in memorie folosind Java Streams
        if ("pret".equals(sort)) {
            spectacole = spectacole.stream()
                    .sorted(Comparator.comparingInt(Show::getPret))
                    .collect(Collectors.toList());
        } else if ("data".equals(sort)) {
            spectacole = spectacole.stream()
                    .sorted(Comparator.comparing(Show::getData))
                    .collect(Collectors.toList());
        }

        model.addAttribute("lista", spectacole);
        model.addAttribute("listaArtisti", comediantRepo.findAll()); // Pentru dropdown
        return "admin_spectacole";
    }

    @PostMapping("/spectacole/salveaza")
    public String salveazaShow(@RequestParam String titlu,
                               @RequestParam String data,
                               @RequestParam Integer bilete,
                               @RequestParam Integer pret,
                               @RequestParam String urlPoza) {
        Show s = new Show();
        s.setTitlu(titlu);
        s.setData(java.sql.Date.valueOf(data));
        s.setNrBilete(bilete);
        s.setPret(pret);
        s.setImagineUrl(urlPoza); // 2. Setăm URL-ul imaginii pe obiectul Show

        showRepo.save(s);
        return "redirect:/admin/spectacole";
    }

    @PostMapping("/spectacole/{id}/poza")
    public String schimbaPozaShow(@PathVariable Integer id, @RequestParam String urlPoza) {
        showRepo.updateImagine(id, urlPoza.trim());
        return "redirect:/admin/spectacole";
    }

    // Ruta: /admin/spectacole/sterge/{id}
    @PostMapping("/spectacole/sterge/{id}")
    public String stergeShow(@PathVariable Integer id) {
        showRepo.deleteById(id);
        return "redirect:/admin/spectacole";
    }

    // Afișarea listei de artiști
    @GetMapping("/artisti")
    public String gestionareArtisti(Model model) {
        model.addAttribute("listaArtisti", comediantRepo.findAll());
        return "admin_artisti";
    }

    // Salvare artist nou
    @PostMapping("/artisti/salveaza")
    public String salveazaArtist(@RequestParam String nume,
                                 @RequestParam String prenume,
                                 @RequestParam String numeScena,
                                 @RequestParam String stil,
                                 @RequestParam String urlPoza) {
        Comediant c = new Comediant();
        c.setNume(nume);
        c.setPrenume(prenume);
        c.setNumeScena(numeScena);
        c.setStil(stil);
        c.setImagineUrl(urlPoza);

        comediantRepo.save(c);
        return "redirect:/admin/artisti";
    }

    // Ștergere artist
    @PostMapping("/artisti/sterge/{id}")
    public String stergeArtist(@PathVariable Long id) {
        comediantRepo.deleteById(id);
        return "redirect:/admin/artisti";
    }

    @GetMapping("/utilizatori")
    public String listaUtilizatori(Model model) {
        //Luam toți utilizatorii din baza de date
        List<Utilizator> toti = utilizatorRepo.findAll();

        // trimit lista catre html ca sa o afisez
        model.addAttribute("listaUtilizatori", toti);

        return "admin_useri";
    }

    @PostMapping("/aloca")
    public String alocaArtistLaShow(@RequestParam Integer comediantId, @RequestParam Integer showId) {
        adminRepo.alocaArtistLaShow(comediantId, showId);
        return "redirect:/admin";
    }


    @GetMapping("/artisti/editare/{id}")
    public String afiseazaPaginaEditare(@PathVariable("id") Integer id, Model model) {

        Comediant artistCauta = comediantRepo.findById(Long.valueOf(id));


        model.addAttribute("artist", artistCauta);


        return "editare_artist";
    }


    @PostMapping("/artisti/update")
    public String updateArtistInDB(@ModelAttribute Comediant artist) {
        comediantRepo.updateComediant(artist);
        return "redirect:/admin/artisti";
    }
}