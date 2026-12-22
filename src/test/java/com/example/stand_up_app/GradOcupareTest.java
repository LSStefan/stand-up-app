package com.example.stand_up_app;

import com.example.stand_up_app.repository.AdminRepository;
import com.example.stand_up_app.repository.RezervareRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@Import(BazaDeTestConfig.class)
class GradOcupareTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AdminRepository adminRepo;
    @Autowired
    private RezervareRepository rezervareRepo;
    @Autowired
    private UtilizatorRepository utilizatorRepo;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void pregatesteDate() {
        jdbc.update("DELETE FROM Plati");
        jdbc.update("DELETE FROM Rezervari");
        jdbc.update("DELETE FROM Clienti");
        jdbc.update("UPDATE Showuri SET NrBilete = 10 WHERE ShowID = 1");
        utilizatorRepo.salveazaUtilizator("Pop", "Ana", "ana@example.com", "0700000000", "ana", "parola-test");
    }

    @Test
    void capacitateaNuScadeDupaVanzari() throws Exception {
        int clientId = utilizatorRepo.gasesteDupaUsername("ana").getClientId();
        rezervareRepo.creeazaRezervare(clientId, 1, 2);
        rezervareRepo.creeazaRezervare(clientId, 1, 1);

        assertEquals(10, valoare("Seara de probe", "Capacitate"));
        assertEquals(3, valoare("Seara de probe", "Vandute"));
        assertEquals(0, valoare("Ultimul bilet", "Vandute"));

        mvc.perform(get("/admin").with(user("sefu").roles("ADMIN")))
                .andExpect(content().string(containsString("width: 30%")));
    }

    private int valoare(String titlu, String coloana) {
        Map<String, Object> rand = adminRepo.getGradOcupare().stream()
                .filter(r -> titlu.equals(r.get("Titlu")))
                .findFirst().orElseThrow();
        return ((Number) rand.get(coloana)).intValue();
    }
}
