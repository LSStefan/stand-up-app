CREATE TABLE Clienti (
    ClientID INT AUTO_INCREMENT PRIMARY KEY,
    Nume     VARCHAR(100) NOT NULL,
    Prenume  VARCHAR(100) NOT NULL,
    Email    VARCHAR(255) NOT NULL UNIQUE,
    Telefon  VARCHAR(20),
    Username VARCHAR(50)  NOT NULL UNIQUE,
    Parola   VARCHAR(100) NOT NULL
);

CREATE TABLE Comedianti (
    ComediantID INT AUTO_INCREMENT PRIMARY KEY,
    Nume        VARCHAR(100) NOT NULL,
    Prenume     VARCHAR(100) NOT NULL,
    NumeScena   VARCHAR(100) NOT NULL,
    Stil        VARCHAR(100),
    ImagineUrl  VARCHAR(1000),
    Descriere   TEXT
);

CREATE TABLE Showuri (
    ShowID     INT AUTO_INCREMENT PRIMARY KEY,
    Titlu      VARCHAR(200) NOT NULL,
    Data       DATE         NOT NULL,
    NrBilete   INT          NOT NULL,
    Pret       INT          NOT NULL,
    ImagineUrl VARCHAR(1000),
    CONSTRAINT chk_show_bilete CHECK (NrBilete >= 0),
    CONSTRAINT chk_show_pret CHECK (Pret >= 0)
);

CREATE TABLE Comediant_Show (
    ComediantID INT NOT NULL,
    ShowID      INT NOT NULL,
    PRIMARY KEY (ComediantID, ShowID),
    CONSTRAINT fk_cs_comediant FOREIGN KEY (ComediantID) REFERENCES Comedianti (ComediantID) ON DELETE CASCADE,
    CONSTRAINT fk_cs_show FOREIGN KEY (ShowID) REFERENCES Showuri (ShowID) ON DELETE CASCADE
);

CREATE TABLE Rezervari (
    RezervareID   INT AUTO_INCREMENT PRIMARY KEY,
    ClientID      INT      NOT NULL,
    ShowID        INT      NOT NULL,
    NrBilete      INT      NOT NULL,
    DataRezervare DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rezervare_bilete CHECK (NrBilete > 0),
    CONSTRAINT fk_rez_client FOREIGN KEY (ClientID) REFERENCES Clienti (ClientID),
    CONSTRAINT fk_rez_show FOREIGN KEY (ShowID) REFERENCES Showuri (ShowID)
);

-- UNIQUE: o rezervare se plateste o singura data
CREATE TABLE Plati (
    PlataID     INT AUTO_INCREMENT PRIMARY KEY,
    RezervareID INT            NOT NULL UNIQUE,
    SumaPlata   DECIMAL(10, 2) NOT NULL,
    Metoda      VARCHAR(30)    NOT NULL,
    CONSTRAINT fk_plata_rezervare FOREIGN KEY (RezervareID) REFERENCES Rezervari (RezervareID)
);
