import java.sql.*;

public class DebugPerfis {
    public static void main(String[] args) throws Exception {
        try (Connection c = DatabaseHelper.conectar(); Statement st = c.createStatement()) {
            System.out.println("=== PROFISSIONAIS ===");
            try (ResultSet rs = st.executeQuery(
                    "SELECT u.id, u.nome, u.email, p.profissao, p.genero, p.localizacao, u.endereco, p.disponivel_hoje "
                            + "FROM usuarios u LEFT JOIN perfis_profissionais p ON p.usuario_id = u.id WHERE u.tipo = 'Profissional'")) {
                while (rs.next()) {
                    System.out.println("id=" + rs.getInt("id") + " | " + rs.getString("nome") + " | " + rs.getString("email")
                            + " | profissao=[" + rs.getString("profissao") + "] genero=[" + rs.getString("genero")
                            + "] local=[" + rs.getString("localizacao") + "] endereco=[" + rs.getString("endereco")
                            + "] disponivel=" + rs.getString("disponivel_hoje"));
                }
            }
            System.out.println("=== PEDIDOS ===");
            try (ResultSet rs = st.executeQuery("SELECT id, categoria, genero, localizacao, urgente, status FROM solicitacoes ORDER BY id DESC LIMIT 5")) {
                while (rs.next()) {
                    System.out.println("pedido " + rs.getInt("id") + " | categoria=[" + rs.getString("categoria") + "] genero=["
                            + rs.getString("genero") + "] local=[" + rs.getString("localizacao") + "] urgente=" + rs.getInt("urgente")
                            + " status=" + rs.getString("status"));
                }
            }
        }
    }
}