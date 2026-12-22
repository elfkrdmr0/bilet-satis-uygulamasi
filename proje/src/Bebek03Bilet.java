public class Bebek03Bilet extends Bilet {
    public Bebek03Bilet(int id, int kullaniciId, int seferId, String yolcuAd,
                        String yolcuSoyad, double odenenFiyat, boolean onayDurumu) {
        super(id, kullaniciId, seferId, yolcuAd, yolcuSoyad, "BEBEK_0_3", odenenFiyat, onayDurumu);
    }

    @Override
    public String getDurumAdi() {
        return "0-3 Yas";
    }

    @Override
    public double fiyatHesapla(double tabanFiyat) {
        return 0.0;
    }
}
