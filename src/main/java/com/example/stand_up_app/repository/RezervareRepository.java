package com.example.stand_up_app.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Repository pentru gestionarea rezervărilor.
 * Demonstrează operații de INSERT și interogări complexe cu JOIN.
 */
@Repository
public class RezervareRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Scade stocul si salveaza rezervarea in aceeasi tranzactie: ori reusesc ambele, ori niciuna.
     * Conditia "NrBilete >= ?" este verificata de baza de date chiar in UPDATE, deci doi clienti
     * simultani nu pot lua acelasi ultim bilet.
     *
     * @return false daca numarul cerut este invalid sau nu mai sunt destule bilete
     */
    @Transactional
    public boolean creeazaRezervare(int clientId, int showId, int nrBilete) {
        if (nrBilete <= 0) {
            return false;
        }

        String sqlUpdate = "UPDATE Showuri SET NrBilete = NrBilete - ? WHERE ShowID = ? AND NrBilete >= ?";
        int randuriModificate = jdbcTemplate.update(sqlUpdate, nrBilete, showId, nrBilete);
        if (randuriModificate == 0) {
            return false;
        }

        String sqlInsert = "INSERT INTO Rezervari (ClientID, ShowID, NrBilete) VALUES (?, ?, ?)";
        jdbcTemplate.update(sqlInsert, clientId, showId, nrBilete);
        return true;
    }

    public List<Map<String, Object>> getRezervariUtilizator(int clientId) {
        String sql = "SELECT R.RezervareID, S.Titlu, S.Pret, R.NrBilete, R.DataRezervare " +
                "FROM Rezervari R " +
                "JOIN Showuri S ON R.ShowID = S.ShowID " +
                "WHERE R.ClientId = ? " +
                "ORDER BY R.DataRezervare DESC";
        return jdbcTemplate.queryForList(sql, clientId);
    }

    public List<Map<String, Object>> getRezervariPesteMedie() {
        String sql = "SELECT * FROM Rezervari " +
                "WHERE NrBilete > (SELECT AVG(NrBilete) FROM Rezervari)";
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> getBileteleMele(int clientId) {
        String sql = "SELECT R.RezervareID, S.Titlu, S.Pret AS PretUnitar, R.NrBilete, (R.NrBilete * S.Pret) AS PretTotal, " +
                "CASE WHEN P.PlataID IS NOT NULL THEN 'PLATIT' ELSE 'NEPLATIT' END AS Status " +
                "FROM Rezervari R " +
                "JOIN Showuri S ON R.ShowID = S.ShowID " +
                "LEFT JOIN Plati P ON R.RezervareID = P.RezervareID " +
                "WHERE R.ClientID = ? " +
                "ORDER BY R.RezervareID DESC";

        return jdbcTemplate.queryForList(sql, clientId);
    }

    /**
     * Inregistreaza plata unei rezervari. Suma este calculata in baza de date, nu primita din browser,
     * iar rezervarea trebuie sa apartina clientului si sa nu fie deja platita.
     */
    public boolean platesteRezervarea(int rezervareId, int clientId) {
        String sql = "INSERT INTO Plati (RezervareID, SumaPlata, Metoda) " +
                "SELECT R.RezervareID, R.NrBilete * S.Pret, 'Card' " +
                "FROM Rezervari R " +
                "JOIN Showuri S ON R.ShowID = S.ShowID " +
                "WHERE R.RezervareID = ? AND R.ClientID = ?";
        try {
            return jdbcTemplate.update(sql, rezervareId, clientId) == 1;
        } catch (DuplicateKeyException e) {
            return false; // rezervarea este deja platita
        }
    }
}
