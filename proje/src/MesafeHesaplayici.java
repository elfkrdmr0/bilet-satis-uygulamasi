public class MesafeHesaplayici {
    private static final double DUNYA_YARICAP_KM = 6371.0;
    public static final double MIN_UCAK_KM = 200.0;

    public static double hesaplaKm(Sehir baslangic, Sehir varis) {
        double enlemFark = Math.toRadians(varis.getEnlem() - baslangic.getEnlem());
        double boylamFark = Math.toRadians(varis.getBoylam() - baslangic.getBoylam());
        double lat1 = Math.toRadians(baslangic.getEnlem());
        double lat2 = Math.toRadians(varis.getEnlem());

        double a = Math.sin(enlemFark / 2) * Math.sin(enlemFark / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(boylamFark / 2) * Math.sin(boylamFark / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double mesafe = DUNYA_YARICAP_KM * c;

        return Math.round(mesafe * 10.0) / 10.0;
    }

    public static double tasitCarpani(String tasitTuru) {
        if ("TREN".equals(tasitTuru)) {
            return 0.80;
        }
        if ("UCAK".equals(tasitTuru)) {
            return 3.00;
        }
        return 1.00;
    }

    public static double fiyatHesapla(double km, double kmBasiUcret, String tasitTuru) {
        return Math.round(km * kmBasiUcret * tasitCarpani(tasitTuru) * 100.0) / 100.0;
    }
}