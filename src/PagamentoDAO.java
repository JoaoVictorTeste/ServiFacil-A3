import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Pagamento retido (simulado) com códigos de confirmação.
 * Status: Retido -> Liberado | Concluido (sem código, 72h) -> Liberado | EmDisputa -> Liberado/Parcial/Reembolsado
 *         Retido -> CanceladoCliente | CanceladoProf
 */
public class PagamentoDAO {

    public static final double COMISSAO = 0.10;                          // sobre mão de obra + taxa
    public static final long PRAZO_LIBERACAO_MS = 72L * 60 * 60 * 1000;  // conclusão sem código: 72 horas
    public static final double TAXA_CANCELAMENTO = 0.20;                 // sobre a mão de obra, após o início
    public static final int MAX_TENTATIVAS = 5;
    public static final long BLOQUEIO_MS = 10L * 60 * 1000;              // 10 minutos
    public static final int MAX_FOTOS = 5;
    public static final String PASTA = "uploads";

    private static final SecureRandom RNG = new SecureRandom();

    public static class Pagamento {
        public int id, solicitacaoId, clienteId, profissionalId, tentativas;
        public String metodo = "", status = "", motivo = "", codigoInicio = "", codigoFim = "";
        public double maoObra, material, taxa, comissao, reembolso;
        public boolean materialLiberado, semCodigo;
        public long criadoEm, iniciadoEm, concluidoEm, liberadoEm, bloqueadoAte;
        public double total() { return maoObra + material + taxa; }
        public double retido() { return maoObra + taxa; }
        public long liberaEm() { return concluidoEm + PRAZO_LIBERACAO_MS; }
    }

    public static class Carteira { public double disponivel, aLiberar; }

    public static class Movimento {
        public double valor;
        public String descricao = "";
        public long criadoEm;
    }

    public static class Evento {
        public String descricao = "";
        public long criadoEm;
    }

    public static class ResultadoCancelamento {
        public boolean ok;
        public double reembolso, taxaRetida;
        public String msg = "";
    }

    public static class ResultadoCodigo {
        public boolean ok;
        public String msg = "";
    }

