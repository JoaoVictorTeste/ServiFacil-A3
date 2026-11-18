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
 * Solicitações dos clientes, orçamentos, chat, avaliações e notificações.
 *
 * O profissional só enxerga solicitações COMPATÍVEIS com ele:
 *  - profissão  : a categoria do pedido é a mesma da profissão do perfil dele
 *  - gênero     : o gênero pedido pelo cliente é o mesmo do profissional
 *  - região     : mesma cidade (ou dentro de RAIO_KM, quando a distância é conhecida)
 *  - urgência   : pedidos urgentes só para quem ativou "Atendo urgências" e está disponível hoje
 */
public class SolicitacaoDAO {

    public static final double RAIO_KM = 15;
    public static final int MAX_FOTOS = 5;
    public static final String PASTA = "uploads";

    public static class Solicitacao {
        public int id;
        public int clienteId;
        public String clienteNome = "";
        public String categoria = "";
        public String genero = "";        // gênero do profissional pedido: "Homem", "Mulher" ou "" (qualquer)
        public String titulo = "";
        public String descricao = "";
        public String localizacao = "";
        public String prazo = "";
        public Double distanciaKm;        // null = desconhecida
        public boolean urgente;
        public long criadoEm;
        public int fotos;
        public int alvoId;                // > 0 = pedido direcionado a um profissional (urgência "Chamar agora")
        public boolean materialCliente;   // o cliente já tem os materiais: orçamento só de mão de obra
        public String status = "";        // Aberta, Contratada, Concluida ou Cancelada
    }

    public static class OrcamentoEnviado {
        public int id;
        public int solicitacaoId;
        public String titulo = "";
        public String clienteNome = "";
        public String prazo = "";
        public String status = "Enviado";
        public double maoObra;
        public double material;
        public long criadoEm;
        public int clienteId;
        public String statusPedido = "";
        public double taxa;
        public String taxaDesc = "";
        public double total() { return maoObra + material + taxa; }
    }

    public static class ServicoCliente {
        public int solicitacaoId;
        public String titulo = "", categoria = "", status = "", prazo = "";
        public long criadoEm;
        public int profissionalId;
        public double maoObra, material, taxa;
        public int nota;                  // 0 = ainda não avaliado
        public double total() { return maoObra + material + taxa; }
    }

    public static class Media {
        public double media;
        public int total;
    }

    public static class Avaliacao {
        public String clienteNome = "";
        public int nota;
        public String comentario = "";
        public long criadoEm;
    }

    public static class Mensagem {
        public int id;
        public int remetenteId;
        public String texto = "";
        public long criadoEm;
    }

    public static class Conversa {
        public int solicitacaoId;
        public int outroId;
        public int ultimoRemetenteId;
        public String titulo = "";
        public String ultimaMensagem = "";
        public long ultimaEm;
        public String nomeOutro = "";
        public int naoLidas;
    }

    public static class Notificacao {
        public int id;
        public String tipo = "", titulo = "", texto = "";
        public int solicitacaoId;
        public long criadoEm;
        public boolean lida;
    }

