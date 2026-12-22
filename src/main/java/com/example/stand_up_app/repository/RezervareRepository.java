package com.example.stand_up_app.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
     * @return id-ul rezervarii sau Optional gol daca numarul cerut este invalid ori nu mai sunt destule bilete
     */
    @Transactional
    public Optional<Integer> creeazaRezervare(int clientId, int showId, int nrBilete) {
        if (nrBilete <= 0) {
            return Optional.empty();
        }

        String sqlUpdate = "UPDATE Showuri SET NrBilete = NrBilete - ? WHERE ShowID = ? AND NrBilete >= ?";
        int randuriModificate = jdbcTemplate.update(sqlUpdate, nrBilete, showId, nrBilete);
        if (randuriModificate == 0) {
            return Optional.empty();
        }

        String sqlInsert = "INSERT INTO Rezervari (ClientID, ShowID, NrBilete) VALUES (?, ?, ?)";
        KeyHolder idGenerat = new GeneratedKeyHolder();
        jdbcTemplate.update(conexiune -> {
            PreparedStatement ps = conexiune.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, clientId);
            ps.setInt(2, showId);
            ps.setInt(3, nrBilete);
            return ps;
        }, idGenerat);
        return Optional.of(idGenerat.getKey().intValue());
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
