public class Yasli65UstuBilet extends Bilet {
    public Yasli65UstuBilet(int id, int kullaniciId, int seferId, String yolcuAd,
                            String yolcuSoyad, double odenenFiyat, boolean onayDurumu) {
        super(id, kullaniciId, seferId, yolcuAd, yolcuSoyad, "YASLI_65_USTU", odenenFiyat, onayDurumu);
    }

    @Override
    public String getDurumAdi() {
        return "65 Yas Ustu";
    }

    @Override
    public double fiyatHesapla(double tabanFiyat) {
        return tabanFiyat * 0.50;
    }
}