package com.example.stand_up_app.repository;

import com.example.stand_up_app.model.Show;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


/**
 * Repository responsabil pentru managementul evenimentelor (spectacolelor).
 * Realizeaza operatiuni de salvare, stergere si listare a show-urilor,
 * facilitand organizarea acestora in functie de data si disponibilitate.
 * * @author Stefanita Lican
 * @version 10 Ianuarie 2026
 */

@Repository
public class ShowRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SELECT_SHOW = "SELECT S.*, " +
            "(SELECT GROUP_CONCAT(A.NumeScena SEPARATOR ', ') " +
            " FROM Comedianti A " +
            " JOIN Comediant_Show CS ON A.ComediantID = CS.ComediantID " +
            " WHERE CS.ShowID = S.ShowID) AS NumeArtisti " +
            "FROM Showuri S";

    private static final RowMapper<Show> SHOW_MAPPER = (rs, rowNum) -> {
        Show s = new Show();
        s.setShowID(rs.getInt("ShowID"));
        s.setTitlu(rs.getString("Titlu"));
        s.setData(rs.getDate("Data"));
        s.setNrBilete(rs.getInt("NrBilete"));
        s.setPret(rs.getInt("Pret"));
        s.setImagineUrl(rs.getString("ImagineUrl"));

        String artisti = rs.getString("NumeArtisti");
        s.setNumeArtisti(artisti != null ? artisti : "Line-up în curs de confirmare");
        return s;
    };

    public List<Show> findAll() {
        try {
            return jdbcTemplate.query(SELECT_SHOW, SHOW_MAPPER);
        } catch (Exception e) {
            System.err.println("EROARE la findAll: " + e.getMessage());
            return List.of();
        }
    }

    public Optional<Show> findById(int id) {
        return jdbcTemplate.query(SELECT_SHOW + " WHERE S.ShowID = ?", SHOW_MAPPER, id).stream().findFirst();
    }

    public int save(Show s) {
        String sql = "INSERT INTO Showuri (Titlu, Data, NrBilete, Pret, ImagineUrl) VALUES (?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                s.getTitlu(),
                s.getData(),
                s.getNrBilete(),
                s.getPret(),
                s.getImagineUrl() // <--- Noua valoare trimisă către DB
        );
    }

    public void updateImagine(int id, String imagineUrl) {
        jdbcTemplate.update("UPDATE Showuri SET ImagineUrl = ? WHERE ShowID = ?", imagineUrl, id);
    }

    public void deleteById(Integer id) {
        String sqlPlati = "DELETE FROM Plati WHERE RezervareID IN (SELECT RezervareID FROM Rezervari WHERE ShowID = ?)";
        jdbcTemplate.update(sqlPlati, id);

        String sqlRezervari = "DELETE FROM Rezervari WHERE ShowID = ?";
        jdbcTemplate.update(sqlRezervari, id);

        // Sterge showul
        String sqlShow = "DELETE FROM Showuri WHERE ShowID = ?";
        jdbcTemplate.update(sqlShow, id);
    }


}