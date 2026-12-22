public class Admin extends Kullanici {
    public Admin(int id, String kullaniciAdi, String sifre,
                 String ad, String soyad, String email, String telefon) {
        super(id, kullaniciAdi, sifre, "ADMIN", ad, soyad, email, telefon);
    }

    @Override
    public String getRolAdi() {
        return "Admin";
    }
}
