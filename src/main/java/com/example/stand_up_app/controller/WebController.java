package com.example.stand_up_app.controller;

import com.example.stand_up_app.repository.ComediantRepository;
import com.example.stand_up_app.repository.ShowRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Scanner;



/**
 * Controller pentru paginile de login si inregistrare.
 * Verificarea parolei, sesiunea si logout-ul sunt gestionate de Spring Security (SecurityConfig).
 * * @author Stefanita Lican
 * @version 9 Ianuarie 2026
 */

@Controller
public class WebController {

    @Autowired
    private UtilizatorRepository utilizatorRepository;

    @Autowired
    private ComediantRepository comediantRepo;

    @Autowired
    private ShowRepository showRepo;


    @GetMapping("/index")
    public String pornireAplicatie() {
        // Thymeleaf va cauta fișierul index.html in folderul templates
        return "index";
    }

    @GetMapping("/login")
    public String paginaLogin() {
        return "login";
    }

    @PostMapping("/register")
    public String proceseazaInregistrare(@RequestParam String username,
                                         @RequestParam String password,
                                         @RequestParam String nume,
                                         @RequestParam String prenume,
                                         @RequestParam String email,
                                         @RequestParam String telefon,
                                         RedirectAttributes redirectAttributes) {

        boolean areErori = false;

        // Validare Email
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            redirectAttributes.addFlashAttribute("errorEmail", "Format email invalid (ex: nume@yahoo.com)!");
            areErori = true;
        }

        // Validare Telefon
        if (!telefon.matches("^\\d{10}$")) {
            redirectAttributes.addFlashAttribute("errorTelefon", "Telefonul trebuie să aibă fix 10 cifre!");
            areErori = true;
        }

        // Validare Parola
        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("errorPassword", "Parola este prea scurtă (minim 6 caractere)!");
            areErori = true;
        }

        // Daca am gasit cel putin o eroare, ne oprim si ne intoarcem la formular
        if (areErori) {
            return "redirect:/register";
        }

        try {
            utilizatorRepository.salveazaUtilizator(nume, prenume, email, telefon, username, password);
            return "redirect:/login?success=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorGeneral", "Username sau Email deja existente!");
            return "redirect:/register";
        }
    }

    @GetMapping("/dashboard")
    public String paginaDashboard() {
        return "dashboard";
    }



    @GetMapping({"/register"})
    public String paginaRegister() {
        return "register";
    }

//    @GetMapping("/home")
//    public String dashboardSimplu(Model model) {
//        // Punem un nume de test ca să nu crape Thymeleaf-ul unde scrie ${username}
//        model.addAttribute("username", "Vizitator");
//        return "home";
//    }
}