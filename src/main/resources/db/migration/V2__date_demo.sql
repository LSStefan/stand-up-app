-- Date fictive, doar pentru demonstratie
INSERT INTO Comedianti (ComediantID, Nume, Prenume, NumeScena, Stil, Descriere) VALUES
    (1, 'Exemplu', 'Ana', 'Ana Demo', 'Observational', 'Artist fictiv pentru demonstratie.'),
    (2, 'Exemplu', 'Radu', 'Radu Test', 'Improvizatie', 'Artist fictiv pentru demonstratie.');

INSERT INTO Showuri (ShowID, Titlu, Data, NrBilete, Pret) VALUES
    (1, 'Seara de probe', '2027-06-10', 50, 60),
    (2, 'Ultimul bilet', '2027-06-17', 1, 80);

INSERT INTO Comediant_Show (ComediantID, ShowID) VALUES (1, 1), (2, 1), (2, 2);
