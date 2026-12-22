package com.example.stand_up_app;

import com.example.stand_up_app.repository.RezervareRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(BazaDeTestConfig.class)
class SecuritateTest {

    private static final String PAROLA = "parola-test";
    private static final int SHOW_ID = 1; // 60 RON biletul, din V2__date_demo.sql

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilizatorRepository utilizatorRepo;
    @Autowired
    private RezervareRepository rezervareRepo;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void pregatesteDate() {
        jdbc.update("DELETE FROM Plati");
        jdbc.update("DELETE FROM Rezervari");
        jdbc.update("DELETE FROM Clienti");
        jdbc.update("UPDATE Showuri SET NrBilete = 50 WHERE ShowID = ?", SHOW_ID);
        utilizatorRepo.salveazaUtilizator("Pop", "Ana", "ana@example.com", "0700000000", "ana", PAROLA);
        utilizatorRepo.salveazaUtilizator("Pop", "Dan", "dan@example.com", "0700000001", "dan", PAROLA);
        utilizatorRepo.creeazaAdmin("sefu", "sefu@example.com", PAROLA);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin", "/admin/artisti", "/admin/spectacole", "/admin/utilizatori", "/admin/artisti/editare/1"})
    void doarAdminulVedePaginileDeAdmin(String pagina) throws Exception {
        mvc.perform(get(pagina)).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get(pagina).with(client("ana"))).andExpect(status().isForbidden());
        mvc.perform(get(pagina).with(admin())).andExpect(status().isOk());
    }

    @Test
    void doarAdminulPoateAlocaArtisti() throws Exception {
        jdbc.update("DELETE FROM Comediant_Show WHERE ComediantID = 1 AND ShowID = 2");

        mvc.perform(post("/admin/aloca").with(csrf()).with(client("ana"))
                .param("comediantId", "1").param("showId", "2")).andExpect(status().isForbidden());
        assertEquals(0, numara("Comediant_Show WHERE ComediantID = 1 AND ShowID = 2"));

        mvc.perform(post("/admin/aloca").with(csrf()).with(admin())
                .param("comediantId", "1").param("showId", "2")).andExpect(redirectedUrl("/admin"));
        assertEquals(1, numara("Comediant_Show WHERE ComediantID = 1 AND ShowID = 2"));
    }

    @Test
    void loginulTrimiteFiecareRolLaPaginaLui() throws Exception {
        mvc.perform(formLogin().user("ana").password(PAROLA)).andExpect(redirectedUrl("/home"));
        mvc.perform(formLogin().user("sefu").password(PAROLA)).andExpect(redirectedUrl("/admin"));
        mvc.perform(formLogin().user("ana").password("gresit")).andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    void nimeniNuDevineAdminPrinInregistrare() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("username", "admin").param("password", PAROLA).param("rol", "ADMIN")
                .param("nume", "X").param("prenume", "Y")
                .param("email", "x@example.com").param("telefon", "0700000002"))
                .andExpect(redirectedUrl("/login?success=true"));

        assertEquals("CLIENT", utilizatorRepo.gasesteDupaUsername("admin").getRol());
        mvc.perform(formLogin().user("admin").password(PAROLA)).andExpect(redirectedUrl("/home"));
    }

    @Test
    void cerereaFaraTokenCsrfEsteRefuzata() throws Exception {
        mvc.perform(post("/rezerva").with(client("ana"))
                .param("showId", "1").param("nrBilete", "1")).andExpect(status().isForbidden());
        assertEquals(0, numara("Rezervari"));
    }

    @Test
    void sumaPlatitaEsteCalculataDeServer() throws Exception {
        int rezervareId = rezervareaAnei();

        mvc.perform(post("/plateste").with(csrf()).with(client("ana"))
                .param("rezervareId", "" + rezervareId).param("suma", "0"))
                .andExpect(redirectedUrl("/biletele-mele?paid=true"));

        assertEquals(120, jdbc.queryForObject("SELECT SumaPlata FROM Plati", Integer.class));
    }

    @Test
    void rezervareaNuPoateFiPlatitaDeAltcinevaSauDeDouaOri() throws Exception {
        int rezervareId = rezervareaAnei();

        mvc.perform(post("/plateste").with(csrf()).with(client("dan")).param("rezervareId", "" + rezervareId))
                .andExpect(redirectedUrl("/biletele-mele?error=plata"));
        assertEquals(0, numara("Plati"));

        mvc.perform(post("/plateste").with(csrf()).with(client("ana")).param("rezervareId", "" + rezervareId))
                .andExpect(redirectedUrl("/biletele-mele?paid=true"));
        mvc.perform(post("/plateste").with(csrf()).with(client("ana")).param("rezervareId", "" + rezervareId))
                .andExpect(redirectedUrl("/biletele-mele?error=plata"));
        assertEquals(1, numara("Plati"));
    }

    private int rezervareaAnei() {
        rezervareRepo.creeazaRezervare(utilizatorRepo.gasesteDupaUsername("ana").getClientId(), SHOW_ID, 2);
        return jdbc.queryForObject("SELECT RezervareID FROM Rezervari", Integer.class);
    }

    private int numara(String tabelSiConditie) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabelSiConditie, Integer.class);
    }

    private static RequestPostProcessor client(String username) {
        return user(username).roles("CLIENT");
    }

    private static RequestPostProcessor admin() {
        return user("sefu").roles("ADMIN");
    }
}