    // ------------------------------------------------------------------
    // CRIAÇÃO DAS TABELAS (primeiro as tabelas, depois as colunas novas)
    // ------------------------------------------------------------------
    public static void inicializar() {
        try (Connection c = DatabaseHelper.conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS solicitacoes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "cliente_id INTEGER, cliente_nome TEXT, categoria TEXT, titulo TEXT, descricao TEXT, "
                    + "localizacao TEXT, distancia_km REAL, urgente INTEGER DEFAULT 0, criado_em INTEGER, "
                    + "prazo TEXT, fotos INTEGER DEFAULT 0, status TEXT DEFAULT 'Aberta', genero TEXT DEFAULT '', "
                    + "alvo_id INTEGER DEFAULT 0, material_cliente INTEGER DEFAULT 0, endereco_completo TEXT DEFAULT '')");
            st.execute("CREATE TABLE IF NOT EXISTS orcamentos_enviados ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "solicitacao_id INTEGER NOT NULL, profissional_id INTEGER NOT NULL, "
                    + "mao_obra REAL, material REAL, taxa REAL DEFAULT 0, taxa_desc TEXT DEFAULT '', "
                    + "prazo TEXT, status TEXT DEFAULT 'Enviado', criado_em INTEGER, "
                    + "UNIQUE(solicitacao_id, profissional_id))");
            st.execute("CREATE TABLE IF NOT EXISTS solicitacao_fotos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "solicitacao_id INTEGER NOT NULL, caminho TEXT NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS mensagens ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "solicitacao_id INTEGER NOT NULL, remetente_id INTEGER NOT NULL, "
                    + "destinatario_id INTEGER NOT NULL, texto TEXT NOT NULL, criado_em INTEGER, lida INTEGER DEFAULT 1)");
            st.execute("CREATE TABLE IF NOT EXISTS avaliacoes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "solicitacao_id INTEGER NOT NULL UNIQUE, profissional_id INTEGER NOT NULL, "
                    + "cliente_id INTEGER NOT NULL, nota INTEGER NOT NULL, comentario TEXT, criado_em INTEGER)");
            st.execute("CREATE TABLE IF NOT EXISTS notificacoes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "usuario_id INTEGER NOT NULL, tipo TEXT, titulo TEXT, texto TEXT, "
                    + "solicitacao_id INTEGER, criado_em INTEGER, lida INTEGER DEFAULT 0)");

            // Bancos antigos: acrescenta as colunas que faltarem (as tabelas já existem neste ponto)
            DatabaseHelper.garantirColuna(c, "solicitacoes", "genero", "TEXT DEFAULT ''");
            DatabaseHelper.garantirColuna(c, "solicitacoes", "alvo_id", "INTEGER DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "solicitacoes", "material_cliente", "INTEGER DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "orcamentos_enviados", "taxa", "REAL DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "orcamentos_enviados", "taxa_desc", "TEXT DEFAULT ''");
            DatabaseHelper.garantirColuna(c, "mensagens", "lida", "INTEGER DEFAULT 1");// mensagens antigas ficam como lidas
            DatabaseHelper.garantirColuna(c, "solicitacoes", "endereco_completo", "TEXT DEFAULT ''");
            // Remove os pedidos de exemplo de versões anteriores (eles não tinham cliente).
            st.execute("DELETE FROM solicitacoes WHERE cliente_id IS NULL");
            st.execute("DELETE FROM orcamentos_enviados WHERE solicitacao_id NOT IN (SELECT id FROM solicitacoes)");
            st.execute("DELETE FROM solicitacao_fotos WHERE solicitacao_id NOT IN (SELECT id FROM solicitacoes)");
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas de solicitações: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // CLIENTE cria uma solicitação. Devolve o id, ou -1 se falhar.
    // ------------------------------------------------------------------
    public static int criar(int clienteId, String clienteNome, String categoria, String titulo, String descricao,
                            String localizacao, String prazo, boolean urgente, String genero, int alvoId,
                            boolean materialCliente, String enderecoCompleto, List<File> fotos) {
        String desc = descricao == null ? "" : descricao.trim();
        String t = titulo == null ? "" : titulo.trim();
        if (t.isEmpty()) {
            String resumo = desc.replaceAll("\\s+", " ");
            if (resumo.length() > 40) resumo = resumo.substring(0, 40).trim() + "...";
            t = categoria + (resumo.isEmpty() ? "" : ": " + resumo);
        }
        String sql = "INSERT INTO solicitacoes (cliente_id, cliente_nome, categoria, titulo, descricao, localizacao, "
                + "distancia_km, urgente, criado_em, prazo, fotos, status, genero, alvo_id, material_cliente, endereco_completo) "
                + "VALUES (?, ?, ?, ?, ?, ?, NULL, ?, ?, ?, 0, 'Aberta', ?, ?, ?, ?)";
        try (Connection c = DatabaseHelper.conectar()) {
            int id;
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, clienteId);
                ps.setString(2, clienteNome);
                ps.setString(3, categoria);
                ps.setString(4, t);
                ps.setString(5, desc);
                ps.setString(6, localizacao == null ? "" : localizacao.trim());
                ps.setInt(7, urgente ? 1 : 0);
                ps.setLong(8, System.currentTimeMillis());
                ps.setString(9, prazo == null || prazo.trim().isEmpty() ? "A combinar" : prazo.trim());
                ps.setString(10, genero == null ? "" : genero.trim());
                ps.setInt(11, alvoId);
                ps.setInt(12, materialCliente ? 1 : 0);
                ps.setString(13, enderecoCompleto == null ? "" : enderecoCompleto.trim());
                ps.executeUpdate();
            }
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                id = rs.next() ? rs.getInt(1) : -1;
            }
            if (id <= 0) return -1;

            int salvas = 0;
            if (fotos != null) {
                for (File f : fotos) {
                    if (salvas >= MAX_FOTOS) break;
                    try {
                        Path dir = Paths.get(PASTA, "solicitacoes", "s" + id);
                        Files.createDirectories(dir);
                        Path destino = dir.resolve(System.currentTimeMillis() + "_" + salvas + "_" + limpar(f.getName()));
                        Files.copy(f.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
                        try (PreparedStatement ps = c.prepareStatement("INSERT INTO solicitacao_fotos (solicitacao_id, caminho) VALUES (?, ?)")) {
                            ps.setInt(1, id);
                            ps.setString(2, destino.toString());
                            ps.executeUpdate();
                        }
                        salvas++;
                    } catch (IOException e) {
                        System.err.println("Erro ao copiar foto da solicitação: " + e.getMessage());
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET fotos = ? WHERE id = ?")) {
                ps.setInt(1, salvas);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            return id;
        } catch (SQLException e) {
            System.err.println("Erro ao criar solicitação: " + e.getMessage());
            return -1;
        }
    }

    public static List<String> listarFotos(int solicitacaoId) {
        List<String> caminhos = new ArrayList<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT caminho FROM solicitacao_fotos WHERE solicitacao_id = ? ORDER BY id")) {
            ps.setInt(1, solicitacaoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String p = rs.getString("caminho");
                    if (p != null && new File(p).exists()) caminhos.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar fotos da solicitação: " + e.getMessage());
        }
        return caminhos;
    }

    // ------------------------------------------------------------------
    // PROFISSIONAL: lista compatível (profissão + gênero + região + urgência)
    // ------------------------------------------------------------------
    public static List<Solicitacao> compativeis(int profissionalId, String profissao, String generoProf,
                                                String localizacaoProf, boolean disponivelHoje, boolean aceitaUrgencia) {
        List<Solicitacao> todas = new ArrayList<>();
        String sql = "SELECT * FROM solicitacoes s WHERE s.status = 'Aberta' AND NOT EXISTS ("
                + "SELECT 1 FROM orcamentos_enviados o WHERE o.solicitacao_id = s.id AND o.profissional_id = ?) "
                + "ORDER BY s.urgente DESC, s.criado_em DESC";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, profissionalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitacao s = mapear(rs);
                    if (s.alvoId > 0 && s.alvoId != profissionalId) continue;   // pedido direcionado a outro profissional
                    todas.add(s);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar solicitações: " + e.getMessage());
        }
        return filtrar(todas, profissao, generoProf, localizacaoProf, disponivelHoje, aceitaUrgencia);
    }

    /** Profissão, gênero e região obrigatórios. Urgentes só para quem ativou urgência e está disponível hoje. */
    public static List<Solicitacao> filtrar(List<Solicitacao> todas, String profissao, String generoProf,
                                            String localizacaoProf, boolean disponivelHoje, boolean aceitaUrgencia) {
        List<Solicitacao> out = new ArrayList<>();
        if (profissao == null || profissao.trim().isEmpty()) return out;
        if (generoProf == null || generoProf.trim().isEmpty()) return out;

        String cidadeProf = cidadeDe(localizacaoProf);
        for (Solicitacao s : todas) {
            if (!profissao.trim().equalsIgnoreCase(s.categoria)) continue;
            if (!generoProf.trim().equalsIgnoreCase(s.genero)) continue;
            if (s.distanciaKm != null) {
                if (s.distanciaKm > RAIO_KM) continue;
            } else {
                String cidadeSol = cidadeDe(s.localizacao);
                if (!cidadeProf.isEmpty() && !cidadeSol.isEmpty() && !cidadeProf.equals(cidadeSol)) continue;
            }
            if (s.urgente && !(disponivelHoje && aceitaUrgencia)) continue;
            out.add(s);
        }
        return out;
    }

    public static String cidadeDe(String localizacao) {
        if (localizacao == null) return "";
        String[] partes = localizacao.split(",");
        // "Bairro, Cidade, UF": a cidade é a penúltima parte. "Cidade, UF" ou "Cidade": a primeira.
        String c = partes.length >= 3 ? partes[partes.length - 2] : partes[0];
        c = c.split("[\\-/]")[0].trim().toLowerCase();
        return java.text.Normalizer.normalize(c, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
    public static String tempoRelativo(long criadoEm) {
        long min = Math.max(0, (System.currentTimeMillis() - criadoEm) / 60_000L);
        if (min < 60) return "Hoje, há " + Math.max(1, min) + " min";
        long h = min / 60;
        if (h < 24) return "Há " + h + " h";
        long d = h / 24;
        return "Há " + d + (d == 1 ? " dia" : " dias");
    }

    // ------------------------------------------------------------------
    // ORÇAMENTOS
    // ------------------------------------------------------------------
    public static void enviarOrcamento(int solicitacaoId, int profissionalId, double maoObra, double material,
                                       double taxa, String taxaDesc, String prazo) throws SQLException {
        try (Connection c = DatabaseHelper.conectar()) {
            // Se o cliente já tem os materiais, o material é sempre zero (mesmo que alguém tente burlar)
            try (PreparedStatement q = c.prepareStatement("SELECT material_cliente FROM solicitacoes WHERE id = ?")) {
                q.setInt(1, solicitacaoId);
                try (ResultSet rs = q.executeQuery()) { if (rs.next() && rs.getInt(1) == 1) material = 0; }
            }
            String sql = "INSERT OR REPLACE INTO orcamentos_enviados (solicitacao_id, profissional_id, mao_obra, material, taxa, taxa_desc, prazo, status, criado_em) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Enviado', ?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, solicitacaoId);
                ps.setInt(2, profissionalId);
                ps.setDouble(3, maoObra);
                ps.setDouble(4, material);
                ps.setDouble(5, taxa);
                ps.setString(6, taxaDesc == null ? "" : taxaDesc);
                ps.setString(7, prazo);
                ps.setLong(8, System.currentTimeMillis());
                ps.executeUpdate();
            }
        }
    }

    public static int contarOrcamentos(int profissionalId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM orcamentos_enviados WHERE profissional_id = ?")) {
            ps.setInt(1, profissionalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar orçamentos: " + e.getMessage());
        }
        return 0;
    }

    private static OrcamentoEnviado lerOrcamento(ResultSet rs) throws SQLException {
        OrcamentoEnviado o = new OrcamentoEnviado();
        o.id = rs.getInt("id");
        o.solicitacaoId = rs.getInt("solicitacao_id");
        o.prazo = nz(rs.getString("prazo"));
        o.status = nz(rs.getString("status"));
        o.maoObra = rs.getDouble("mao_obra");
        o.material = rs.getDouble("material");
        o.taxa = rs.getDouble("taxa");
        o.taxaDesc = nz(rs.getString("taxa_desc"));
        o.criadoEm = rs.getLong("criado_em");
        return o;
    }

    public static List<OrcamentoEnviado> orcamentosDoProfissional(int profissionalId) {
        List<OrcamentoEnviado> lista = new ArrayList<>();
        String sql = "SELECT o.*, s.titulo AS titulo, s.cliente_nome AS cliente_nome, s.cliente_id AS cliente_id, "
                + "s.status AS status_pedido FROM orcamentos_enviados o "
                + "JOIN solicitacoes s ON s.id = o.solicitacao_id WHERE o.profissional_id = ? ORDER BY o.criado_em DESC";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, profissionalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrcamentoEnviado o = lerOrcamento(rs);
                    o.titulo = nz(rs.getString("titulo"));
                    o.clienteNome = nz(rs.getString("cliente_nome"));
                    o.clienteId = rs.getInt("cliente_id");
                    o.statusPedido = nz(rs.getString("status_pedido"));
                    lista.add(o);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar orçamentos: " + e.getMessage());
        }
        return lista;
    }

    /** Orçamento que um profissional enviou para uma solicitação (null se ainda não enviou). */
    public static OrcamentoEnviado orcamentoDe(int solicitacaoId, int profissionalId) {
        String sql = "SELECT * FROM orcamentos_enviados WHERE solicitacao_id = ? AND profissional_id = ?";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId);
            ps.setInt(2, profissionalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return lerOrcamento(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar orçamento: " + e.getMessage());
        }
        return null;
    }

    /** Todos os orçamentos de um pedido, indexados pelo id do profissional (1 consulta só). */
    public static java.util.Map<Integer, OrcamentoEnviado> orcamentosDaSolicitacao(int solicitacaoId) {
        java.util.Map<Integer, OrcamentoEnviado> mapa = new java.util.HashMap<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM orcamentos_enviados WHERE solicitacao_id = ?")) {
            ps.setInt(1, solicitacaoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) mapa.put(rs.getInt("profissional_id"), lerOrcamento(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar orçamentos do pedido: " + e.getMessage());
        }
        return mapa;
    }

    public static Solicitacao buscar(int id) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM solicitacoes WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar solicitação: " + e.getMessage());
        }
        return null;
    }

    /** Pedido ainda aberto mais recente do cliente (para retomar o acompanhamento ao entrar). */
    public static Solicitacao ultimaAbertaDoCliente(int clienteId) {
        String sql = "SELECT * FROM solicitacoes WHERE cliente_id = ? AND status = 'Aberta' ORDER BY criado_em DESC LIMIT 1";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar pedido aberto: " + e.getMessage());
        }
        return null;
    }

