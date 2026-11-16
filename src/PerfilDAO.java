import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Perfil dos profissionais: dados extras, especialidades, contatos, gênero, foto de perfil
 * e fotos do portfólio. Usa as mesmas conexões do DatabaseHelper (SQLite).
 */
public class PerfilDAO {

    public static final String PASTA = "uploads";
    public static final int MAX_FOTOS = 12;
    public static final long MAX_BYTES = 5L * 1024 * 1024;

    public static class Perfil {
        public int usuarioId;
        public String nomeUsuario = "";
        public String apelido = "";
        public String profissao = "";
        public String genero = "";          // "Homem", "Mulher" ou "" (não definido)
        public String localizacao = "";
        public String sobre = "";
        public String whatsapp = "";
        public String instagram = "";
        public String facebook = "";
        public String preco = "";
        public boolean precoACombinar = false;
        public String prazo = "1 dia";
        public boolean disponivelHoje = true;
        public List<String> especialidades = new ArrayList<>();
        public boolean aceitaUrgencia = false;
        public double taxaUrgencia = 0;
        public double taxaFds = 0;
    }

    public static class Foto {
        public int id;
        public String caminho;
    }
    public static class Resumo {
        public int usuarioId;
        public String nome = "";
        public String apelido = "";
        public String profissao = "";
        public String genero = "";
        public String localizacao = "";
        public String sobre = "";
        public String preco = "";
        public boolean precoACombinar = false;
        public String prazo = "";
        public boolean disponivelHoje = true;
        public boolean aceitaUrgencia = false;
        public double taxaUrgencia = 0;
        public double taxaFds = 0;
    }
    // ------------------------------------------------------------------
    public static void inicializar() {
        try (Connection c = DatabaseHelper.conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS favoritos ("
                    + "usuario_id INTEGER NOT NULL, profissional_id INTEGER NOT NULL, criado_em INTEGER, "
                    + "PRIMARY KEY (usuario_id, profissional_id))");
            st.execute("CREATE TABLE IF NOT EXISTS perfis_profissionais ("
                    + "usuario_id INTEGER PRIMARY KEY, "
                    + "apelido TEXT, profissao TEXT, localizacao TEXT, sobre TEXT, "
                    + "especialidades TEXT, whatsapp TEXT, instagram TEXT, facebook TEXT, "
                    + "preco TEXT, preco_combinar INTEGER DEFAULT 0, prazo TEXT, "
                    + "disponivel_hoje INTEGER DEFAULT 1, foto_path TEXT, genero TEXT DEFAULT '')");
            // Bancos antigos: acrescenta a coluna de gênero
            DatabaseHelper.garantirColuna(c, "perfis_profissionais", "genero", "TEXT DEFAULT ''");
            DatabaseHelper.garantirColuna(c, "perfis_profissionais", "aceita_urgencia", "INTEGER DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "perfis_profissionais", "taxa_urgencia", "REAL DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "perfis_profissionais", "taxa_fds", "REAL DEFAULT 0");
            st.execute("CREATE TABLE IF NOT EXISTS portfolio_fotos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, caminho TEXT NOT NULL)");
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas de perfil: " + e.getMessage());
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static void garantirLinha(Connection c, int usuarioId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT OR IGNORE INTO perfis_profissionais (usuario_id) VALUES (?)")) {
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    public static Perfil carregar(int usuarioId) {
        Perfil p = new Perfil();
        p.usuarioId = usuarioId;
        try (Connection c = DatabaseHelper.conectar()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT nome, sobre, endereco FROM usuarios WHERE id = ?")) {
                ps.setInt(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p.nomeUsuario = nz(rs.getString("nome"));
                        p.sobre = nz(rs.getString("sobre"));
                        p.localizacao = nz(rs.getString("endereco"));
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM perfis_profissionais WHERE usuario_id = ?")) {
                ps.setInt(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p.apelido = nz(rs.getString("apelido"));
                        p.profissao = nz(rs.getString("profissao"));
                        p.genero = nz(rs.getString("genero"));
                        p.aceitaUrgencia = rs.getInt("aceita_urgencia") == 1;
                        p.taxaUrgencia = rs.getDouble("taxa_urgencia");
                        p.taxaFds = rs.getDouble("taxa_fds");
                        String loc = nz(rs.getString("localizacao"));
                        if (!loc.isEmpty()) p.localizacao = loc;
                        String sobre = nz(rs.getString("sobre"));
                        if (!sobre.isEmpty()) p.sobre = sobre;
                        p.whatsapp = nz(rs.getString("whatsapp"));
                        p.instagram = nz(rs.getString("instagram"));
                        p.facebook = nz(rs.getString("facebook"));
                        p.preco = nz(rs.getString("preco"));
                        p.precoACombinar = rs.getInt("preco_combinar") == 1;
                        String prazo = nz(rs.getString("prazo"));
                        if (!prazo.isEmpty()) p.prazo = prazo;
                        Object disp = rs.getObject("disponivel_hoje");
                        p.disponivelHoje = disp == null || rs.getInt("disponivel_hoje") == 1;
                        String esp = nz(rs.getString("especialidades"));
                        for (String s : esp.split("\\|")) {
                            if (!s.trim().isEmpty()) p.especialidades.add(s.trim());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao carregar perfil: " + e.getMessage());
        }
        return p;
    }

    public static void salvar(Perfil p) throws SQLException {
        try (Connection c = DatabaseHelper.conectar()) {
            garantirLinha(c, p.usuarioId);
            String sql = "UPDATE perfis_profissionais SET apelido = ?, profissao = ?, localizacao = ?, sobre = ?, "
                    + "especialidades = ?, whatsapp = ?, instagram = ?, facebook = ?, preco = ?, preco_combinar = ?, "
                    + "prazo = ?, disponivel_hoje = ?, genero = ?, aceita_urgencia = ?, taxa_urgencia = ?, taxa_fds = ? "
                    + "WHERE usuario_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, p.apelido);
                ps.setString(2, p.profissao);
                ps.setString(3, p.localizacao);
                ps.setString(4, p.sobre);
                ps.setString(5, String.join("|", p.especialidades));
                ps.setString(6, p.whatsapp);
                ps.setString(7, p.instagram);
                ps.setString(8, p.facebook);
                ps.setString(9, p.preco);
                ps.setInt(10, p.precoACombinar ? 1 : 0);
                ps.setString(11, p.prazo);
                ps.setInt(12, p.disponivelHoje ? 1 : 0);
                ps.setString(13, p.genero == null ? "" : p.genero);
                ps.setInt(14, p.aceitaUrgencia ? 1 : 0);
                ps.setDouble(15, p.taxaUrgencia);
                ps.setDouble(16, p.taxaFds);
                ps.setInt(17, p.usuarioId);
                ps.executeUpdate();
            }
        }
    }
    /** Mantém "sobre" e "localização" iguais quando o profissional edita isso nas Configurações. */
    public static void atualizarSobreLocalizacao(int usuarioId, String sobre, String localizacao) throws SQLException {
        try (Connection c = DatabaseHelper.conectar()) {
            garantirLinha(c, usuarioId);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE perfis_profissionais SET sobre = ?, localizacao = ? WHERE usuario_id = ?")) {
                ps.setString(1, sobre);
                ps.setString(2, localizacao);
                ps.setInt(3, usuarioId);
                ps.executeUpdate();
            }
        }
    }
    /** Todos os usuários cadastrados como Profissional (para a vitrine da tela inicial). */
    public static List<Resumo> listarProfissionais(int limite) {
        List<Resumo> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.nome, p.apelido, p.profissao FROM usuarios u "
                + "LEFT JOIN perfis_profissionais p ON p.usuario_id = u.id "
                + "WHERE u.tipo = 'Profissional' ORDER BY u.id DESC LIMIT ?";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resumo r = new Resumo();
                    r.usuarioId = rs.getInt("id");
                    r.nome = nz(rs.getString("nome"));
                    r.apelido = nz(rs.getString("apelido"));
                    r.profissao = nz(rs.getString("profissao"));
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar profissionais: " + e.getMessage());
        }
        return lista;
    }
    /** Profissionais cadastrados com a MESMA profissão e o MESMO gênero (ex.: Pintura + Mulher). */
    public static List<Resumo> listarCompativeis(String profissao, String genero) {
        List<Resumo> lista = new ArrayList<>();
        if (profissao == null || profissao.trim().isEmpty() || genero == null || genero.trim().isEmpty()) return lista;
        String sql = "SELECT u.id, u.nome, u.endereco, u.sobre AS usobre, p.apelido, p.profissao, p.genero, "
                + "p.localizacao, p.sobre AS psobre, p.preco, p.preco_combinar, p.prazo, p.disponivel_hoje, "
                + "p.aceita_urgencia, p.taxa_urgencia, p.taxa_fds "
                + "FROM usuarios u JOIN perfis_profissionais p ON p.usuario_id = u.id "
                + "WHERE u.tipo = 'Profissional' AND LOWER(p.profissao) = LOWER(?) AND LOWER(p.genero) = LOWER(?) "
                + "ORDER BY u.id";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, profissao.trim());
            ps.setString(2, genero.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resumo r = new Resumo();
                    r.usuarioId = rs.getInt("id");
                    r.nome = nz(rs.getString("nome"));
                    r.apelido = nz(rs.getString("apelido"));
                    r.profissao = nz(rs.getString("profissao"));
                    r.genero = nz(rs.getString("genero"));
                    String loc = nz(rs.getString("localizacao"));
                    r.localizacao = loc.isEmpty() ? nz(rs.getString("endereco")) : loc;
                    String sobre = nz(rs.getString("psobre"));
                    r.sobre = sobre.isEmpty() ? nz(rs.getString("usobre")) : sobre;
                    r.preco = nz(rs.getString("preco"));
                    r.precoACombinar = rs.getInt("preco_combinar") == 1;
                    r.prazo = nz(rs.getString("prazo"));
                    Object disp = rs.getObject("disponivel_hoje");
                    r.disponivelHoje = disp == null || rs.getInt("disponivel_hoje") == 1;
                    r.aceitaUrgencia = rs.getInt("aceita_urgencia") == 1;
                    r.taxaUrgencia = rs.getDouble("taxa_urgencia");
                    r.taxaFds = rs.getDouble("taxa_fds");
                    lista.add(r);
                }

            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar profissionais compatíveis: " + e.getMessage());
        }
        return lista;
    }
    /** Profissionais que atendem urgências, estão disponíveis hoje e têm taxa definida. */
    public static List<Resumo> listarUrgentes(String profissao, String genero) {
        List<Resumo> out = new ArrayList<>();
        for (Resumo r : listarCompativeis(profissao, genero))
            if (r.aceitaUrgencia && r.disponivelHoje && r.taxaUrgencia > 0) out.add(r);
        return out;
    }
    // ------------------------------------------------------------------
    // FAVORITOS
    // ------------------------------------------------------------------
    public static boolean ehFavorito(int usuarioId, int profissionalId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM favoritos WHERE usuario_id = ? AND profissional_id = ?")) {
            ps.setInt(1, usuarioId); ps.setInt(2, profissionalId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            System.err.println("Erro ao ler favorito: " + e.getMessage());
            return false;
        }
    }

    /** Favorita ou desfavorita. Devolve true se ficou favoritado. */
    public static boolean alternarFavorito(int usuarioId, int profissionalId) {
        try (Connection c = DatabaseHelper.conectar()) {
            boolean existe;
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM favoritos WHERE usuario_id = ? AND profissional_id = ?")) {
                ps.setInt(1, usuarioId); ps.setInt(2, profissionalId);
                try (ResultSet rs = ps.executeQuery()) { existe = rs.next(); }
            }
            if (existe) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM favoritos WHERE usuario_id = ? AND profissional_id = ?")) {
                    ps.setInt(1, usuarioId); ps.setInt(2, profissionalId); ps.executeUpdate();
                }
                return false;
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO favoritos (usuario_id, profissional_id, criado_em) VALUES (?, ?, ?)")) {
                ps.setInt(1, usuarioId); ps.setInt(2, profissionalId); ps.setLong(3, System.currentTimeMillis()); ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao alternar favorito: " + e.getMessage());
            return false;
        }
    }

    /** Profissionais favoritados pelo usuário, do mais recente para o mais antigo. */
    public static List<Resumo> listarFavoritos(int usuarioId) {
        List<Resumo> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.nome, u.endereco, p.apelido, p.profissao, p.genero, p.localizacao, p.disponivel_hoje "
                + "FROM favoritos f JOIN usuarios u ON u.id = f.profissional_id "
                + "LEFT JOIN perfis_profissionais p ON p.usuario_id = u.id "
                + "WHERE f.usuario_id = ? ORDER BY f.criado_em DESC";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resumo r = new Resumo();
                    r.usuarioId = rs.getInt("id");
                    r.nome = nz(rs.getString("nome"));
                    r.apelido = nz(rs.getString("apelido"));
                    r.profissao = nz(rs.getString("profissao"));
                    r.genero = nz(rs.getString("genero"));
                    String loc = nz(rs.getString("localizacao"));
                    r.localizacao = loc.isEmpty() ? nz(rs.getString("endereco")) : loc;
                    Object disp = rs.getObject("disponivel_hoje");
                    r.disponivelHoje = disp == null || rs.getInt("disponivel_hoje") == 1;
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar favoritos: " + e.getMessage());
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // ENDEREÇO DO CLIENTE
    // ------------------------------------------------------------------
    public static class Endereco {
        public String cep = "", rua = "", complemento = "", bairro = "", cidade = "", uf = "";
        public boolean preenchido() { return !rua.isEmpty() && !cidade.isEmpty() && !uf.isEmpty(); }
        public String ruaComComplemento() { return rua + (complemento.isEmpty() ? "" : " - " + complemento); }
    }

    public static Endereco carregarEndereco(int usuarioId) {
        Endereco e = new Endereco();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT cep, rua, complemento, bairro, cidade, uf FROM usuarios WHERE id = ?")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e.cep = nz(rs.getString("cep")); e.rua = nz(rs.getString("rua")); e.complemento = nz(rs.getString("complemento"));
                    e.bairro = nz(rs.getString("bairro")); e.cidade = nz(rs.getString("cidade")); e.uf = nz(rs.getString("uf"));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erro ao carregar endereço: " + ex.getMessage());
        }
        return e;
    }

    /** Salva o endereço e atualiza "endereco" com "Cidade, UF" (usado para casar pedido e profissional). */
    public static void salvarEndereco(int usuarioId, Endereco e) throws SQLException {
        String sql = "UPDATE usuarios SET cep = ?, rua = ?, complemento = ?, bairro = ?, cidade = ?, uf = ?, endereco = ? WHERE id = ?";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.cep); ps.setString(2, e.rua); ps.setString(3, e.complemento);
            ps.setString(4, e.bairro); ps.setString(5, e.cidade); ps.setString(6, e.uf);
            ps.setString(7, e.cidade + ", " + e.uf); ps.setInt(8, usuarioId);
            ps.executeUpdate();
        }
    }
    /** Procura um profissional cadastrado pelo primeiro nome (usado nos cartões de demonstração). */
    public static int buscarUsuarioIdPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) return -1;
        String primeiro = nome.trim().split("\\s+")[0];
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM usuarios WHERE tipo = 'Profissional' AND nome LIKE ? ORDER BY id LIMIT 1")) {
            ps.setString(1, "%" + primeiro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar profissional: " + e.getMessage());
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // PORTFÓLIO
    // ------------------------------------------------------------------
    public static List<Foto> listarFotos(int usuarioId) {
        List<Foto> lista = new ArrayList<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, caminho FROM portfolio_fotos WHERE usuario_id = ? ORDER BY id")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Foto f = new Foto();
                    f.id = rs.getInt("id");
                    f.caminho = rs.getString("caminho");
                    lista.add(f);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar fotos: " + e.getMessage());
        }
        return lista;
    }

    public static Foto adicionarFoto(int usuarioId, File origem) throws IOException, SQLException {
        if (listarFotos(usuarioId).size() >= MAX_FOTOS) {
            throw new IOException("Limite de " + MAX_FOTOS + " fotos atingido.");
        }
        Path dir = Paths.get(PASTA, "portfolio", "u" + usuarioId);
        Files.createDirectories(dir);
        Path destino = dir.resolve(System.currentTimeMillis() + "_" + limpar(origem.getName()));
        Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        String caminho = destino.toString();
        try (Connection c = DatabaseHelper.conectar()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO portfolio_fotos (usuario_id, caminho) VALUES (?, ?)")) {
                ps.setInt(1, usuarioId);
                ps.setString(2, caminho);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM portfolio_fotos WHERE usuario_id = ? AND caminho = ?")) {
                ps.setInt(1, usuarioId);
                ps.setString(2, caminho);
                try (ResultSet rs = ps.executeQuery()) {
                    Foto f = new Foto();
                    f.caminho = caminho;
                    if (rs.next()) f.id = rs.getInt("id");
                    return f;
                }
            }
        } catch (SQLException e) {
            Files.deleteIfExists(destino);
            throw e;
        }
    }

    public static void removerFoto(Foto f) throws SQLException, IOException {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM portfolio_fotos WHERE id = ?")) {
            ps.setInt(1, f.id);
            ps.executeUpdate();
        }
        Files.deleteIfExists(Paths.get(f.caminho));
    }

    // ------------------------------------------------------------------
    // FOTO DE PERFIL
    // ------------------------------------------------------------------
    public static String caminhoFotoPerfil(int usuarioId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT foto_path FROM perfis_profissionais WHERE usuario_id = ?")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String p = rs.getString("foto_path");
                    if (p != null && !p.isEmpty() && new File(p).exists()) return p;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler foto de perfil: " + e.getMessage());
        }
        return null;
    }

    public static void salvarFotoPerfil(int usuarioId, File origem) throws IOException, SQLException {
        Path dir = Paths.get(PASTA, "avatars");
        Files.createDirectories(dir);
        Path destino = dir.resolve("u" + usuarioId + "_" + System.currentTimeMillis() + "." + extensao(origem.getName()));
        Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        String antigo = caminhoFotoPerfil(usuarioId);
        try (Connection c = DatabaseHelper.conectar()) {
            garantirLinha(c, usuarioId);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE perfis_profissionais SET foto_path = ? WHERE usuario_id = ?")) {
                ps.setString(1, destino.toString());
                ps.setInt(2, usuarioId);
                ps.executeUpdate();
            }
        }
        if (antigo != null) Files.deleteIfExists(Paths.get(antigo));
    }

    public static void removerFotoPerfil(int usuarioId) throws IOException, SQLException {
        String antigo = caminhoFotoPerfil(usuarioId);
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE perfis_profissionais SET foto_path = NULL WHERE usuario_id = ?")) {
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
        }
        if (antigo != null) Files.deleteIfExists(Paths.get(antigo));
    }

    // ------------------------------------------------------------------
    private static String limpar(String nome) {
        return nome.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static String extensao(String nome) {
        int i = nome.lastIndexOf('.');
        if (i < 0 || i == nome.length() - 1) return "png";
        String ext = nome.substring(i + 1).toLowerCase().replaceAll("[^a-z0-9]", "");
        return ext.isEmpty() ? "png" : ext;
    }
}