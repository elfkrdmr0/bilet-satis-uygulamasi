public abstract class Bilet implements Fiyatlandirilabilir, Onaylanabilir {
    private int id;
    private int kullaniciId;
    private int seferId;
    private String yolcuAd;
    private String yolcuSoyad;
    private String yolcuDurumu;
    private double odenenFiyat;
    private boolean onayDurumu;

    public Bilet(int id, int kullaniciId, int seferId, String yolcuAd,
                 String yolcuSoyad, String yolcuDurumu, double odenenFiyat,
                 boolean onayDurumu) {
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.seferId = seferId;
        this.yolcuAd = yolcuAd;
        this.yolcuSoyad = yolcuSoyad;
        this.yolcuDurumu = yolcuDurumu;
        this.odenenFiyat = odenenFiyat;
        this.onayDurumu = onayDurumu;
    }

    public abstract String getDurumAdi();

    @Override
    public String onayla() {
        this.onayDurumu = true;
        return "Bilet alindi (" + getDurumAdi() + " - " + String.format("%.2f TL", odenenFiyat) + ")";
    }

    public void setOdenenFiyat(double odenenFiyat) {
        this.odenenFiyat = odenenFiyat;
    }

    public int getId() { return id; }
    public int getKullaniciId() { return kullaniciId; }
    public int getSeferId() { return seferId; }
    public String getYolcuAd() { return yolcuAd; }
    public String getYolcuSoyad() { return yolcuSoyad; }
    public String getYolcuDurumu() { return yolcuDurumu; }
    public double getOdenenFiyat() { return odenenFiyat; }
    public boolean isOnayDurumu() { return onayDurumu; }
}