    /** Cliente escolheu um profissional: aceita o dele, recusa os outros e fecha o pedido. */
    public static void aceitarOrcamento(int solicitacaoId, int profissionalId) throws SQLException {
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE orcamentos_enviados SET status = 'Aceito' WHERE solicitacao_id = ? AND profissional_id = ?")) {
                    ps.setInt(1, solicitacaoId); ps.setInt(2, profissionalId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE orcamentos_enviados SET status = 'Recusado' WHERE solicitacao_id = ? AND profissional_id <> ?")) {
                    ps.setInt(1, solicitacaoId); ps.setInt(2, profissionalId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET status = 'Contratada' WHERE id = ?")) {
                    ps.setInt(1, solicitacaoId); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static void cancelar(int solicitacaoId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET status = 'Cancelada' WHERE id = ?")) {
            ps.setInt(1, solicitacaoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao cancelar solicitação: " + e.getMessage());
        }
    }

    /** Marca o serviço contratado como concluído. */
    public static boolean concluirServico(int solicitacaoId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET status = 'Concluida' WHERE id = ? AND status = 'Contratada'")) {
            ps.setInt(1, solicitacaoId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao concluir serviço: " + e.getMessage());
            return false;
        }
    }

    /** Telefone e endereço do cliente (só usado depois que o orçamento foi aceito). */
    public static String[] contatoDoCliente(int clienteId) {
        String[] r = {"", ""};
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT telefone, endereco FROM usuarios WHERE id = ?")) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { r[0] = nz(rs.getString("telefone")); r[1] = nz(rs.getString("endereco")); }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao ler contato do cliente: " + e.getMessage());
        }
        return r;
    }

    // ------------------------------------------------------------------
    private static Solicitacao mapear(ResultSet rs) throws SQLException {
        Solicitacao s = new Solicitacao();
        s.id = rs.getInt("id");
        s.clienteId = rs.getInt("cliente_id");
        s.clienteNome = nz(rs.getString("cliente_nome"));
        s.categoria = nz(rs.getString("categoria"));
        s.genero = nz(rs.getString("genero"));
        s.titulo = nz(rs.getString("titulo"));
        s.descricao = nz(rs.getString("descricao"));
        s.localizacao = nz(rs.getString("localizacao"));
        double d = rs.getDouble("distancia_km");
        s.distanciaKm = rs.wasNull() ? null : d;
        s.urgente = rs.getInt("urgente") == 1;
        s.criadoEm = rs.getLong("criado_em");
        s.prazo = nz(rs.getString("prazo"));
        s.fotos = rs.getInt("fotos");
        s.alvoId = rs.getInt("alvo_id");
        s.materialCliente = rs.getInt("material_cliente") == 1;
        s.status = nz(rs.getString("status"));
        return s;
    }

    // ------------------------------------------------------------------
    // CHAT
    // ------------------------------------------------------------------
    public static void enviarMensagem(int solicitacaoId, int remetenteId, int destinatarioId, String texto) throws SQLException {
        String sql = "INSERT INTO mensagens (solicitacao_id, remetente_id, destinatario_id, texto, criado_em, lida) VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId);
            ps.setInt(2, remetenteId);
            ps.setInt(3, destinatarioId);
            ps.setString(4, texto);
            ps.setLong(5, System.currentTimeMillis());
            ps.executeUpdate();
        }
    }

