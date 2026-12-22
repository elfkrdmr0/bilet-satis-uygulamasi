public class OtobusSeferi extends Sefer {
    public OtobusSeferi(int id, String nereden, String nereye,
                        String seferGunu, String seferSaati, double tabanFiyat) {
        super(id, "OTOBUS", nereden, nereye, seferGunu, seferSaati, tabanFiyat);
    }

    @Override
    public String getTasitAdi() {
        return "Otobus";
    }
}
