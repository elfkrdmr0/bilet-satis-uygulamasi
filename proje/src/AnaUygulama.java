import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AnaUygulama extends JFrame {
    private static final Color KIRMIZI = new Color(210, 59, 56);
    private static final Color KIRMIZI_KOYU = new Color(180, 44, 41);
    private static final Color YESIL = new Color(15, 157, 118);
    private static final Color YESIL_KOYU = new Color(12, 130, 97);
    private static final Color ARKA_PLAN = new Color(245, 246, 248);
    private static final Color KUTU_BG = new Color(246, 247, 249);
    private static final Color BEYAZ = Color.WHITE;
    private static final Color KENAR = new Color(222, 226, 232);
    private static final Color YAZI = new Color(33, 37, 41);
    private static final Color GRI_YAZI = new Color(108, 117, 125);
    private static final Font ANA_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private final VeritabaniServisi servis = new VeritabaniServisi();

    public AnaUygulama() {
        setTitle("Bilet Rezervasyon Sistemi");
        setSize(1060, 700);
        setMinimumSize(new Dimension(920, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        girisEkraniGoster();
        setVisible(true);
    }

    private JPanel ustBarOlustur(JComponent sagIcerik) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(KIRMIZI);
        bar.setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel logo = new JLabel("bilet sistemi");
        logo.setForeground(BEYAZ);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        bar.add(logo, BorderLayout.WEST);

        if (sagIcerik != null) {
            bar.add(sagIcerik, BorderLayout.EAST);
        }
        return bar;
    }

    private void girisEkraniGoster() {
        JPanel ana = new JPanel(new BorderLayout());
        ana.setBackground(ARKA_PLAN);
        ana.add(ustBarOlustur(null), BorderLayout.NORTH);

        JPanel orta = new JPanel(new GridBagLayout());
        orta.setBackground(ARKA_PLAN);

        RoundedPanel kart = new RoundedPanel(new GridBagLayout(), BEYAZ, KENAR, 18);
        kart.setBorder(new EmptyBorder(28, 34, 28, 34));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel baslik = new JLabel("Giriş Yap");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        baslik.setForeground(YAZI);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        kart.add(baslik, gbc);

        gbc.gridwidth = 1;
        JTextField txtKullaniciAdi = new JTextField(20);
        JPasswordField txtSifre = new JPasswordField(20);
        txtKullaniciAdi.setFont(ANA_FONT);
        txtSifre.setFont(ANA_FONT);
        txtKullaniciAdi.setPreferredSize(new Dimension(220, 34));
        txtSifre.setPreferredSize(new Dimension(220, 34));

        gbc.gridx = 0; gbc.gridy = 1;
        kart.add(new JLabel("Kullanıcı Adı:"), gbc);
        gbc.gridx = 1;
        kart.add(txtKullaniciAdi, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        kart.add(new JLabel("Şifre:"), gbc);
        gbc.gridx = 1;
        kart.add(txtSifre, gbc);

        RoundedButton btnGiris = new RoundedButton("Giriş Yap", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 12);
        RoundedButton btnKayit = new RoundedButton("Kayıt Ol", BEYAZ, KUTU_BG, YAZI, KENAR, 12);
        btnGiris.setPreferredSize(new Dimension(120, 36));
        btnKayit.setPreferredSize(new Dimension(120, 36));

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        butonlar.setOpaque(false);
        butonlar.add(btnGiris);
        butonlar.add(btnKayit);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        kart.add(butonlar, gbc);

        btnGiris.addActionListener(e -> {
            String kAdi = txtKullaniciAdi.getText().trim();
            String sifre = new String(txtSifre.getPassword());
            if (kAdi.isEmpty() || sifre.isEmpty()) {
                uyari("Kullanıcı adı ve şifre boş bırakılamaz.");
                return;
            }
            try {
                Kullanici kullanici = servis.girisYap(kAdi, sifre);
                if (kullanici == null) {
                    uyari("Kullanıcı adı veya şifre hatalı.");
                    return;
                }
                if (kullanici instanceof Admin) {
                    adminPaneliGoster(kullanici);
                } else {
                    yolcuPaneliGoster(kullanici);
                }
            } catch (SQLException ex) {
                hata("Veritabanı hatası: " + ex.getMessage());
            }
        });

        btnKayit.addActionListener(e -> kayitEkraniGoster());

        orta.add(kart);
        ana.add(orta, BorderLayout.CENTER);
        setContentPane(ana);
        getRootPane().setDefaultButton(btnGiris);
        revalidate();
        repaint();
    }

    private void kayitEkraniGoster() {
        JPanel ana = new JPanel(new BorderLayout());
        ana.setBackground(ARKA_PLAN);
        ana.add(ustBarOlustur(null), BorderLayout.NORTH);

        JPanel orta = new JPanel(new GridBagLayout());
        orta.setBackground(ARKA_PLAN);

        RoundedPanel kart = new RoundedPanel(new GridBagLayout(), BEYAZ, KENAR, 18);
        kart.setBorder(new EmptyBorder(22, 32, 22, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel baslik = new JLabel("Yolcu Kayıt");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        baslik.setForeground(YAZI);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        kart.add(baslik, gbc);
        gbc.gridwidth = 1;

        JTextField txtKullaniciAdi = new JTextField(20);
        JPasswordField txtSifre = new JPasswordField(20);
        JTextField txtAd = new JTextField(20);
        JTextField txtSoyad = new JTextField(20);
        JTextField txtTelefon = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JTextField txtDogumYili = new JTextField(20);
        JTextField txtEgitim = new JTextField(20);

        String[] etiketler = {
                "Kullanıcı Adı:", "Şifre:", "Ad:", "Soyad:",
                "Telefon:", "E-posta:", "Doğum Yılı:", "Eğitim Kurumu:"
        };
        JComponent[] alanlar = {
                txtKullaniciAdi, txtSifre, txtAd, txtSoyad,
                txtTelefon, txtEmail, txtDogumYili, txtEgitim
        };

        for (int i = 0; i < etiketler.length; i++) {
            alanlar[i].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 0; gbc.gridy = i + 1;
            kart.add(new JLabel(etiketler[i]), gbc);
            gbc.gridx = 1;
            kart.add(alanlar[i], gbc);
        }

        RoundedButton btnKaydet = new RoundedButton("Kaydı Tamamla", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 12);
        RoundedButton btnGeri = new RoundedButton("Girişe Dön", BEYAZ, KUTU_BG, YAZI, KENAR, 12);
        btnKaydet.setPreferredSize(new Dimension(140, 36));
        btnGeri.setPreferredSize(new Dimension(120, 36));

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        butonlar.setOpaque(false);
        butonlar.add(btnKaydet);
        butonlar.add(btnGeri);
        gbc.gridx = 0; gbc.gridy = etiketler.length + 1; gbc.gridwidth = 2;
        kart.add(butonlar, gbc);

        btnKaydet.addActionListener(e -> {
            String kAdi = txtKullaniciAdi.getText().trim();
            String sifre = new String(txtSifre.getPassword());
            String ad = txtAd.getText().trim();
            String soyad = txtSoyad.getText().trim();
            String tel = txtTelefon.getText().trim();
            String email = txtEmail.getText().trim();
            String yilStr = txtDogumYili.getText().trim();
            String egitim = txtEgitim.getText().trim();

            if (kAdi.isEmpty() || sifre.isEmpty() || ad.isEmpty() || soyad.isEmpty()
                    || tel.isEmpty() || email.isEmpty() || yilStr.isEmpty()) {
                uyari("Eğitim kurumu dışındaki tüm alanlar doldurulmalıdır.");
                return;
            }

            int dogumYili;
            try {
                dogumYili = Integer.parseInt(yilStr);
                int buYil = LocalDate.now().getYear();
                if (dogumYili < 1900 || dogumYili > buYil) {
                    uyari("Geçerli bir doğum yılı girin (1900-" + buYil + ").");
                    return;
                }
            } catch (NumberFormatException ex) {
                uyari("Doğum yılı sayısal olmalıdır.");
                return;
            }

            try {
                servis.yolcuKayitOl(kAdi, sifre, ad, soyad, email, tel, dogumYili, egitim);
                bilgi("Kayıt başarılı! Giriş yapabilirsiniz.");
                girisEkraniGoster();
            } catch (SQLException ex) {
                hata("Kayıt yapılamadı (kullanıcı adı veya e-posta kullanılıyor olabilir):\n" + ex.getMessage());
            }
        });

        btnGeri.addActionListener(e -> girisEkraniGoster());

        orta.add(kart);
        ana.add(orta, BorderLayout.CENTER);
        setContentPane(ana);
        getRootPane().setDefaultButton(btnKaydet);
        revalidate();
        repaint();
    }

    private void adminPaneliGoster(Kullanici admin) {
        JPanel ana = new JPanel(new BorderLayout());
        ana.setBackground(ARKA_PLAN);

        double[] kmUcret = {1.0};
        List<Sehir> sehirler = new ArrayList<>();
        List<Sefer> mevcutSeferler = new ArrayList<>();

        try {
            kmUcret[0] = servis.kmBasiUcretGetir();
            sehirler.addAll(servis.sehirleriGetir());
        } catch (SQLException ex) {
            hata("Başlangıç verileri alınamadı: " + ex.getMessage());
        }

        JPanel ustSag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ustSag.setOpaque(false);
        JLabel lblAdmin = new JLabel("Admin: " + admin.getAd() + " " + admin.getSoyad());
        lblAdmin.setForeground(BEYAZ);
        lblAdmin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        RoundedButton btnCikis = new RoundedButton("Çıkış Yap", KIRMIZI_KOYU, new Color(150, 35, 32), BEYAZ, new Color(240, 140, 138), 16);
        btnCikis.setPreferredSize(new Dimension(100, 32));
        btnCikis.addActionListener(e -> girisEkraniGoster());
        ustSag.add(lblAdmin);
        ustSag.add(btnCikis);
        ana.add(ustBarOlustur(ustSag), BorderLayout.NORTH);

        JPanel icerik = new JPanel(new BorderLayout(12, 12));
        icerik.setBackground(ARKA_PLAN);
        icerik.setBorder(new EmptyBorder(14, 22, 14, 22));

        RoundedPanel kmKart = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 8), BEYAZ, KENAR, 14);
        JLabel lblKmBaslik = new JLabel("KM Başı Ücret (TL):");
        lblKmBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextField txtKmUcret = new JTextField(String.format(Locale.US, "%.2f", kmUcret[0]), 7);
        txtKmUcret.setPreferredSize(new Dimension(80, 30));
        RoundedButton btnKmGuncelle = new RoundedButton("KM Ücretini Güncelle", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 10);
        btnKmGuncelle.setPreferredSize(new Dimension(170, 32));
        JLabel lblKmNot = new JLabel("Otobüs: 1.0x  •  Tren: 0.8x  •  Uçak: 3.0x  (güncellemede tüm seferler yenilenir)");
        lblKmNot.setForeground(GRI_YAZI);
        kmKart.add(lblKmBaslik);
        kmKart.add(txtKmUcret);
        kmKart.add(btnKmGuncelle);
        kmKart.add(lblKmNot);

        DefaultTableModel seferModel = new DefaultTableModel(
                new String[]{"ID", "Taşıt", "Nereden", "Nereye", "Gün", "Saat", "Taban Fiyat (TL)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablo = new JTable(seferModel);
        tablo.setRowHeight(26);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tablo);
        scroll.setBorder(BorderFactory.createTitledBorder("Son Eklenen Seferler (200 kayıt)"));
        scroll.getViewport().setBackground(BEYAZ);

        seferTablosuDoldur(seferModel, mevcutSeferler);

        JPanel altPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        altPanel.setOpaque(false);

        RoundedPanel eklePanel = new RoundedPanel(new GridLayout(2, 1, 4, 4), BEYAZ, KENAR, 14);
        eklePanel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel ekleSatir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ekleSatir1.setOpaque(false);
        JLabel ekleBaslik = new JLabel("Yeni Sefer Ekle:");
        ekleBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JComboBox<String> cbTasit = new JComboBox<>(new String[]{"OTOBUS", "TREN", "UCAK"});
        JComboBox<Sehir> cbNereden = new JComboBox<>(sehirler.toArray(new Sehir[0]));
        JComboBox<Sehir> cbNereye = new JComboBox<>(sehirler.toArray(new Sehir[0]));
        sehirSec(cbNereden, sehirler, "Bolu");
        sehirSec(cbNereye, sehirler, "İstanbul");
        SwapButton btnAdminSwap = new SwapButton();
        JLabel lblMesafe = new JLabel("Mesafe: - km");
        lblMesafe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMesafe.setForeground(KIRMIZI);

        ekleSatir1.add(ekleBaslik);
        ekleSatir1.add(new JLabel("Taşıt:"));
        ekleSatir1.add(cbTasit);
        ekleSatir1.add(new JLabel("Nereden:"));
        ekleSatir1.add(cbNereden);
        ekleSatir1.add(btnAdminSwap);
        ekleSatir1.add(new JLabel("Nereye:"));
        ekleSatir1.add(cbNereye);
        ekleSatir1.add(lblMesafe);

        JPanel ekleSatir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ekleSatir2.setOpaque(false);
        JTextField txtGun = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
        JTextField txtSaat = new JTextField("12:00", 6);
        JTextField txtFiyat = new JTextField(8);
        RoundedButton btnSeferEkle = new RoundedButton("Sefer Ekle", YESIL, YESIL_KOYU, BEYAZ, null, 10);
        btnSeferEkle.setPreferredSize(new Dimension(120, 30));

        ekleSatir2.add(new JLabel("Gün (YYYY-AA-GG):"));
        ekleSatir2.add(txtGun);
        ekleSatir2.add(new JLabel("Saat (SS:DD):"));
        ekleSatir2.add(txtSaat);
        ekleSatir2.add(new JLabel("Taban Fiyat (TL):"));
        ekleSatir2.add(txtFiyat);
        ekleSatir2.add(btnSeferEkle);

        eklePanel.add(ekleSatir1);
        eklePanel.add(ekleSatir2);

        Runnable onizlemeGuncelle = () -> {
            Sehir kalkis = (Sehir) cbNereden.getSelectedItem();
            Sehir varis = (Sehir) cbNereye.getSelectedItem();
            String tasit = (String) cbTasit.getSelectedItem();
            if (kalkis == null || varis == null) {
                lblMesafe.setText("Mesafe: - km");
                txtFiyat.setText("");
                return;
            }
            double km = MesafeHesaplayici.hesaplaKm(kalkis, varis);
            double carpan = MesafeHesaplayici.tasitCarpani(tasit);
            double fiyat = MesafeHesaplayici.fiyatHesapla(km, kmUcret[0], tasit);
            String uyariNot = "";
            if ("UCAK".equals(tasit)) {
                if (!kalkis.isHavalimaniVar() || !varis.isHavalimaniVar()) {
                    uyariNot = "  •  Havalimanı eksik!";
                } else if (km < MesafeHesaplayici.MIN_UCAK_KM) {
                    uyariNot = "  •  200 km altı uçak yok!";
                }
            } else if ("TREN".equals(tasit) && (!kalkis.isTrenVar() || !varis.isTrenVar())) {
                uyariNot = "  •  Tren hattı eksik!";
            }
            lblMesafe.setText(String.format(Locale.US, "Mesafe: %.1f km (x%.1f)%s", km, carpan, uyariNot));
            txtFiyat.setText(String.format(Locale.US, "%.2f", fiyat));
        };
        cbTasit.addActionListener(e -> onizlemeGuncelle.run());
        cbNereden.addActionListener(e -> onizlemeGuncelle.run());
        cbNereye.addActionListener(e -> onizlemeGuncelle.run());
        btnAdminSwap.addActionListener(e -> {
            Object a = cbNereden.getSelectedItem();
            Object b = cbNereye.getSelectedItem();
            cbNereden.setSelectedItem(b);
            cbNereye.setSelectedItem(a);
        });
        onizlemeGuncelle.run();

        RoundedPanel guncellePanel = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 8, 8), BEYAZ, KENAR, 14);
        guncellePanel.setBorder(new EmptyBorder(6, 14, 6, 14));
        JLabel guncelleBaslik = new JLabel("Seçili Seferi Güncelle:");
        guncelleBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblSeciliId = new JLabel("-");
        JTextField txtDuzenleGun = new JTextField(10);
        JTextField txtDuzenleSaat = new JTextField(8);
        JTextField txtDuzenleFiyat = new JTextField(8);
        RoundedButton btnSeferGuncelle = new RoundedButton("Güncelle", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 10);
        btnSeferGuncelle.setPreferredSize(new Dimension(110, 30));

        guncellePanel.add(guncelleBaslik);
        guncellePanel.add(new JLabel("ID:"));
        guncellePanel.add(lblSeciliId);
        guncellePanel.add(new JLabel("Gün:"));
        guncellePanel.add(txtDuzenleGun);
        guncellePanel.add(new JLabel("Saat:"));
        guncellePanel.add(txtDuzenleSaat);
        guncellePanel.add(new JLabel("Fiyat (TL):"));
        guncellePanel.add(txtDuzenleFiyat);
        guncellePanel.add(btnSeferGuncelle);

        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int satir = tablo.getSelectedRow();
            if (satir >= 0 && satir < mevcutSeferler.size()) {
                Sefer s = mevcutSeferler.get(satir);
                lblSeciliId.setText(String.valueOf(s.getId()));
                txtDuzenleGun.setText(s.getSeferGunu());
                txtDuzenleSaat.setText(s.getSeferSaati());
                txtDuzenleFiyat.setText(String.format(Locale.US, "%.2f", s.getTabanFiyat()));
            }
        });

        btnKmGuncelle.addActionListener(e -> {
            Double yeniUcret = sayiOku(txtKmUcret.getText());
            if (yeniUcret == null || yeniUcret <= 0) {
                uyari("Geçerli ve sıfırdan büyük bir KM ücreti girin.");
                return;
            }
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            try {
                servis.kmBasiUcretGuncelle(yeniUcret);
                kmUcret[0] = yeniUcret;
                txtKmUcret.setText(String.format(Locale.US, "%.2f", yeniUcret));
                onizlemeGuncelle.run();
                seferTablosuDoldur(seferModel, mevcutSeferler);
                bilgi("KM başı ücret " + String.format(Locale.US, "%.2f TL", yeniUcret)
                        + " olarak güncellendi. Tüm seferler taşıt çarpanına göre yeniden hesaplandı.");
            } catch (SQLException ex) {
                hata("KM ücreti güncellenemedi: " + ex.getMessage());
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        });

        btnSeferEkle.addActionListener(e -> {
            Sehir kalkis = (Sehir) cbNereden.getSelectedItem();
            Sehir varis = (Sehir) cbNereye.getSelectedItem();
            if (kalkis == null || varis == null) {
                uyari("Şehir listesi boş. sehirler tablosunu kontrol edin.");
                return;
            }
            if (kalkis.getAd().equals(varis.getAd())) {
                uyari("Kalkış ve varış şehri aynı olamaz.");
                return;
            }
            String tasit = (String) cbTasit.getSelectedItem();
            double km = MesafeHesaplayici.hesaplaKm(kalkis, varis);
            if ("UCAK".equals(tasit)) {
                if (!kalkis.isHavalimaniVar()) {
                    uyari(kalkis.getAd() + " ilinde aktif havalimanı bulunmuyor.");
                    return;
                }
                if (!varis.isHavalimaniVar()) {
                    uyari(varis.getAd() + " ilinde aktif havalimanı bulunmuyor.");
                    return;
                }
                if (km < MesafeHesaplayici.MIN_UCAK_KM) {
                    uyari("200 km altındaki mesafeler için uçak seferi eklenemez.");
                    return;
                }
            } else if ("TREN".equals(tasit)) {
                if (!kalkis.isTrenVar()) {
                    uyari(kalkis.getAd() + " ilinde tren hattı bulunmuyor.");
                    return;
                }
                if (!varis.isTrenVar()) {
                    uyari(varis.getAd() + " ilinde tren hattı bulunmuyor.");
                    return;
                }
            }
            String gun = txtGun.getText().trim();
            String saat = txtSaat.getText().trim();
            Double fiyat = sayiOku(txtFiyat.getText());
            if (gun.isEmpty() || saat.isEmpty() || fiyat == null || fiyat <= 0) {
                uyari("Gün, saat ve sıfırdan büyük fiyat alanlarını doğru doldurun.");
                return;
            }
            try {
                servis.seferEkle(tasit, kalkis.getAd(), varis.getAd(), gun, saat, fiyat);
                seferTablosuDoldur(seferModel, mevcutSeferler);
                bilgi("Yeni sefer eklendi.");
            } catch (SQLException ex) {
                hata("Sefer eklenemedi (tarih YYYY-AA-GG, saat SS:DD olmalı):\n" + ex.getMessage());
            }
        });

        btnSeferGuncelle.addActionListener(e -> {
            if ("-".equals(lblSeciliId.getText())) {
                uyari("Önce tablodan bir sefer seçin.");
                return;
            }
            int id = Integer.parseInt(lblSeciliId.getText());
            String gun = txtDuzenleGun.getText().trim();
            String saat = txtDuzenleSaat.getText().trim();
            Double fiyat = sayiOku(txtDuzenleFiyat.getText());
            if (gun.isEmpty() || saat.isEmpty() || fiyat == null || fiyat <= 0) {
                uyari("Gün, saat ve sıfırdan büyük fiyat girin.");
                return;
            }
            try {
                servis.seferGuncelle(id, gun, saat, fiyat);
                seferTablosuDoldur(seferModel, mevcutSeferler);
                bilgi("Sefer güncellendi.");
            } catch (SQLException ex) {
                hata("Sefer güncellenemedi:\n" + ex.getMessage());
            }
        });

        altPanel.add(eklePanel);
        altPanel.add(guncellePanel);

        icerik.add(kmKart, BorderLayout.NORTH);
        icerik.add(scroll, BorderLayout.CENTER);
        icerik.add(altPanel, BorderLayout.SOUTH);

        ana.add(icerik, BorderLayout.CENTER);
        setContentPane(ana);
        getRootPane().setDefaultButton(null);
        revalidate();
        repaint();
    }

    private void yolcuPaneliGoster(Kullanici yolcu) {
        JPanel ana = new JPanel(new BorderLayout());
        ana.setBackground(ARKA_PLAN);

        List<Sehir> sehirler = new ArrayList<>();
        try {
            sehirler.addAll(servis.sehirleriGetir());
        } catch (SQLException ex) {
            hata("Şehirler yüklenemedi: " + ex.getMessage());
        }

        CardLayout kartDuzeni = new CardLayout();
        JPanel icerikKartlar = new JPanel(kartDuzeni);
        icerikKartlar.setBackground(ARKA_PLAN);

        RoundedButton btnNavAra = new RoundedButton("Sefer Ara", BEYAZ, KUTU_BG, KIRMIZI, null, 16);
        RoundedButton btnNavBiletler = new RoundedButton("Biletlerim", KIRMIZI_KOYU, new Color(150, 35, 32), BEYAZ, new Color(240, 140, 138), 16);
        RoundedButton btnCikis = new RoundedButton("Çıkış Yap", KIRMIZI_KOYU, new Color(150, 35, 32), BEYAZ, new Color(240, 140, 138), 16);
        btnNavAra.setPreferredSize(new Dimension(105, 32));
        btnNavBiletler.setPreferredSize(new Dimension(105, 32));
        btnCikis.setPreferredSize(new Dimension(100, 32));

        JLabel lblHosgeldin = new JLabel(yolcu.getAd() + " " + yolcu.getSoyad());
        lblHosgeldin.setForeground(BEYAZ);
        lblHosgeldin.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel ustSag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ustSag.setOpaque(false);
        ustSag.add(lblHosgeldin);
        ustSag.add(btnNavAra);
        ustSag.add(btnNavBiletler);
        ustSag.add(btnCikis);
        ana.add(ustBarOlustur(ustSag), BorderLayout.NORTH);

        JPanel aramaEkrani = new JPanel(new BorderLayout());
        aramaEkrani.setBackground(ARKA_PLAN);

        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));

        JPanel pillBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pillBar.setBackground(BEYAZ);
        pillBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, KENAR),
                new EmptyBorder(0, 18, 0, 18)
        ));

        String[] turKodlari = {"TUMU", "OTOBUS", "TREN", "UCAK"};
        String[] turAdlari = {"Tümü", "Otobüs", "Tren", "Uçak"};
        RoundedButton[] pillButonlar = new RoundedButton[turKodlari.length];
        String[] aktifTur = {"TUMU"};

        for (int i = 0; i < turKodlari.length; i++) {
            RoundedButton pill = new RoundedButton(turAdlari[i], BEYAZ, KUTU_BG, YAZI, KENAR, 20);
            pill.setPreferredSize(new Dimension(104, 34));
            pill.setFont(new Font("Segoe UI", Font.BOLD, 13));
            pillButonlar[i] = pill;
            pillBar.add(pill);
        }

        Runnable pillGorunumGuncelle = () -> {
            for (int i = 0; i < turKodlari.length; i++) {
                if (turKodlari[i].equals(aktifTur[0])) {
                    pillButonlar[i].renkAyarla(KIRMIZI, KIRMIZI_KOYU, BEYAZ, KIRMIZI);
                } else {
                    pillButonlar[i].renkAyarla(BEYAZ, KUTU_BG, YAZI, KENAR);
                }
            }
        };
        pillGorunumGuncelle.run();

        JPanel heroBanner = new JPanel(new BorderLayout(0, 12));
        heroBanner.setBackground(KIRMIZI);
        heroBanner.setBorder(new EmptyBorder(18, 24, 24, 24));

        JLabel heroYazi = new JLabel("Türkiye'nin 81 İline Sefer Ara ve Biletini Seç");
        heroYazi.setForeground(BEYAZ);
        heroYazi.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heroBanner.add(heroYazi, BorderLayout.NORTH);

        RoundedPanel aramaKart = new RoundedPanel(new GridBagLayout(), BEYAZ, KENAR, 20);
        aramaKart.setBorder(new EmptyBorder(14, 16, 14, 16));

        JComboBox<Sehir> cbNereden = new JComboBox<>(sehirler.toArray(new Sehir[0]));
        JComboBox<Sehir> cbNereye = new JComboBox<>(sehirler.toArray(new Sehir[0]));
        cbNereden.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbNereye.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sehirSec(cbNereden, sehirler, "Bolu");
        sehirSec(cbNereye, sehirler, "İstanbul");

        SwapButton btnSwap = new SwapButton();
        btnSwap.addActionListener(e -> {
            Object a = cbNereden.getSelectedItem();
            Object b = cbNereye.getSelectedItem();
            cbNereden.setSelectedItem(b);
            cbNereye.setSelectedItem(a);
        });

        JTextField txtTarih = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
        txtTarih.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtTarih.setEnabled(false);

        JCheckBox chkTumTarihler = new JCheckBox("Tarih fark etmez", true);
        chkTumTarihler.setOpaque(false);
        chkTumTarihler.setForeground(GRI_YAZI);
        chkTumTarihler.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkTumTarihler.addActionListener(e -> txtTarih.setEnabled(!chkTumTarihler.isSelected()));

        JPanel tarihIcerik = new JPanel(new BorderLayout(4, 2));
        tarihIcerik.setOpaque(false);
        tarihIcerik.add(txtTarih, BorderLayout.CENTER);
        tarihIcerik.add(chkTumTarihler, BorderLayout.SOUTH);

        RoundedButton btnSeferBul = new RoundedButton("Sefer Bul", YESIL, YESIL_KOYU, BEYAZ, null, 14);
        btnSeferBul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSeferBul.setPreferredSize(new Dimension(130, 58));

        GridBagConstraints sg = new GridBagConstraints();
        sg.gridy = 0;
        sg.fill = GridBagConstraints.BOTH;

        sg.gridx = 0; sg.weightx = 1.0; sg.insets = new Insets(0, 0, 0, 4);
        aramaKart.add(alanKutusuOlustur("Nereden", cbNereden), sg);

        sg.gridx = 1; sg.weightx = 0; sg.fill = GridBagConstraints.NONE; sg.insets = new Insets(0, 2, 0, 2);
        aramaKart.add(btnSwap, sg);

        sg.gridx = 2; sg.weightx = 1.0; sg.fill = GridBagConstraints.BOTH; sg.insets = new Insets(0, 4, 0, 10);
        aramaKart.add(alanKutusuOlustur("Nereye", cbNereye), sg);

        sg.gridx = 3; sg.weightx = 0.75; sg.insets = new Insets(0, 0, 0, 10);
        aramaKart.add(alanKutusuOlustur("Gidiş Tarihi (YYYY-AA-GG)", tarihIcerik), sg);

        sg.gridx = 4; sg.weightx = 0; sg.fill = GridBagConstraints.BOTH; sg.insets = new Insets(0, 0, 0, 0);
        aramaKart.add(btnSeferBul, sg);

        heroBanner.add(aramaKart, BorderLayout.CENTER);

        ustBlok.add(pillBar);
        ustBlok.add(heroBanner);
        aramaEkrani.add(ustBlok, BorderLayout.NORTH);

        JPanel sonucAlani = new JPanel(new BorderLayout(0, 10));
        sonucAlani.setBackground(ARKA_PLAN);
        sonucAlani.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel sonucBaslikBar = new JPanel(new BorderLayout());
        sonucBaslikBar.setOpaque(false);
        JLabel lblSonucBaslik = new JLabel("Mevcut Seferler");
        lblSonucBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSonucBaslik.setForeground(YAZI);

        RoundedButton btnTumunuGoster = new RoundedButton("Tüm Seferleri Göster", BEYAZ, KUTU_BG, YAZI, KENAR, 10);
        btnTumunuGoster.setPreferredSize(new Dimension(165, 32));
        sonucBaslikBar.add(lblSonucBaslik, BorderLayout.WEST);
        sonucBaslikBar.add(btnTumunuGoster, BorderLayout.EAST);

        JPanel kartListesi = new JPanel();
        kartListesi.setLayout(new BoxLayout(kartListesi, BoxLayout.Y_AXIS));
        kartListesi.setBackground(ARKA_PLAN);

        JPanel ustHiza = new JPanel(new BorderLayout());
        ustHiza.setBackground(ARKA_PLAN);
        ustHiza.add(kartListesi, BorderLayout.NORTH);

        JScrollPane sonucScroll = new JScrollPane(ustHiza);
        sonucScroll.setBorder(null);
        sonucScroll.getViewport().setBackground(ARKA_PLAN);
        sonucScroll.getVerticalScrollBar().setUnitIncrement(16);

        sonucAlani.add(sonucBaslikBar, BorderLayout.NORTH);
        sonucAlani.add(sonucScroll, BorderLayout.CENTER);
        aramaEkrani.add(sonucAlani, BorderLayout.CENTER);

        JPanel biletlerimEkrani = new JPanel(new BorderLayout(10, 10));
        biletlerimEkrani.setBackground(ARKA_PLAN);
        biletlerimEkrani.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel biletBaslik = new JPanel(new BorderLayout());
        biletBaslik.setOpaque(false);
        JLabel lblBiletlerBaslik = new JLabel("Satın Aldığım Biletler");
        lblBiletlerBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBiletlerBaslik.setForeground(YAZI);
        RoundedButton btnYenile = new RoundedButton("Yenile", BEYAZ, KUTU_BG, YAZI, KENAR, 10);
        btnYenile.setPreferredSize(new Dimension(95, 32));
        biletBaslik.add(lblBiletlerBaslik, BorderLayout.WEST);
        biletBaslik.add(btnYenile, BorderLayout.EAST);

        DefaultTableModel biletModel = new DefaultTableModel(
                new String[]{"Bilet No", "Taşıt", "Güzergah", "Gün", "Saat", "Yolcu", "Durum", "Fiyat", "Onay"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable biletTablo = new JTable(biletModel);
        biletTablo.setRowHeight(28);
        JScrollPane biletScroll = new JScrollPane(biletTablo);
        biletScroll.getViewport().setBackground(BEYAZ);

        biletlerimEkrani.add(biletBaslik, BorderLayout.NORTH);
        biletlerimEkrani.add(biletScroll, BorderLayout.CENTER);

        Runnable navAraAktif = () -> {
            btnNavAra.renkAyarla(BEYAZ, KUTU_BG, KIRMIZI, BEYAZ);
            btnNavBiletler.renkAyarla(KIRMIZI_KOYU, new Color(150, 35, 32), BEYAZ, new Color(240, 140, 138));
            kartDuzeni.show(icerikKartlar, "ARA");
        };

        Runnable navBiletAktif = () -> {
            btnNavBiletler.renkAyarla(BEYAZ, KUTU_BG, KIRMIZI, BEYAZ);
            btnNavAra.renkAyarla(KIRMIZI_KOYU, new Color(150, 35, 32), BEYAZ, new Color(240, 140, 138));
            biletTablosuDoldur(biletModel, yolcu.getId());
            kartDuzeni.show(icerikKartlar, "BILETLERIM");
        };

        boolean[] rotaFiltreAktif = {false};

        Runnable listeyiYenile = () -> {
            kartListesi.removeAll();
            Sehir secilenKalkis = (Sehir) cbNereden.getSelectedItem();
            Sehir secilenVaris = (Sehir) cbNereye.getSelectedItem();
            String tarihFiltre = chkTumTarihler.isSelected() ? null : txtTarih.getText().trim();

            List<Sefer> eslesen;
            try {
                if (rotaFiltreAktif[0] && secilenKalkis != null && secilenVaris != null) {
                    eslesen = servis.seferAra(aktifTur[0], secilenKalkis.getAd(), secilenVaris.getAd(), tarihFiltre);
                } else {
                    eslesen = servis.seferleriGetirLimitli(aktifTur[0], 50);
                }
            } catch (SQLException ex) {
                hata("Seferler yüklenemedi: " + ex.getMessage());
                return;
            }

            if (rotaFiltreAktif[0] && secilenKalkis != null && secilenVaris != null) {
                lblSonucBaslik.setText(secilenKalkis.getAd() + " → " + secilenVaris.getAd()
                        + " (" + eslesen.size() + " sefer)");
            } else {
                lblSonucBaslik.setText("Mevcut Seferler (" + eslesen.size() + " sefer)");
            }

            if (eslesen.isEmpty()) {
                RoundedPanel bosKart = new RoundedPanel(new BorderLayout(), BEYAZ, KENAR, 14);
                bosKart.setBorder(new EmptyBorder(24, 20, 24, 20));
                String mesaj = uygunBosMesaj(aktifTur[0], secilenKalkis, secilenVaris, rotaFiltreAktif[0]);
                JLabel lblBos = new JLabel("<html><div style='text-align:center;'>" + mesaj + "</div></html>", SwingConstants.CENTER);
                lblBos.setForeground(GRI_YAZI);
                lblBos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                bosKart.add(lblBos, BorderLayout.CENTER);
                bosKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
                kartListesi.add(bosKart);
            } else {
                for (Sefer s : eslesen) {
                    Sehir k = servis.sehirBul(sehirler, s.getNereden());
                    Sehir v = servis.sehirBul(sehirler, s.getNereye());
                    double km = (k != null && v != null) ? MesafeHesaplayici.hesaplaKm(k, v) : -1;

                    JPanel kart = seferKartiOlustur(s, km, () ->
                            biletSatinAlDialog(yolcu, s, km, navBiletAktif)
                    );
                    kartListesi.add(kart);
                    kartListesi.add(Box.createVerticalStrut(10));
                }
                if (!rotaFiltreAktif[0] && eslesen.size() == 50) {
                    RoundedPanel notKart = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 10, 12), BEYAZ, KENAR, 12);
                    JLabel lblFazla = new JLabel("İlk 50 sefer gösteriliyor. İstediğiniz güzergâh için yukarıdan arama yapın.");
                    lblFazla.setForeground(GRI_YAZI);
                    notKart.add(lblFazla);
                    notKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
                    kartListesi.add(notKart);
                }
            }

            kartListesi.revalidate();
            kartListesi.repaint();
        };

        for (int i = 0; i < turKodlari.length; i++) {
            String kod = turKodlari[i];
            pillButonlar[i].addActionListener(e -> {
                aktifTur[0] = kod;
                pillGorunumGuncelle.run();
                listeyiYenile.run();
            });
        }

        btnSeferBul.addActionListener(e -> {
            Sehir kalkis = (Sehir) cbNereden.getSelectedItem();
            Sehir varis = (Sehir) cbNereye.getSelectedItem();
            if (kalkis == null || varis == null) {
                uyari("Şehir listesi boş.");
                return;
            }
            if (kalkis.getAd().equals(varis.getAd())) {
                uyari("Kalkış ve varış şehri aynı olamaz.");
                return;
            }
            if (!chkTumTarihler.isSelected()) {
                try {
                    LocalDate.parse(txtTarih.getText().trim());
                } catch (DateTimeParseException ex) {
                    uyari("Tarihi YYYY-AA-GG formatında girin (örn. 2026-12-25).");
                    return;
                }
            }
            rotaFiltreAktif[0] = true;
            listeyiYenile.run();
        });

        btnTumunuGoster.addActionListener(e -> {
            rotaFiltreAktif[0] = false;
            aktifTur[0] = "TUMU";
            pillGorunumGuncelle.run();
            listeyiYenile.run();
        });

        btnYenile.addActionListener(e -> biletTablosuDoldur(biletModel, yolcu.getId()));
        btnNavAra.addActionListener(e -> navAraAktif.run());
        btnNavBiletler.addActionListener(e -> navBiletAktif.run());
        btnCikis.addActionListener(e -> girisEkraniGoster());

        listeyiYenile.run();
        biletTablosuDoldur(biletModel, yolcu.getId());

        icerikKartlar.add(aramaEkrani, "ARA");
        icerikKartlar.add(biletlerimEkrani, "BILETLERIM");
        ana.add(icerikKartlar, BorderLayout.CENTER);

        setContentPane(ana);
        getRootPane().setDefaultButton(btnSeferBul);
        revalidate();
        repaint();
    }

    private String uygunBosMesaj(String aktifTur, Sehir kalkis, Sehir varis, boolean rotaFiltre) {
        if (rotaFiltre && kalkis != null && varis != null) {
            double km = MesafeHesaplayici.hesaplaKm(kalkis, varis);
            boolean trenUygun = kalkis.isTrenVar() && varis.isTrenVar();
            boolean ucakUygun = kalkis.isHavalimaniVar() && varis.isHavalimaniVar() && km >= MesafeHesaplayici.MIN_UCAK_KM;

            if ("UCAK".equals(aktifTur) && !ucakUygun) {
                String sebep = (!kalkis.isHavalimaniVar() || !varis.isHavalimaniVar())
                        ? "Seçtiğiniz şehirlerden en az birinde aktif havalimanı bulunmuyor."
                        : "Bu iki şehir arası mesafe 200 km'nin altında olduğu için uçak seferi bulunmuyor.";
                return sebep + (trenUygun ? " Otobüs veya tren seçeneklerine bakabilirsiniz." : " Otobüs seçeneklerine bakabilirsiniz.");
            }
            if ("TREN".equals(aktifTur) && !trenUygun) {
                return "Seçtiğiniz şehirlerden en az birinde tren hattı bulunmuyor."
                        + (ucakUygun ? " Otobüs veya uçak seçeneklerine bakabilirsiniz." : " Otobüs seçeneklerine bakabilirsiniz.");
            }
        }
        return "Aradığınız kriterlere uygun sefer bulunamadı. Farklı bir tarih veya güzergâh deneyebilirsiniz.";
    }

    private JPanel alanKutusuOlustur(String etiket, JComponent bilesen) {
        RoundedPanel kutu = new RoundedPanel(new BorderLayout(0, 4), KUTU_BG, KENAR, 12);
        kutu.setBorder(new EmptyBorder(6, 10, 6, 10));
        JLabel lbl = new JLabel(etiket);
        lbl.setForeground(GRI_YAZI);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        kutu.add(lbl, BorderLayout.NORTH);
        kutu.add(bilesen, BorderLayout.CENTER);
        return kutu;
    }

    private JPanel seferKartiOlustur(Sefer sefer, double km, Runnable secAksiyonu) {
        RoundedPanel kart = new RoundedPanel(new BorderLayout(16, 0), BEYAZ, KENAR, 14);
        kart.setBorder(new EmptyBorder(14, 18, 14, 18));
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        sol.setOpaque(false);

        Color rozetRenk = "UCAK".equals(sefer.getTasitTuru())
                ? new Color(54, 107, 196)
                : ("TREN".equals(sefer.getTasitTuru()) ? YESIL : KIRMIZI);
        RoundedPanel rozet = new RoundedPanel(new BorderLayout(), rozetRenk, null, 10);
        rozet.setBorder(new EmptyBorder(6, 12, 6, 12));
        JLabel lblTur = new JLabel(sefer.getTasitAdi());
        lblTur.setForeground(BEYAZ);
        lblTur.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rozet.add(lblTur, BorderLayout.CENTER);

        JPanel bilgiAlani = new JPanel();
        bilgiAlani.setLayout(new BoxLayout(bilgiAlani, BoxLayout.Y_AXIS));
        bilgiAlani.setOpaque(false);

        JLabel lblRota = new JLabel(sefer.getNereden() + "  →  " + sefer.getNereye());
        lblRota.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRota.setForeground(YAZI);

        String mesafeMetni = km >= 0 ? String.format(Locale.US, "  •  %.1f km", km) : "";
        JLabel lblAlt = new JLabel(sefer.getSeferGunu() + "  •  " + kisaSaat(sefer.getSeferSaati()) + mesafeMetni);
        lblAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAlt.setForeground(GRI_YAZI);

        bilgiAlani.add(lblRota);
        bilgiAlani.add(Box.createVerticalStrut(3));
        bilgiAlani.add(lblAlt);

        sol.add(rozet);
        sol.add(bilgiAlani);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        sag.setOpaque(false);

        JLabel lblFiyat = new JLabel(String.format("%.2f TL", sefer.getTabanFiyat()));
        lblFiyat.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblFiyat.setForeground(YAZI);

        RoundedButton btnSec = new RoundedButton("Bilet Seç", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 10);
        btnSec.setPreferredSize(new Dimension(110, 36));
        btnSec.addActionListener(e -> secAksiyonu.run());

        sag.add(lblFiyat);
        sag.add(btnSec);

        kart.add(sol, BorderLayout.CENTER);
        kart.add(sag, BorderLayout.EAST);
        return kart;
    }

    private void biletSatinAlDialog(Kullanici yolcu, Sefer sefer, double km, Runnable basariliAksiyon) {
        JDialog dialog = new JDialog(this, "Bilet Satın Al", true);
        dialog.setSize(720, 660);
        dialog.setMinimumSize(new Dimension(680, 620));
        dialog.setLocationRelativeTo(this);

        String kayitliOkulTemp = "";
        try {
            kayitliOkulTemp = servis.egitimKurumuGetir(yolcu.getId());
        } catch (SQLException ignored) {
        }
        String kayitliOkul = kayitliOkulTemp;

        JPanel ana = new JPanel(new BorderLayout(10, 12));
        ana.setBackground(ARKA_PLAN);
        ana.setBorder(new EmptyBorder(16, 18, 16, 18));

        String kmYazi = km >= 0 ? String.format(Locale.US, "  •  %.1f km", km) : "";
        RoundedPanel ozetKart = new RoundedPanel(new GridLayout(2, 1, 2, 2), BEYAZ, KENAR, 12);
        ozetKart.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lblOzet1 = new JLabel(sefer.getTasitAdi() + "  |  " + sefer.getNereden() + " → " + sefer.getNereye());
        lblOzet1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblOzet2 = new JLabel(sefer.getSeferGunu() + "  " + kisaSaat(sefer.getSeferSaati())
                + kmYazi + String.format("  •  Taban: %.2f TL", sefer.getTabanFiyat()));
        lblOzet2.setForeground(GRI_YAZI);
        ozetKart.add(lblOzet1);
        ozetKart.add(lblOzet2);

        JPanel orta = new JPanel(new BorderLayout(0, 10));
        orta.setOpaque(false);

        RoundedPanel form = new RoundedPanel(new GridBagLayout(), BEYAZ, KENAR, 12);
        form.setBorder(new EmptyBorder(12, 14, 12, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JRadioButton rbKendim = new JRadioButton("Kendim için", true);
        JRadioButton rbBaskasi = new JRadioButton("Başkası için");
        rbKendim.setOpaque(false);
        rbBaskasi.setOpaque(false);
        rbKendim.setFont(ANA_FONT);
        rbBaskasi.setFont(ANA_FONT);
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbKendim);
        grup.add(rbBaskasi);
        JPanel radyoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        radyoPanel.setOpaque(false);
        radyoPanel.add(rbKendim);
        radyoPanel.add(rbBaskasi);

        JTextField txtAd = new JTextField(yolcu.getAd() == null ? "" : yolcu.getAd(), 14);
        JTextField txtSoyad = new JTextField(yolcu.getSoyad() == null ? "" : yolcu.getSoyad(), 14);
        txtAd.setEditable(false);
        txtSoyad.setEditable(false);
        txtAd.setBackground(KUTU_BG);
        txtSoyad.setBackground(KUTU_BG);
        txtAd.setPreferredSize(new Dimension(140, 28));
        txtSoyad.setPreferredSize(new Dimension(140, 28));

        JComboBox<String> cbDurum = new JComboBox<>(new String[]{"Yetişkin", "Öğrenci", "65 Yaş Üstü", "0-3 Yaş"});
        JLabel lblTekTutar = new JLabel("-");
        lblTekTutar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTekTutar.setForeground(YESIL);

        RoundedPanel kimlikPanel = new RoundedPanel(new BorderLayout(0, 6), new Color(255, 248, 238), new Color(235, 196, 148), 10);
        kimlikPanel.setBorder(new EmptyBorder(8, 12, 8, 12));
        JLabel lblKimlikBilgi = new JLabel();
        lblKimlikBilgi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKimlikBilgi.setForeground(new Color(146, 92, 20));
        JTextField txtTc = new JTextField(12);
        JTextField txtDogumTarihi = new JTextField(10);
        txtTc.setPreferredSize(new Dimension(130, 28));
        txtDogumTarihi.setPreferredSize(new Dimension(115, 28));

        JPanel kimlikAlanlar = new JPanel(new GridBagLayout());
        kimlikAlanlar.setOpaque(false);
        GridBagConstraints kg = new GridBagConstraints();
        kg.insets = new Insets(2, 4, 2, 8);
        kg.fill = GridBagConstraints.HORIZONTAL;
        kg.gridx = 0; kg.gridy = 0; kg.weightx = 0;
        kimlikAlanlar.add(new JLabel("T.C. Kimlik No:"), kg);
        kg.gridx = 1; kg.weightx = 1;
        kimlikAlanlar.add(txtTc, kg);
        kg.gridx = 2; kg.weightx = 0;
        kimlikAlanlar.add(new JLabel("Doğum Tarihi (YYYY-AA-GG):"), kg);
        kg.gridx = 3; kg.weightx = 1;
        kimlikAlanlar.add(txtDogumTarihi, kg);

        kimlikPanel.add(lblKimlikBilgi, BorderLayout.NORTH);
        kimlikPanel.add(kimlikAlanlar, BorderLayout.CENTER);
        kimlikPanel.setVisible(false);

        RoundedPanel ogrenciPanel = new RoundedPanel(new BorderLayout(0, 6), new Color(239, 245, 255), new Color(173, 202, 240), 10);
        ogrenciPanel.setBorder(new EmptyBorder(8, 12, 8, 12));
        JLabel lblOgrenciBilgi = new JLabel();
        lblOgrenciBilgi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblOgrenciBilgi.setForeground(new Color(32, 78, 148));
        JTextField txtOkul = new JTextField(24);
        JTextField txtOgrenciNo = new JTextField(12);
        JTextField txtOgrenciTc = new JTextField(12);
        txtOkul.setPreferredSize(new Dimension(260, 28));
        txtOgrenciNo.setPreferredSize(new Dimension(130, 28));
        txtOgrenciTc.setPreferredSize(new Dimension(130, 28));

        JPanel ogrenciAlanlar = new JPanel(new GridBagLayout());
        ogrenciAlanlar.setOpaque(false);
        GridBagConstraints og = new GridBagConstraints();
        og.insets = new Insets(2, 4, 2, 8);
        og.fill = GridBagConstraints.HORIZONTAL;
        og.gridx = 0; og.gridy = 0; og.weightx = 0; og.gridwidth = 1;
        ogrenciAlanlar.add(new JLabel("Okul / Üniversite:"), og);
        og.gridx = 1; og.weightx = 1; og.gridwidth = 3;
        ogrenciAlanlar.add(txtOkul, og);

        og.gridwidth = 1;
        og.gridx = 0; og.gridy = 1; og.weightx = 0;
        ogrenciAlanlar.add(new JLabel("Öğrenci No:"), og);
        og.gridx = 1; og.weightx = 1;
        ogrenciAlanlar.add(txtOgrenciNo, og);
        og.gridx = 2; og.weightx = 0;
        ogrenciAlanlar.add(new JLabel("T.C. Kimlik No:"), og);
        og.gridx = 3; og.weightx = 1;
        ogrenciAlanlar.add(txtOgrenciTc, og);

        ogrenciPanel.add(lblOgrenciBilgi, BorderLayout.NORTH);
        ogrenciPanel.add(ogrenciAlanlar, BorderLayout.CENTER);
        ogrenciPanel.setVisible(false);

        RoundedButton btnYolcuEkle = new RoundedButton("+ Yolcu Ekle", KIRMIZI, KIRMIZI_KOYU, BEYAZ, null, 10);
        btnYolcuEkle.setPreferredSize(new Dimension(135, 34));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Kimin için:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        form.add(radyoPanel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Yolcu Ad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtAd, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Yolcu Soyad:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        form.add(txtSoyad, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Yolcu Durumu:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cbDurum, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Bilet Tutarı:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        form.add(lblTekTutar, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4; gbc.weightx = 1;
        form.add(kimlikPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4; gbc.weightx = 1;
        form.add(ogrenciPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 4; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(btnYolcuEkle, gbc);

        RoundedPanel listeKart = new RoundedPanel(new BorderLayout(0, 8), BEYAZ, KENAR, 12);
        listeKart.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel listeUst = new JPanel(new BorderLayout());
        listeUst.setOpaque(false);
        JLabel lblListeBaslik = new JLabel("Eklenen Yolcular (0)");
        lblListeBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        RoundedButton btnCikar = new RoundedButton("Seçiliyi Çıkar", BEYAZ, KUTU_BG, YAZI, KENAR, 10);
        btnCikar.setPreferredSize(new Dimension(125, 28));
        listeUst.add(lblListeBaslik, BorderLayout.WEST);
        listeUst.add(btnCikar, BorderLayout.EAST);

        DefaultTableModel yolcuModel = new DefaultTableModel(
                new String[]{"Ad Soyad", "Durum", "Doğrulama", "Tutar (TL)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable yolcuTablo = new JTable(yolcuModel);
        yolcuTablo.setRowHeight(26);
        yolcuTablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        yolcuTablo.getColumnModel().getColumn(0).setPreferredWidth(150);
        yolcuTablo.getColumnModel().getColumn(1).setPreferredWidth(90);
        yolcuTablo.getColumnModel().getColumn(2).setPreferredWidth(260);
        yolcuTablo.getColumnModel().getColumn(3).setPreferredWidth(85);
        JScrollPane yolcuScroll = new JScrollPane(yolcuTablo);
        yolcuScroll.getViewport().setBackground(BEYAZ);

        listeKart.add(listeUst, BorderLayout.NORTH);
        listeKart.add(yolcuScroll, BorderLayout.CENTER);

        orta.add(form, BorderLayout.NORTH);
        orta.add(listeKart, BorderLayout.CENTER);

        JPanel altBar = new JPanel(new BorderLayout());
        altBar.setOpaque(false);
        JLabel lblToplam = new JLabel("Toplam: 0.00 TL");
        lblToplam.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblToplam.setForeground(YAZI);

        JPanel altButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        altButonlar.setOpaque(false);
        RoundedButton btnVazgec = new RoundedButton("Vazgeç", BEYAZ, KUTU_BG, YAZI, KENAR, 10);
        RoundedButton btnOnay = new RoundedButton("Satın Al ve Onayla", YESIL, YESIL_KOYU, BEYAZ, null, 10);
        btnVazgec.setPreferredSize(new Dimension(95, 36));
        btnOnay.setPreferredSize(new Dimension(165, 36));
        altButonlar.add(btnVazgec);
        altButonlar.add(btnOnay);

        altBar.add(lblToplam, BorderLayout.WEST);
        altBar.add(altButonlar, BorderLayout.EAST);

        List<YolcuKaydi> eklenenler = new ArrayList<>();

        Runnable toplamGuncelle = () -> {
            double toplam = 0.0;
            for (YolcuKaydi yk : eklenenler) {
                toplam += yk.bilet.getOdenenFiyat();
            }
            lblToplam.setText(String.format("Toplam: %.2f TL", toplam));
            lblListeBaslik.setText("Eklenen Yolcular (" + eklenenler.size() + ")");
        };

        Runnable durumGuncelle = () -> {
            String secilenDurum = (String) cbDurum.getSelectedItem();
            String kod = durumKodu(secilenDurum);
            Bilet onizleme = servis.biletOlustur(yolcu.getId(), sefer.getId(), "", "", kod, sefer.getTabanFiyat());
            lblTekTutar.setText(String.format("%.2f TL", onizleme.getOdenenFiyat()));

            boolean kimlikGerekli = "BEBEK_0_3".equals(kod) || "YASLI_65_USTU".equals(kod);
            boolean ogrenciGerekli = "OGRENCI".equals(kod);

            if (kimlikGerekli) {
                lblKimlikBilgi.setText("BEBEK_0_3".equals(kod)
                        ? "Kimlik Kontrolü: 0-3 Yaş için sefer tarihinde 0-3 yaş aralığı doğrulanır."
                        : "Kimlik Kontrolü: 65 Yaş Üstü için sefer tarihinde en az 65 yaş doğrulanır.");
                txtOgrenciTc.setText("");
                txtOkul.setText("");
                txtOgrenciNo.setText("");
            } else if (ogrenciGerekli) {
                if (rbKendim.isSelected() && !kayitliOkul.isEmpty()) {
                    lblOgrenciBilgi.setText("Öğrenci Sorgusu: Kayıtlı okul bilginiz getirildi. Öğrenci no ve T.C. ile doğrulayın.");
                    if (txtOkul.getText().trim().isEmpty()) {
                        txtOkul.setText(kayitliOkul);
                    }
                } else {
                    lblOgrenciBilgi.setText("Öğrenci Sorgusu: Okul/üniversite, öğrenci numarası ve T.C. Kimlik No doğrulanır.");
                }
                txtTc.setText("");
                txtDogumTarihi.setText("");
            } else {
                txtTc.setText("");
                txtDogumTarihi.setText("");
                txtOgrenciTc.setText("");
                txtOkul.setText("");
                txtOgrenciNo.setText("");
            }

            kimlikPanel.setVisible(kimlikGerekli);
            ogrenciPanel.setVisible(ogrenciGerekli);
            form.revalidate();
            form.repaint();
            ana.revalidate();
            ana.repaint();
        };

        ActionListener modDegisti = e -> {
            boolean kendim = rbKendim.isSelected();
            if (kendim) {
                txtAd.setText(yolcu.getAd() == null ? "" : yolcu.getAd());
                txtSoyad.setText(yolcu.getSoyad() == null ? "" : yolcu.getSoyad());
                txtOkul.setText(kayitliOkul);
            } else {
                txtAd.setText("");
                txtSoyad.setText("");
                txtOkul.setText("");
                txtAd.requestFocusInWindow();
            }
            txtAd.setEditable(!kendim);
            txtSoyad.setEditable(!kendim);
            txtAd.setBackground(kendim ? KUTU_BG : BEYAZ);
            txtSoyad.setBackground(kendim ? KUTU_BG : BEYAZ);
            txtTc.setText("");
            txtDogumTarihi.setText("");
            txtOgrenciTc.setText("");
            txtOgrenciNo.setText("");
            durumGuncelle.run();
        };
        rbKendim.addActionListener(modDegisti);
        rbBaskasi.addActionListener(modDegisti);
        cbDurum.addActionListener(e -> durumGuncelle.run());
        durumGuncelle.run();

        LocalDate seferTarihi;
        try {
            seferTarihi = LocalDate.parse(sefer.getSeferGunu());
        } catch (DateTimeParseException ex) {
            seferTarihi = LocalDate.now();
        }
        LocalDate referansTarih = seferTarihi;

        btnYolcuEkle.addActionListener(e -> {
            boolean kendim = rbKendim.isSelected();
            if (kendim) {
                for (YolcuKaydi yk : eklenenler) {
                    if (yk.kendim) {
                        uyari("Kendi adınıza bu işlemde zaten bilet eklediniz. Başka bir yolcu için 'Başkası için' seçeneğini kullanın.");
                        return;
                    }
                }
            }

            String ad = txtAd.getText().trim();
            String soyad = txtSoyad.getText().trim();
            if (ad.isEmpty() || soyad.isEmpty()) {
                uyari("Yolcu ad ve soyad boş olamaz.");
                return;
            }

            String durumEtiket = (String) cbDurum.getSelectedItem();
            String kod = durumKodu(durumEtiket);
            String tc = "";
            String ogrenciAnahtari = "";
            String kimlikOzeti = "-";

            if ("BEBEK_0_3".equals(kod) || "YASLI_65_USTU".equals(kod)) {
                tc = txtTc.getText().trim();
                if (!tcGecerliMi(tc)) {
                    uyari("Geçerli bir 11 haneli T.C. Kimlik No girin.");
                    return;
                }
                for (YolcuKaydi yk : eklenenler) {
                    if (tc.equals(yk.tc)) {
                        uyari("Bu T.C. Kimlik No ile listeye zaten bir yolcu eklendi.");
                        return;
                    }
                }
                LocalDate dogumTarihi;
                try {
                    dogumTarihi = LocalDate.parse(txtDogumTarihi.getText().trim());
                } catch (DateTimeParseException ex) {
                    uyari("Doğum tarihini YYYY-AA-GG formatında girin (örn. 2024-05-10).");
                    return;
                }
                if (dogumTarihi.isAfter(referansTarih) || dogumTarihi.getYear() < 1900) {
                    uyari("Geçerli bir doğum tarihi girin.");
                    return;
                }
                int yas = Period.between(dogumTarihi, referansTarih).getYears();
                if ("BEBEK_0_3".equals(kod) && yas > 3) {
                    uyari("0-3 Yaş bileti için yolcunun sefer tarihinde 0-3 yaş aralığında olması gerekir (hesaplanan yaş: " + yas + ").");
                    return;
                }
                if ("YASLI_65_USTU".equals(kod) && yas < 65) {
                    uyari("65 Yaş Üstü bileti için yolcunun sefer tarihinde en az 65 yaşında olması gerekir (hesaplanan yaş: " + yas + ").");
                    return;
                }
                kimlikOzeti = "Doğrulandı • *******" + tc.substring(7) + " (" + yas + " yaş)";
            } else if ("OGRENCI".equals(kod)) {
                tc = txtOgrenciTc.getText().trim();
                if (!tcGecerliMi(tc)) {
                    uyari("Geçerli bir 11 haneli T.C. Kimlik No girin.");
                    return;
                }
                for (YolcuKaydi yk : eklenenler) {
                    if (tc.equals(yk.tc)) {
                        uyari("Bu T.C. Kimlik No ile listeye zaten bir yolcu eklendi.");
                        return;
                    }
                }
                String okul = txtOkul.getText().trim();
                if (okul.length() < 3) {
                    uyari("Geçerli bir okul veya üniversite adı girin.");
                    return;
                }
                String ogrenciNo = txtOgrenciNo.getText().trim();
                if (!ogrenciNo.matches("[0-9]{4,15}")) {
                    uyari("Öğrenci numarası 4-15 haneli rakamlardan oluşmalıdır.");
                    return;
                }
                ogrenciAnahtari = okul.toLowerCase(Locale.forLanguageTag("tr-TR")) + "|" + ogrenciNo;
                for (YolcuKaydi yk : eklenenler) {
                    if (ogrenciAnahtari.equals(yk.ogrenciAnahtari)) {
                        uyari("Bu okul ve öğrenci numarası ile listeye zaten bir yolcu eklendi.");
                        return;
                    }
                }
                String kisaOkul = okul.length() > 18 ? okul.substring(0, 18) + "..." : okul;
                kimlikOzeti = "Öğrenci • " + kisaOkul + " (#" + ogrenciNo + ")";
            }

            Bilet bilet = servis.biletOlustur(yolcu.getId(), sefer.getId(), ad, soyad, kod, sefer.getTabanFiyat());
            eklenenler.add(new YolcuKaydi(bilet, tc, ogrenciAnahtari, kendim));
            yolcuModel.addRow(new Object[]{
                    ad + " " + soyad,
                    durumEtiket,
                    kimlikOzeti,
                    String.format("%.2f", bilet.getOdenenFiyat())
            });
            toplamGuncelle.run();

            if (kendim) {
                rbBaskasi.setSelected(true);
            }
            modDegisti.actionPerformed(null);
            cbDurum.setSelectedItem("Yetişkin");
        });

        btnCikar.addActionListener(e -> {
            int satir = yolcuTablo.getSelectedRow();
            if (satir < 0) {
                uyari("Çıkarmak için tablodan bir yolcu seçin.");
                return;
            }
            eklenenler.remove(satir);
            yolcuModel.removeRow(satir);
            toplamGuncelle.run();
        });

        btnVazgec.addActionListener(e -> dialog.dispose());
        btnOnay.addActionListener(e -> {
            if (eklenenler.isEmpty()) {
                uyari("Önce '+ Yolcu Ekle' butonuna basarak en az bir yolcu ekleyin.");
                return;
            }
            boolean bebekVar = false;
            boolean refakatciVar = false;
            List<Bilet> biletler = new ArrayList<>();
            for (YolcuKaydi yk : eklenenler) {
                String kod = yk.bilet.getYolcuDurumu();
                if ("BEBEK_0_3".equals(kod)) {
                    bebekVar = true;
                } else if ("YETISKIN".equals(kod) || "YASLI_65_USTU".equals(kod)) {
                    refakatciVar = true;
                }
                biletler.add(yk.bilet);
            }
            if (bebekVar && !refakatciVar) {
                uyari("0-3 Yaş bilet tek başına alınamaz. Aynı işlemde en az bir Yetişkin veya 65 Yaş Üstü yolcu eklemelisiniz.");
                return;
            }
            try {
                String mesaj = servis.biletleriKaydet(biletler);
                dialog.dispose();
                bilgi(mesaj);
                basariliAksiyon.run();
            } catch (SQLException ex) {
                hata("Biletler kaydedilemedi: " + ex.getMessage());
            }
        });

        ana.add(ozetKart, BorderLayout.NORTH);
        ana.add(orta, BorderLayout.CENTER);
        ana.add(altBar, BorderLayout.SOUTH);

        dialog.setContentPane(ana);
        dialog.setVisible(true);
    }

    private boolean tcGecerliMi(String tc) {
        if (tc == null || !tc.matches("[1-9][0-9]{10}")) {
            return false;
        }
        int[] d = new int[11];
        for (int i = 0; i < 11; i++) {
            d[i] = tc.charAt(i) - '0';
        }
        int tekToplam = d[0] + d[2] + d[4] + d[6] + d[8];
        int ciftToplam = d[1] + d[3] + d[5] + d[7];
        int hane10 = ((tekToplam * 7 - ciftToplam) % 10 + 10) % 10;
        if (hane10 != d[9]) {
            return false;
        }
        int ilkOnToplam = 0;
        for (int i = 0; i < 10; i++) {
            ilkOnToplam += d[i];
        }
        return (ilkOnToplam % 10) == d[10];
    }

    private void sehirSec(JComboBox<Sehir> cb, List<Sehir> sehirler, String aranan) {
        Sehir bulunan = servis.sehirBul(sehirler, aranan);
        if (bulunan != null) {
            cb.setSelectedItem(bulunan);
        }
    }

    private String kisaSaat(String saat) {
        return (saat != null && saat.length() >= 5) ? saat.substring(0, 5) : saat;
    }

    private void seferTablosuDoldur(DefaultTableModel model, List<Sefer> liste) {
        model.setRowCount(0);
        liste.clear();
        try {
            liste.addAll(servis.seferleriGetirLimitli("TUMU", 200));
            for (Sefer s : liste) {
                model.addRow(new Object[]{
                        s.getId(),
                        s.getTasitAdi(),
                        s.getNereden(),
                        s.getNereye(),
                        s.getSeferGunu(),
                        s.getSeferSaati(),
                        String.format(Locale.US, "%.2f", s.getTabanFiyat())
                });
            }
        } catch (SQLException ex) {
            hata("Seferler listelenemedi: " + ex.getMessage());
        }
    }

    private void biletTablosuDoldur(DefaultTableModel model, int kullaniciId) {
        model.setRowCount(0);
        try {
            for (String[] satir : servis.kullaniciBiletleriniGetir(kullaniciId)) {
                model.addRow(satir);
            }
        } catch (SQLException ex) {
            hata("Biletler yüklenemedi: " + ex.getMessage());
        }
    }

    private String durumKodu(String etiket) {
        if ("Öğrenci".equals(etiket)) return "OGRENCI";
        if ("65 Yaş Üstü".equals(etiket)) return "YASLI_65_USTU";
        if ("0-3 Yaş".equals(etiket)) return "BEBEK_0_3";
        return "YETISKIN";
    }

    private Double sayiOku(String metin) {
        try {
            return Double.parseDouble(metin.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void bilgi(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void uyari(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    private void hata(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    private static class YolcuKaydi {
        final Bilet bilet;
        final String tc;
        final String ogrenciAnahtari;
        final boolean kendim;

        YolcuKaydi(Bilet bilet, String tc, String ogrenciAnahtari, boolean kendim) {
            this.bilet = bilet;
            this.tc = tc;
            this.ogrenciAnahtari = ogrenciAnahtari;
            this.kendim = kendim;
        }
    }

    private static class RoundedPanel extends JPanel {
        private final Color arkaPlan;
        private final Color kenar;
        private final int radius;

        public RoundedPanel(LayoutManager layout, Color arkaPlan, Color kenar, int radius) {
            super(layout);
            this.arkaPlan = arkaPlan;
            this.kenar = kenar;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(arkaPlan);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (kenar != null) {
                g2.setColor(kenar);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private Color arkaPlan;
        private Color hover;
        private Color kenar;
        private final int radius;

        public RoundedButton(String text, Color arkaPlan, Color hover, Color yazi, Color kenar, int radius) {
            super(text);
            this.arkaPlan = arkaPlan;
            this.hover = hover;
            this.kenar = kenar;
            this.radius = radius;
            setForeground(yazi);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void renkAyarla(Color arkaPlan, Color hover, Color yazi, Color kenar) {
            this.arkaPlan = arkaPlan;
            this.hover = hover;
            this.kenar = kenar;
            setForeground(yazi);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color dolgu = (getModel().isRollover() || getModel().isPressed()) ? hover : arkaPlan;
            g2.setColor(dolgu);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (kenar != null) {
                g2.setColor(kenar);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SwapButton extends JButton {
        public SwapButton() {
            setPreferredSize(new Dimension(38, 38));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setToolTipText("Şehirleri yer değiştir");
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getModel().isRollover() ? KUTU_BG : BEYAZ);
            g2.fillOval(1, 1, w - 3, h - 3);
            g2.setColor(KENAR);
            g2.drawOval(1, 1, w - 3, h - 3);

            g2.setColor(GRI_YAZI);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x1 = 11;
            int x2 = w - 12;
            int yTop = h / 2 - 4;
            int yBot = h / 2 + 4;

            g2.drawLine(x1, yTop, x2, yTop);
            g2.drawLine(x2 - 4, yTop - 4, x2, yTop);
            g2.drawLine(x2 - 4, yTop + 4, x2, yTop);

            g2.drawLine(x1, yBot, x2, yBot);
            g2.drawLine(x1 + 4, yBot - 4, x1, yBot);
            g2.drawLine(x1 + 4, yBot + 4, x1, yBot);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(AnaUygulama::new);
    }
}