    /** Conversa entre dois usuários sobre um pedido, da mais antiga para a mais nova. */
    public static List<Mensagem> listarMensagens(int solicitacaoId, int usuarioA, int usuarioB) {
        List<Mensagem> lista = new ArrayList<>();
        String sql = "SELECT id, remetente_id, texto, criado_em FROM mensagens WHERE solicitacao_id = ? AND "
                + "((remetente_id = ? AND destinatario_id = ?) OR (remetente_id = ? AND destinatario_id = ?)) ORDER BY id";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId);
            ps.setInt(2, usuarioA); ps.setInt(3, usuarioB);
            ps.setInt(4, usuarioB); ps.setInt(5, usuarioA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mensagem m = new Mensagem();
                    m.id = rs.getInt("id");
                    m.remetenteId = rs.getInt("remetente_id");
                    m.texto = nz(rs.getString("texto"));
                    m.criadoEm = rs.getLong("criado_em");
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar mensagens: " + e.getMessage());
        }
        return lista;
    }

    /** Todas as conversas de um usuário (uma por pedido + pessoa), da mais recente para a mais antiga. */
    public static List<Conversa> listarConversas(int usuarioId) {
        List<Conversa> lista = new ArrayList<>();
        String sql = "SELECT t.solicitacao_id, t.outro_id, m.texto, m.criado_em, m.remetente_id, s.titulo AS titulo, "
                + "COALESCE(NULLIF(p.apelido, ''), u.nome, 'Usuário') AS nome_outro, "
                + "(SELECT COUNT(*) FROM mensagens x WHERE x.solicitacao_id = t.solicitacao_id AND x.remetente_id = t.outro_id "
                + "AND x.destinatario_id = ? AND x.lida = 0) AS nao_lidas "
                + "FROM (SELECT solicitacao_id, "
                + "CASE WHEN remetente_id = ? THEN destinatario_id ELSE remetente_id END AS outro_id, MAX(id) AS ultimo_id "
                + "FROM mensagens WHERE remetente_id = ? OR destinatario_id = ? GROUP BY solicitacao_id, outro_id) t "
                + "JOIN mensagens m ON m.id = t.ultimo_id "
                + "LEFT JOIN solicitacoes s ON s.id = t.solicitacao_id "
                + "LEFT JOIN usuarios u ON u.id = t.outro_id "
                + "LEFT JOIN perfis_profissionais p ON p.usuario_id = t.outro_id "
                + "ORDER BY t.ultimo_id DESC";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setInt(i, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Conversa v = new Conversa();
                    v.solicitacaoId = rs.getInt("solicitacao_id");
                    v.outroId = rs.getInt("outro_id");
                    v.ultimoRemetenteId = rs.getInt("remetente_id");
                    v.titulo = nz(rs.getString("titulo"));
                    v.ultimaMensagem = nz(rs.getString("texto"));
                    v.ultimaEm = rs.getLong("criado_em");
                    v.nomeOutro = nz(rs.getString("nome_outro"));
                    v.naoLidas = rs.getInt("nao_lidas");
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar conversas: " + e.getMessage());
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // SERVIÇOS DO CLIENTE E AVALIAÇÕES
    // ------------------------------------------------------------------
    public static List<ServicoCliente> listarServicosDoCliente(int clienteId) {
        List<ServicoCliente> lista = new ArrayList<>();
        String sql = "SELECT s.id AS sid, s.titulo AS stitulo, s.categoria AS scat, s.status AS sstatus, s.criado_em AS screado, "
                + "o.profissional_id AS oprof, o.mao_obra AS omao, o.material AS omat, o.taxa AS otaxa, o.prazo AS oprazo, a.nota AS anota "
                + "FROM solicitacoes s "
                + "LEFT JOIN orcamentos_enviados o ON o.solicitacao_id = s.id AND o.status = 'Aceito' "
                + "LEFT JOIN avaliacoes a ON a.solicitacao_id = s.id "
                + "WHERE s.cliente_id = ? ORDER BY s.criado_em DESC";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ServicoCliente s = new ServicoCliente();
                    s.solicitacaoId = rs.getInt("sid");
                    s.titulo = nz(rs.getString("stitulo"));
                    s.categoria = nz(rs.getString("scat"));
                    s.status = nz(rs.getString("sstatus"));
                    s.criadoEm = rs.getLong("screado");
                    s.profissionalId = rs.getInt("oprof");
                    s.maoObra = rs.getDouble("omao");
                    s.material = rs.getDouble("omat");
                    s.taxa = rs.getDouble("otaxa");
                    s.prazo = nz(rs.getString("oprazo"));
                    s.nota = rs.getInt("anota");
                    lista.add(s);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar serviços do cliente: " + e.getMessage());
        }
        return lista;
    }

    public static void salvarAvaliacao(int solicitacaoId, int profissionalId, int clienteId, int nota, String comentario) throws SQLException {
        if (nota < 1 || nota > 5) throw new SQLException("Nota inválida.");
        try (Connection c = DatabaseHelper.conectar()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM solicitacoes WHERE id = ? AND cliente_id = ? AND status = 'Concluida'")) {
                ps.setInt(1, solicitacaoId); ps.setInt(2, clienteId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("O serviço ainda não foi concluído pelo profissional.");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR REPLACE INTO avaliacoes (solicitacao_id, profissional_id, cliente_id, nota, comentario, criado_em) VALUES (?, ?, ?, ?, ?, ?)")) {
                ps.setInt(1, solicitacaoId); ps.setInt(2, profissionalId); ps.setInt(3, clienteId);
                ps.setInt(4, nota); ps.setString(5, comentario == null ? "" : comentario);
                ps.setLong(6, System.currentTimeMillis());
                ps.executeUpdate();
            }
        }
    }

    public static Media mediaDoProfissional(int profissionalId) {
        Media m = new Media();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT AVG(nota), COUNT(*) FROM avaliacoes WHERE profissional_id = ?")) {
            ps.setInt(1, profissionalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { m.media = rs.getDouble(1); m.total = rs.getInt(2); }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao calcular média: " + e.getMessage());
        }
        return m;
    }

    public static List<Avaliacao> listarAvaliacoes(int profissionalId, int limite) {
        List<Avaliacao> lista = new ArrayList<>();
        String sql = "SELECT a.nota, a.comentario, a.criado_em, u.nome FROM avaliacoes a "
                + "LEFT JOIN usuarios u ON u.id = a.cliente_id WHERE a.profissional_id = ? ORDER BY a.id DESC LIMIT ?";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, profissionalId); ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avaliacao a = new Avaliacao();
                    a.clienteNome = abreviar(rs.getString("nome"));
                    a.nota = rs.getInt("nota");
                    a.comentario = nz(rs.getString("comentario"));
                    a.criadoEm = rs.getLong("criado_em");
                    lista.add(a);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar avaliações: " + e.getMessage());
        }
        return lista;
    }

    /** "Maria Souza Lima" -> "Maria L." */
    private static String abreviar(String nome) {
        if (nome == null || nome.trim().isEmpty()) return "Cliente";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0];
        return p[0] + " " + Character.toUpperCase(p[p.length - 1].charAt(0)) + ".";
    }

    // ------------------------------------------------------------------
    // NOTIFICAÇÕES E MENSAGENS NÃO LIDAS
    // ------------------------------------------------------------------
    public static void notificar(int usuarioId, String tipo, String titulo, String texto, int solicitacaoId) {
        if (usuarioId <= 0) return;
        String sql = "INSERT INTO notificacoes (usuario_id, tipo, titulo, texto, solicitacao_id, criado_em, lida) VALUES (?, ?, ?, ?, ?, ?, 0)";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, usuarioId); ps.setString(2, tipo); ps.setString(3, titulo); ps.setString(4, texto);
            ps.setInt(5, solicitacaoId); ps.setLong(6, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao criar notificação: " + e.getMessage());
        }
    }

    public static List<Notificacao> listarNotificacoes(int usuarioId, int limite) {
        List<Notificacao> lista = new ArrayList<>();
        String sql = "SELECT id, tipo, titulo, texto, solicitacao_id, criado_em, lida FROM notificacoes WHERE usuario_id = ? ORDER BY id DESC LIMIT ?";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, usuarioId); ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notificacao n = new Notificacao();
                    n.id = rs.getInt("id"); n.tipo = nz(rs.getString("tipo")); n.titulo = nz(rs.getString("titulo"));
                    n.texto = nz(rs.getString("texto")); n.solicitacaoId = rs.getInt("solicitacao_id");
                    n.criadoEm = rs.getLong("criado_em"); n.lida = rs.getInt("lida") == 1;
                    lista.add(n);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar notificações: " + e.getMessage());
        }
        return lista;
    }

    public static int contarNotificacoesNaoLidas(int usuarioId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM notificacoes WHERE usuario_id = ? AND lida = 0")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            System.err.println("Erro ao contar notificações: " + e.getMessage());
        }
        return 0;
    }

    public static void marcarNotificacaoLida(int id) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE notificacoes SET lida = 1 WHERE id = ?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao marcar notificação: " + e.getMessage());
        }
    }

    public static void marcarTodasLidas(int usuarioId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE notificacoes SET lida = 1 WHERE usuario_id = ?")) {
            ps.setInt(1, usuarioId); ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao marcar notificações: " + e.getMessage());
        }
    }

    public static int contarMensagensNaoLidas(int usuarioId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM mensagens WHERE destinatario_id = ? AND lida = 0")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            System.err.println("Erro ao contar mensagens: " + e.getMessage());
        }
        return 0;
    }

    public static int naoLidasDaConversa(int solicitacaoId, int meuId, int outroId) {
        String sql = "SELECT COUNT(*) FROM mensagens WHERE solicitacao_id = ? AND destinatario_id = ? AND remetente_id = ? AND lida = 0";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId); ps.setInt(2, meuId); ps.setInt(3, outroId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            System.err.println("Erro ao contar mensagens da conversa: " + e.getMessage());
        }
        return 0;
    }

    public static void marcarMensagensLidas(int solicitacaoId, int meuId, int outroId) {
        String sql = "UPDATE mensagens SET lida = 1 WHERE solicitacao_id = ? AND destinatario_id = ? AND remetente_id = ? AND lida = 0";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId); ps.setInt(2, meuId); ps.setInt(3, outroId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao marcar mensagens como lidas: " + e.getMessage());
        }
    }
    // ------------------------------------------------------------------
    // VÁRIOS PEDIDOS ABERTOS: contar, cancelar e editar
    // ------------------------------------------------------------------
    /** Máximo de pedidos abertos por cliente. 0 = sem limite (o cliente pode solicitar quantos serviços quiser). */
    public static final int LIMITE_ABERTOS = 0;

    public static int contarAbertas(int clienteId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM solicitacoes WHERE cliente_id = ? AND status = 'Aberta'")) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            System.err.println("Erro ao contar pedidos abertos: " + e.getMessage());
        }
        return 0;
    }

    public static int contarOrcamentosDoPedido(int solicitacaoId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM orcamentos_enviados WHERE solicitacao_id = ?")) {
            ps.setInt(1, solicitacaoId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            System.err.println("Erro ao contar orçamentos do pedido: " + e.getMessage());
        }
        return 0;
    }

    /** Cancela só se o pedido é do cliente e ainda está aberto (sem orçamento aceito). */
    public static boolean cancelarAberta(int solicitacaoId, int clienteId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE solicitacoes SET status = 'Cancelada' WHERE id = ? AND cliente_id = ? AND status = 'Aberta'")) {
            ps.setInt(1, solicitacaoId); ps.setInt(2, clienteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao cancelar pedido: " + e.getMessage());
            return false;
        }
    }

    /** Edita título, descrição e prazo, mas só se o pedido está aberto e ainda não recebeu nenhum orçamento. */
    public static boolean editarPedido(int solicitacaoId, int clienteId, String titulo, String descricao, String prazo) {
        String sql = "UPDATE solicitacoes SET titulo = ?, descricao = ?, prazo = ? WHERE id = ? AND cliente_id = ? AND status = 'Aberta' "
                + "AND NOT EXISTS (SELECT 1 FROM orcamentos_enviados o WHERE o.solicitacao_id = solicitacoes.id)";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, titulo); ps.setString(2, descricao); ps.setString(3, prazo);
            ps.setInt(4, solicitacaoId); ps.setInt(5, clienteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao editar pedido: " + e.getMessage());
            return false;
        }
    }
    // ------------------------------------------------------------------
    // TAXA DE URGÊNCIA
    // ------------------------------------------------------------------
    public static boolean ehFimDeSemana(long ms) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(ms);
        int d = c.get(java.util.Calendar.DAY_OF_WEEK);
        return d == java.util.Calendar.SATURDAY || d == java.util.Calendar.SUNDAY;
    }

    /** Pedido urgente sempre paga a taxa de urgência; em sábado/domingo soma o adicional de fim de semana. */
    public static double calcularTaxa(boolean urgente, long criadoEm, double taxaUrgencia, double taxaFds) {
        if (!urgente) return 0;
        return taxaUrgencia + (ehFimDeSemana(criadoEm) ? taxaFds : 0);
    }

    public static String descricaoTaxa(boolean urgente, long criadoEm, double taxaFds) {
        if (!urgente) return "";
        return (ehFimDeSemana(criadoEm) && taxaFds > 0) ? "Urgência + fim de semana" : "Taxa de urgência";
    }

    // ------------------------------------------------------------------
    private static String nz(String s) { return s == null ? "" : s; }

    private static String limpar(String nome) { return nome.replaceAll("[^A-Za-z0-9._-]", "_"); }
}