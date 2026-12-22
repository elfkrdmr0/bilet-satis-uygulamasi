CREATE DATABASE IF NOT EXISTS bilet_sistemi;
USE bilet_sistemi;

CREATE TABLE kullanicilar(
    id INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_adi VARCHAR(50) NOT NULL UNIQUE,
    sifre VARCHAR(50) NOT NULL,
    rol VARCHAR(10) NOT NULL,
    ad VARCHAR(50),
    soyad VARCHAR(50),
    email VARCHAR(100) NOT NULL UNIQUE,
    telefon VARCHAR(15) NOT NULL,
    dogum_yili INT,
    egitim_kurumu VARCHAR(100));

INSERT INTO kullanicilar (kullanici_adi, sifre, rol, ad, soyad, email, telefon)
VALUES ('admin0', '1234', 'ADMİN', 'Sistem', 'Yoneticisi', 'admin0@example.com', '0000000000');

SELECT * FROM kullanicilar;

USE bilet_sistemi;

CREATE TABLE seferler (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tasit_turu VARCHAR(10) NOT NULL,
    nereden VARCHAR(50) NOT NULL,
    nereye VARCHAR(50) NOT NULL,
    sefer_gunu DATE NOT NULL,
    sefer_saati TIME NOT NULL,
    taban_fiyat DECIMAL(10, 2) NOT NULL
);

INSERT INTO seferler (tasit_turu, nereden, nereye, sefer_gunu, sefer_saati, taban_fiyat)
VALUES
('OTOBUS', 'Bolu', 'Istanbul', '2026-12-25', '10:30:00', 500.00),
('TREN', 'Ankara', 'Eskisehir', '2026-12-26', '14:00:00', 350.00),
('UCAK', 'Istanbul', 'Izmir', '2026-12-27', '18:45:00', 1800.00);

CREATE TABLE biletler (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_id INT NOT NULL,
    sefer_id INT NOT NULL,
    yolcu_ad VARCHAR(50) NOT NULL,
    yolcu_soyad VARCHAR(50) NOT NULL,
    yolcu_durumu VARCHAR(20) NOT NULL,
    odenen_fiyat DECIMAL(10, 2) NOT NULL,
    onay_durumu BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id),
    FOREIGN KEY (sefer_id) REFERENCES seferler(id)
);

SELECT * FROM seferler;
SELECT * FROM biletler;