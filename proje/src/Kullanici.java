public abstract class Kullanici implements GirisYapilabilir {
    private int id;
    private String kullaniciAdi;
    private String sifre;
    private String rol;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;

    public Kullanici(int id, String kullaniciAdi, String sifre, String rol,
                     String ad, String soyad, String email, String telefon) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.rol = rol;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.telefon = telefon;
    }

    public abstract String getRolAdi();

    @Override
    public boolean girisKontrol(String kullaniciAdi, String sifre) {
        return this.kullaniciAdi.equals(kullaniciAdi) && this.sifre.equals(sifre);
    }

    public int getId() { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getSifre() { return sifre; }
    public String getRol() { return rol; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getEmail() { return email; }
    public String getTelefon() { return telefon; }
}