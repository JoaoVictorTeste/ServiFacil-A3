import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TesteConexao {
    public static void main(String[] args) {
        System.out.println("Pasta de trabalho: " + new java.io.File(".").getAbsoluteFile().getParent());
        System.out.println("servifacil.properties existe? " + new java.io.File("servifacil.properties").exists());
        try (Connection c = DatabaseHelper.conectar(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT version()")) {
                if (rs.next()) System.out.println("Conectou! " + rs.getString(1));
            }
            DatabaseHelper.inicializarBanco();
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
                if (rs.next()) System.out.println("Usuários cadastrados: " + rs.getInt(1));
            }
        } catch (Throwable e) {
            System.out.println("FALHOU: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            Throwable causa = e.getCause();
            while (causa != null) {
                System.out.println("  causa: " + causa.getClass().getSimpleName() + ": " + causa.getMessage());
                causa = causa.getCause();
            }
        }
        System.exit(0);
    }
}