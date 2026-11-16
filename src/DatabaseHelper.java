import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Conexão com o banco central (PostgreSQL na nuvem, por exemplo o Neon).
 *
 * A configuração fica no arquivo "servifacil.properties", na pasta onde o programa é executado:
 *   db.url=jdbc:postgresql://HOST/BANCO?sslmode=require
 *   db.user=USUARIO
 *   db.password=SENHA
 * (ou nas variáveis de ambiente SERVIFACIL_DB_URL, SERVIFACIL_DB_USER e SERVIFACIL_DB_PASSWORD)
 *
 * As conexões vêm de um pool: abrir uma conexão nova a cada consulta seria lento pela internet.
 * As demais tabelas são criadas por PerfilDAO.inicializar(), SolicitacaoDAO.inicializar() e PagamentoDAO.inicializar().
 * Depois de todas, o app chama instalarGatilhos().
 */
public class DatabaseHelper {

    private static HikariDataSource pool;

    private static String config(Properties p, String chave, String variavelAmbiente) {
        String v = System.getenv(variavelAmbiente);
        if (v != null && !v.trim().isEmpty()) return v.trim();
        return p.getProperty(chave, "").trim();
    }

    private static synchronized HikariDataSource pool() throws SQLException {
        if (pool != null) return pool;
        Properties p = new Properties();
        File f = new File("servifacil.properties");
        if (f.exists()) {
            try (FileInputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Não foi possível ler servifacil.properties: " + e.getMessage(), e);
            }
        }
        String url = config(p, "db.url", "SERVIFACIL_DB_URL");
        if (url.isEmpty()) {
            throw new SQLException("Banco não configurado. Crie o arquivo servifacil.properties em "
                    + f.getAbsoluteFile().getParent() + " com db.url, db.user e db.password.");
        }
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(config(p, "db.user", "SERVIFACIL_DB_USER"));
        cfg.setPassword(config(p, "db.password", "SERVIFACIL_DB_PASSWORD"));
        cfg.setPoolName("servifacil");
        cfg.setMaximumPoolSize(6);
        cfg.setMinimumIdle(1);
        cfg.setConnectionTimeout(20_000);   // tempo para o banco "acordar" depois de ficar parado
        cfg.setIdleTimeout(120_000);
        cfg.setMaxLifetime(240_000);
        try {
            pool = new HikariDataSource(cfg);
        } catch (RuntimeException e) {
            throw new SQLException("Sem conexão com o banco de dados: " + e.getMessage(), e);
        }
        return pool;
    }

    public static Connection conectar() throws SQLException {
        return pool().getConnection();
    }

    // ------------------------------------------------------------------
    public static void inicializarBanco() {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS usuarios ("
                    + "id SERIAL PRIMARY KEY, "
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
                    + "cartaoTitular TEXT, "
                    + "cep TEXT DEFAULT '', "
                    + "rua TEXT DEFAULT '', "
                    + "complemento TEXT DEFAULT '', "
                    + "bairro TEXT DEFAULT '', "
                    + "cidade TEXT DEFAULT '', "
                    + "uf TEXT DEFAULT '')");
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar o banco de dados: " + e.getMessage());
        }
    }

    /** Acrescenta a coluna se ela ainda não existir (os DAOs usam isto para bancos criados em versões antigas). */
    public static void garantirColuna(Connection c, String tabela, String coluna, String definicao) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.execute("ALTER TABLE " + tabela + " ADD COLUMN IF NOT EXISTS " + coluna + " " + ajustarTipo(coluna, definicao));
        }
    }

    /** No PostgreSQL: REAL é de 32 bits (impreciso para dinheiro) e INTEGER não guarda datas em milissegundos. */
    private static String ajustarTipo(String coluna, String definicao) {
        String d = definicao.replace("REAL", "DOUBLE PRECISION");
        String col = coluna.toLowerCase();
        if (col.endsWith("_em") || col.endsWith("_ate")) d = d.replace("INTEGER", "BIGINT");
        return d;
    }

    /** true se o erro é de valor repetido em coluna UNIQUE (e-mail ou CPF já cadastrado). */
    public static boolean ehDuplicado(SQLException e) {
        return e != null && "23505".equals(e.getSQLState());
    }

    // ------------------------------------------------------------------
    // Detecção de mudanças: os timers do app só consultam o banco quando este número muda.
    // Um gatilho em cada tabela soma 1 em "mudancas.versao" a cada INSERT, UPDATE ou DELETE.
    // ------------------------------------------------------------------
    private static final String[] TABELAS_MONITORADAS = {
            "usuarios", "perfis_profissionais", "portfolio_fotos", "favoritos", "solicitacoes", "orcamentos_enviados",
            "solicitacao_fotos", "mensagens", "avaliacoes", "notificacoes", "pagamentos", "movimentos",
            "pagamento_fotos", "pagamento_eventos", "arquivos"
    };

    public static void instalarGatilhos() {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS mudancas (id INTEGER PRIMARY KEY, versao BIGINT NOT NULL DEFAULT 0)");
            st.execute("INSERT INTO mudancas (id, versao) VALUES (1, 0) ON CONFLICT (id) DO NOTHING");
            st.execute("CREATE OR REPLACE FUNCTION sf_registrar_mudanca() RETURNS trigger AS $$ "
                    + "BEGIN UPDATE mudancas SET versao = versao + 1 WHERE id = 1; RETURN NULL; END; "
                    + "$$ LANGUAGE plpgsql");
            for (String t : TABELAS_MONITORADAS) {
                try {
                    boolean existe;
                    try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pg_trigger WHERE tgname = ?")) {
                        ps.setString(1, "sf_mudanca_" + t);
                        try (ResultSet rs = ps.executeQuery()) { existe = rs.next(); }
                    }
                    if (!existe) {
                        st.execute("CREATE TRIGGER sf_mudanca_" + t + " AFTER INSERT OR UPDATE OR DELETE ON " + t
                                + " FOR EACH STATEMENT EXECUTE FUNCTION sf_registrar_mudanca()");
                    }
                } catch (SQLException e) {
                    System.err.println("Aviso: gatilho não instalado em " + t + ": " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao instalar os gatilhos de mudança: " + e.getMessage());
        }
    }

    public static long versaoDados() {
        try (Connection c = conectar(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT versao FROM mudancas WHERE id = 1")) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            // sem banco: devolve um número diferente a cada vez, o que força a tela a tentar atualizar
        }
        return System.nanoTime();
    }
}