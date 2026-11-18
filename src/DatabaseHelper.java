import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Banco de dados local (SQLite): o arquivo "servifacil.db" fica na pasta onde o programa é executado
 * (o ServiFacil.bat entra nessa pasta antes de abrir o programa). Não precisa instalar nem configurar nada.
 *
 * As demais tabelas são criadas por PerfilDAO.inicializar(), SolicitacaoDAO.inicializar() e PagamentoDAO.inicializar().
 */
public class DatabaseHelper {

    private static final String URL = "jdbc:sqlite:servifacil.db";

    /** Conexão mantida aberta só para perguntar "o banco mudou?" (veja versaoDados). */
    private static Connection sondagem;

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // ------------------------------------------------------------------
    public static void inicializarBanco() {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS usuarios ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, "
                    + "email TEXT NOT NULL UNIQUE, "
                    + "cpf TEXT NOT NULL UNIQUE, "
                    + "senhaHash TEXT NOT NULL, "
                    + "tipo TEXT NOT NULL, "
                    + "telefone TEXT DEFAULT '', "
                    + "endereco TEXT DEFAULT '', "
                    + "sobre TEXT DEFAULT '', "
                    + "formaPagamento TEXT DEFAULT 'Pix', "
                    + "cartaoMascarado TEXT, "
                    + "cartaoTitular TEXT)");
            // Bancos criados em versões antigas: acrescenta as colunas que faltarem
            garantirColuna(c, "usuarios", "telefone", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "endereco", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "sobre", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "formaPagamento", "TEXT DEFAULT 'Pix'");
            garantirColuna(c, "usuarios", "cartaoMascarado", "TEXT");
            garantirColuna(c, "usuarios", "cartaoTitular", "TEXT");
            garantirColuna(c, "usuarios", "cep", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "rua", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "complemento", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "bairro", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "cidade", "TEXT DEFAULT ''");
            garantirColuna(c, "usuarios", "uf", "TEXT DEFAULT ''");
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar o banco de dados: " + e.getMessage());
        }
    }

    /** Acrescenta a coluna se ela ainda não existir (SQLite não tem "ADD COLUMN IF NOT EXISTS"). */
    public static void garantirColuna(Connection c, String tabela, String coluna, String definicao) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (rs.next()) {
                if (coluna.equalsIgnoreCase(rs.getString("name"))) return;
            }
        }
        try (Statement st = c.createStatement()) {
            st.execute("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao);
        }
    }

    /** true se o erro é de valor repetido em coluna UNIQUE (e-mail ou CPF já cadastrado). */
    public static boolean ehDuplicado(SQLException e) {
        String m = e == null || e.getMessage() == null ? "" : e.getMessage();
        return m.contains("UNIQUE");
    }

    /**
     * Número que muda sempre que o banco é alterado por OUTRA conexão (PRAGMA data_version do SQLite).
     * Os timers do app só consultam o banco de novo quando este número muda.
     */
    public static synchronized long versaoDados() {
        try {
            if (sondagem == null || sondagem.isClosed()) sondagem = conectar();
            try (Statement st = sondagem.createStatement(); ResultSet rs = st.executeQuery("PRAGMA data_version")) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            try { if (sondagem != null) sondagem.close(); } catch (SQLException ignore) { }
            sondagem = null;
        }
        return System.nanoTime();   // sem banco: número diferente a cada vez, força a tela a tentar atualizar
    }
}
