public class OgrenciBilet extends Bilet {
    public OgrenciBilet(int id, int kullaniciId, int seferId, String yolcuAd,
                        String yolcuSoyad, double odenenFiyat, boolean onayDurumu) {
        super(id, kullaniciId, seferId, yolcuAd, yolcuSoyad, "OGRENCI", odenenFiyat, onayDurumu);
    }

    @Override
    public String getDurumAdi() {
        return "Ogrenci";
    }

    @Override
    public double fiyatHesapla(double tabanFiyat) {
        return tabanFiyat * 0.75;
    }
}
