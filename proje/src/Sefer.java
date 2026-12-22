public abstract class Sefer {
    private int id;
    private String tasitTuru;
    private String nereden;
    private String nereye;
    private String seferGunu;
    private String seferSaati;
    private double tabanFiyat;

    public Sefer(int id, String tasitTuru, String nereden, String nereye,
                 String seferGunu, String seferSaati, double tabanFiyat) {
        this.id = id;
        this.tasitTuru = tasitTuru;
        this.nereden = nereden;
        this.nereye = nereye;
        this.seferGunu = seferGunu;
        this.seferSaati = seferSaati;
        this.tabanFiyat = tabanFiyat;
    }

    public abstract String getTasitAdi();

    public int getId() { return id; }
    public String getTasitTuru() { return tasitTuru; }
    public String getNereden() { return nereden; }
    public String getNereye() { return nereye; }
    public String getSeferGunu() { return seferGunu; }
    public String getSeferSaati() { return seferSaati; }
    public double getTabanFiyat() { return tabanFiyat; }

    @Override
    public String toString() {
        return "[" + getTasitAdi() + "] " + nereden + " -> " + nereye
                + " | " + seferGunu + " " + seferSaati
                + " | " + String.format("%.2f TL", tabanFiyat);
    }
}
