public class UcakSeferi extends Sefer {
    public UcakSeferi(int id, String nereden, String nereye,
                      String seferGunu, String seferSaati, double tabanFiyat) {
        super(id, "UCAK", nereden, nereye, seferGunu, seferSaati, tabanFiyat);
    }

    @Override
    public String getTasitAdi() {
        return "Ucak";
    }
}
