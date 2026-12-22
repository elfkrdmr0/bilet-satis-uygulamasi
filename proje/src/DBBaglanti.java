import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBBaglanti {
    private static final String URL = "jdbc:mysql://localhost:3306/bilet_sistemi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Istanbul";
    private static final String KULLANICI = "root";
    private static final String SIFRE = "KENDİ_SİFRENİZ";

    public static Connection baglan() throws SQLException {
        return DriverManager.getConnection(URL, KULLANICI, SIFRE);
    }

    public static void main(String[] args) {
        try (Connection conn = baglan()) {
            System.out.println("Baglanti basarili! Veritabani: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }
}