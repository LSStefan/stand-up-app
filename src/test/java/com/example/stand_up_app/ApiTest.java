package com.example.stand_up_app;

import com.example.stand_up_app.repository.UtilizatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(BazaDeTestConfig.class)
class ApiTest {

    private static final String PAROLA = "parola-test";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilizatorRepository utilizatorRepo;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void pregatesteDate() {
        jdbc.update("DELETE FROM Plati");
        jdbc.update("DELETE FROM Rezervari");
        jdbc.update("DELETE FROM Clienti");
        jdbc.update("UPDATE Showuri SET NrBilete = 5 WHERE ShowID = 1"); // 60 RON biletul
        utilizatorRepo.salveazaUtilizator("Pop", "Ana", "ana@example.com", "0700000000", "ana", PAROLA);
        utilizatorRepo.salveazaUtilizator("Pop", "Dan", "dan@example.com", "0700000001", "dan", PAROLA);
    }

    @Test
    void spectacoleleSuntPublice() throws Exception {
        mvc.perform(get("/api/spectacole")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/spectacole/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.titlu").value("Seara de probe"))
                .andExpect(jsonPath("$.data").value("2027-06-10"))
                .andExpect(jsonPath("$.bileteRamase").value(5));
    }

    @Test
    void spectacolulInexistentIntoarce404() throws Exception {
        mvc.perform(get("/api/spectacole/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Spectacolul nu exista."));
        mvc.perform(rezerva(999, 1).with(ana())).andExpect(status().isNotFound());
    }

    @Test
    void rezervarileCerAutentificare() throws Exception {
        mvc.perform(get("/api/rezervari")).andExpect(status().isUnauthorized());
        mvc.perform(rezerva(1, 1)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/rezervari").with(httpBasic("ana", "gresit"))).andExpect(status().isUnauthorized());
    }

    @Test
    void sesiuneaDinBrowserNuEsteAcceptataDeApi() throws Exception {
        MockHttpSession sesiune = (MockHttpSession) mvc.perform(formLogin().user("ana").password(PAROLA))
                .andReturn().getRequest().getSession();

        mvc.perform(get("/profil").session(sesiune)).andExpect(status().isOk());
        mvc.perform(rezerva(1, 1).session(sesiune)).andExpect(status().isUnauthorized());
    }

    @Test
    void rezervareaReusitaIntoarce201SiAdresaEi() throws Exception {
        String adresa = mvc.perform(rezerva(1, 2).with(ana())).andExpect(status().isCreated())
                .andExpect(jsonPath("$.spectacol").value("Seara de probe"))
                .andExpect(jsonPath("$.nrBilete").value(2))
                .andExpect(jsonPath("$.pretTotal").value(120))
                .andExpect(jsonPath("$.platita").value(false))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(adresa).with(ana())).andExpect(status().isOk());
        mvc.perform(get("/api/rezervari").with(ana())).andExpect(jsonPath("$", hasSize(1)));
        assertEquals(3, jdbc.queryForObject("SELECT NrBilete FROM Showuri WHERE ShowID = 1", Integer.class));

        // Alt client nu vede rezervarea
        mvc.perform(get(adresa).with(httpBasic("dan", PAROLA))).andExpect(status().isNotFound());
        mvc.perform(get("/api/rezervari").with(httpBasic("dan", PAROLA))).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void preaMulteBileteIntoarce409() throws Exception {
        mvc.perform(rezerva(1, 6).with(ana())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Nu mai sunt destule bilete."));
    }

    @Test
    void cerereaInvalidaIntoarce400() throws Exception {
        mvc.perform(rezerva(1, 0).with(ana())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erori.nrBilete").exists());
        mvc.perform(post("/api/rezervari").with(ana()).contentType(MediaType.APPLICATION_JSON).content("{gresit"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void inregistrareaValideazaDateleSiNuDivulgaErori() throws Exception {
        mvc.perform(inregistreaza("eva", "eva@example.com", "secret1")).andExpect(status().isCreated())
                .andExpect(content().string(not(containsString("secret1"))));
        mvc.perform(get("/api/rezervari").with(httpBasic("eva", "secret1"))).andExpect(status().isOk());

        mvc.perform(inregistreaza("eva", "alta@example.com", "secret1")).andExpect(status().isConflict())
                .andExpect(content().string(not(containsString("Clienti"))));

        mvc.perform(inregistreaza("ion", "fara-arond", "abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erori.email").exists())
                .andExpect(jsonPath("$.erori.parola").exists())
                .andExpect(content().string(not(containsString("abc"))));
    }

    private static MockHttpServletRequestBuilder rezerva(int showId, int nrBilete) {
        return post("/api/rezervari").contentType(MediaType.APPLICATION_JSON)
                .content("{\"showId\": %d, \"nrBilete\": %d}".formatted(showId, nrBilete));
    }

    private static MockHttpServletRequestBuilder inregistreaza(String username, String email, String parola) {
        return post("/api/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"nume": "Test", "prenume": "Test", "telefon": "0700000002",
                 "username": "%s", "email": "%s", "parola": "%s"}
                """.formatted(username, email, parola));
    }

    private static RequestPostProcessor ana() {
        return httpBasic("ana", PAROLA);
    }
}
