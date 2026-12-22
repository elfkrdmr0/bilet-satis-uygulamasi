public class Sehir {
    private int plaka;
    private String ad;
    private double enlem;
    private double boylam;
    private boolean havalimaniVar;
    private boolean trenVar;

    public Sehir(int plaka, String ad, double enlem, double boylam,
                 boolean havalimaniVar, boolean trenVar) {
        this.plaka = plaka;
        this.ad = ad;
        this.enlem = enlem;
        this.boylam = boylam;
        this.havalimaniVar = havalimaniVar;
        this.trenVar = trenVar;
    }

    public int getPlaka() { return plaka; }
    public String getAd() { return ad; }
    public double getEnlem() { return enlem; }
    public double getBoylam() { return boylam; }
    public boolean isHavalimaniVar() { return havalimaniVar; }
    public boolean isTrenVar() { return trenVar; }

    @Override
    public String toString() {
        return ad;
    }
}