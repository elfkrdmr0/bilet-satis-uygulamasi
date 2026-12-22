import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VeritabaniServisi {

    public Kullanici girisYap(String kullaniciAdi, String sifre) throws SQLException {
        String sql = "SELECT id, kullanici_adi, sifre, rol, ad, soyad, email, telefon, dogum_yili, egitim_kurumu "
                + "FROM kullanicilar WHERE kullanici_adi = ? AND sifre = ?";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kullaniciAdi);
            ps.setString(2, sifre);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                int id = rs.getInt("id");
                String kAdi = rs.getString("kullanici_adi");
                String dbSifre = rs.getString("sifre");
                String rol = rs.getString("rol");
                String ad = rs.getString("ad");
                String soyad = rs.getString("soyad");
                String email = rs.getString("email");
                String telefon = rs.getString("telefon");

                Kullanici kullanici;
                if ("ADMIN".equals(rol) || "ADMİN".equals(rol)) {
                    kullanici = new Admin(id, kAdi, dbSifre, ad, soyad, email, telefon);
                } else {
                    int dogumYili = rs.getInt("dogum_yili");
                    String egitimKurumu = rs.getString("egitim_kurumu");
                    kullanici = new Yolcu(id, kAdi, dbSifre, ad, soyad, email, telefon, dogumYili, egitimKurumu);
                }

                return kullanici.girisKontrol(kullaniciAdi, sifre) ? kullanici : null;
            }
        }
    }

    public void yolcuKayitOl(String kullaniciAdi, String sifre, String ad, String soyad,
                             String email, String telefon, int dogumYili,
                             String egitimKurumu) throws SQLException {
        String sql = "INSERT INTO kullanicilar "
                + "(kullanici_adi, sifre, rol, ad, soyad, email, telefon, dogum_yili, egitim_kurumu) "
                + "VALUES (?, ?, 'YOLCU', ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kullaniciAdi);
            ps.setString(2, sifre);
            ps.setString(3, ad);
            ps.setString(4, soyad);
            ps.setString(5, email);
            ps.setString(6, telefon);
            ps.setInt(7, dogumYili);
            ps.setString(8, egitimKurumu);
            ps.executeUpdate();
        }
    }

    public List<Sehir> sehirleriGetir() throws SQLException {
        List<Sehir> liste = new ArrayList<>();
        String sql = "SELECT plaka, ad, enlem, boylam, havalimani_var, tren_var FROM sehirler ORDER BY ad ASC";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Sehir(
                        rs.getInt("plaka"),
                        rs.getString("ad"),
                        rs.getDouble("enlem"),
                        rs.getDouble("boylam"),
                        rs.getBoolean("havalimani_var"),
                        rs.getBoolean("tren_var")
                ));
            }
        }
        return liste;
    }

    public Sehir sehirBul(List<Sehir> sehirler, String aranan) {
        if (aranan == null) {
            return null;
        }
        String hedef = normallestir(aranan);
        for (Sehir sehir : sehirler) {
            if (normallestir(sehir.getAd()).equals(hedef)) {
                return sehir;
            }
        }
        return null;
    }

    private String normallestir(String metin) {
        return metin.trim()
                .replace("İ", "i")
                .replace("I", "i")
                .replace("ı", "i")
                .replace("Ş", "s").replace("ş", "s")
                .replace("Ğ", "g").replace("ğ", "g")
                .replace("Ü", "u").replace("ü", "u")
                .replace("Ö", "o").replace("ö", "o")
                .replace("Ç", "c").replace("ç", "c")
                .toLowerCase(Locale.ROOT);
    }

    public double kmBasiUcretGetir() throws SQLException {
        String sql = "SELECT deger FROM ayarlar WHERE anahtar = 'km_basi_ucret'";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("deger");
            }
        }
        return 1.0;
    }

    public void kmBasiUcretGuncelle(double yeniUcret) throws SQLException {
        String ayarSql = "INSERT INTO ayarlar (anahtar, deger) VALUES ('km_basi_ucret', ?) "
                + "ON DUPLICATE KEY UPDATE deger = ?";
        String seferSql = "UPDATE seferler sf "
                + "JOIN ("
                + "  SELECT s1.ad AS nereden, s2.ad AS nereye, "
                + "  LEAST(1.0, POW(SIN(RADIANS(s2.enlem - s1.enlem) / 2), 2) "
                + "    + COS(RADIANS(s1.enlem)) * COS(RADIANS(s2.enlem)) "
                + "    * POW(SIN(RADIANS(s2.boylam - s1.boylam) / 2), 2)) AS a "
                + "  FROM sehirler s1 CROSS JOIN sehirler s2 WHERE s1.plaka <> s2.plaka"
                + ") d ON sf.nereden = d.nereden AND sf.nereye = d.nereye "
                + "SET sf.taban_fiyat = ROUND("
                + "  ROUND(6371.0 * 2 * ATAN2(SQRT(d.a), SQRT(1 - d.a)), 1) "
                + "  * ? "
                + "  * CASE sf.tasit_turu WHEN 'TREN' THEN 0.80 WHEN 'UCAK' THEN 3.00 ELSE 1.00 END, 2)";

        try (Connection conn = DBBaglanti.baglan()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psAyar = conn.prepareStatement(ayarSql);
                 PreparedStatement psSefer = conn.prepareStatement(seferSql)) {
                psAyar.setDouble(1, yeniUcret);
                psAyar.setDouble(2, yeniUcret);
                psAyar.executeUpdate();

                psSefer.setDouble(1, yeniUcret);
                psSefer.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Sefer> seferleriGetirLimitli(String tasitTuru, int limit) throws SQLException {
        List<Sefer> liste = new ArrayList<>();
        boolean tumu = "TUMU".equals(tasitTuru);
        String sql = tumu
                ? "SELECT id, tasit_turu, nereden, nereye, sefer_gunu, sefer_saati, taban_fiyat FROM seferler ORDER BY id DESC LIMIT ?"
                : "SELECT id, tasit_turu, nereden, nereye, sefer_gunu, sefer_saati, taban_fiyat FROM seferler WHERE tasit_turu = ? ORDER BY id DESC LIMIT ?";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (tumu) {
                ps.setInt(1, limit);
            } else {
                ps.setString(1, tasitTuru);
                ps.setInt(2, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(satirdanSefer(rs));
                }
            }
        }
        return liste;
    }

    public List<Sefer> seferAra(String tasitTuru, String nereden, String nereye,
                                String seferGunu) throws SQLException {
        List<Sefer> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, tasit_turu, nereden, nereye, sefer_gunu, sefer_saati, taban_fiyat "
                + "FROM seferler WHERE nereden = ? AND nereye = ?");
        if (!"TUMU".equals(tasitTuru)) {
            sql.append(" AND tasit_turu = ?");
        }
        if (seferGunu != null && !seferGunu.trim().isEmpty()) {
            sql.append(" AND sefer_gunu = ?");
        }
        sql.append(" ORDER BY sefer_gunu ASC, sefer_saati ASC LIMIT 100");

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, nereden);
            ps.setString(i++, nereye);
            if (!"TUMU".equals(tasitTuru)) {
                ps.setString(i++, tasitTuru);
            }
            if (seferGunu != null && !seferGunu.trim().isEmpty()) {
                ps.setString(i++, seferGunu.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(satirdanSefer(rs));
                }
            }
        }
        return liste;
    }

    private Sefer satirdanSefer(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tur = rs.getString("tasit_turu");
        String nereden = rs.getString("nereden");
        String nereye = rs.getString("nereye");
        String gun = rs.getString("sefer_gunu");
        String saat = rs.getString("sefer_saati");
        double fiyat = rs.getDouble("taban_fiyat");

        switch (tur) {
            case "TREN":
                return new TrenSeferi(id, nereden, nereye, gun, saat, fiyat);
            case "UCAK":
                return new UcakSeferi(id, nereden, nereye, gun, saat, fiyat);
            default:
                return new OtobusSeferi(id, nereden, nereye, gun, saat, fiyat);
        }
    }

    public void seferEkle(String tasitTuru, String nereden, String nereye,
                          String seferGunu, String seferSaati, double tabanFiyat) throws SQLException {
        String duzenliSaat = seferSaati.trim().length() == 5 ? seferSaati.trim() + ":00" : seferSaati.trim();
        String sql = "INSERT INTO seferler (tasit_turu, nereden, nereye, sefer_gunu, sefer_saati, taban_fiyat) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tasitTuru);
            ps.setString(2, nereden);
            ps.setString(3, nereye);
            ps.setString(4, seferGunu.trim());
            ps.setString(5, duzenliSaat);
            ps.setDouble(6, tabanFiyat);
            ps.executeUpdate();
        }
    }

    public void seferGuncelle(int seferId, String yeniGun, String yeniSaat,
                              double yeniFiyat) throws SQLException {
        String duzenliSaat = yeniSaat.trim().length() == 5 ? yeniSaat.trim() + ":00" : yeniSaat.trim();
        String sql = "UPDATE seferler SET sefer_gunu = ?, sefer_saati = ?, taban_fiyat = ? WHERE id = ?";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yeniGun.trim());
            ps.setString(2, duzenliSaat);
            ps.setDouble(3, yeniFiyat);
            ps.setInt(4, seferId);
            ps.executeUpdate();
        }
    }

    public Bilet biletOlustur(int kullaniciId, int seferId, String yolcuAd,
                              String yolcuSoyad, String yolcuDurumu, double tabanFiyat) {
        Bilet bilet;
        switch (yolcuDurumu) {
            case "OGRENCI":
                bilet = new OgrenciBilet(0, kullaniciId, seferId, yolcuAd, yolcuSoyad, 0.0, false);
                break;
            case "YASLI_65_USTU":
                bilet = new Yasli65UstuBilet(0, kullaniciId, seferId, yolcuAd, yolcuSoyad, 0.0, false);
                break;
            case "BEBEK_0_3":
                bilet = new Bebek03Bilet(0, kullaniciId, seferId, yolcuAd, yolcuSoyad, 0.0, false);
                break;
            default:
                bilet = new YetiskinBilet(0, kullaniciId, seferId, yolcuAd, yolcuSoyad, 0.0, false);
                break;
        }
        double hesaplanan = bilet.fiyatHesapla(tabanFiyat);
        bilet.setOdenenFiyat(hesaplanan);
        return bilet;
    }

    public String biletKaydet(Bilet bilet) throws SQLException {
        String mesaj = bilet.onayla();
        String sql = "INSERT INTO biletler "
                + "(kullanici_id, sefer_id, yolcu_ad, yolcu_soyad, yolcu_durumu, odenen_fiyat, onay_durumu) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bilet.getKullaniciId());
            ps.setInt(2, bilet.getSeferId());
            ps.setString(3, bilet.getYolcuAd());
            ps.setString(4, bilet.getYolcuSoyad());
            ps.setString(5, bilet.getYolcuDurumu());
            ps.setDouble(6, bilet.getOdenenFiyat());
            ps.setBoolean(7, bilet.isOnayDurumu());
            ps.executeUpdate();
        }
        return mesaj;
    }

    public String biletleriKaydet(List<Bilet> biletler) throws SQLException {
        String sql = "INSERT INTO biletler "
                + "(kullanici_id, sefer_id, yolcu_ad, yolcu_soyad, yolcu_durumu, odenen_fiyat, onay_durumu) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        double toplam = 0.0;

        try (Connection conn = DBBaglanti.baglan()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Bilet bilet : biletler) {
                    bilet.onayla();
                    ps.setInt(1, bilet.getKullaniciId());
                    ps.setInt(2, bilet.getSeferId());
                    ps.setString(3, bilet.getYolcuAd());
                    ps.setString(4, bilet.getYolcuSoyad());
                    ps.setString(5, bilet.getYolcuDurumu());
                    ps.setDouble(6, bilet.getOdenenFiyat());
                    ps.setBoolean(7, bilet.isOnayDurumu());
                    ps.addBatch();
                    toplam += bilet.getOdenenFiyat();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return biletler.size() + " adet bilet alındı (Toplam: " + String.format("%.2f TL", toplam) + ")";
    }

    public String egitimKurumuGetir(int kullaniciId) throws SQLException {
        String sql = "SELECT egitim_kurumu FROM kullanicilar WHERE id = ?";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String kurum = rs.getString("egitim_kurumu");
                    return kurum == null ? "" : kurum.trim();
                }
            }
        }
        return "";
    }

    public List<String[]> kullaniciBiletleriniGetir(int kullaniciId) throws SQLException {
        List<String[]> satirlar = new ArrayList<>();
        String sql = "SELECT b.id, s.tasit_turu, s.nereden, s.nereye, s.sefer_gunu, s.sefer_saati, "
                + "b.yolcu_ad, b.yolcu_soyad, b.yolcu_durumu, b.odenen_fiyat, b.onay_durumu "
                + "FROM biletler b "
                + "INNER JOIN seferler s ON b.sefer_id = s.id "
                + "WHERE b.kullanici_id = ? "
                + "ORDER BY b.id DESC";

        try (Connection conn = DBBaglanti.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String onay = rs.getBoolean("onay_durumu") ? "Onaylandi" : "Bekliyor";
                    satirlar.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("tasit_turu"),
                            rs.getString("nereden") + " -> " + rs.getString("nereye"),
                            rs.getString("sefer_gunu"),
                            rs.getString("sefer_saati"),
                            rs.getString("yolcu_ad") + " " + rs.getString("yolcu_soyad"),
                            durumEtiketi(rs.getString("yolcu_durumu")),
                            String.format("%.2f TL", rs.getDouble("odenen_fiyat")),
                            onay
                    });
                }
            }
        }
        return satirlar;
    }

    private String durumEtiketi(String durum) {
        switch (durum) {
            case "YETISKIN":
                return "Yetiskin";
            case "OGRENCI":
                return "Ogrenci";
            case "YASLI_65_USTU":
                return "65 Yas Ustu";
            case "BEBEK_0_3":
                return "0-3 Yas";
            default:
                return durum;
        }
    }
}