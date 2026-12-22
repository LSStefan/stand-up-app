-- Orice cont nou este CLIENT; rolul nu se poate alege la inregistrare
ALTER TABLE Clienti
    ADD COLUMN Rol VARCHAR(20) NOT NULL DEFAULT 'CLIENT',
    ADD CONSTRAINT chk_client_rol CHECK (Rol IN ('CLIENT', 'ADMIN'));
