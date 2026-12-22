public class YetiskinBilet extends Bilet {
    public YetiskinBilet(int id, int kullaniciId, int seferId, String yolcuAd,
                         String yolcuSoyad, double odenenFiyat, boolean onayDurumu) {
        super(id, kullaniciId, seferId, yolcuAd, yolcuSoyad, "YETISKIN", odenenFiyat, onayDurumu);
    }

    @Override
    public String getDurumAdi() {
        return "Yetiskin";
    }

    @Override
    public double fiyatHesapla(double tabanFiyat) {
        return tabanFiyat;
    }
}