    // ------------------------------------------------------------------
    public static void inicializar() {
        try (Connection c = DatabaseHelper.conectar(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS pagamentos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, solicitacao_id INTEGER NOT NULL UNIQUE, "
                    + "cliente_id INTEGER NOT NULL, profissional_id INTEGER NOT NULL, metodo TEXT, "
                    + "mao_obra REAL, material REAL, taxa REAL, comissao REAL DEFAULT 0, reembolso REAL DEFAULT 0, "
                    + "status TEXT DEFAULT 'Retido', material_liberado INTEGER DEFAULT 0, motivo TEXT DEFAULT '', "
                    + "criado_em INTEGER, iniciado_em INTEGER DEFAULT 0, concluido_em INTEGER DEFAULT 0, liberado_em INTEGER DEFAULT 0, "
                    + "codigo_inicio TEXT DEFAULT '', codigo_fim TEXT DEFAULT '', tentativas INTEGER DEFAULT 0, "
                    + "bloqueado_ate INTEGER DEFAULT 0, sem_codigo INTEGER DEFAULT 0)");
            DatabaseHelper.garantirColuna(c, "pagamentos", "codigo_inicio", "TEXT DEFAULT ''");
            DatabaseHelper.garantirColuna(c, "pagamentos", "codigo_fim", "TEXT DEFAULT ''");
            DatabaseHelper.garantirColuna(c, "pagamentos", "tentativas", "INTEGER DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "pagamentos", "bloqueado_ate", "INTEGER DEFAULT 0");
            DatabaseHelper.garantirColuna(c, "pagamentos", "sem_codigo", "INTEGER DEFAULT 0");
            st.execute("CREATE TABLE IF NOT EXISTS movimentos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, usuario_id INTEGER NOT NULL, pagamento_id INTEGER, "
                    + "valor REAL NOT NULL, descricao TEXT, criado_em INTEGER)");
            st.execute("CREATE TABLE IF NOT EXISTS pagamento_fotos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, pagamento_id INTEGER NOT NULL, caminho TEXT NOT NULL, tipo TEXT DEFAULT 'depois')");
            st.execute("CREATE TABLE IF NOT EXISTS pagamento_eventos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, pagamento_id INTEGER NOT NULL, evento TEXT, criado_em INTEGER)");

            // pagamentos feitos antes dos códigos existirem ganham códigos agora
            List<Integer> semCodigo = new ArrayList<>();
            try (ResultSet rs = st.executeQuery("SELECT id FROM pagamentos WHERE codigo_inicio IS NULL OR codigo_inicio = '' "
                    + "OR codigo_fim IS NULL OR codigo_fim = ''")) {
                while (rs.next()) semCodigo.add(rs.getInt(1));
            }
            for (int id : semCodigo) {
                String a = novoCodigo(), b = codigoDiferente(a);
                try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET codigo_inicio = ?, codigo_fim = ? WHERE id = ?")) {
                    ps.setString(1, a); ps.setString(2, b); ps.setInt(3, id); ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas de pagamento: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // apoio
    // ------------------------------------------------------------------
    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private static String nz(String s) { return s == null ? "" : s; }
    private static String limpar(String nome) { return nome.replaceAll("[^A-Za-z0-9._-]", "_"); }

    private static String novoCodigo() { return String.format("%04d", RNG.nextInt(10000)); }
    private static String codigoDiferente(String outro) {
        String c;
        do { c = novoCodigo(); } while (c.equals(outro));
        return c;
    }

    private static Pagamento mapear(ResultSet rs) throws SQLException {
        Pagamento p = new Pagamento();
        p.id = rs.getInt("id"); p.solicitacaoId = rs.getInt("solicitacao_id");
        p.clienteId = rs.getInt("cliente_id"); p.profissionalId = rs.getInt("profissional_id");
        p.metodo = nz(rs.getString("metodo")); p.status = nz(rs.getString("status")); p.motivo = nz(rs.getString("motivo"));
        p.maoObra = rs.getDouble("mao_obra"); p.material = rs.getDouble("material"); p.taxa = rs.getDouble("taxa");
        p.comissao = rs.getDouble("comissao"); p.reembolso = rs.getDouble("reembolso");
        p.materialLiberado = rs.getInt("material_liberado") == 1;
        p.criadoEm = rs.getLong("criado_em"); p.iniciadoEm = rs.getLong("iniciado_em");
        p.concluidoEm = rs.getLong("concluido_em"); p.liberadoEm = rs.getLong("liberado_em");
        p.codigoInicio = nz(rs.getString("codigo_inicio")); p.codigoFim = nz(rs.getString("codigo_fim"));
        p.tentativas = rs.getInt("tentativas"); p.bloqueadoAte = rs.getLong("bloqueado_ate");
        p.semCodigo = rs.getInt("sem_codigo") == 1;
        return p;
    }

    private static Pagamento lerUm(Connection c, String coluna, int valor) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pagamentos WHERE " + coluna + " = ?")) {
            ps.setInt(1, valor);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapear(rs) : null; }
        }
    }

    public static Pagamento buscarPorSolicitacao(int solicitacaoId) {
        try (Connection c = DatabaseHelper.conectar()) { return lerUm(c, "solicitacao_id", solicitacaoId); }
        catch (SQLException e) { System.err.println("Erro ao ler pagamento: " + e.getMessage()); return null; }
    }

    public static Pagamento buscarPorId(int id) {
        try (Connection c = DatabaseHelper.conectar()) { return lerUm(c, "id", id); }
        catch (SQLException e) { System.err.println("Erro ao ler pagamento: " + e.getMessage()); return null; }
    }

    private static void credito(Connection c, int usuarioId, int pagId, double valor, String desc) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO movimentos (usuario_id, pagamento_id, valor, descricao, criado_em) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, usuarioId); ps.setInt(2, pagId); ps.setDouble(3, round2(valor));
            ps.setString(4, desc); ps.setLong(5, System.currentTimeMillis());
            ps.executeUpdate();
        }
    }

    private static void evento(Connection c, int pagId, String texto) {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO pagamento_eventos (pagamento_id, evento, criado_em) VALUES (?, ?, ?)")) {
            ps.setInt(1, pagId); ps.setString(2, texto); ps.setLong(3, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("Erro ao registrar evento: " + e.getMessage()); }
    }

    public static List<Evento> listarEventos(int pagId) {
        List<Evento> lista = new ArrayList<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT evento, criado_em FROM pagamento_eventos WHERE pagamento_id = ? ORDER BY id")) {
            ps.setInt(1, pagId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { Evento e = new Evento(); e.descricao = nz(rs.getString(1)); e.criadoEm = rs.getLong(2); lista.add(e); }
            }
        } catch (SQLException e) { System.err.println("Erro ao listar eventos: " + e.getMessage()); }
        return lista;
    }

    public static List<String> listarFotos(int pagId) {
        List<String> lista = new ArrayList<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT caminho FROM pagamento_fotos WHERE pagamento_id = ? ORDER BY id")) {
            ps.setInt(1, pagId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { String p = rs.getString(1); if (p != null && new File(p).exists()) lista.add(p); }
            }
        } catch (SQLException e) { System.err.println("Erro ao listar fotos: " + e.getMessage()); }
        return lista;
    }

    // ------------------------------------------------------------------
    // PAGAR (valor fica retido e o app gera os dois códigos)
    // ------------------------------------------------------------------
    public static int registrar(int solicitacaoId, int clienteId, int profissionalId, String metodo,
                                double maoObra, double material, double taxa) throws SQLException {
        String a = novoCodigo(), b = codigoDiferente(a);
        try (Connection c = DatabaseHelper.conectar()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pagamentos (solicitacao_id, cliente_id, profissional_id, metodo, mao_obra, material, taxa, status, criado_em, codigo_inicio, codigo_fim) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Retido', ?, ?, ?)")) {
                ps.setInt(1, solicitacaoId); ps.setInt(2, clienteId); ps.setInt(3, profissionalId);
                ps.setString(4, metodo); ps.setDouble(5, maoObra); ps.setDouble(6, material); ps.setDouble(7, taxa);
                ps.setLong(8, System.currentTimeMillis()); ps.setString(9, a); ps.setString(10, b);
                ps.executeUpdate();
            }
            int id = -1;
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) id = rs.getInt(1);
            }
            if (id > 0) evento(c, id, "Pagamento realizado (" + metodo + "): valor retido pelo app");
            return id;
        }
    }

    public static void desfazer(int pagamentoId) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pagamentos WHERE id = ?")) {
            ps.setInt(1, pagamentoId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("Erro ao desfazer pagamento: " + e.getMessage()); }
    }

    // ------------------------------------------------------------------
    // CONFERÊNCIA DO CÓDIGO (com limite de tentativas)
    // ------------------------------------------------------------------
    private static ResultadoCodigo conferir(Connection c, Pagamento p, String digitado, boolean inicio) throws SQLException {
        ResultadoCodigo r = new ResultadoCodigo();
        long agora = System.currentTimeMillis();
        if (p.bloqueadoAte > agora) {
            long min = (p.bloqueadoAte - agora + 59_999L) / 60_000L;
            r.msg = "Muitas tentativas erradas. Tente de novo em " + min + " min.";
            return r;
        }
        String esperado = inicio ? p.codigoInicio : p.codigoFim;
        String d = digitado == null ? "" : digitado.trim();
        if (!esperado.isEmpty() && esperado.equals(d)) {
            try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET tentativas = 0, bloqueado_ate = 0 WHERE id = ?")) {
                ps.setInt(1, p.id); ps.executeUpdate();
            }
            r.ok = true;
            return r;
        }
        int t = p.tentativas + 1;
        if (t >= MAX_TENTATIVAS) {
            try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET tentativas = 0, bloqueado_ate = ? WHERE id = ?")) {
                ps.setLong(1, agora + BLOQUEIO_MS); ps.setInt(2, p.id); ps.executeUpdate();
            }
            evento(c, p.id, "Campo de código bloqueado por 10 minutos (tentativas erradas)");
            r.msg = "Código incorreto. Muitas tentativas: o campo ficou bloqueado por 10 minutos.";
        } else {
            try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET tentativas = ? WHERE id = ?")) {
                ps.setInt(1, t); ps.setInt(2, p.id); ps.executeUpdate();
            }
            int restam = MAX_TENTATIVAS - t;
            r.msg = "Código incorreto. Restam " + restam + (restam == 1 ? " tentativa." : " tentativas.");
        }
        return r;
    }

    // ------------------------------------------------------------------
    // INICIAR (código de início) e CONCLUIR (código de conclusão)
    // ------------------------------------------------------------------
    private static void iniciarInterno(Connection c, Pagamento p) throws SQLException {
        if (p.iniciadoEm > 0) return;
        try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET iniciado_em = ? WHERE id = ?")) {
            ps.setLong(1, System.currentTimeMillis()); ps.setInt(2, p.id); ps.executeUpdate();
        }
        if (p.material > 0 && !p.materialLiberado) {
            credito(c, p.profissionalId, p.id, p.material, "Material liberado (serviço iniciado)");
            try (PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET material_liberado = 1 WHERE id = ?")) {
                ps.setInt(1, p.id); ps.executeUpdate();
            }
        }
    }

    private static void marcarConcluidoInterno(Connection c, Pagamento p, boolean semCodigo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE pagamentos SET status = 'Concluido', concluido_em = ?, sem_codigo = ? WHERE id = ?")) {
            ps.setLong(1, System.currentTimeMillis()); ps.setInt(2, semCodigo ? 1 : 0); ps.setInt(3, p.id); ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET status = 'Concluida' WHERE id = ? AND status = 'Contratada'")) {
            ps.setInt(1, p.solicitacaoId); ps.executeUpdate();
        }
    }

    public static ResultadoCodigo iniciarComCodigo(int solicitacaoId, String codigo) {
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                ResultadoCodigo r = new ResultadoCodigo();
                Pagamento p = lerUm(c, "solicitacao_id", solicitacaoId);
                if (p == null || !"Retido".equals(p.status)) { c.rollback(); r.msg = "Este serviço não está aguardando início."; return r; }
                if (p.iniciadoEm > 0) { c.rollback(); r.msg = "O serviço já foi iniciado."; return r; }
                r = conferir(c, p, codigo, true);
                if (!r.ok) { c.commit(); return r; }      // grava a contagem de tentativas
                iniciarInterno(c, p);
                evento(c, p.id, "Serviço iniciado (código de início confirmado pelo cliente)");
                c.commit();
                return r;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) {
            System.err.println("Erro ao iniciar serviço: " + e.getMessage());
            ResultadoCodigo r = new ResultadoCodigo(); r.msg = "Erro ao acessar o banco de dados."; return r;
        }
    }

    /** O profissional digita o código de conclusão que o cliente informou: libera o pagamento na hora. */
    public static ResultadoCodigo concluirComCodigo(int solicitacaoId, String codigo) {
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                ResultadoCodigo r = new ResultadoCodigo();
                Pagamento p = lerUm(c, "solicitacao_id", solicitacaoId);
                if (p == null || !"Retido".equals(p.status)) { c.rollback(); r.msg = "Este serviço não pode mais ser concluído."; return r; }
                if (p.iniciadoEm == 0) { c.rollback(); r.msg = "Inicie o serviço com o código de início antes de concluir."; return r; }
                r = conferir(c, p, codigo, false);
                if (!r.ok) { c.commit(); return r; }
                marcarConcluidoInterno(c, p, false);
                evento(c, p.id, "Conclusão confirmada com o código do cliente");
                resolverInterno(c, p, 0);
                c.commit();
                return r;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) {
            System.err.println("Erro ao concluir com código: " + e.getMessage());
            ResultadoCodigo r = new ResultadoCodigo(); r.msg = "Erro ao acessar o banco de dados."; return r;
        }
    }

    /** O cliente confirma a conclusão direto pelo app (sem código) e libera o pagamento. */
    public static boolean concluirPeloCliente(int solicitacaoId) {
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                Pagamento p = lerUm(c, "solicitacao_id", solicitacaoId);
                if (p == null || !"Retido".equals(p.status)) { c.rollback(); return false; }
                iniciarInterno(c, p);
                marcarConcluidoInterno(c, p, false);
                evento(c, p.id, "Cliente confirmou a conclusão pelo app");
                resolverInterno(c, p, 0);
                c.commit();
                return true;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { System.err.println("Erro ao confirmar conclusão: " + e.getMessage()); return false; }
    }

    /** Conclusão sem código: exige fotos. O cliente tem 72h para confirmar ou abrir disputa. */
    public static ResultadoCodigo concluirSemCodigo(int solicitacaoId, List<File> fotos) {
        ResultadoCodigo r = new ResultadoCodigo();
        try (Connection c = DatabaseHelper.conectar()) {
            Pagamento p = lerUm(c, "solicitacao_id", solicitacaoId);
            if (p == null || !"Retido".equals(p.status)) { r.msg = "Este serviço não pode mais ser concluído."; return r; }
            if (fotos == null || fotos.isEmpty()) { r.msg = "Anexe ao menos uma foto do serviço concluído."; return r; }

            List<String> salvos = new ArrayList<>();
            Path dir = Paths.get(PASTA, "conclusao", "p" + p.id);
            try { Files.createDirectories(dir); } catch (IOException e) { System.err.println("Erro ao criar pasta: " + e.getMessage()); }
            for (File f : fotos) {
                if (salvos.size() >= MAX_FOTOS) break;
                try {
                    Path d = dir.resolve(System.currentTimeMillis() + "_" + salvos.size() + "_" + limpar(f.getName()));
                    Files.copy(f.toPath(), d, StandardCopyOption.REPLACE_EXISTING);
                    salvos.add(d.toString());
                } catch (IOException e) { System.err.println("Erro ao copiar foto: " + e.getMessage()); }
            }
            if (salvos.isEmpty()) { r.msg = "Não foi possível salvar as fotos."; return r; }

            c.setAutoCommit(false);
            try {
                iniciarInterno(c, p);
                marcarConcluidoInterno(c, p, true);
                for (String caminho : salvos) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO pagamento_fotos (pagamento_id, caminho, tipo) VALUES (?, ?, 'depois')")) {
                        ps.setInt(1, p.id); ps.setString(2, caminho); ps.executeUpdate();
                    }
                }
                evento(c, p.id, "Profissional concluiu SEM código (" + salvos.size() + " foto(s) enviada(s)); cliente tem 72h para confirmar ou contestar");
                c.commit();
                r.ok = true;
                return r;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) {
            System.err.println("Erro ao concluir sem código: " + e.getMessage());
            r.msg = "Erro ao acessar o banco de dados.";
            return r;
        }
    }

    // ------------------------------------------------------------------
    // LIBERAR / REEMBOLSAR
    // ------------------------------------------------------------------
    private static void resolverInterno(Connection c, Pagamento p, double pct) throws SQLException {
        double reemb = round2(p.retido() * pct);
        double paga = round2(p.retido() - reemb);
        double com = round2(paga * COMISSAO);
        if (paga > 0) credito(c, p.profissionalId, p.id, paga - com, pct > 0 ? "Pagamento parcial liberado" : "Pagamento liberado");
        String novo = pct <= 0 ? "Liberado" : (pct >= 1 ? "Reembolsado" : "Parcial");
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE pagamentos SET status = ?, comissao = ?, reembolso = ?, liberado_em = ? WHERE id = ?")) {
            ps.setString(1, novo); ps.setDouble(2, com); ps.setDouble(3, reemb);
            ps.setLong(4, System.currentTimeMillis()); ps.setInt(5, p.id); ps.executeUpdate();
        }
        evento(c, p.id, pct <= 0 ? "Pagamento liberado ao profissional"
                : "Resolvido com reembolso de " + (int) Math.round(pct * 100) + "% ao cliente");
    }

    /** pctReembolso: 0 = libera tudo ao profissional, 1 = devolve tudo ao cliente, entre 0 e 1 = parcial. */
    public static boolean resolver(int pagamentoId, double pctReembolso) {
        final double pct = Math.max(0, Math.min(1, pctReembolso));
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                Pagamento p = lerUm(c, "id", pagamentoId);
                if (p == null || !("Concluido".equals(p.status) || "EmDisputa".equals(p.status))) { c.rollback(); return false; }
                resolverInterno(c, p, pct);
                c.commit();
                return true;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { System.err.println("Erro ao liberar pagamento: " + e.getMessage()); return false; }
    }

    /** Libera sozinho as conclusões sem código que passaram de 72h sem contestação. */
    public static List<Pagamento> liberarVencidos() {
        List<Integer> ids = new ArrayList<>();
        long limite = System.currentTimeMillis() - PRAZO_LIBERACAO_MS;
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM pagamentos WHERE status = 'Concluido' AND concluido_em > 0 AND concluido_em < ?")) {
            ps.setLong(1, limite);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) ids.add(rs.getInt(1)); }
        } catch (SQLException e) { System.err.println("Erro ao procurar pagamentos vencidos: " + e.getMessage()); }
        List<Pagamento> feitos = new ArrayList<>();
        for (int id : ids) if (resolver(id, 0)) { Pagamento p = buscarPorId(id); if (p != null) feitos.add(p); }
        return feitos;
    }

    public static boolean abrirDisputa(int pagamentoId, String motivo) {
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE pagamentos SET status = 'EmDisputa', motivo = ? WHERE id = ? AND status = 'Concluido'")) {
            ps.setString(1, motivo); ps.setInt(2, pagamentoId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) evento(c, pagamentoId, "Cliente abriu disputa: " + motivo);
            return ok;
        } catch (SQLException e) { System.err.println("Erro ao abrir disputa: " + e.getMessage()); return false; }
    }

    // ------------------------------------------------------------------
    // CANCELAMENTO (só antes da conclusão)
    // ------------------------------------------------------------------
    /** Quanto o cliente perde se cancelar agora (0 se o profissional ainda não iniciou com o código). */
    public static double taxaCancelamentoCliente(Pagamento p) {
        if (p == null || p.iniciadoEm == 0) return 0;
        return Math.min(p.retido(), round2(p.maoObra * TAXA_CANCELAMENTO + p.taxa));
    }

    public static ResultadoCancelamento cancelar(int solicitacaoId, boolean porCliente) {
        ResultadoCancelamento r = new ResultadoCancelamento();
        try (Connection c = DatabaseHelper.conectar()) {
            c.setAutoCommit(false);
            try {
                Pagamento p = lerUm(c, "solicitacao_id", solicitacaoId);
                if (p == null || !"Retido".equals(p.status)) {
                    c.rollback(); r.msg = "Este serviço não pode mais ser cancelado."; return r;
                }
                String novo; double com = 0;
                if (!porCliente) {
                    r.reembolso = p.total();
                    if (p.materialLiberado) credito(c, p.profissionalId, p.id, -p.material, "Estorno de material (cancelado pelo profissional)");
                    novo = "CanceladoProf";
                } else {
                    double fee = taxaCancelamentoCliente(p);
                    r.taxaRetida = fee;
                    r.reembolso = (p.iniciadoEm == 0) ? p.total() : round2(p.retido() - fee);
                    if (fee > 0) {
                        com = round2(fee * COMISSAO);
                        credito(c, p.profissionalId, p.id, fee - com, "Taxa de cancelamento");
                    }
                    novo = "CanceladoCliente";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE pagamentos SET status = ?, reembolso = ?, comissao = ?, liberado_em = ? WHERE id = ?")) {
                    ps.setString(1, novo); ps.setDouble(2, r.reembolso); ps.setDouble(3, com);
                    ps.setLong(4, System.currentTimeMillis()); ps.setInt(5, p.id); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE solicitacoes SET status = 'Cancelada' WHERE id = ?")) {
                    ps.setInt(1, solicitacaoId); ps.executeUpdate();
                }
                evento(c, p.id, porCliente ? "Cancelado pelo cliente (reembolso " + round2(r.reembolso) + ")"
                        : "Cancelado pelo profissional (reembolso integral ao cliente)");
                c.commit();
                r.ok = true;
                return r;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) {
            System.err.println("Erro ao cancelar: " + e.getMessage());
            r.msg = "Erro ao cancelar no banco de dados.";
            return r;
        }
    }
    /** Endereço completo do cliente: só é entregue ao profissional contratado enquanto o serviço está pago e em andamento. */
    public static String enderecoLiberado(int solicitacaoId, int profissionalId) {
        String sql = "SELECT s.endereco_completo FROM solicitacoes s JOIN pagamentos p ON p.solicitacao_id = s.id "
                + "WHERE s.id = ? AND p.profissional_id = ? AND p.status = 'Retido'";
        try (Connection c = DatabaseHelper.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, solicitacaoId); ps.setInt(2, profissionalId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return nz(rs.getString(1)); }
        } catch (SQLException e) { System.err.println("Erro ao ler endereço: " + e.getMessage()); }
        return "";
    }
    // ------------------------------------------------------------------
    // CARTEIRA DO PROFISSIONAL (simulada)
    // ------------------------------------------------------------------
    public static Carteira carteira(int usuarioId) {
        Carteira w = new Carteira();
        try (Connection c = DatabaseHelper.conectar()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(valor), 0) FROM movimentos WHERE usuario_id = ?")) {
                ps.setInt(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) w.disponivel = rs.getDouble(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COALESCE(SUM((mao_obra + taxa) * (1 - ?) + CASE WHEN material_liberado = 0 THEN material ELSE 0 END), 0) "
                            + "FROM pagamentos WHERE profissional_id = ? AND status IN ('Retido', 'Concluido', 'EmDisputa')")) {
                ps.setDouble(1, COMISSAO); ps.setInt(2, usuarioId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) w.aLiberar = rs.getDouble(1); }
            }
        } catch (SQLException e) { System.err.println("Erro ao ler carteira: " + e.getMessage()); }
        return w;
    }

    public static double sacar(int usuarioId) {
        double v = carteira(usuarioId).disponivel;
        if (v <= 0) return 0;
        try (Connection c = DatabaseHelper.conectar()) { credito(c, usuarioId, 0, -v, "Saque (simulado)"); }
        catch (SQLException e) { System.err.println("Erro ao sacar: " + e.getMessage()); return 0; }
        return v;
    }

    public static List<Movimento> listarMovimentos(int usuarioId, int limite) {
        List<Movimento> lista = new ArrayList<>();
        try (Connection c = DatabaseHelper.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT valor, descricao, criado_em FROM movimentos WHERE usuario_id = ? ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, usuarioId); ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimento m = new Movimento();
                    m.valor = rs.getDouble("valor"); m.descricao = nz(rs.getString("descricao")); m.criadoEm = rs.getLong("criado_em");
                    lista.add(m);
                }
            }
        } catch (SQLException e) { System.err.println("Erro ao listar movimentos: " + e.getMessage()); }
        return lista;
    }
}