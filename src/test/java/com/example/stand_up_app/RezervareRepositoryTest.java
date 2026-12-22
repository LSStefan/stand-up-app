package com.example.stand_up_app;

import com.example.stand_up_app.repository.RezervareRepository;
import com.example.stand_up_app.repository.UtilizatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(BazaDeTestConfig.class)
class RezervareRepositoryTest {

    private static final int SHOW_ID = 1;

    @Autowired
    private RezervareRepository rezervareRepo;
    @Autowired
    private UtilizatorRepository utilizatorRepo;
    @Autowired
    private JdbcTemplate jdbc;

    private int clientId;

    @BeforeEach
    void pregatesteDate() {
        jdbc.update("DELETE FROM Plati");
        jdbc.update("DELETE FROM Rezervari");
        jdbc.update("DELETE FROM Clienti");
        utilizatorRepo.salveazaUtilizator("Pop", "Ana", "ana@example.com", "0700000000", "ana", "parola-test");
        clientId = utilizatorRepo.gasesteDupaUsername("ana").getClientId();
    }

    @Test
    void rezervareaScadeStocul() {
        seteazaStoc(5);

        assertTrue(rezervareRepo.creeazaRezervare(clientId, SHOW_ID, 2).isPresent());

        assertEquals(3, stoc());
        assertEquals(1, numarRezervari());
    }

    @Test
    void preaMulteBileteNuSchimbaNimic() {
        seteazaStoc(1);

        assertFalse(rezervareRepo.creeazaRezervare(clientId, SHOW_ID, 5).isPresent());

        assertEquals(1, stoc());
        assertEquals(0, numarRezervari());
    }

    @Test
    void numarInvalidDeBileteEsteRefuzat() {
        seteazaStoc(5);

        assertFalse(rezervareRepo.creeazaRezervare(clientId, SHOW_ID, 0).isPresent());
        assertFalse(rezervareRepo.creeazaRezervare(clientId, SHOW_ID, -3).isPresent());

        assertEquals(5, stoc());
        assertEquals(0, numarRezervari());
    }

    @Test
    void dacaSalvareaEsueazaStoculRevine() {
        seteazaStoc(5);
        int clientInexistent = -1;

        assertThrows(DataAccessException.class,
                () -> rezervareRepo.creeazaRezervare(clientInexistent, SHOW_ID, 2));

        assertEquals(5, stoc());
    }

    @Test
    void ultimulBiletEsteVandutOSinguraData() throws Exception {
        seteazaStoc(1);
        int cereri = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(cereri);
        try {
            List<Future<Boolean>> rezultate = new ArrayList<>();
            for (int i = 0; i < cereri; i++) {
                rezultate.add(executor.submit(() -> {
                    start.await();
                    return rezervareRepo.creeazaRezervare(clientId, SHOW_ID, 1).isPresent();
                }));
            }
            start.countDown();

            int reusite = 0;
            for (Future<Boolean> rezultat : rezultate) {
                if (rezultat.get(20, TimeUnit.SECONDS)) reusite++;
            }

            assertEquals(1, reusite);
            assertEquals(0, stoc());
            assertEquals(1, numarRezervari());
        } finally {
            executor.shutdownNow();
        }
    }

    private void seteazaStoc(int bilete) {
        jdbc.update("UPDATE Showuri SET NrBilete = ? WHERE ShowID = ?", bilete, SHOW_ID);
    }

    private int stoc() {
        return jdbc.queryForObject("SELECT NrBilete FROM Showuri WHERE ShowID = ?", Integer.class, SHOW_ID);
    }

    private int numarRezervari() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM Rezervari", Integer.class);
    }
}
