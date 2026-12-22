public class TrenSeferi extends Sefer {
    public TrenSeferi(int id, String nereden, String nereye,
                      String seferGunu, String seferSaati, double tabanFiyat) {
        super(id, "TREN", nereden, nereye, seferGunu, seferSaati, tabanFiyat);
    }

    @Override
    public String getTasitAdi() {
        return "Tren";
    }
}
