public class Yolcu extends Kullanici {
    private int dogumYili;
    private String egitimKurumu;

    public Yolcu(int id, String kullaniciAdi, String sifre,
                 String ad, String soyad, String email, String telefon,
                 int dogumYili, String egitimKurumu) {
        super(id, kullaniciAdi, sifre, "YOLCU", ad, soyad, email, telefon);
        this.dogumYili = dogumYili;
        this.egitimKurumu = egitimKurumu;
    }

    @Override
    public String getRolAdi() {
        return "Yolcu";
    }

    public int getDogumYili() { return dogumYili; }
    public String getEgitimKurumu() { return egitimKurumu; }
}
