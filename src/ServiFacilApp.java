import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.io.File;
import java.sql.*;
import java.util.regex.Pattern;


public class ServiFacilApp extends JFrame implements Tema {

    // O banco de dados agora fica em DatabaseHelper.java e as senhas em SenhaUtil.java

    // =====================================================================
    // ---------- TEMA ESCURO ----------
    //  =====================================================================


    private final CardLayout clienteCards = new CardLayout();
    private final JPanel clientePanel = new JPanel(clienteCards);
    private final CardLayout mainCards = new CardLayout();
    private final JPanel mainPanel = new JPanel(mainCards);
    private final CardLayout outerCards = new CardLayout();
    private final JPanel outerPanel = new JPanel(outerCards);
    private final CardLayout loginCards = new CardLayout();
    private final JPanel loginPanel = new JPanel(loginCards);

    private String categoriaEscolhida = "";
    /** Profissional compatível com o pedido + o orçamento dele (null = ainda não enviou). */
    private static class Candidato {
        PerfilDAO.Resumo perfil;
        SolicitacaoDAO.OrcamentoEnviado orcamento;
    }

    /** Círculo girando ("carregando"). */

    private static class Categoria {
        final String nome, descricao, icone;
        final Color cor;
        Categoria(String nome, String descricao, Color cor, String icone) {
            this.nome = nome; this.descricao = descricao; this.cor = cor; this.icone = icone;
        }
    }

    private static final Categoria[] CATEGORIAS = {
            new Categoria("Pintura", "Paredes, portões e texturas", new Color(255, 112, 82), "Pintura"),
            new Categoria("Elétrica", "Tomadas, chuveiro e fiação", new Color(255, 190, 40), "Elétrica"),
            new Categoria("Hidráulica", "Vazamentos e encanamento", new Color(45, 170, 255), "Hidráulica"),
            new Categoria("Pedreiro", "Reformas, reboco e piso", new Color(226, 120, 84), "Pedreiro"),
            new Categoria("Marcenaria", "Móveis sob medida e reparos", new Color(196, 142, 92), "Marcenaria"),
            new Categoria("Limpeza", "Faxina comum e pós-obra", new Color(38, 210, 170), "Limpeza"),
            new Categoria("Ar-condicionado", "Instalação e higienização", new Color(110, 160, 255), "Ar-condicionado"),
            new Categoria("Outros", "Conte o que você precisa", new Color(160, 130, 255), "Ver todas"),
    };

    private static final int MAX_CATEGORIAS_HOME = 7;

    private JLabel descricaoCategoriaLabel;
    private JPanel gridCategoriasSelecao;
    private JTextField filtroCategoriasField;

    private JTextArea descricaoArea;
    private JTextField localizacaoField;
    private JComboBox<String> categoriaCombo;
    private JToggleButton generoHomemBtn, generoMulherBtn;
    private ButtonGroup generoGrupoCliente;
    private JTextField designerField;
    private JTextField maoObraField;
    private JTextField materialField;
    private JLabel profErroLabel;
    private JPanel profEnvioPanel;
    private JPanel profConfirmadoPanel;
    private int estrelasSelecionadas = 0;
    private JLabel[] estrelasLabels;
    private JLabel estrelasErro;
    private JLabel chatNomeLabel;
    private JPanel chatMensagensPanel;
    private JScrollPane chatScroll;
    private String profissionalSelecionado = "Carlos";

    private CircleAvatar perfilAvatar;
    private JLabel perfilNomeLabel;
    private JLabel perfilNotaLabel;
    private JLabel perfilEspecialidadeLabel;
    private JLabel perfilLocalDistLabel;
    private JPanel perfilDisponivelWrap;
    private JLabel perfilPrecoLabel;
    private JLabel perfilPrazoLabel;
    private JLabel perfilBioLabel;
    private JLabel perfilMediaAvaliacaoLabel;
    private final CardLayout perfilTabsCardLayout = new CardLayout();
    private final JPanel perfilTabsPanel = new JPanel(perfilTabsCardLayout);
    private JButton perfilTabSobreBtn, perfilTabPortfolioBtn;

    private final java.util.List<RoundedPanel> orcamentoCardsRefs = new java.util.ArrayList<>();
    private final java.util.List<JRadioButton> orcamentoRadiosRefs = new java.util.ArrayList<>();
    private String[] orcamentoNomesRefs = new String[0];
    private String[] orcamentoPrecosRefs = new String[0];
    private JButton resumoContinuarBtn;
    private JLabel resumoContinuarSubLabel;
    private String orcamentoEscolhido = "Carlos";
    private JButton sideConversas, bottomConversas;
    private JPanel conversasListaPanel, conversasDireitaPanel;
    private final CardLayout conversasCards = new CardLayout();
    private ChatPanel conversasChat;
    private String assinaturaConversas = "";
    private int conversaAbertaSol = -1, conversaAbertaOutro = -1;
    private javax.swing.Timer timerConversas;
    private JPanel historicoListaWrap, perfilAvaliacoesPanel;
    private int avaliacaoSolId = -1, avaliacaoProfId = -1;
    private JTextArea avaliacaoComentarioArea;
    private JLabel perfilEstrelasLabel, configAvalInfo;
    private SinoBadge sinoRef;
    private JPanel notifListaPanel;
    private JComponent telaNotificacoesRef;
    private String assinaturaNotif = "";
    private javax.swing.Timer timerNotif;
    private int indicadoresUsuario = -1, ultimoNotif = 0, ultimoMsgs = 0;
    private JPanel favoritosListaPanel;
    private JButton perfilFavBtn;
    private JCheckBox ppUrgenciaCk;
    private JTextField ppTaxaUrgField, ppTaxaFdsField;
    private JComboBox<String> urgCategoriaCombo;
    private JToggleButton urgHomemBtn, urgMulherBtn;
    private ButtonGroup urgGeneroGrupo;
    private JTextField urgLocalField;
    private JPanel urgListaPanel, pagTaxaLinha;
    private JLabel urgAvisoLabel, pagTaxaTitulo, pagTaxaVal;
    private int solicitacaoAtualAlvo = 0;
    private String pagMetodo = "Pix";
    private boolean solicitacaoAtualMatCliente = false;
    private JCheckBox descMatClienteCk;
    private javax.swing.Timer timerPagamentos;
    private JLabel concluidoCodigoLabel;
    private int orcOrdem = 0;                       // 0 = menor preço, 1 = melhor avaliação, 2 = menor prazo
    private boolean orcSoDisponivel = false, orcSoCompleto = false;
    private String orcBusca = "";
    private final java.util.List<RoundedPanel> orcPills = new java.util.ArrayList<>();
    private java.util.List<Candidato> orcTodos = new java.util.ArrayList<>();
    private boolean vitrineExpandida = false;
    private JCheckBox lembrarCk;
    private JLabel pagVerifLabel, perfilCheckBadge, perfilVerifTop;
    private static final java.util.prefs.Preferences PREFS = java.util.prefs.Preferences.userNodeForPackage(ServiFacilApp.class);

    private static class Usuario {
        int id;
        String nome, email, cpf, senhaHash, tipo;
        Image foto;
        String telefone = "";
        String endereco = "";
        String sobre = "";
        String formaPagamento = "Pix";
        String cartaoMascarado;
        String cartaoTitular;
        Usuario(String nome, String email, String cpf, String senhaHash, String tipo) {
            this.nome = nome; this.email = email; this.cpf = cpf; this.senhaHash = senhaHash; this.tipo = tipo;
        }
    }

    private Usuario usuarioLogado;
    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private JPanel headerContainer;
    private JLabel saudacaoLabel;
    private JButton sideInicio, sideCategorias, sideServicos, sideFavoritos, sideNotificacoes, sideConfig;
    private CircleAvatar userAvatarRef;
    private JLabel userNomeTopo;

    // Campos das Configurações
    private CircleAvatar configAvatarPreview;
    private JTextField configNomeField, configEmailField, configTelefoneField, configEnderecoField;
    private JTextArea configSobreArea;
    private JLabel configTipoLabel;
    private JPanel configTipoBadgeWrap;
    private JLabel configPerfilErro;
    private JPasswordField configSenhaAtualField, configNovaSenhaField, configConfirmarSenhaField;
    private JLabel configSenhaErro;
    private JRadioButton configPixRb, configCartaoRb;
    private JPanel configCartaoCamposPanel;
    private JTextField configCartaoTitularField, configCartaoNumeroField, configCartaoValidadeField;
    private JLabel configPagamentoErro, configPagamentoResumo;

    // ---- Perfil profissional editável (aba nas Configurações) ----
    private JButton tabPerfilProfissionalBtn;
    private CircleAvatar ppAvatar;
    private JTextField ppApelidoField, ppLocalizacaoField, ppPrazoField, ppEspecialidadesField, ppPrecoField;
    private JTextField ppWhatsappField, ppInstagramField, ppFacebookField;
    private JComboBox<String> ppProfissaoCombo;
    private JTextArea ppSobreArea;
    private JCheckBox ppPrecoCombinarCk, ppDisponivelCk;
    private JLabel ppErroLabel;
    private JPanel ppFotosPanel;
    private JToggleButton ppGeneroHomemBtn, ppGeneroMulherBtn;
    private ButtonGroup ppGeneroGrupo;



    // ---- Página pública do profissional (o que o cliente vê) ----
    private JPanel perfilChipsPanel, perfilFatosPanel, perfilPortfolioGrid;
    private JPanel gridProfDestaque;
    private int perfilUidForcado = -1;

    // ---- Tela inicial do profissional: solicitações de clientes ----
    private JPanel profListaPanel, profDetalhePanel, profServicosLista;
    private JLabel profStatNovas, profStatUrgentes, profStatEnviados, profAvisoLabel;
    private CampoBusca profBuscaField;
    private String profFiltro = "Todos";
    private final java.util.List<RoundedPanel> profChips = new java.util.ArrayList<>();
    private final java.util.List<String> profChipsNomes = new java.util.ArrayList<>();
    private java.util.List<SolicitacaoDAO.Solicitacao> profCompativeis = new java.util.ArrayList<>();
    private SolicitacaoDAO.Solicitacao profSelecionada;
    private String profLocalizacaoAtual = "";

    // ---- Formulário do cliente (tela "Descreva o serviço") ----
    private JTextField descTituloField, descPrazoField;
    private JCheckBox descUrgenteCk;
    private JLabel descFotosLabel;
    private final java.util.List<File> descFotosSelecionadas = new java.util.ArrayList<>();

    private static final int LARGURA_LIMITE_MOBILE = 760;
    private JPanel appContainerRef;
    private JPanel sidebarPanel;
    private JPanel bottomNavPanel;
    private JPanel searchWrapRef;
    private boolean modoMobileAtual = false;
    private JButton bottomInicio, bottomCategorias, bottomServicos, bottomFavoritos, bottomNotificacoes, bottomConfig;
    private JTextField endCepField, endRuaField, endComplField, endBairroField, endCidadeField, endUfField;
    private JLabel endErroLabel;
    private JPanel configEnderecoCard;
    private JTextField descBairroField, descRuaField;

    public ServiFacilApp() {
        DatabaseHelper.inicializarBanco();
        PerfilDAO.inicializar();
        SolicitacaoDAO.inicializar();
        PagamentoDAO.inicializar();

        setTitle("ServiFácil");
        setSize(1150, 720);
        setMinimumSize(new Dimension(360, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CINZA_FUNDO);
        setLayout(new BorderLayout());

        semearContasDemo();

        JPanel appContainer = new JPanel(new BorderLayout());
        appContainer.setOpaque(false);
        appContainerRef = appContainer;

        sidebarPanel = criarSidebar();
        bottomNavPanel = criarBottomNav();
        appContainer.add(sidebarPanel, BorderLayout.WEST);

        headerContainer = criarTopBar();
        appContainer.add(headerContainer, BorderLayout.NORTH);
        appContainer.add(criarConteudo(), BorderLayout.CENTER);

        appContainer.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                aplicarLayoutResponsivo(appContainer.getWidth());
            }
        });

        outerPanel.setOpaque(false);
        outerPanel.add(criarTelaLogin(), "login");
        outerPanel.add(appContainer, "app");
        outerCards.show(outerPanel, "login");

        add(outerPanel, BorderLayout.CENTER);
    }

    private static class TemaEscuro extends DefaultMetalTheme {
        private static final ColorUIResource P1 = new ColorUIResource(79, 140, 255);
        private static final ColorUIResource P2 = new ColorUIResource(60, 100, 200);
        private static final ColorUIResource P3 = new ColorUIResource(48, 78, 160);
        private static final ColorUIResource S1 = new ColorUIResource(46, 56, 104);
        private static final ColorUIResource S2 = new ColorUIResource(78, 90, 140);
        private static final ColorUIResource S3 = new ColorUIResource(22, 28, 56);
        private static final ColorUIResource CLARO = new ColorUIResource(232, 236, 255);
        private static final ColorUIResource ESCURO_CAMPO = new ColorUIResource(18, 23, 48);
        private final FontUIResource fonte = new FontUIResource(new Font(FAMILIA, Font.PLAIN, 13));

        @Override public String getName() { return "ServiFacil Escuro"; }
        @Override protected ColorUIResource getPrimary1() { return P1; }
        @Override protected ColorUIResource getPrimary2() { return P2; }
        @Override protected ColorUIResource getPrimary3() { return P3; }
        @Override protected ColorUIResource getSecondary1() { return S1; }
        @Override protected ColorUIResource getSecondary2() { return S2; }
        @Override protected ColorUIResource getSecondary3() { return S3; }
        @Override protected ColorUIResource getWhite() { return ESCURO_CAMPO; }
        @Override protected ColorUIResource getBlack() { return CLARO; }
        @Override public FontUIResource getControlTextFont() { return fonte; }
        @Override public FontUIResource getSystemTextFont() { return fonte; }
        @Override public FontUIResource getUserTextFont() { return fonte; }
        @Override public FontUIResource getMenuTextFont() { return fonte; }
        @Override public FontUIResource getWindowTitleFont() { return fonte; }
        @Override public FontUIResource getSubTextFont() { return fonte; }
    }

    private static void aplicarTemaGlobal() {
        UIManager.put("Panel.background", CINZA_FUNDO);
        UIManager.put("OptionPane.background", SUPERFICIE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("TextField.caretForeground", TEXTO);
        UIManager.put("PasswordField.caretForeground", TEXTO);
        UIManager.put("TextArea.caretForeground", TEXTO);
        UIManager.put("TextField.selectionBackground", AZUL);
        UIManager.put("TextArea.selectionBackground", AZUL);
        UIManager.put("PasswordField.selectionBackground", AZUL);
        UIManager.put("ToolTip.background", SUPERFICIE_ALTA);
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDA));
        UIManager.put("Button.gradient", null);
        UIManager.put("CheckBox.gradient", null);
        UIManager.put("RadioButton.gradient", null);
        UIManager.put("ToggleButton.gradient", null);
        UIManager.put("ScrollBar.gradient", null);
    }

    private static Color mix(Color a, Color b, double t) { return Tema.mix(a, b, t); }

    private void aplicarLayoutResponsivo(int largura) {
        boolean mobile = largura > 0 && largura < LARGURA_LIMITE_MOBILE;
        if (mobile == modoMobileAtual && largura > 0) return;
        modoMobileAtual = mobile;

        appContainerRef.remove(sidebarPanel);
        appContainerRef.remove(bottomNavPanel);
        if (mobile) {
            appContainerRef.add(bottomNavPanel, BorderLayout.SOUTH);
        } else {
            appContainerRef.add(sidebarPanel, BorderLayout.WEST);
        }
        ajustarTopBarResponsivo(mobile);

        appContainerRef.revalidate();
        appContainerRef.repaint();
    }

    private void ajustarTopBarResponsivo(boolean mobile) {
        if (searchWrapRef != null) searchWrapRef.setVisible(!mobile);
        if (userNomeTopo != null) userNomeTopo.setVisible(!mobile);
    }

    private void semearContasDemo() {
        cadastrarUsuario("João Victor", "joao@demo.com", "52998224725", "123456", "Cliente");
        cadastrarUsuario("Carlos Profissional", "profissional@demo.com", "11144477735", "123456", "Profissional");
    }

    private String hashSenha(String senha) {
        return SenhaUtil.gerarHash(senha);
    }

    private boolean emailValido(String email) {
        return email != null && EMAIL_REGEX.matcher(email.trim()).matches();
    }

    private boolean cpfValido(String cpfBruto) {
        if (cpfBruto == null) return false;
        String cpf = cpfBruto.replaceAll("[^0-9]", "");
        if (cpf.length() != 11) return false;
        boolean todosIguais = true;
        for (int i = 1; i < cpf.length(); i++) {
            if (cpf.charAt(i) != cpf.charAt(0)) { todosIguais = false; break; }
        }
        if (todosIguais) return false;
        try {
            int soma = 0;
            for (int i = 0; i < 9; i++) soma += (cpf.charAt(i) - '0') * (10 - i);
            int resto = soma % 11;
            int dv1 = (resto < 2) ? 0 : 11 - resto;
            if (dv1 != (cpf.charAt(9) - '0')) return false;

            soma = 0;
            for (int i = 0; i < 10; i++) soma += (cpf.charAt(i) - '0') * (11 - i);
            resto = soma % 11;
            int dv2 = (resto < 2) ? 0 : 11 - resto;
            return dv2 == (cpf.charAt(10) - '0');
        } catch (Exception e) {
            return false;
        }
    }

    private boolean cadastrarUsuario(String nome, String email, String cpf, String senha, String tipo) {
        String sql = "INSERT INTO usuarios (nome, email, cpf, senhaHash, tipo, formaPagamento) VALUES (?, ?, ?, ?, ?, 'Pix')";
        try (Connection conn = DatabaseHelper.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, email.trim().toLowerCase());
            pstmt.setString(3, cpf.replaceAll("[^0-9]", ""));
            pstmt.setString(4, hashSenha(senha));
            pstmt.setString(5, tipo);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (!msg.contains("UNIQUE")) {
                System.err.println("Erro ao cadastrar usuário: " + msg);
            }
            return false;
        }
    }

    private Usuario autenticar(String email, String senha) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        try (Connection conn = DatabaseHelper.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) return null;

                String hashSalvo = rs.getString("senhaHash");
                if (!SenhaUtil.verificar(senha, hashSalvo)) return null;

                Usuario u = new Usuario(
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("cpf"),
                        hashSalvo,
                        rs.getString("tipo")
                );
                u.id = rs.getInt("id");
                u.telefone = rs.getString("telefone") != null ? rs.getString("telefone") : "";
                u.endereco = rs.getString("endereco") != null ? rs.getString("endereco") : "";
                u.sobre = rs.getString("sobre") != null ? rs.getString("sobre") : "";
                u.formaPagamento = rs.getString("formaPagamento") != null ? rs.getString("formaPagamento") : "Pix";
                u.cartaoMascarado = rs.getString("cartaoMascarado");
                u.cartaoTitular = rs.getString("cartaoTitular");

                if (SenhaUtil.precisaAtualizar(hashSalvo)) {
                    String novoHash = SenhaUtil.gerarHash(senha);
                    try (PreparedStatement up = conn.prepareStatement("UPDATE usuarios SET senhaHash = ? WHERE id = ?")) {
                        up.setString(1, novoHash);
                        up.setInt(2, u.id);
                        up.executeUpdate();
                        u.senhaHash = novoHash;
                    }
                }
                return u;
            }
        } catch (SQLException e) {
            System.err.println("Erro na autenticação: " + e.getMessage());
        }
        return null;
    }

    // ---------- COMPONENTES MODERNOS ----------


    private static void desenharCover(Graphics2D g2, Image img, int x, int y, int w, int h) { Tema.desenharCover(g2, img, x, y, w, h); }

    private Image carregarImagem(String... caminhos) {
        for (String c : caminhos) {
            try {
                File f = new File(c);
                if (!f.exists()) continue;
                String chave = f.getAbsolutePath() + "|" + f.lastModified();
                Image cacheada = cacheImagens.get(chave);
                if (cacheada != null) return cacheada;
                Image i = ImageIO.read(f);
                if (i != null) {
                    i = reduzirImagem(i, 1200);
                    cacheImagens.put(chave, i);
                    return i;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    /** Reduz fotos grandes (poupa memória); fotos pequenas passam direto. */
    private Image reduzirImagem(Image img, int max) {
        int w = img.getWidth(null), h = img.getHeight(null);
        if (w <= 0 || h <= 0 || (w <= max && h <= max)) return img;
        double s = Math.min((double) max / w, (double) max / h);
        int nw = Math.max(1, (int) Math.round(w * s)), nh = Math.max(1, (int) Math.round(h * s));
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(nw, nh, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, nw, nh, null);
        g.dispose();
        return out;
    }

    private JScrollPane moderno(JScrollPane s) {
        s.getVerticalScrollBar().setUI(new ScrollFino()); s.getHorizontalScrollBar().setUI(new ScrollFino());
        s.getViewport().setBackground(CINZA_FUNDO); s.setBackground(CINZA_FUNDO); return s;
    }



    private JPanel criarCampoTransparente(String icone, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(12, 0)); p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 120)), new EmptyBorder(5, 5, 5, 5)));
        p.setMaximumSize(new Dimension(300, 45));
        JLabel iconLabel = new JLabel(icone); iconLabel.setForeground(new Color(255, 255, 255, 180));
        iconLabel.setFont(new Font(FAMILIA, Font.PLAIN, 18));
        p.add(iconLabel, BorderLayout.WEST); p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private JButton criarBotaoGradiente(String texto) {
        JButton b = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, AZUL, getWidth(), 0, VIOLETA);
                g2.setPaint(gp); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                super.paintComponent(g); g2.dispose();
            }
        };
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setForeground(Color.WHITE); b.setFont(new Font(FAMILIA, Font.BOLD, 13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setMaximumSize(new Dimension(300, 45));
        b.setAlignmentX(Component.CENTER_ALIGNMENT); return b;
    }

    private JButton abaEntrarBtn;
    private JButton abaCadastrarBtn;

    private JComponent criarTelaLogin() {
        FundoObrasPanel fundo = new FundoObrasPanel(); fundo.setLayout(new BorderLayout());
        PainelGlass cartao = new PainelGlass(); cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        cartao.setBorder(new EmptyBorder(35, 30, 35, 30));
        JLabel avatar = new JLabel("👷", SwingConstants.CENTER); avatar.setFont(new Font(FAMILIA, Font.PLAIN, 50));
        avatar.setForeground(Color.WHITE); avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        cartao.add(avatar); cartao.add(Box.createVerticalStrut(25));
        JPanel abas = new JPanel(new GridLayout(1, 2, 0, 0)); abas.setOpaque(false);
        abas.setAlignmentX(Component.CENTER_ALIGNMENT); abas.setMaximumSize(new Dimension(280, 35));
        abaEntrarBtn = criarBotaoAbaGlass("LOGIN"); abaCadastrarBtn = criarBotaoAbaGlass("REGISTRAR");
        abaEntrarBtn.addActionListener(e -> { marcarAbaGlassAtiva(abaEntrarBtn, abaCadastrarBtn); loginCards.show(loginPanel, "entrar"); });
        abaCadastrarBtn.addActionListener(e -> { marcarAbaGlassAtiva(abaCadastrarBtn, abaEntrarBtn); loginCards.show(loginPanel, "cadastro"); });
        abas.add(abaEntrarBtn); abas.add(abaCadastrarBtn); cartao.add(abas); cartao.add(Box.createVerticalStrut(20));
        loginPanel.setOpaque(false); loginPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(telaEntrar(), "entrar"); loginPanel.add(telaCadastro(), "cadastro");
        loginCards.show(loginPanel, "entrar"); marcarAbaGlassAtiva(abaEntrarBtn, abaCadastrarBtn); cartao.add(loginPanel);
        JPanel centralizador = new JPanel(new GridBagLayout()); centralizador.setOpaque(false); centralizador.add(cartao, new GridBagConstraints());
        JScrollPane scrollLogin = new JScrollPane(centralizador); scrollLogin.setOpaque(false); scrollLogin.getViewport().setOpaque(false); scrollLogin.setBorder(null);
        fundo.add(scrollLogin, BorderLayout.CENTER);
        return fundo;
    }

    private JButton criarBotaoAbaGlass(String texto) {
        JButton b = new JButton(texto); b.setFocusPainted(false); b.setFont(new Font(FAMILIA, Font.BOLD, 12));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private void marcarAbaGlassAtiva(JButton ativa, JButton inativa) {
        ativa.setForeground(Color.WHITE); ativa.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_HOVER));
        inativa.setForeground(new Color(255, 255, 255, 120)); inativa.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 50)));
    }

    private JTextField entrarEmailField;
    private JPasswordField entrarSenhaField;
    private JLabel loginErro;

    private JPanel telaEntrar() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        entrarEmailField = new TransparentTextField("Email"); entrarSenhaField = new TransparentPasswordField("Senha");
        p.add(criarCampoTransparente("✉", entrarEmailField)); p.add(Box.createVerticalStrut(20));
        p.add(criarCampoTransparente("🔒", entrarSenhaField)); p.add(Box.createVerticalStrut(15));
        JPanel optionsPanel = new JPanel(new BorderLayout()); optionsPanel.setOpaque(false); optionsPanel.setMaximumSize(new Dimension(300, 25));
        JCheckBox rememberMe = new JCheckBox("Lembrar-me"); lembrarCk = rememberMe;
        String emailLembrado = PREFS.get("emailLembrado", "");
        if (!emailLembrado.isEmpty()) { entrarEmailField.setText(emailLembrado); rememberMe.setSelected(true); } rememberMe.setOpaque(false); rememberMe.setForeground(new Color(255, 255, 255, 180));
        rememberMe.setFont(new Font(FAMILIA, Font.PLAIN, 11)); rememberMe.setFocusPainted(false);
        JLabel forgotPass = new JLabel("Esqueceu a senha?"); forgotPass.setForeground(new Color(255, 255, 255, 180));
        forgotPass.setFont(new Font(FAMILIA, Font.ITALIC, 11)); forgotPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPass.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { abrirDialogoEsqueciSenha(); }
        });
        optionsPanel.add(rememberMe, BorderLayout.WEST); optionsPanel.add(forgotPass, BorderLayout.EAST); p.add(optionsPanel);
        p.add(Box.createVerticalStrut(25));
        loginErro = new JLabel(" "); loginErro.setForeground(new Color(255, 110, 110)); loginErro.setFont(FONTE_PEQUENA);
        loginErro.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(loginErro); p.add(Box.createVerticalStrut(10));
        JButton entrar = criarBotaoGradiente("ENTRAR");
        entrar.addActionListener(e -> {
            String email = entrarEmailField.getText().trim(); String senha = new String(entrarSenhaField.getPassword());
            if (email.isEmpty() || senha.isEmpty()) { loginErro.setText("Preencha e-mail e senha."); return; }
            Usuario u = autenticar(email, senha);
            if (u == null) { loginErro.setText("Credenciais incorretas."); return; }
            loginErro.setText(" "); usuarioLogado = u; entrarSenhaField.setText("");
            if (lembrarCk != null && lembrarCk.isSelected()) PREFS.put("emailLembrado", email); else PREFS.remove("emailLembrado");
            aoLogar();
        });
        p.add(entrar); p.add(Box.createVerticalStrut(15));
        JLabel dica = new JLabel("<html><div style='text-align:center; color:#A0B0C0; font-size:10px;'>Demo: joao@demo.com ou profissional@demo.com<br>Senha: 123456</div></html>");
        dica.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(dica);
        return p;
    }

    private JTextField cadNomeField, cadEmailField, cadCpfField;
    private JPasswordField cadSenhaField;
    private JRadioButton cadClienteRb, cadProfRb;
    private JLabel cadastroErro;

    private JPanel telaCadastro() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        cadNomeField = new TransparentTextField("Nome"); cadEmailField = new TransparentTextField("Email");
        cadCpfField = new TransparentTextField("cpf"); cadSenhaField = new TransparentPasswordField("Senha");
        p.add(criarCampoTransparente("👤", cadNomeField)); p.add(Box.createVerticalStrut(15));
        p.add(criarCampoTransparente("✉", cadEmailField)); p.add(Box.createVerticalStrut(15));
        p.add(criarCampoTransparente("📝", cadCpfField)); p.add(Box.createVerticalStrut(15));
        p.add(criarCampoTransparente("🔒", cadSenhaField)); p.add(Box.createVerticalStrut(20));
        JPanel tipo = new JPanel(new GridLayout(1, 2, 8, 0)); tipo.setOpaque(false); ButtonGroup grupo = new ButtonGroup();
        cadClienteRb = new JRadioButton("Cliente", true); cadProfRb = new JRadioButton("Profissional");
        cadClienteRb.setOpaque(false); cadProfRb.setOpaque(false); cadClienteRb.setForeground(Color.WHITE); cadProfRb.setForeground(Color.WHITE);
        cadClienteRb.setFocusPainted(false); cadProfRb.setFocusPainted(false);
        grupo.add(cadClienteRb); grupo.add(cadProfRb); tipo.add(cadClienteRb); tipo.add(cadProfRb);
        p.add(criarCampoTransparente("⚙", tipo)); p.add(Box.createVerticalStrut(20));
        cadastroErro = new JLabel(" "); cadastroErro.setForeground(new Color(255, 110, 110)); cadastroErro.setFont(FONTE_PEQUENA);
        cadastroErro.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(cadastroErro); p.add(Box.createVerticalStrut(10));
        JButton criar = criarBotaoGradiente("CRIAR CONTA");
        criar.addActionListener(e -> {
            String nome = cadNomeField.getText().trim(); String email = cadEmailField.getText().trim();
            String cpf = cadCpfField.getText().trim(); String senha = new String(cadSenhaField.getPassword());
            String tipos = cadClienteRb.isSelected() ? "Cliente" : "Profissional";
            if (nome.isEmpty() || email.isEmpty() || cpf.isEmpty() || senha.isEmpty()) { cadastroErro.setText("Preencha todos os campos."); return; }
            if (!emailValido(email)) { cadastroErro.setText("E-mail em formato inválido."); return; }
            if (!cpfValido(cpf)) { cadastroErro.setText("CPF inválido."); return; }

            boolean cadastrado = cadastrarUsuario(nome, email, cpf, senha, tipos);
            if (!cadastrado) {
                cadastroErro.setText("E-mail ou CPF já cadastrado."); return;
            }
            cadastroErro.setText(" ");
            usuarioLogado = autenticar(email, senha);
            cadNomeField.setText(""); cadEmailField.setText(""); cadCpfField.setText(""); cadSenhaField.setText("");
            aoLogar();
        });
        p.add(criar); return p;
    }

    private void aplicarHover(JButton b, Color normal, Color hover) {
        b.setBackground(normal);
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(normal); }
        });
    }
    // ---------- RECUPERAR SENHA (e-mail + CPF) ----------
    private void abrirDialogoEsqueciSenha() {
        JTextField emailF = campoTexto(entrarEmailField == null ? "" : entrarEmailField.getText().trim());
        JTextField cpfF = campoTexto("");
        JPasswordField novaF = new JPasswordField(); estilizarCampo(novaF);
        JPasswordField confF = new JPasswordField(); estilizarCampo(confF);
        JLabel erro = new JLabel(" "); erro.setForeground(VERMELHO_HOVER); erro.setFont(FONTE_PEQUENA);
        erro.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        JLabel dica = labelSecundario("Confirme seu e-mail e CPF para definir uma senha nova.");
        form.add(dica); form.add(Box.createVerticalStrut(12));
        form.add(wrapCampo("E-mail da conta", emailF)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("CPF cadastrado", cpfF)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Nova senha (mínimo 6 caracteres)", novaF)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Confirmar nova senha", confF)); form.add(Box.createVerticalStrut(8));
        form.add(erro);

        while (true) {
            int r = JOptionPane.showConfirmDialog(this, form, "Recuperar senha",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;

            String msg = redefinirSenha(emailF.getText().trim(), cpfF.getText().trim(),
                    new String(novaF.getPassword()), new String(confF.getPassword()));
            if (msg == null) {
                JOptionPane.showMessageDialog(this, "Senha alterada com sucesso! Faça login com a nova senha.",
                        "Recuperar senha", JOptionPane.INFORMATION_MESSAGE);
                if (entrarEmailField != null) entrarEmailField.setText(emailF.getText().trim());
                if (entrarSenhaField != null) entrarSenhaField.setText("");
                if (loginErro != null) loginErro.setText(" ");
                return;
            }
            erro.setText(msg);
        }
    }

    /** Devolve null se deu certo, ou a mensagem de erro. */
    private String redefinirSenha(String email, String cpf, String nova, String confirmar) {
        if (email.isEmpty() || cpf.isEmpty() || nova.isEmpty() || confirmar.isEmpty()) return "Preencha todos os campos.";
        if (!emailValido(email)) return "E-mail em formato inválido.";
        if (!cpfValido(cpf)) return "CPF inválido.";
        if (nova.length() < 6) return "A nova senha deve ter pelo menos 6 caracteres.";
        if (!nova.equals(confirmar)) return "As senhas não coincidem.";

        String sel = "SELECT id FROM usuarios WHERE email = ? AND cpf = ?";
        try (Connection conn = DatabaseHelper.conectar()) {
            int id = -1;
            try (PreparedStatement ps = conn.prepareStatement(sel)) {
                ps.setString(1, email.trim().toLowerCase());
                ps.setString(2, cpf.replaceAll("[^0-9]", ""));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) id = rs.getInt("id");
                }
            }
            if (id < 0) return "E-mail e CPF não conferem com nenhuma conta.";

            try (PreparedStatement up = conn.prepareStatement("UPDATE usuarios SET senhaHash = ? WHERE id = ?")) {
                up.setString(1, SenhaUtil.gerarHash(nova));
                up.setInt(2, id);
                up.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            return "Erro ao acessar o banco de dados.";
        }
    }
    private void aoLogar() { atualizarCabecalhoParaUsuario(); outerCards.show(outerPanel, "app"); }

    private void sair() {
        usuarioLogado = null; loginErro.setText(" "); cadastroErro.setText(" "); entrarEmailField.setText(""); entrarSenhaField.setText("");
        if (lembrarCk != null && lembrarCk.isSelected()) entrarEmailField.setText(PREFS.get("emailLembrado", ""));
        loginCards.show(loginPanel, "entrar"); marcarAbaGlassAtiva(abaEntrarBtn, abaCadastrarBtn); outerCards.show(outerPanel, "login");
    }

    private String obterIniciais(String nome) {
        if (nome == null || nome.trim().isEmpty()) return "U";
        String[] partes = nome.trim().split("\\s+");
        if (partes.length == 1) return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        return ("" + partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
    }

    private JPanel criarSidebar() {
        JPanel side = new SidebarPanel(); side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(230, 0)); side.setBorder(new EmptyBorder(24, 16, 22, 16));
        JLabel logo = new JLabel("🛠  ServiFácil"); logo.setFont(new Font(FAMILIA, Font.BOLD, 19)); logo.setForeground(TEXTO);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT); side.add(logo); side.add(Box.createVerticalStrut(4));
        saudacaoLabel = new JLabel(" "); saudacaoLabel.setFont(FONTE_PEQUENA); saudacaoLabel.setForeground(TEXTO_SECUNDARIO);
        saudacaoLabel.setAlignmentX(Component.LEFT_ALIGNMENT); side.add(saudacaoLabel); side.add(Box.createVerticalStrut(30));
        sideInicio = criarBotaoSidebar("🏠  Início"); sideCategorias = criarBotaoSidebar("📋  Categorias");
        sideServicos = criarBotaoSidebar("📅  Meus serviços"); sideFavoritos = criarBotaoSidebar("♡  Favoritos");
        sideNotificacoes = criarBotaoSidebar("🔔  Notificações"); sideConfig = criarBotaoSidebar("⚙  Configurações");
        sideConversas = criarBotaoSidebar("💬  Conversas");
        sideInicio.addActionListener(e -> irParaInicio()); sideCategorias.addActionListener(e -> irParaCategorias());
        sideServicos.addActionListener(e -> irParaServicos()); sideFavoritos.addActionListener(e -> irParaFavoritos());
        sideNotificacoes.addActionListener(e -> irParaNotificacoes()); sideConfig.addActionListener(e -> irParaConfig());
        sideConversas.addActionListener(e -> irParaConversas());
        for (JButton b : new JButton[]{sideInicio, sideCategorias, sideServicos, sideConversas, sideFavoritos, sideNotificacoes, sideConfig}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT); side.add(b); side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        JButton sairBtn = criarBotaoSidebar("🚪  Sair"); sairBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        sairBtn.addActionListener(e -> sair()); side.add(sairBtn); return side;
    }

    private JButton criarBotaoSidebar(String texto) {
        RoundButton b = new RoundButton(texto, 14); b.setFont(new Font(FAMILIA, Font.PLAIN, 14));
        b.setForeground(TEXTO_SECUNDARIO); b.setBackground(SIDE_NORMAL); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(11, 14, 11, 14)); b.setMaximumSize(new Dimension(220, 42)); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (b.getBackground() != SIDE_ATIVO) { b.setBackground(SIDE_HOVER); b.setForeground(TEXTO); } }
            @Override public void mouseExited(MouseEvent e) { if (b.getBackground() != SIDE_ATIVO) { b.setBackground(SIDE_NORMAL); b.setForeground(TEXTO_SECUNDARIO); } }
        });
        return b;
    }

    private void marcarSidebarAtivo(JButton ativo) {
        JButton[] todos = {sideInicio, sideCategorias, sideServicos, sideConversas, sideFavoritos, sideNotificacoes, sideConfig};
        for (JButton b : todos) { boolean ehAtivo = (b == ativo); b.setBackground(ehAtivo ? SIDE_ATIVO : SIDE_NORMAL); b.setForeground(ehAtivo ? TEXTO : TEXTO_SECUNDARIO); }
    }

    private JPanel criarBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, 7, 4, 0)); nav.setBackground(SUPERFICIE_TOPO);
        nav.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDA), new EmptyBorder(6, 8, 6, 8)));
        bottomInicio = criarBotaoNavInferior("🏠"); bottomCategorias = criarBotaoNavInferior("📋");
        bottomServicos = criarBotaoNavInferior("📅"); bottomFavoritos = criarBotaoNavInferior("♡");
        bottomNotificacoes = criarBotaoNavInferior("🔔"); bottomConfig = criarBotaoNavInferior("⚙");
        bottomConversas = criarBotaoNavInferior("💬");
        bottomConversas.addActionListener(e -> irParaConversas());
        bottomInicio.addActionListener(e -> irParaInicio()); bottomCategorias.addActionListener(e -> irParaCategorias());
        bottomServicos.addActionListener(e -> irParaServicos()); bottomFavoritos.addActionListener(e -> irParaFavoritos());
        bottomNotificacoes.addActionListener(e -> irParaNotificacoes()); bottomConfig.addActionListener(e -> irParaConfig());
        nav.add(bottomInicio); nav.add(bottomCategorias); nav.add(bottomServicos); nav.add(bottomConversas); nav.add(bottomFavoritos); nav.add(bottomNotificacoes); nav.add(bottomConfig); nav.add(bottomServicos); nav.add(bottomFavoritos); nav.add(bottomNotificacoes); nav.add(bottomConfig);
        return nav;
    }

    private JButton criarBotaoNavInferior(String emoji) {
        RoundButton b = new RoundButton(emoji, 14); b.setFont(new Font(FAMILIA, Font.PLAIN, 19));
        b.setBackground(SIDE_NORMAL); b.setForeground(TEXTO_SECUNDARIO); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 4, 9, 4)); return b;
    }

    private void marcarNavAtivo(JButton sideAtivo, JButton bottomAtivo) {
        marcarSidebarAtivo(sideAtivo);
        JButton[] todosBottom = {bottomInicio, bottomCategorias, bottomServicos, bottomConversas, bottomFavoritos, bottomNotificacoes, bottomConfig};
        for (JButton b : todosBottom) { boolean ativo = (b == bottomAtivo); b.setBackground(ativo ? SIDE_ATIVO : SIDE_NORMAL); b.setForeground(ativo ? TEXTO : TEXTO_SECUNDARIO); }
    }

    private void irParaInicio() {
        preencherProfissionaisDestaque();   // <-- linha nova, primeira do método
        boolean ehCliente = usuarioLogado != null && "Cliente".equals(usuarioLogado.tipo);
        mainCards.show(mainPanel, ehCliente ? "home" : "profissional");
        if (!ehCliente) atualizarTelaProfissional();
        marcarNavAtivo(sideInicio, bottomInicio);
    }
    private void irParaCategorias() {
        boolean ehCliente = usuarioLogado != null && "Cliente".equals(usuarioLogado.tipo);
        if (ehCliente) { mainCards.show(mainPanel, "cliente"); clienteCards.show(clientePanel, "categoria"); }
        else { mainCards.show(mainPanel, "profissional"); }
        marcarNavAtivo(sideCategorias, bottomCategorias);
    }

    private void irParaFavoritos() { atualizarFavoritos(); mainCards.show(mainPanel, "favoritos"); marcarNavAtivo(sideFavoritos, bottomFavoritos); }
    private void irParaNotificacoes() { atualizarNotificacoes(true); mainCards.show(mainPanel, "notificacoes"); marcarNavAtivo(sideNotificacoes, bottomNotificacoes); }
    private void irParaConfig() { mainCards.show(mainPanel, "config"); marcarNavAtivo(sideConfig, bottomConfig); }

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0)); bar.setBackground(SUPERFICIE_TOPO);
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA), new EmptyBorder(14, 22, 14, 22)));
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0)); direita.setOpaque(false);
        sinoRef = new SinoBadge();
        sinoRef.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { irParaNotificacoes(); } });
        direita.add(sinoRef);
        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); userBox.setOpaque(false); userBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        userAvatarRef = new CircleAvatar("U"); userNomeTopo = new JLabel(""); userNomeTopo.setFont(new Font(FAMILIA, Font.BOLD, 13)); userNomeTopo.setForeground(TEXTO);
        JLabel seta = new JLabel("▾"); seta.setForeground(TEXTO_SECUNDARIO);
        userBox.add(userAvatarRef); userBox.add(userNomeTopo); userBox.add(seta);
        JPopupMenu menu = new JPopupMenu();
        JMenuItem configItem = new JMenuItem("Configurações"); configItem.addActionListener(e -> irParaConfig());
        JMenuItem sairItem = new JMenuItem("Sair"); sairItem.addActionListener(e -> sair());
        menu.add(configItem); menu.add(sairItem);
        userBox.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { menu.show(userBox, 0, userBox.getHeight()); } });
        direita.add(userBox); bar.add(direita, BorderLayout.EAST); return bar;
    }

    private void atualizarCabecalhoParaUsuario() {
        if (usuarioLogado == null) return;
        saudacaoLabel.setText("Olá, " + usuarioLogado.nome);
        userNomeTopo.setText(usuarioLogado.nome.split(" ")[0]);
        String caminhoFotoSalva = PerfilDAO.caminhoFotoPerfil(usuarioLogado.id);
        if (caminhoFotoSalva != null) {
            Image fotoSalva = carregarImagem(caminhoFotoSalva);
            if (fotoSalva != null) usuarioLogado.foto = fotoSalva;
        }
        atualizarAvataresUsuario();
        if (configNomeField != null) configNomeField.setText(usuarioLogado.nome);
        if (configEmailField != null) configEmailField.setText(usuarioLogado.email);
        if (configTelefoneField != null) configTelefoneField.setText(usuarioLogado.telefone);
        if (configEnderecoField != null) configEnderecoField.setText(usuarioLogado.endereco);
        if (configSobreArea != null) configSobreArea.setText(usuarioLogado.sobre);
        if (configTipoLabel != null) configTipoLabel.setText(usuarioLogado.tipo);
        if (configTipoBadgeWrap != null) {
            configTipoBadgeWrap.removeAll();
            configTipoBadgeWrap.add(chipStatus(usuarioLogado.tipo, "Cliente".equals(usuarioLogado.tipo) ? AZUL : VERDE_TEXTO));
            configTipoBadgeWrap.revalidate(); configTipoBadgeWrap.repaint();
        }
        if (configPixRb != null && configCartaoRb != null) {
            if ("Cartão de crédito".equals(usuarioLogado.formaPagamento)) configCartaoRb.setSelected(true);
            else configPixRb.setSelected(true);
        }
        boolean ehProfissional = "Profissional".equals(usuarioLogado.tipo);
        if (tabPerfilProfissionalBtn != null) tabPerfilProfissionalBtn.setVisible(ehProfissional);
        if (ehProfissional) carregarPerfilProfissional();
        if (configEnderecoField != null) configEnderecoField.setEditable(ehProfissional);   // para o cliente, vem do endereço abaixo
        if (configEnderecoCard != null) configEnderecoCard.setVisible(!ehProfissional);
        if (!ehProfissional) carregarEnderecoNoForm();
        if ("Cliente".equals(usuarioLogado.tipo)) {
            aplicarPedidoAtual(SolicitacaoDAO.ultimaAbertaDoCliente(usuarioLogado.id));
        } else {
            aplicarPedidoAtual(null);
        }
        atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);

        // ===== BLOCO NOVO COMEÇA AQUI =====
        if (configAvalInfo != null) {
            boolean ehProf = "Profissional".equals(usuarioLogado.tipo);
            SolicitacaoDAO.Media mp = ehProf ? SolicitacaoDAO.mediaDoProfissional(usuarioLogado.id) : new SolicitacaoDAO.Media();
            configAvalInfo.setText(mp.total > 0 ? "★ " + notaFormatada(mp.media) + " (" + mp.total + (mp.total == 1 ? " avaliação)" : " avaliações)")
                    : (ehProf ? "Ainda sem avaliações" : " "));
        } // ===== BLOCO NOVO TERMINA AQUI =====

        indicadoresUsuario = -1; atualizarIndicadores();
        atualizarResumoPagamento(); irParaInicio();

        atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        verificarLiberacoesAutomaticas();
        atualizarResumoPagamento(); irParaInicio();

        atualizarFavoritos();
    }

    private void atualizarAvataresUsuario() {
        if (usuarioLogado == null) return;
        String iniciais = obterIniciais(usuarioLogado.nome);
        if (userAvatarRef != null) { userAvatarRef.setIniciais(iniciais); userAvatarRef.setFoto(usuarioLogado.foto); }
        if (configAvatarPreview != null) { configAvatarPreview.setIniciais(iniciais); configAvatarPreview.setFoto(usuarioLogado.foto); }
    }

    private void escolherFotoPerfil() {
        trocarFotoPerfilProfissional();   // salva a foto no banco, vale para cliente e profissional
    }

    private JComponent criarConteudo() {
        mainPanel.setOpaque(false); mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        mainPanel.add(envolverComScroll(criarTelaHome()), "home");
        mainPanel.add(criarTelaCliente(), "cliente");
        mainPanel.add(criarTelaProfissional(), "profissional");
        mainPanel.add(criarTelaHistorico(), "historico");
        mainPanel.add(criarTelaServicosProfissional(), "profservicos");
        mainPanel.add(criarTelaFavoritos(), "favoritos");
        mainPanel.add(criarTelaNotificacoes(), "notificacoes");
        mainPanel.add(criarTelaConfig(), "config");
        mainPanel.add(criarTelaConversas(), "conversas");

        mainCards.show(mainPanel, "home"); return mainPanel;
    }

    private ChatPanel chatPanel;
    private Candidato pagamentoCandidato;
    private int perfilAbertoUid = -1;
    private CircleAvatar pagAvatar;
    private JLabel pagProfNome, pagProfSub, pagMaoObraVal, pagMaterialVal, pagTotalVal;
    private JLabel concluidoSubLabel, avaliacaoSubLabel;

    /** Painel de conversa reutilizável (cliente em tela cheia, profissional em janela). */
    private class ChatPanel extends JPanel {
        private int solicitacaoId = -1, meuId = -1, outroId = -1;
        private int ultimoIdRenderizado = -2, qtdRenderizada = -1;
        private final CircleAvatar avatar = new CircleAvatar("?", 52);
        private final JLabel nomeLbl = new JLabel(" ");
        private final JLabel subLbl = new JLabel(" ");
        private final JPanel listaMsgs = new PainelScrollavel();
        private final JScrollPane scroll;
        private final JTextField campo = new JTextField();
        private final javax.swing.Timer timer;
        private long versaoVista = -1;

        ChatPanel() {
            super(new BorderLayout(0, 12));
            setBackground(CINZA_FUNDO); setBorder(new EmptyBorder(4, 4, 4, 4));

            RoundedPanel cab = new RoundedPanel(SUPERFICIE, BORDA, 20);
            cab.setLayout(new BorderLayout(14, 0)); cab.setBorder(new EmptyBorder(12, 16, 12, 16));
            JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
            nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 17)); nomeLbl.setForeground(TEXTO);
            subLbl.setFont(FONTE_PEQUENA); subLbl.setForeground(TEXTO_SECUNDARIO);
            txt.add(nomeLbl); txt.add(Box.createVerticalStrut(2)); txt.add(subLbl);
            JPanel avWrap = new JPanel(new GridBagLayout()); avWrap.setOpaque(false); avWrap.add(avatar);
            cab.add(avWrap, BorderLayout.WEST); cab.add(txt, BorderLayout.CENTER);
            add(cab, BorderLayout.NORTH);

            listaMsgs.setLayout(new BoxLayout(listaMsgs, BoxLayout.Y_AXIS));
            listaMsgs.setBackground(CAMPO); listaMsgs.setBorder(new EmptyBorder(16, 16, 16, 16));
            scroll = new JScrollPane(listaMsgs); scroll.setBorder(new BordaCampo(20)); moderno(scroll);
            scroll.getViewport().setBackground(CAMPO); scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);

            JPanel envio = new JPanel(new BorderLayout(10, 0)); envio.setOpaque(false);
            estilizarCampo(campo); campo.setPreferredSize(new Dimension(100, 46)); campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            JButton btnEnviar = botaoPrimario("Enviar ➤", AZUL); btnEnviar.setPreferredSize(new Dimension(130, 46));
            envio.add(campo, BorderLayout.CENTER); envio.add(btnEnviar, BorderLayout.EAST);
            add(envio, BorderLayout.SOUTH);
            btnEnviar.addActionListener(e -> enviar());
            campo.addActionListener(e -> enviar());

            timer = new javax.swing.Timer(2000, e -> {
                if (solicitacaoId > 0 && isShowing()) {
                    long v = DatabaseHelper.versaoDados();
                    if (v != versaoVista) { versaoVista = v; recarregar(false); }
                }
            });
        }

        @Override public void addNotify() { super.addNotify(); timer.start(); }
        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

        void abrir(int solId, int meu, int outro, String nome, String sub, Image foto) {
            solicitacaoId = solId; meuId = meu; outroId = outro;
            nomeLbl.setText(nome); subLbl.setText(sub);
            avatar.setIniciais(obterIniciais(nome)); avatar.setFoto(foto);
            ultimoIdRenderizado = -2; qtdRenderizada = -1;
            campo.setText("");
            recarregar(true);
            SwingUtilities.invokeLater(() -> campo.requestFocusInWindow());
        }

        void recarregar(boolean forcar) {
            if (solicitacaoId <= 0) return;
            java.util.List<SolicitacaoDAO.Mensagem> msgs = SolicitacaoDAO.listarMensagens(solicitacaoId, meuId, outroId);
            int ultimo = msgs.isEmpty() ? -1 : msgs.get(msgs.size() - 1).id;
            if (!forcar && ultimo == ultimoIdRenderizado && msgs.size() == qtdRenderizada) return;
            ultimoIdRenderizado = ultimo; qtdRenderizada = msgs.size();
            if (forcar || isShowing()) { SolicitacaoDAO.marcarMensagensLidas(solicitacaoId, meuId, outroId); atualizarIndicadores(); }

            listaMsgs.removeAll();
            if (msgs.isEmpty()) {
                JLabel vazio = new JLabel("Nenhuma mensagem ainda. Diga olá! 👋");
                vazio.setFont(FONTE_NORMAL); vazio.setForeground(TEXTO_SECUNDARIO); vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
                listaMsgs.add(vazio);
            }
            for (SolicitacaoDAO.Mensagem m : msgs) {
                listaMsgs.add(linhaMensagem(m)); listaMsgs.add(Box.createVerticalStrut(8));
            }
            listaMsgs.revalidate(); listaMsgs.repaint();
            SwingUtilities.invokeLater(() -> { JScrollBar b = scroll.getVerticalScrollBar(); b.setValue(b.getMaximum()); });
        }

        private JPanel linhaMensagem(SolicitacaoDAO.Mensagem m) {
            boolean minha = m.remetenteId == meuId;
            Color fundo = minha ? new Color(58, 92, 196) : SUPERFICIE_ALTA;
            RoundedPanel bolha = new RoundedPanel(fundo, minha ? fundo : BORDA, 20);
            bolha.setLayout(new BorderLayout(0, 2)); bolha.setBorder(new EmptyBorder(9, 14, 7, 14));
            int w = Math.max(40, Math.min(420, getFontMetrics(FONTE_NORMAL).stringWidth(m.texto) + 10));
            JLabel t = new JLabel("<html><div style='width:" + w + "px'>" + escaparHtml(m.texto) + "</div></html>");
            t.setFont(FONTE_NORMAL); t.setForeground(TEXTO);
            String hora = new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date(m.criadoEm));
            JLabel h = new JLabel(hora, SwingConstants.RIGHT);
            h.setFont(new Font(FAMILIA, Font.PLAIN, 10)); h.setForeground(new Color(190, 200, 235));
            bolha.add(t, BorderLayout.CENTER); bolha.add(h, BorderLayout.SOUTH);

            JPanel linha = new JPanel(new BorderLayout()) {
                @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
            };
            linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            linha.add(bolha, minha ? BorderLayout.EAST : BorderLayout.WEST);
            return linha;
        }

        private void enviar() {
            String texto = campo.getText().trim();
            if (texto.isEmpty() || solicitacaoId <= 0) return;
            if (texto.length() > 1000) texto = texto.substring(0, 1000);
            try {
                SolicitacaoDAO.enviarMensagem(solicitacaoId, meuId, outroId, texto);
                campo.setText("");
                atualizarConversas(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(ServiFacilApp.this, "Não foi possível enviar a mensagem.", "Chat", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void irParaServicos() {
        boolean ehProfissional = usuarioLogado != null && "Profissional".equals(usuarioLogado.tipo);
        if (ehProfissional) { atualizarServicosProfissional(); mainCards.show(mainPanel, "profservicos"); }
        else { atualizarPedidoEmAndamento(); atualizarHistoricoCliente(); mainCards.show(mainPanel, "historico"); }
        marcarNavAtivo(sideServicos, bottomServicos);
    }
    private JScrollPane envolverComScroll(JPanel p) {
        JScrollPane s = new JScrollPane(p); s.setBorder(null); s.getVerticalScrollBar().setUnitIncrement(16); return moderno(s);
    }

    private JPanel telaPlaceholder(String titulo, String texto) {
        JPanel p = card(); p.add(labelTitulo(titulo)); p.add(Box.createVerticalStrut(8)); p.add(labelSecundario(texto)); return p;
    }

    private JSeparator separador() {
        JSeparator sep = new JSeparator(); sep.setForeground(BORDA); sep.setBackground(CINZA_FUNDO);
        sep.setMaximumSize(new Dimension(500, 1)); sep.setAlignmentX(Component.LEFT_ALIGNMENT); return sep;
    }

    // =====================================================================
    // ---------- TELA DE CONFIGURAÇÕES COM ABAS ----------
    // =====================================================================

    private JPanel wrapCampo(String label, JComponent campo) {
        JPanel wp = new JPanel(); wp.setLayout(new BoxLayout(wp, BoxLayout.Y_AXIS));
        wp.setOpaque(false); wp.setAlignmentX(Component.LEFT_ALIGNMENT);
        wp.add(labelSecundario(label)); wp.add(Box.createVerticalStrut(6));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        wp.add(campo); return wp;
    }

    private void marcarAbaPrincipalAtiva(JButton ativa, JButton... inativas) {
        ativa.setForeground(TEXTO);
        ativa.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 4, 8, 4), BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL)));
        for (JButton b : inativas) {
            b.setForeground(TEXTO_SECUNDARIO);
            b.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 4, 8, 4), BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0,0,0,0))));
        }
        // NOVO: a aba "Perfil profissional" fica apagada quando outra aba é a ativa
        if (tabPerfilProfissionalBtn != null && ativa != tabPerfilProfissionalBtn) {
            tabPerfilProfissionalBtn.setForeground(TEXTO_SECUNDARIO);
            tabPerfilProfissionalBtn.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 4, 8, 4), BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0,0,0,0))));
        }
    }

    private JPanel criarTelaConfig() {
        JPanel container = new JPanel(new BorderLayout()); container.setOpaque(false);

        JPanel header = new JPanel(); header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(labelTitulo("Configurações do Perfil"));
        header.add(Box.createVerticalStrut(20));

        // Abas Superiores
        JPanel abas = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        abas.setOpaque(false); abas.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA));
        JButton tabPerfil = criarBotaoAbaPerfil("Meu Perfil");
        JButton tabSeguranca = criarBotaoAbaPerfil("Segurança e Senha");
        JButton tabPrefs = criarBotaoAbaPerfil("Preferências");
        abas.add(tabPerfil); abas.add(tabSeguranca); abas.add(tabPrefs);
        tabPerfilProfissionalBtn = criarBotaoAbaPerfil("Perfil profissional");
        tabPerfilProfissionalBtn.setVisible(false);   // só aparece para quem é Profissional
        abas.add(tabPerfilProfissionalBtn);
        header.add(abas);
        container.add(header, BorderLayout.NORTH);

        JPanel contentCards = new JPanel(new CardLayout());
        contentCards.setOpaque(false);

        // --- ABA 1: MEU PERFIL (Estilo idêntico ao Perfil do Profissional) ---
        JPanel tab1Perfil = new JPanel(new BorderLayout(24, 0)); tab1Perfil.setOpaque(false);
        tab1Perfil.setBorder(new EmptyBorder(24, 0, 24, 0));

        // Coluna Esquerda: Cartão Estilizado (Igual ao card do perfil do Carlos)
        RoundedPanel leftCard = new RoundedPanel(SUPERFICIE, BORDA, 20);
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setBorder(new EmptyBorder(24, 20, 24, 20));
        leftCard.setPreferredSize(new Dimension(300, 520));
        leftCard.setMaximumSize(new Dimension(300, 520));
        leftCard.setAlignmentY(Component.TOP_ALIGNMENT);

        configAvatarPreview = new CircleAvatar("U", 84);
        configAvatarPreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftCard.add(configAvatarPreview); leftCard.add(Box.createVerticalStrut(14));

        // Nome e selo verificado no card esquerdo
        configTipoLabel = new JLabel(usuarioLogado != null ? usuarioLogado.tipo : "");
        configTipoBadgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        configTipoBadgeWrap.setOpaque(false);
        configTipoBadgeWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        configTipoBadgeWrap.setMaximumSize(new Dimension(280, 34));
        configTipoBadgeWrap.add(chipStatus(usuarioLogado != null ? usuarioLogado.tipo : "Profissional", VERDE_TEXTO));

        JLabel checkBadge = new JLabel("✔ Conta ativa");
        checkBadge.setFont(new Font(FAMILIA, Font.BOLD, 12));
        checkBadge.setForeground(AZUL_HOVER);
        checkBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftCard.add(checkBadge);
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(configTipoBadgeWrap);
        leftCard.add(Box.createVerticalStrut(16));

        JPanel fotoBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0)); fotoBtns.setOpaque(false);
        JButton trocarFoto = botaoSecundario("📷 Alterar foto");
        trocarFoto.addActionListener(e -> escolherFotoPerfil());
        fotoBtns.add(trocarFoto);
        leftCard.add(fotoBtns);
        leftCard.add(Box.createVerticalStrut(18));
        leftCard.add(separador());
        leftCard.add(Box.createVerticalStrut(18));

        configAvalInfo = new JLabel(" "); JLabel avalInfo = configAvalInfo;
        avalInfo.setFont(FONTE_PEQUENA);
        avalInfo.setForeground(AMARELO_ESTRELA);
        avalInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftCard.add(avalInfo);
        leftCard.add(Box.createVerticalStrut(8));

        JLabel membroInfo = labelSecundario("Membro desde Outubro de 2024");
        membroInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftCard.add(membroInfo);

        // Coluna Direita: Formulário de Edição Organizado
        JPanel rightForm = new JPanel(); rightForm.setLayout(new BoxLayout(rightForm, BoxLayout.Y_AXIS));
        rightForm.setOpaque(false); rightForm.setAlignmentY(Component.TOP_ALIGNMENT);

        configNomeField = campoTexto(""); configEmailField = campoTexto("");
        configTelefoneField = campoTexto(""); configEnderecoField = campoTexto("");

        JPanel gridCampos = new JPanel(new GridLayout(2, 2, 16, 16)); gridCampos.setOpaque(false);
        gridCampos.setAlignmentX(Component.LEFT_ALIGNMENT); gridCampos.setMaximumSize(new Dimension(800, 160));
        gridCampos.add(wrapCampo("Nome completo", configNomeField));
        gridCampos.add(wrapCampo("E-mail", configEmailField));
        gridCampos.add(wrapCampo("Telefone", configTelefoneField));
        gridCampos.add(wrapCampo("Cidade / localização", configEnderecoField));
        rightForm.add(gridCampos); rightForm.add(Box.createVerticalStrut(20));

        configSobreArea = new JTextArea(4, 20); estilizarAreaTexto(configSobreArea);
        JScrollPane scrollSobre = new JScrollPane(configSobreArea); scrollSobre.setBorder(new BordaCampo(12));
        scrollSobre.setMaximumSize(new Dimension(800, 110)); scrollSobre.setAlignmentX(Component.LEFT_ALIGNMENT);
        moderno(scrollSobre);
        rightForm.add(wrapCampo("Sobre o profissional (Descrição exibida para os clientes)", scrollSobre)); rightForm.add(Box.createVerticalStrut(24));

        configPerfilErro = new JLabel(" "); configPerfilErro.setForeground(VERMELHO_HOVER); configPerfilErro.setFont(FONTE_PEQUENA);
        configPerfilErro.setAlignmentX(Component.LEFT_ALIGNMENT); rightForm.add(configPerfilErro); rightForm.add(Box.createVerticalStrut(10));

        JPanel pSalvar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); pSalvar.setOpaque(false);
        pSalvar.setAlignmentX(Component.LEFT_ALIGNMENT); pSalvar.setMaximumSize(new Dimension(800, 44));
        JButton salvarPerfil = botaoPrimario("Salvar alterações do perfil", AZUL); salvarPerfil.addActionListener(e -> salvarDadosPerfil());
        pSalvar.add(salvarPerfil); rightForm.add(pSalvar);

        rightForm.add(Box.createVerticalStrut(24)); rightForm.add(criarCardEnderecoCliente());
        JPanel leftWrap = new JPanel(new BorderLayout()); leftWrap.setOpaque(false); leftWrap.add(leftCard, BorderLayout.NORTH);
        tab1Perfil.add(leftWrap, BorderLayout.WEST);
        tab1Perfil.add(rightForm, BorderLayout.CENTER);

        // --- ABA 2: SEGURANÇA E SENHA ---
        JPanel tab2Seguranca = new JPanel(); tab2Seguranca.setLayout(new BoxLayout(tab2Seguranca, BoxLayout.Y_AXIS));
        tab2Seguranca.setOpaque(false); tab2Seguranca.setBorder(new EmptyBorder(24, 0, 24, 0));
        tab2Seguranca.add(labelTitulo("Alterar palavra-passe")); tab2Seguranca.add(Box.createVerticalStrut(16));

        configSenhaAtualField = new JPasswordField(); estilizarCampo(configSenhaAtualField);
        configNovaSenhaField = new JPasswordField(); estilizarCampo(configNovaSenhaField);
        configConfirmarSenhaField = new JPasswordField(); estilizarCampo(configConfirmarSenhaField);

        tab2Seguranca.add(wrapCampo("Palavra-passe atual", configSenhaAtualField)); tab2Seguranca.add(Box.createVerticalStrut(16));
        tab2Seguranca.add(wrapCampo("Nova palavra-passe", configNovaSenhaField)); tab2Seguranca.add(Box.createVerticalStrut(16));
        tab2Seguranca.add(wrapCampo("Confirmar nova palavra-passe", configConfirmarSenhaField)); tab2Seguranca.add(Box.createVerticalStrut(16));

        configSenhaErro = new JLabel(" "); configSenhaErro.setForeground(VERMELHO_HOVER); configSenhaErro.setFont(FONTE_PEQUENA);
        configSenhaErro.setAlignmentX(Component.LEFT_ALIGNMENT); tab2Seguranca.add(configSenhaErro); tab2Seguranca.add(Box.createVerticalStrut(10));
        JButton salvarSenha = botaoPrimario("Alterar palavra-passe", AZUL); salvarSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvarSenha.addActionListener(e -> alterarSenha()); tab2Seguranca.add(salvarSenha);

        // --- ABA 3: PREFERÊNCIAS ---
        JPanel tab3Prefs = new JPanel(); tab3Prefs.setLayout(new BoxLayout(tab3Prefs, BoxLayout.Y_AXIS));
        tab3Prefs.setOpaque(false); tab3Prefs.setBorder(new EmptyBorder(24, 0, 24, 0));
        tab3Prefs.add(labelTitulo("Forma de pagamento")); tab3Prefs.add(Box.createVerticalStrut(8));

        configPagamentoResumo = labelSecundario("Pagamento atual: Pix"); tab3Prefs.add(configPagamentoResumo); tab3Prefs.add(Box.createVerticalStrut(16));

        ButtonGroup grupoPagamento = new ButtonGroup(); configPixRb = new JRadioButton("Pix", true); configCartaoRb = new JRadioButton("Cartão de crédito");
        configPixRb.setOpaque(false); configCartaoRb.setOpaque(false); configPixRb.setFont(FONTE_NORMAL); configCartaoRb.setFont(FONTE_NORMAL);
        configPixRb.setForeground(TEXTO); configCartaoRb.setForeground(TEXTO);
        grupoPagamento.add(configPixRb); grupoPagamento.add(configCartaoRb);
        JPanel rowRadios = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0)); rowRadios.setOpaque(false); rowRadios.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowRadios.add(configPixRb); rowRadios.add(configCartaoRb); tab3Prefs.add(rowRadios); tab3Prefs.add(Box.createVerticalStrut(16));

        configCartaoCamposPanel = new JPanel(); configCartaoCamposPanel.setLayout(new BoxLayout(configCartaoCamposPanel, BoxLayout.Y_AXIS));
        configCartaoCamposPanel.setOpaque(false); configCartaoCamposPanel.setAlignmentX(Component.LEFT_ALIGNMENT); configCartaoCamposPanel.setVisible(false);
        configCartaoTitularField = campoTexto(""); configCartaoNumeroField = campoTexto(""); configCartaoValidadeField = campoTexto(""); configCartaoValidadeField.setMaximumSize(new Dimension(140, 38));
        configCartaoCamposPanel.add(wrapCampo("Nome no cartão", configCartaoTitularField)); configCartaoCamposPanel.add(Box.createVerticalStrut(12));
        configCartaoCamposPanel.add(wrapCampo("Número do cartão", configCartaoNumeroField)); configCartaoCamposPanel.add(Box.createVerticalStrut(12));
        configCartaoCamposPanel.add(wrapCampo("Validade (MM/AA)", configCartaoValidadeField)); configCartaoCamposPanel.add(Box.createVerticalStrut(12));

        tab3Prefs.add(configCartaoCamposPanel);
        configPixRb.addItemListener(e -> configCartaoCamposPanel.setVisible(configCartaoRb.isSelected()));
        configCartaoRb.addItemListener(e -> configCartaoCamposPanel.setVisible(configCartaoRb.isSelected()));

        configPagamentoErro = new JLabel(" "); configPagamentoErro.setForeground(VERMELHO_HOVER); configPagamentoErro.setFont(FONTE_PEQUENA);
        configPagamentoErro.setAlignmentX(Component.LEFT_ALIGNMENT); tab3Prefs.add(configPagamentoErro); tab3Prefs.add(Box.createVerticalStrut(10));
        JButton salvarPagamento = botaoPrimario("Salvar forma de pagamento", AZUL); salvarPagamento.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvarPagamento.addActionListener(e -> salvarFormaPagamento()); tab3Prefs.add(salvarPagamento);

        contentCards.add(tab1Perfil, "perfil");
        contentCards.add(tab2Seguranca, "seguranca");
        contentCards.add(tab3Prefs, "prefs");
        contentCards.add(criarAbaPerfilProfissional(), "profissional");

        CardLayout cl = (CardLayout) contentCards.getLayout();
        marcarAbaPrincipalAtiva(tabPerfil, tabSeguranca, tabPrefs);

        tabPerfil.addActionListener(e -> { cl.show(contentCards, "perfil"); marcarAbaPrincipalAtiva(tabPerfil, tabSeguranca, tabPrefs); });
        tabSeguranca.addActionListener(e -> { cl.show(contentCards, "seguranca"); marcarAbaPrincipalAtiva(tabSeguranca, tabPerfil, tabPrefs); });
        tabPrefs.addActionListener(e -> { cl.show(contentCards, "prefs"); marcarAbaPrincipalAtiva(tabPrefs, tabPerfil, tabSeguranca); });
        tabPerfilProfissionalBtn.addActionListener(e -> {
            cl.show(contentCards, "profissional");
            marcarAbaPrincipalAtiva(tabPerfilProfissionalBtn, tabPerfil, tabSeguranca, tabPrefs);
        });

        container.add(contentCards, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(container);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(moderno(scroll), BorderLayout.CENTER);

        return wrapper;
    }

    // =====================================================================
    // ---------- PERFIL PROFISSIONAL EDITÁVEL (aba em Configurações) ----------
    // =====================================================================
    private JPanel criarAbaPerfilProfissional() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false); p.setBorder(new EmptyBorder(24, 0, 24, 0));
        p.add(labelTitulo("Perfil profissional"));
        p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Estas informações aparecem para os clientes na página do seu perfil."));
        p.add(Box.createVerticalStrut(20));

        // --- foto de perfil ---
        JPanel fotoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        fotoRow.setOpaque(false); fotoRow.setAlignmentX(Component.LEFT_ALIGNMENT); fotoRow.setMaximumSize(new Dimension(800, 100));
        ppAvatar = new CircleAvatar("U", 84);
        JPanel fotoBtns = new JPanel(); fotoBtns.setLayout(new BoxLayout(fotoBtns, BoxLayout.Y_AXIS)); fotoBtns.setOpaque(false);
        JButton trocar = botaoSecundario("📷 Alterar foto"); trocar.setAlignmentX(Component.LEFT_ALIGNMENT);
        trocar.addActionListener(e -> trocarFotoPerfilProfissional());
        JLabel remover = new JLabel("Remover foto"); remover.setFont(FONTE_PEQUENA); remover.setForeground(VERMELHO_HOVER);
        remover.setCursor(new Cursor(Cursor.HAND_CURSOR)); remover.setAlignmentX(Component.LEFT_ALIGNMENT);
        remover.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { removerFotoPerfilProfissional(); } });
        fotoBtns.add(trocar); fotoBtns.add(Box.createVerticalStrut(6)); fotoBtns.add(remover);
        fotoRow.add(ppAvatar); fotoRow.add(fotoBtns);
        p.add(fotoRow); p.add(Box.createVerticalStrut(20));

        // --- dados principais ---
        ppApelidoField = campoTexto(""); ppLocalizacaoField = campoTexto(""); ppPrazoField = campoTexto("");
        String[] nomesProfissao = new String[CATEGORIAS.length];
        for (int i = 0; i < CATEGORIAS.length; i++) nomesProfissao[i] = CATEGORIAS[i].nome;
        ppProfissaoCombo = new JComboBox<>(nomesProfissao); estilizarCombo(ppProfissaoCombo);
        JPanel grid1 = new JPanel(new GridLayout(2, 2, 16, 16)); grid1.setOpaque(false);
        grid1.setAlignmentX(Component.LEFT_ALIGNMENT); grid1.setMaximumSize(new Dimension(800, 160));
        grid1.add(wrapCampo("Nome profissional (apelido)", ppApelidoField));
        grid1.add(wrapCampo("Profissão", ppProfissaoCombo));
        grid1.add(wrapCampo("Localização", ppLocalizacaoField));
        grid1.add(wrapCampo("Prazo estimado (ex.: 2 dias)", ppPrazoField));
        p.add(grid1); p.add(Box.createVerticalStrut(16));

        // --- gênero do profissional ---
        ppGeneroHomemBtn = criarToggleGenero("♂ Homem");
        ppGeneroMulherBtn = criarToggleGenero("♀ Mulher");
        ppGeneroGrupo = new ButtonGroup();
        ppGeneroGrupo.add(ppGeneroHomemBtn);
        ppGeneroGrupo.add(ppGeneroMulherBtn);
        JPanel linhaGeneroProf = new JPanel(new GridLayout(1, 2, 10, 0));
        linhaGeneroProf.setOpaque(false);
        linhaGeneroProf.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaGeneroProf.setMaximumSize(new Dimension(400, 40));
        linhaGeneroProf.add(ppGeneroHomemBtn);
        linhaGeneroProf.add(ppGeneroMulherBtn);
        p.add(wrapCampo("Seu gênero (define quais pedidos você recebe)", linhaGeneroProf));
        p.add(Box.createVerticalStrut(16));
        ppEspecialidadesField = campoTexto("");
        p.add(wrapCampo("Especialidades (separe por vírgula)", ppEspecialidadesField)); p.add(Box.createVerticalStrut(16));

        ppSobreArea = new JTextArea(4, 20); estilizarAreaTexto(ppSobreArea);
        JScrollPane scrollSobre = new JScrollPane(ppSobreArea); scrollSobre.setBorder(new BordaCampo(12));
        scrollSobre.setMaximumSize(new Dimension(800, 110)); scrollSobre.setAlignmentX(Component.LEFT_ALIGNMENT); moderno(scrollSobre);
        p.add(wrapCampo("Sobre você", scrollSobre)); p.add(Box.createVerticalStrut(16));
        // --- preço ---
        ppPrecoField = campoTexto("");
        p.add(wrapCampo("Preço do serviço (ex.: R$ 950)", ppPrecoField)); p.add(Box.createVerticalStrut(6));
        ppPrecoCombinarCk = new JCheckBox("Preço a combinar"); ppPrecoCombinarCk.setOpaque(false); ppPrecoCombinarCk.setFocusPainted(false);
        ppPrecoCombinarCk.setForeground(TEXTO); ppPrecoCombinarCk.setFont(FONTE_NORMAL); ppPrecoCombinarCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        ppPrecoCombinarCk.addActionListener(e -> ppPrecoField.setEnabled(!ppPrecoCombinarCk.isSelected()));
        p.add(ppPrecoCombinarCk); p.add(Box.createVerticalStrut(16));

        // --- contatos ---
        ppWhatsappField = campoTexto(""); ppInstagramField = campoTexto(""); ppFacebookField = campoTexto("");
        JPanel grid2 = new JPanel(new GridLayout(1, 3, 16, 0)); grid2.setOpaque(false);
        grid2.setAlignmentX(Component.LEFT_ALIGNMENT); grid2.setMaximumSize(new Dimension(800, 70));
        grid2.add(wrapCampo("WhatsApp", ppWhatsappField));
        grid2.add(wrapCampo("Instagram", ppInstagramField));
        grid2.add(wrapCampo("Facebook", ppFacebookField));
        p.add(grid2); p.add(Box.createVerticalStrut(14));

        ppDisponivelCk = new JCheckBox("Disponível hoje"); ppDisponivelCk.setOpaque(false); ppDisponivelCk.setFocusPainted(false);
        ppDisponivelCk.setForeground(TEXTO); ppDisponivelCk.setFont(FONTE_NORMAL); ppDisponivelCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(ppDisponivelCk); p.add(Box.createVerticalStrut(14));

        // --- urgências (opt-in, sempre com taxa extra) ---
        ppUrgenciaCk = new JCheckBox("⚡ Atendo urgências (quero receber pedidos urgentes)");
        ppUrgenciaCk.setOpaque(false); ppUrgenciaCk.setFocusPainted(false); ppUrgenciaCk.setForeground(TEXTO);
        ppUrgenciaCk.setFont(FONTE_NORMAL); ppUrgenciaCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        ppTaxaUrgField = campoTexto(""); ppTaxaFdsField = campoTexto("");
        JPanel gridTaxas = new JPanel(new GridLayout(1, 2, 16, 0)); gridTaxas.setOpaque(false);
        gridTaxas.setAlignmentX(Component.LEFT_ALIGNMENT); gridTaxas.setMaximumSize(new Dimension(800, 70));
        gridTaxas.add(wrapCampo("Taxa de urgência (R$), somada ao orçamento", ppTaxaUrgField));
        gridTaxas.add(wrapCampo("Adicional de fim de semana (R$), sáb. e dom.", ppTaxaFdsField));
        ppTaxaUrgField.setEnabled(false); ppTaxaFdsField.setEnabled(false);
        ppUrgenciaCk.addActionListener(e -> {
            boolean on = ppUrgenciaCk.isSelected();
            ppTaxaUrgField.setEnabled(on); ppTaxaFdsField.setEnabled(on);
        });
        p.add(ppUrgenciaCk); p.add(Box.createVerticalStrut(8)); p.add(gridTaxas); p.add(Box.createVerticalStrut(14));

        ppErroLabel = new JLabel(" "); ppErroLabel.setForeground(VERMELHO_HOVER); ppErroLabel.setFont(FONTE_PEQUENA);
        ppErroLabel.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(ppErroLabel); p.add(Box.createVerticalStrut(8));
        JButton salvar = botaoPrimario("Salvar perfil profissional", AZUL); salvar.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvar.addActionListener(e -> salvarPerfilProfissional());
        p.add(salvar); p.add(Box.createVerticalStrut(28)); p.add(separador()); p.add(Box.createVerticalStrut(20));

        // --- portfólio ---
        p.add(labelTitulo("Portfólio"));
        p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Até " + PerfilDAO.MAX_FOTOS + " fotos de trabalhos anteriores (máx. 5 MB cada)."));
        p.add(Box.createVerticalStrut(12));
        ppFotosPanel = new JPanel(new GridLayout(0, 4, 10, 10)); ppFotosPanel.setOpaque(false);
        ppFotosPanel.setAlignmentX(Component.LEFT_ALIGNMENT); ppFotosPanel.setMaximumSize(new Dimension(560, 2000));
        p.add(ppFotosPanel); p.add(Box.createVerticalStrut(12));
        JButton add = botaoSecundario("➕ Adicionar foto"); add.setAlignmentX(Component.LEFT_ALIGNMENT);
        add.addActionListener(e -> adicionarFotoPortfolio());
        p.add(add);
        return p;
    }

    /** Preenche a aba com os dados salvos no banco (chamado no login do profissional). */
    private void carregarPerfilProfissional() {
        if (usuarioLogado == null || ppApelidoField == null || ppEspecialidadesField == null
                || ppSobreArea == null || ppPrecoField == null || ppWhatsappField == null
                || ppInstagramField == null || ppFacebookField == null || ppGeneroGrupo == null) return;
        PerfilDAO.Perfil pf = PerfilDAO.carregar(usuarioLogado.id);
        ppApelidoField.setText(pf.apelido);
        if (!pf.profissao.isEmpty()) ppProfissaoCombo.setSelectedItem(pf.profissao);
        ppLocalizacaoField.setText(pf.localizacao);
        if ("Homem".equals(pf.genero)) ppGeneroHomemBtn.setSelected(true);
        else if ("Mulher".equals(pf.genero)) ppGeneroMulherBtn.setSelected(true);
        else ppGeneroGrupo.clearSelection();
        ppPrazoField.setText(pf.prazo);
        ppEspecialidadesField.setText(String.join(", ", pf.especialidades));
        ppSobreArea.setText(pf.sobre);
        ppPrecoField.setText(pf.preco);
        ppPrecoCombinarCk.setSelected(pf.precoACombinar);
        ppPrecoField.setEnabled(!pf.precoACombinar);
        ppWhatsappField.setText(pf.whatsapp);
        ppInstagramField.setText(pf.instagram);
        ppFacebookField.setText(pf.facebook);
        ppDisponivelCk.setSelected(pf.disponivelHoje);
        ppUrgenciaCk.setSelected(pf.aceitaUrgencia);
        ppTaxaUrgField.setEnabled(pf.aceitaUrgencia); ppTaxaFdsField.setEnabled(pf.aceitaUrgencia);
        java.util.Locale brl = java.util.Locale.forLanguageTag("pt-BR");
        ppTaxaUrgField.setText(pf.taxaUrgencia > 0 ? String.format(brl, "%.2f", pf.taxaUrgencia) : "");
        ppTaxaFdsField.setText(pf.taxaFds > 0 ? String.format(brl, "%.2f", pf.taxaFds) : "");
        ppErroLabel.setText(" ");

        String caminhoFoto = PerfilDAO.caminhoFotoPerfil(usuarioLogado.id);
        if (caminhoFoto != null) {
            Image img = carregarImagem(caminhoFoto);
            if (img != null) usuarioLogado.foto = img;
        }
        atualizarAvataresUsuario();
        ppAvatar.setIniciais(obterIniciais(usuarioLogado.nome));
        ppAvatar.setFoto(usuarioLogado.foto);
        recarregarPortfolioEditavel();
    }

    private void salvarPerfilProfissional() {
        if (usuarioLogado == null) return;
        boolean combinar = ppPrecoCombinarCk.isSelected();
        String preco = ppPrecoField.getText().trim();
        if (!combinar && preco.isEmpty()) {
            ppErroLabel.setText("Informe o preço ou marque \"Preço a combinar\"."); return;
        }        if (!ppGeneroHomemBtn.isSelected() && !ppGeneroMulherBtn.isSelected()) {
            ppErroLabel.setText("Selecione seu gênero (Homem ou Mulher)."); return;
        }
        if (ppUrgenciaCk.isSelected()) {
            Double tu = parseValor(ppTaxaUrgField.getText());
            if (tu == null || tu <= 0) { ppErroLabel.setText("Informe a taxa de urgência (maior que zero) para atender urgências."); return; }
            Double tf = ppTaxaFdsField.getText().trim().isEmpty() ? Double.valueOf(0) : parseValor(ppTaxaFdsField.getText());
            if (tf == null || tf < 0) { ppErroLabel.setText("Adicional de fim de semana inválido."); return; }
        }
        PerfilDAO.Perfil pf = new PerfilDAO.Perfil();
        pf.usuarioId = usuarioLogado.id;
        pf.apelido = ppApelidoField.getText().trim();
        pf.profissao = ppProfissaoCombo.getSelectedItem() == null ? "" : (String) ppProfissaoCombo.getSelectedItem();
        pf.genero = ppGeneroMulherBtn.isSelected() ? "Mulher" : "Homem";
        pf.localizacao = ppLocalizacaoField.getText().trim();
        pf.sobre = ppSobreArea.getText().trim();
        for (String s : ppEspecialidadesField.getText().split(",")) {
            String t = s.replace("|", " ").trim();
            if (!t.isEmpty() && pf.especialidades.size() < 8) pf.especialidades.add(t);
        }
        pf.whatsapp = ppWhatsappField.getText().trim();
        pf.instagram = ppInstagramField.getText().trim();
        pf.facebook = ppFacebookField.getText().trim();
        pf.preco = combinar ? "" : preco;
        pf.precoACombinar = combinar;
        String prazo = ppPrazoField.getText().trim();
        pf.prazo = prazo.isEmpty() ? "1 dia" : prazo;
        pf.disponivelHoje = ppDisponivelCk.isSelected();
        pf.aceitaUrgencia = ppUrgenciaCk.isSelected();
        Double tuSalvar = parseValor(ppTaxaUrgField.getText()), tfSalvar = parseValor(ppTaxaFdsField.getText());
        pf.taxaUrgencia = (pf.aceitaUrgencia && tuSalvar != null) ? tuSalvar : 0;
        pf.taxaFds = (pf.aceitaUrgencia && tfSalvar != null) ? tfSalvar : 0;

        try {
            PerfilDAO.salvar(pf);
            // mantém a tabela de usuários em sincronia (sobre e localização aparecem na aba "Meu Perfil")
            try (Connection conn = DatabaseHelper.conectar();
                 PreparedStatement ps = conn.prepareStatement("UPDATE usuarios SET sobre = ?, endereco = ? WHERE id = ?")) {
                ps.setString(1, pf.sobre);
                ps.setString(2, pf.localizacao);
                ps.setInt(3, usuarioLogado.id);
                ps.executeUpdate();
            }
            usuarioLogado.sobre = pf.sobre;
            usuarioLogado.endereco = pf.localizacao;
            if (configSobreArea != null) configSobreArea.setText(pf.sobre);
            if (configEnderecoField != null) configEnderecoField.setText(pf.localizacao);
            ppErroLabel.setText(" ");
            JOptionPane.showMessageDialog(this, "Perfil profissional salvo!", "Perfil", JOptionPane.INFORMATION_MESSAGE);
            atualizarTelaProfissional();
        } catch (SQLException e) {
            ppErroLabel.setText("Erro ao salvar no banco de dados.");
        }
    }

    private void trocarFotoPerfilProfissional() {
        if (usuarioLogado == null) return;
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Escolher foto de perfil");
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = chooser.getSelectedFile();
        if (arquivo.length() > PerfilDAO.MAX_BYTES) {
            JOptionPane.showMessageDialog(this, "A imagem deve ter no máximo 5 MB.", "Erro", JOptionPane.ERROR_MESSAGE); return;
        }
        try {
            Image imagem = ImageIO.read(arquivo);
            if (imagem == null) { JOptionPane.showMessageDialog(this, "Não foi possível abrir essa imagem.", "Erro", JOptionPane.ERROR_MESSAGE); return; }
            PerfilDAO.salvarFotoPerfil(usuarioLogado.id, arquivo);
            usuarioLogado.foto = imagem;
            atualizarAvataresUsuario();
            if (ppAvatar != null) ppAvatar.setFoto(imagem);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar a foto.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerFotoPerfilProfissional() {
        if (usuarioLogado == null) return;
        try {
            PerfilDAO.removerFotoPerfil(usuarioLogado.id);
            usuarioLogado.foto = null;
            atualizarAvataresUsuario();
            if (ppAvatar != null) ppAvatar.setFoto(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao remover a foto.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarFotoPortfolio() {
        if (usuarioLogado == null) return;
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Adicionar foto ao portfólio");
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = chooser.getSelectedFile();
        if (arquivo.length() > PerfilDAO.MAX_BYTES) {
            JOptionPane.showMessageDialog(this, "A imagem deve ter no máximo 5 MB.", "Portfólio", JOptionPane.ERROR_MESSAGE); return;
        }
        try {
            if (ImageIO.read(arquivo) == null) {
                JOptionPane.showMessageDialog(this, "Não foi possível abrir essa imagem.", "Portfólio", JOptionPane.ERROR_MESSAGE); return;
            }
            PerfilDAO.adicionarFoto(usuarioLogado.id, arquivo);
            recarregarPortfolioEditavel();
        } catch (Exception ex) {
            String msg = ex.getMessage() == null ? "Erro ao adicionar a foto." : ex.getMessage();
            JOptionPane.showMessageDialog(this, msg, "Portfólio", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recarregarPortfolioEditavel() {
        if (ppFotosPanel == null) return;
        ppFotosPanel.removeAll();
        if (usuarioLogado != null) {
            for (PerfilDAO.Foto f : PerfilDAO.listarFotos(usuarioLogado.id)) {
                final PerfilDAO.Foto foto = f;
                ppFotosPanel.add(criarMiniaturaFoto(carregarImagem(f.caminho), () -> {
                    int r = JOptionPane.showConfirmDialog(this, "Remover esta foto do portfólio?", "Portfólio", JOptionPane.YES_NO_OPTION);
                    if (r != JOptionPane.YES_OPTION) return;
                    try { PerfilDAO.removerFoto(foto); }
                    catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erro ao remover a foto.", "Erro", JOptionPane.ERROR_MESSAGE); }
                    recarregarPortfolioEditavel();
                }));
            }
        }
        ppFotosPanel.revalidate(); ppFotosPanel.repaint();
    }

    /** Miniatura de foto com cantos arredondados. Se aoRemover != null, mostra um "✕" para apagar. */
    private JPanel criarMiniaturaFoto(final Image img, Runnable aoRemover) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE_ALTA, BORDA, 14) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
                g2.setColor(SUPERFICIE_ALTA); g2.fillRect(0, 0, w, h);
                if (img != null) desenharCover(g2, img, 0, 0, w, h);
                g2.dispose();
            }
        };
        c.setLayout(new BorderLayout());
        c.setPreferredSize(new Dimension(120, 96));
        if (aoRemover != null) {
            JLabel x = new JLabel(" ✕ "); x.setOpaque(true); x.setBackground(CINZA_FUNDO); x.setForeground(Color.WHITE);
            x.setFont(new Font(FAMILIA, Font.BOLD, 12)); x.setCursor(new Cursor(Cursor.HAND_CURSOR));
            x.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { aoRemover.run(); } });
            JPanel topo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4)); topo.setOpaque(false); topo.add(x);
            c.add(topo, BorderLayout.NORTH);
        }
        return c;
    }

    private JTextField campoTexto(String valorInicial) {
        JTextField f = new JTextField(valorInicial); estilizarCampo(f); return f;
    }

    private void estilizarCampo(JTextField f) {
        f.setFont(FONTE_NORMAL); f.setOpaque(true); f.setBackground(CAMPO); f.setForeground(TEXTO);
        f.setCaretColor(TEXTO); f.setSelectionColor(AZUL);
        f.setBorder(BorderFactory.createCompoundBorder(new BordaCampo(12), new EmptyBorder(7, 12, 7, 12)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT); f.setMaximumSize(new Dimension(800, 38));
    }

    private void estilizarAreaTexto(JTextArea a) {
        a.setLineWrap(true); a.setWrapStyleWord(true); a.setFont(FONTE_NORMAL); a.setBackground(CAMPO);
        a.setForeground(TEXTO); a.setCaretColor(TEXTO); a.setSelectionColor(AZUL); a.setBorder(new EmptyBorder(10, 12, 10, 12));
    }

    private void salvarDadosPerfil() {
        if (usuarioLogado == null) return;
        String novoNome = configNomeField.getText().trim();
        String novoEmail = configEmailField.getText().trim();
        String novoTelefone = configTelefoneField.getText().trim();
        String novoEndereco = configEnderecoField.getText().trim();
        String novoSobre = configSobreArea.getText().trim();

        if (novoNome.isEmpty() || novoEmail.isEmpty()) {
            configPerfilErro.setText("O nome e o email não podem ficar vazios."); return;
        }
        if (!emailValido(novoEmail)) {
            configPerfilErro.setText("O formato de e-mail é inválido."); return;
        }
        String novaChave = novoEmail.toLowerCase();

        String sql = "UPDATE usuarios SET nome = ?, email = ?, telefone = ?, endereco = ?, sobre = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, novoNome);
            pstmt.setString(2, novaChave);
            pstmt.setString(3, novoTelefone);
            pstmt.setString(4, novoEndereco);
            pstmt.setString(5, novoSobre);
            pstmt.setInt(6, usuarioLogado.id);
            pstmt.executeUpdate();

            usuarioLogado.nome = novoNome;
            usuarioLogado.email = novaChave;
            usuarioLogado.telefone = novoTelefone;
            usuarioLogado.endereco = novoEndereco;
            usuarioLogado.sobre = novoSobre;
            if ("Profissional".equals(usuarioLogado.tipo)) PerfilDAO.atualizarSobreLocalizacao(usuarioLogado.id, novoSobre, novoEndereco);

            configPerfilErro.setText(" ");
            saudacaoLabel.setText("Olá, " + usuarioLogado.nome);
            userNomeTopo.setText(usuarioLogado.nome.split(" ")[0]);
            atualizarAvataresUsuario();
            JOptionPane.showMessageDialog(this, "Dados do perfil atualizados com sucesso!", "Perfil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("UNIQUE")) {
                configPerfilErro.setText("Esse e-mail já está sendo utilizado por outra conta.");
            } else {
                configPerfilErro.setText("Erro ao salvar no banco de dados.");
            }
        }
    }

    private void alterarSenha() {
        if (usuarioLogado == null) return;
        String atual = new String(configSenhaAtualField.getPassword());
        String nova = new String(configNovaSenhaField.getPassword());
        String confirmar = new String(configConfirmarSenhaField.getPassword());

        if (atual.isEmpty() || nova.isEmpty() || confirmar.isEmpty()) {
            configSenhaErro.setText("Preencha todos os campos da palavra-passe."); return;
        }
        if (!SenhaUtil.verificar(atual, usuarioLogado.senhaHash)) {
            configSenhaErro.setText("Palavra-passe atual incorreta."); return;
        }
        if (nova.length() < 6) {
            configSenhaErro.setText("A nova palavra-passe deve ter pelo menos 6 caracteres."); return;
        }
        if (!nova.equals(confirmar)) {
            configSenhaErro.setText("As palavras-passe não coincidem."); return;
        }

        String novaHash = SenhaUtil.gerarHash(nova);
        String sql = "UPDATE usuarios SET senhaHash = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, novaHash);
            pstmt.setInt(2, usuarioLogado.id);
            pstmt.executeUpdate();

            usuarioLogado.senhaHash = novaHash;
            configSenhaErro.setText(" ");
            configSenhaAtualField.setText(""); configNovaSenhaField.setText(""); configConfirmarSenhaField.setText("");
            JOptionPane.showMessageDialog(this, "Palavra-passe alterada com sucesso!", "Segurança", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            configSenhaErro.setText("Erro ao guardar palavra-passe.");
        }
    }

    private void salvarFormaPagamento() {
        if (usuarioLogado == null) return;

        if (configPixRb.isSelected()) {
            String sql = "UPDATE usuarios SET formaPagamento = 'Pix', cartaoMascarado = NULL, cartaoTitular = NULL WHERE id = ?";
            try (Connection conn = DatabaseHelper.conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, usuarioLogado.id);
                pstmt.executeUpdate();
                usuarioLogado.formaPagamento = "Pix";
                usuarioLogado.cartaoMascarado = null;
                usuarioLogado.cartaoTitular = null;
                configPagamentoErro.setText(" ");
                atualizarResumoPagamento();
                JOptionPane.showMessageDialog(this, "Forma de pagamento definida como Pix.", "Pagamento", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                configPagamentoErro.setText("Erro ao salvar no banco de dados.");
            }
            return;
        }

        String numero = configCartaoNumeroField.getText().replaceAll("[^0-9]", "");
        String titular = configCartaoTitularField.getText().trim();
        String validade = configCartaoValidadeField.getText().trim();

        if (numero.length() < 13 || numero.length() > 19) {
            configPagamentoErro.setText("Número de cartão inválido."); return;
        }
        if (titular.isEmpty() || validade.isEmpty()) {
            configPagamentoErro.setText("Preencha o nome no cartão e a validade."); return;
        }
        if (!validade.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            configPagamentoErro.setText("Validade inválida. Use o formato MM/AA."); return;
        }

        String cartaoMask = "**** **** **** " + numero.substring(numero.length() - 4);
        String sql = "UPDATE usuarios SET formaPagamento = 'Cartão de crédito', cartaoMascarado = ?, cartaoTitular = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cartaoMask);
            pstmt.setString(2, titular);
            pstmt.setInt(3, usuarioLogado.id);
            pstmt.executeUpdate();

            configPagamentoErro.setText(" ");
            usuarioLogado.formaPagamento = "Cartão de crédito";
            usuarioLogado.cartaoMascarado = cartaoMask;
            usuarioLogado.cartaoTitular = titular;
            configCartaoNumeroField.setText("");
            atualizarResumoPagamento();
            JOptionPane.showMessageDialog(this, "Cartão guardado com sucesso!", "Pagamento", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            configPagamentoErro.setText("Erro ao salvar no banco de dados.");
        }
    }

    private void atualizarResumoPagamento() {
        if (configPagamentoResumo == null || usuarioLogado == null) return;
        if ("Cartão de crédito".equals(usuarioLogado.formaPagamento) && usuarioLogado.cartaoMascarado != null) {
            configPagamentoResumo.setText("Pagamento atual: Cartão " + usuarioLogado.cartaoMascarado + " (" + usuarioLogado.cartaoTitular + ")");
        } else {
            configPagamentoResumo.setText("Pagamento atual: Pix");
        }
    }

    private JPanel criarTelaHome() {
        JPanel p = new PainelScrollavel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CINZA_FUNDO); p.setBorder(new EmptyBorder(0, 0, 24, 0));
        p.add(criarBanner()); p.add(Box.createVerticalStrut(14));
        p.add(criarChipsFeatures()); p.add(Box.createVerticalStrut(28));
        p.add(criarCabecalhoSecao("Categorias populares", "Ver todas ›", this::irParaCategorias));
        p.add(Box.createVerticalStrut(12));
        JPanel gridCategorias = criarGrade(140, 108, 8);
        int mostradas = 0;
        for (Categoria cat : CATEGORIAS) {
            if ("Outros".equals(cat.nome)) continue;
            if (mostradas++ >= MAX_CATEGORIAS_HOME) break;
            gridCategorias.add(cartaoCategoriaHome(cat.nome, cat.cor));
        }
        gridCategorias.add(cartaoCategoriaHome("Ver todas", new Color(160, 130, 255)));
        p.add(gridCategorias); p.add(Box.createVerticalStrut(28));
        final JLabel[] verTodosRef = new JLabel[1];
        JPanel cabProf = criarCabecalhoSecao("Profissionais em destaque", "Ver todos ›", () -> {
            vitrineExpandida = !vitrineExpandida;
            if (verTodosRef[0] != null) verTodosRef[0].setText(vitrineExpandida ? "Ver menos ‹" : "Ver todos ›");
            assinaturaVitrine = ""; preencherProfissionaisDestaque();
        });
        verTodosRef[0] = (JLabel) ((BorderLayout) cabProf.getLayout()).getLayoutComponent(BorderLayout.EAST);
        p.add(cabProf);
        p.add(Box.createVerticalStrut(12));
        gridProfDestaque = criarGrade(220, 220, 6);
        preencherProfissionaisDestaque();
        p.add(gridProfDestaque); p.add(Box.createVerticalStrut(28));
        p.add(criarCabecalhoSecao("Como funciona", "", () -> {})); p.add(Box.createVerticalStrut(12));
        JPanel gridPassos = criarGrade(250, 100, 3);
        gridPassos.add(cartaoPasso("1", "Descreva o serviço", "Conte o que você precisa e envie fotos."));
        gridPassos.add(cartaoPasso("2", "Receba orçamentos", "Profissionais próximos respondem rápido."));
        gridPassos.add(cartaoPasso("3", "Contrate com segurança", "Pague pelo app e avalie o serviço."));
        p.add(gridPassos);
        return p;
    }

    private JPanel criarGrade(int larguraMin, int alturaCelula, int maxColunas) {
        JPanel g = new JPanel(new GradeResponsiva(larguraMin, alturaCelula, 14, maxColunas)) {
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
        };
        g.setOpaque(false); g.setAlignmentX(Component.LEFT_ALIGNMENT); return g;
    }

    private JPanel criarCabecalhoSecao(String titulo, String link, Runnable acao) {
        JPanel h = new JPanel(new BorderLayout()); h.setOpaque(false);
        h.setAlignmentX(Component.LEFT_ALIGNMENT); h.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        h.add(labelTitulo(titulo), BorderLayout.WEST);
        if (!link.isEmpty()) {
            JLabel ver = new JLabel(link); ver.setForeground(AZUL_HOVER); ver.setFont(new Font(FAMILIA, Font.BOLD, 12));
            ver.setCursor(new Cursor(Cursor.HAND_CURSOR));
            ver.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { acao.run(); } });
            h.add(ver, BorderLayout.EAST);
        }
        return h;
    }

    private JPanel criarBanner() {
        final Image fotoBanner = carregarImagem("img/banner.jpg", "img/banner.png");
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int w = getWidth(), h = getHeight(); g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 26, 26));
                if (fotoBanner != null) { desenharCover(g2, fotoBanner, 0, 0, w, h); g2.setPaint(new GradientPaint(0, 0, new Color(24, 18, 80, 240), w * 0.8f, 0, new Color(24, 18, 80, 40))); g2.fillRect(0, 0, w, h); }
                else { g2.setPaint(new GradientPaint(0, 0, new Color(76, 44, 200), w, h, new Color(20, 130, 235))); g2.fillRect(0, 0, w, h); g2.setColor(new Color(255, 255, 255, 20)); g2.fillOval(w - 300, -110, 340, 340); g2.fillOval(w - 170, 80, 250, 250); g2.fillOval(w / 2 - 40, h - 60, 120, 120); }
                g2.dispose();
            }
        };
        banner.setOpaque(false); banner.setAlignmentX(Component.LEFT_ALIGNMENT); banner.setPreferredSize(new Dimension(100, 180));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180)); banner.setBorder(new EmptyBorder(20, 30, 20, 30));
        JPanel texto = new JPanel(); texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS)); texto.setOpaque(false);
        JLabel titulo = new JLabel("<html>Encontre profissionais qualificados<br>para o que você precisa!</html>"); titulo.setFont(new Font(FAMILIA, Font.BOLD, 22));
        titulo.setForeground(Color.WHITE); titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Serviços com segurança, agilidade e confiança."); sub.setFont(FONTE_NORMAL);
        sub.setForeground(new Color(255, 255, 255, 220)); sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundButton cta = new RoundButton("Pedir um serviço  →", 22); cta.setFont(new Font(FAMILIA, Font.BOLD, 13));
        cta.setForeground(new Color(30, 22, 64)); cta.setBorder(new EmptyBorder(10, 22, 10, 22)); cta.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cta.setAlignmentX(Component.LEFT_ALIGNMENT); aplicarHover(cta, AMBAR, AMBAR_HOVER); cta.setMaximumSize(cta.getPreferredSize());
        cta.addActionListener(e -> irParaCategorias()); texto.add(Box.createVerticalGlue()); texto.add(titulo); texto.add(Box.createVerticalStrut(6));
        texto.add(sub); texto.add(Box.createVerticalStrut(14)); texto.add(cta); texto.add(Box.createVerticalGlue()); banner.add(texto, BorderLayout.WEST);
        return banner;
    }

    private JPanel criarChipsFeatures() {
        JPanel chips = criarGrade(190, 34, 4); chips.add(chipTexto("✔ Profissionais verificados"));
        chips.add(chipTexto("✔ Avaliações reais")); chips.add(chipTexto("✔ Atendimento rápido")); chips.add(chipTexto("✔ Pagamento seguro")); return chips;
    }

    private JComponent chipTexto(String texto) {
        RoundedPanel pill = new RoundedPanel(new Color(16, 52, 52), new Color(26, 96, 80), 34);
        pill.setLayout(new GridBagLayout()); JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.BOLD, 12));
        l.setForeground(VERDE_TEXTO); pill.add(l); return pill;
    }

    private JPanel cartaoPasso(String numero, String titulo, String desc) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 20); c.setLayout(new BorderLayout(12, 0)); c.setBorder(new EmptyBorder(14, 14, 14, 14));
        JPanel numWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); numWrap.setOpaque(false); numWrap.add(new CircleAvatar(numero, 38));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel t = new JLabel(titulo); t.setFont(new Font(FAMILIA, Font.BOLD, 14)); t.setForeground(TEXTO);
        JLabel d = new JLabel("<html><div style='width:150px'>" + desc + "</div></html>"); d.setFont(FONTE_PEQUENA); d.setForeground(TEXTO_SECUNDARIO);
        txt.add(t); txt.add(Box.createVerticalStrut(4)); txt.add(d); c.add(numWrap, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); return c;
    }

    private JPanel cartaoCategoriaHome(String nome, Color cor) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 20); c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS)); c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        IconeVetor icone = new IconeVetor(nome, cor, 50); icone.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nomeLbl = new JLabel(nome, SwingConstants.CENTER); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 12));
        nomeLbl.setForeground(TEXTO); nomeLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(Box.createVerticalGlue()); c.add(icone); c.add(Box.createVerticalStrut(8)); c.add(nomeLbl); c.add(Box.createVerticalGlue());
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { c.setFundo(SUPERFICIE_ALTA); c.setBorda(cor); }
            @Override public void mouseExited(MouseEvent e) { c.setFundo(SUPERFICIE); c.setBorda(BORDA); }
            @Override public void mouseClicked(MouseEvent e) { mainCards.show(mainPanel, "cliente"); if ("Ver todas".equals(nome)) { clienteCards.show(clientePanel, "categoria"); } else { selecionarCategoria(nome); } marcarNavAtivo(sideCategorias, bottomCategorias); }
        }); return c;
    }
    /** Preenche a vitrine só com profissionais realmente cadastrados. */
    private void preencherProfissionaisDestaque() {
        if (gridProfDestaque == null) return;
        String sig = (usuarioLogado == null ? 0 : usuarioLogado.id) + ":" + DatabaseHelper.versaoDados() + ":" + vitrineExpandida;
        if (sig.equals(assinaturaVitrine)) return;
        assinaturaVitrine = sig;
        gridProfDestaque.removeAll();
        java.util.List<PerfilDAO.Resumo> lista = PerfilDAO.listarProfissionais(vitrineExpandida ? 100 : 8);
        if (lista.isEmpty()) {
            gridProfDestaque.add(labelSecundario("Nenhum profissional cadastrado ainda."));
        }
        for (PerfilDAO.Resumo r : lista) gridProfDestaque.add(cartaoProfissionalReal(r));
        gridProfDestaque.revalidate(); gridProfDestaque.repaint();
    }

    private JPanel cartaoProfissionalReal(PerfilDAO.Resumo r) {
        final String nomeExibido = !r.apelido.isEmpty() ? r.apelido : r.nome;
        final String especialidade = r.profissao.isEmpty() ? "Profissional" : r.profissao;

        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 20);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS)); c.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topo = new JPanel(new BorderLayout()); topo.setOpaque(false); topo.setAlignmentX(Component.LEFT_ALIGNMENT);
        topo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        CircleAvatar av = new CircleAvatar(obterIniciais(nomeExibido), 54);
        String caminhoFoto = PerfilDAO.caminhoFotoPerfil(r.usuarioId);
        if (caminhoFoto != null) { Image foto = carregarImagem(caminhoFoto); if (foto != null) av.setFoto(foto); }
        JPanel avWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); avWrap.setOpaque(false); avWrap.add(av);
        boolean fav0 = usuarioLogado != null && PerfilDAO.ehFavorito(usuarioLogado.id, r.usuarioId);
        JLabel coracao = new JLabel(fav0 ? "♥" : "♡"); coracao.setFont(new Font(FAMILIA, Font.PLAIN, 18));
        coracao.setForeground(fav0 ? VERMELHO_HOVER : TEXTO_SECUNDARIO);
        coracao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        coracao.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (usuarioLogado == null) return;
                boolean agora = PerfilDAO.alternarFavorito(usuarioLogado.id, r.usuarioId);
                coracao.setText(agora ? "♥" : "♡");
                coracao.setForeground(agora ? VERMELHO_HOVER : TEXTO_SECUNDARIO);
                atualizarFavoritos();
            }
        });
        JPanel coracaoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); coracaoWrap.setOpaque(false); coracaoWrap.add(coracao);
        topo.add(avWrap, BorderLayout.WEST); topo.add(coracaoWrap, BorderLayout.EAST);
        c.add(topo); c.add(Box.createVerticalStrut(10));

        JLabel nomeLbl = new JLabel(nomeExibido); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 14)); nomeLbl.setForeground(TEXTO); nomeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel espLbl = new JLabel(especialidade); espLbl.setFont(FONTE_PEQUENA); espLbl.setForeground(TEXTO_SECUNDARIO); espLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        SolicitacaoDAO.Media mm = SolicitacaoDAO.mediaDoProfissional(r.usuarioId);
        JLabel notaLbl = new JLabel(mm.total > 0 ? "★ " + notaFormatada(mm.media) + " · " + mm.total + (mm.total == 1 ? " avaliação" : " avaliações") : "Novo na plataforma"); notaLbl.setFont(FONTE_PEQUENA); notaLbl.setForeground(TEXTO_SECUNDARIO); notaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel verificado = new JLabel("✔ Verificado"); verificado.setFont(new Font(FAMILIA, Font.BOLD, 11)); verificado.setForeground(VERDE_TEXTO); verificado.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(nomeLbl); c.add(espLbl); c.add(Box.createVerticalStrut(4)); c.add(notaLbl); c.add(Box.createVerticalStrut(4)); c.add(verificado);
        c.add(Box.createVerticalGlue()); c.add(Box.createVerticalStrut(8));

        JButton verPerfil = botaoPrimario("Ver perfil", AZUL); verPerfil.setFont(new Font(FAMILIA, Font.BOLD, 12)); verPerfil.setBorder(new EmptyBorder(8, 12, 8, 12));
        verPerfil.setAlignmentX(Component.LEFT_ALIGNMENT); verPerfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        verPerfil.addActionListener(e -> {
            perfilUidForcado = r.usuarioId;
            mainCards.show(mainPanel, "cliente");
            abrirPerfilProfissional(nomeExibido, especialidade, "—", "Novo", "sem avaliações", "A combinar", "A combinar", true);
            marcarNavAtivo(sideCategorias, bottomCategorias);
        });
        c.add(verPerfil);
        return c;
    }



    private JPanel historicoCard(String servico, String profissional, String status, String data, Color corStatus) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(520, 84));
        JPanel linha = new JPanel(new BorderLayout()); linha.setOpaque(false);
        JLabel nomeLbl = new JLabel(servico); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 14)); nomeLbl.setForeground(TEXTO);
        JLabel statusLbl = new JLabel(status); statusLbl.setFont(new Font(FAMILIA, Font.BOLD, 12)); statusLbl.setForeground(corStatus);
        linha.add(nomeLbl, BorderLayout.WEST); linha.add(statusLbl, BorderLayout.EAST); c.add(linha); c.add(Box.createVerticalStrut(2));
        JLabel detalhes = new JLabel("Profissional: " + profissional + " · " + data); detalhes.setFont(FONTE_PEQUENA); detalhes.setForeground(TEXTO_SECUNDARIO); c.add(detalhes); return c;
    }

    private JComponent criarTelaCliente() {
        clientePanel.setOpaque(false);
        clientePanel.add(telaEscolherCategoria(), "categoria"); clientePanel.add(telaDescricao(), "descricao");
        clientePanel.add(telaAguardando(), "aguardando"); clientePanel.add(telaOrcamentos(), "orcamentos");
        clientePanel.add(telaPagamento(), "pagamento"); clientePanel.add(telaConcluido(), "concluido");
        clientePanel.add(telaAvaliacao(), "avaliacao"); clientePanel.add(telaObrigado(), "obrigado");
        clientePanel.add(telaUrgencia(), "urgencia"); clientePanel.add(telaUrgenciaConfirmada(), "urgenciaConfirmada");
        clientePanel.add(telaPerfilProfissional(), "perfil"); clientePanel.add(telaChat(), "chat");
        clienteCards.show(clientePanel, "categoria");
        iniciarTimerCliente();
        return clientePanel;
    }

    private JPanel telaEscolherCategoria() {
        JPanel raiz = new JPanel(new BorderLayout()); raiz.setBackground(CINZA_FUNDO);
        PainelScrollavel p = new PainelScrollavel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CINZA_FUNDO); p.setBorder(new EmptyBorder(4, 4, 24, 4));
        p.add(indicadorProgresso(1, "Categoria")); p.add(labelTitulo("O que você precisa?")); p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Escolha uma categoria para começar")); p.add(Box.createVerticalStrut(16));
        filtroCategoriasField = new CampoBusca("Buscar categoria..."); filtroCategoriasField.setAlignmentX(Component.LEFT_ALIGNMENT);
        filtroCategoriasField.setPreferredSize(new Dimension(360, 40)); filtroCategoriasField.setMaximumSize(new Dimension(360, 40));
        filtroCategoriasField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void atualizar() { preencherCategorias(filtroCategoriasField.getText()); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { atualizar(); }
        });
        p.add(filtroCategoriasField); p.add(Box.createVerticalStrut(16));
        gridCategoriasSelecao = criarGrade(200, 116, 4); preencherCategorias("");
        p.add(gridCategoriasSelecao); p.add(Box.createVerticalStrut(22)); p.add(faixaUrgencia());
        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(moderno(scroll), BorderLayout.CENTER); return raiz;
    }

    private void preencherCategorias(String filtro) {
        if (gridCategoriasSelecao == null) return;
        String f = filtro == null ? "" : filtro.trim().toLowerCase(); gridCategoriasSelecao.removeAll();
        for (Categoria c : CATEGORIAS) { boolean casa = f.isEmpty() || c.nome.toLowerCase().contains(f) || c.descricao.toLowerCase().contains(f); if (casa) gridCategoriasSelecao.add(cartaoCategoriaSelecao(c)); }
        if (gridCategoriasSelecao.getComponentCount() == 0) gridCategoriasSelecao.add(cartaoCategoriaSelecao(CATEGORIAS[CATEGORIAS.length - 1]));
        gridCategoriasSelecao.revalidate(); gridCategoriasSelecao.repaint();
    }

    private JPanel cartaoCategoriaSelecao(Categoria cat) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 22); c.setLayout(new BorderLayout(14, 0)); c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel iconWrap = new JPanel(new GridBagLayout()); iconWrap.setOpaque(false); iconWrap.add(new IconeVetor(cat.icone, cat.cor, 46));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nome = new JLabel(cat.nome); nome.setFont(new Font(FAMILIA, Font.BOLD, 14)); nome.setForeground(TEXTO); nome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = new JLabel("<html><div style='width:130px'>" + cat.descricao + "</div></html>"); desc.setFont(FONTE_PEQUENA); desc.setForeground(TEXTO_SECUNDARIO); desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(Box.createVerticalGlue()); txt.add(nome); txt.add(Box.createVerticalStrut(4)); txt.add(desc); txt.add(Box.createVerticalGlue());
        JLabel seta = new JLabel("›"); seta.setFont(new Font(FAMILIA, Font.BOLD, 20)); seta.setForeground(BORDA);
        c.add(iconWrap, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(seta, BorderLayout.EAST);
        c.addMouseListener(new MouseAdapter() { @Override public void mouseEntered(MouseEvent e) { c.setFundo(SUPERFICIE_ALTA); c.setBorda(cat.cor); seta.setForeground(cat.cor); } @Override public void mouseExited(MouseEvent e) { c.setFundo(SUPERFICIE); c.setBorda(BORDA); seta.setForeground(BORDA); } @Override public void mouseClicked(MouseEvent e) { selecionarCategoria(cat.nome); } }); return c;
    }

    private void selecionarCategoria(String nome) {
        categoriaEscolhida = nome; if (descricaoCategoriaLabel != null) descricaoCategoriaLabel.setText("Categoria: " + nome);
        if (categoriaCombo != null) categoriaCombo.setSelectedItem(nome); clienteCards.show(clientePanel, "descricao");
    }

    private JComponent faixaUrgencia() {
        RoundedPanel faixa = new RoundedPanel(new Color(58, 22, 44), new Color(120, 40, 66), 22); faixa.setLayout(new BorderLayout(16, 0)); faixa.setBorder(new EmptyBorder(14, 18, 14, 18)); faixa.setAlignmentX(Component.LEFT_ALIGNMENT); faixa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel t = new JLabel("É uma emergência?"); t.setFont(new Font(FAMILIA, Font.BOLD, 15)); t.setForeground(new Color(255, 130, 130)); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d = new JLabel("Veja quem está disponível agora perto de você."); d.setFont(FONTE_PEQUENA); d.setForeground(new Color(214, 170, 184)); d.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(Box.createVerticalGlue()); txt.add(t); txt.add(Box.createVerticalStrut(4)); txt.add(d); txt.add(Box.createVerticalGlue());
        JButton urgente = botaoPrimario("🚨 Preciso agora", VERMELHO);urgente.addActionListener(e -> { atualizarUrgencia(); clienteCards.show(clientePanel, "urgencia"); });
        JPanel btnWrap = new JPanel(new GridBagLayout()); btnWrap.setOpaque(false); btnWrap.add(urgente); faixa.add(txt, BorderLayout.CENTER); faixa.add(btnWrap, BorderLayout.EAST); return faixa;
    }

    // =====================================================================
    // ---------- URGÊNCIA ("Preciso agora") ----------
    // =====================================================================
    private JPanel telaUrgencia() {
        JPanel p = card();
        JLabel voltar = new JLabel("‹ Voltar"); voltar.setFont(new Font(FAMILIA, Font.BOLD, 13)); voltar.setForeground(TEXTO_SECUNDARIO);
        voltar.setCursor(new Cursor(Cursor.HAND_CURSOR)); voltar.setAlignmentX(Component.LEFT_ALIGNMENT);
        voltar.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { clienteCards.show(clientePanel, "categoria"); }
            @Override public void mouseEntered(MouseEvent e) { voltar.setForeground(TEXTO); }
            @Override public void mouseExited(MouseEvent e) { voltar.setForeground(TEXTO_SECUNDARIO); }
        });
        p.add(voltar); p.add(Box.createVerticalStrut(12));
        p.add(labelTitulo("🚨 Preciso agora")); p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Profissionais que atendem urgências e estão disponíveis hoje. Urgências têm taxa extra.")); p.add(Box.createVerticalStrut(16));

        String[] nomes = new String[CATEGORIAS.length];
        for (int i = 0; i < CATEGORIAS.length; i++) nomes[i] = CATEGORIAS[i].nome;
        urgCategoriaCombo = new JComboBox<>(nomes); estilizarCombo(urgCategoriaCombo);
        urgHomemBtn = criarToggleGenero("♂ Homem"); urgMulherBtn = criarToggleGenero("♀ Mulher");
        urgGeneroGrupo = new ButtonGroup(); urgGeneroGrupo.add(urgHomemBtn); urgGeneroGrupo.add(urgMulherBtn); urgHomemBtn.setSelected(true);
        urgLocalField = campoTexto("");

        JPanel generoBox = new JPanel(new GridLayout(1, 2, 8, 0)); generoBox.setOpaque(false);
        generoBox.add(urgHomemBtn); generoBox.add(urgMulherBtn); generoBox.setMaximumSize(new Dimension(300, 40));
        JPanel filtros = new JPanel(new GridLayout(1, 3, 12, 0)); filtros.setOpaque(false);
        filtros.setAlignmentX(Component.LEFT_ALIGNMENT); filtros.setMaximumSize(new Dimension(780, 70));
        filtros.add(wrapCampo("Categoria", urgCategoriaCombo));
        filtros.add(wrapCampo("Gênero do profissional", generoBox));
        filtros.add(wrapCampo("Sua cidade (ex.: Sete Lagoas, MG)", urgLocalField));
        p.add(filtros); p.add(Box.createVerticalStrut(10));

        JButton buscar = botaoSecundario("🔎 Buscar profissionais"); buscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        buscar.setMaximumSize(new Dimension(260, 40));
        buscar.addActionListener(e -> atualizarUrgencia());
        urgCategoriaCombo.addActionListener(e -> atualizarUrgencia());
        urgHomemBtn.addActionListener(e -> atualizarUrgencia());
        urgMulherBtn.addActionListener(e -> atualizarUrgencia());
        urgLocalField.addActionListener(e -> atualizarUrgencia());
        p.add(buscar); p.add(Box.createVerticalStrut(14));

        urgAvisoLabel = labelSecundario(" "); p.add(urgAvisoLabel); p.add(Box.createVerticalStrut(10));
        urgListaPanel = new JPanel(); urgListaPanel.setLayout(new BoxLayout(urgListaPanel, BoxLayout.Y_AXIS));
        urgListaPanel.setOpaque(false); urgListaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(urgListaPanel);

        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false); wrapper.add(moderno(scroll), BorderLayout.CENTER);
        return wrapper;
    }

    private void atualizarUrgencia() {
        if (urgListaPanel == null || urgCategoriaCombo == null) return;
        if (urgLocalField.getText().trim().isEmpty() && usuarioLogado != null && usuarioLogado.endereco != null)
            urgLocalField.setText(usuarioLogado.endereco);
        String cat = (String) urgCategoriaCombo.getSelectedItem();
        String gen = urgMulherBtn.isSelected() ? "Mulher" : "Homem";
        String cidadeCliente = SolicitacaoDAO.cidadeDe(urgLocalField.getText());

        urgListaPanel.removeAll();
        int n = 0;
        for (PerfilDAO.Resumo r : PerfilDAO.listarUrgentes(cat, gen)) {
            String cidadeProf = SolicitacaoDAO.cidadeDe(r.localizacao);
            if (!cidadeCliente.isEmpty() && !cidadeProf.isEmpty() && !cidadeCliente.equals(cidadeProf)) continue;
            urgListaPanel.add(cartaoUrgencia(r)); urgListaPanel.add(Box.createVerticalStrut(10));
            n++;
        }
        if (n == 0) {
            urgAvisoLabel.setText("Nenhum profissional de " + cat + " (" + gen + ") atende urgências agora na sua região.");
        } else {
            urgAvisoLabel.setText(n + (n == 1 ? " profissional disponível agora" : " profissionais disponíveis agora"));
        }
        urgListaPanel.revalidate(); urgListaPanel.repaint();
    }

    private JPanel cartaoUrgencia(PerfilDAO.Resumo r) {
        final String nome = nomeProf(r);
        final long agora = System.currentTimeMillis();
        final double taxaTotal = SolicitacaoDAO.calcularTaxa(true, agora, r.taxaUrgencia, r.taxaFds);
        final boolean fds = SolicitacaoDAO.ehFimDeSemana(agora) && r.taxaFds > 0;

        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BorderLayout(14, 0));
        c.setBorder(new EmptyBorder(14, 16, 14, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(780, 112));

        JPanel avWrap = new JPanel(new GridBagLayout()); avWrap.setOpaque(false); avWrap.add(avatarProfissional(r, 60));

        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nomeLbl = new JLabel(nome + (perfilCompleto(r.usuarioId) ? "  ✔" : "")); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 15)); nomeLbl.setForeground(TEXTO); nomeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        SolicitacaoDAO.Media mm = SolicitacaoDAO.mediaDoProfissional(r.usuarioId);
        String nota = mm.total > 0 ? "★ " + notaFormatada(mm.media) + " (" + mm.total + ")   ·   " : "";
        JLabel meta = new JLabel(nota + r.profissao + (r.localizacao.isEmpty() ? "" : "   ·   📍 " + r.localizacao));
        meta.setFont(FONTE_PEQUENA); meta.setForeground(TEXTO_SECUNDARIO); meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); chips.setOpaque(false); chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(chipStatus("Disponível agora", VERDE_TEXTO));
        JLabel taxaLbl = new JLabel("⚡ Taxa de urgência: " + formatarReais(taxaTotal) + (fds ? "  (inclui fim de semana)" : ""));
        taxaLbl.setFont(new Font(FAMILIA, Font.BOLD, 12)); taxaLbl.setForeground(AMBAR); taxaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(nomeLbl); txt.add(Box.createVerticalStrut(2)); txt.add(meta); txt.add(Box.createVerticalStrut(4)); txt.add(chips);
        txt.add(Box.createVerticalStrut(4)); txt.add(taxaLbl);

        JButton chamar = botaoPrimario("🚨 Chamar agora", VERMELHO); chamar.setFont(new Font(FAMILIA, Font.BOLD, 13));
        chamar.setBorder(new EmptyBorder(10, 18, 10, 18));
        chamar.addActionListener(e -> chamarUrgente(r, taxaTotal));
        JPanel btnWrap = new JPanel(new GridBagLayout()); btnWrap.setOpaque(false); btnWrap.add(chamar);

        c.add(avWrap, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(btnWrap, BorderLayout.EAST);
        return c;
    }

    private void chamarUrgente(PerfilDAO.Resumo r, double taxaTotal) {
        if (usuarioLogado == null) return;
        String cidadeUf = normalizarCidadeUf(urgLocalField.getText());
        if (cidadeUf == null) {
            JOptionPane.showMessageDialog(this, "Informe a sua cidade e UF neste formato: Sete Lagoas, MG", "Urgência", JOptionPane.WARNING_MESSAGE);
            urgLocalField.requestFocusInWindow();
            return;
        }
        PerfilDAO.Endereco end = PerfilDAO.carregarEndereco(usuarioLogado.id);
        JTextArea desc = new JTextArea(4, 28); estilizarAreaTexto(desc);
        JScrollPane sp = new JScrollPane(desc); sp.setBorder(new BordaCampo(12)); moderno(sp); sp.getViewport().setBackground(CAMPO);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField bairroF = campoTexto(end.bairro), ruaF = campoTexto(end.ruaComComplemento());

        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        form.add(labelSecundario("Descreva rapidamente o problema para " + nomeProf(r))); form.add(Box.createVerticalStrut(8));
        form.add(sp); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Bairro", bairroF)); form.add(Box.createVerticalStrut(8));
        form.add(wrapCampo("Rua, número e complemento (🔒 só liberado após o pagamento)", ruaF)); form.add(Box.createVerticalStrut(10));
        JLabel aviso = new JLabel("<html><div style='width:320px'>⚡ A taxa de urgência de <b>" + formatarReais(taxaTotal)
                + "</b> será somada ao orçamento dele.</div></html>");
        aviso.setFont(FONTE_PEQUENA); aviso.setForeground(AMBAR); aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(aviso); form.add(Box.createVerticalStrut(8));
        JCheckBox matCk = new JCheckBox("🧰 Já tenho os materiais (só mão de obra)");
        matCk.setOpaque(false); matCk.setFocusPainted(false); matCk.setForeground(TEXTO); matCk.setFont(FONTE_PEQUENA); matCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(matCk);

        if (JOptionPane.showConfirmDialog(this, form, "Chamar " + nomeProf(r), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String texto = desc.getText().trim();
        if (texto.isEmpty()) { JOptionPane.showMessageDialog(this, "Descreva o problema para continuar.", "Urgência", JOptionPane.WARNING_MESSAGE); return; }
        String rua = ruaF.getText().trim();
        if (rua.isEmpty()) { JOptionPane.showMessageDialog(this, "Informe a rua e o número do local do serviço.", "Urgência", JOptionPane.WARNING_MESSAGE); return; }
        String bairro = bairroF.getText().trim().replace(",", " ");

        String cat = (String) urgCategoriaCombo.getSelectedItem();
        String gen = urgMulherBtn.isSelected() ? "Mulher" : "Homem";
        String local = montarLocalAproximado(cidadeUf, bairro);
        String enderecoCompleto = rua + (bairro.isEmpty() ? "" : " - " + bairro) + " - " + cidadeUf;
        int id = SolicitacaoDAO.criar(usuarioLogado.id, usuarioLogado.nome, cat, "", texto, local, "Hoje (urgente)", true, gen,
                r.usuarioId, matCk.isSelected(), enderecoCompleto, new java.util.ArrayList<>());
        if (id <= 0) {
            JOptionPane.showMessageDialog(this, "Não foi possível registrar o pedido.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        aplicarPedidoAtual(SolicitacaoDAO.buscar(id));
        notificarProfissionaisDoPedido(id);
        atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        clienteCards.show(clientePanel, "aguardando");
    }

    private JPanel telaUrgenciaConfirmada() {
        JPanel p = card(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); JLabel icone = new JLabel("🚗", SwingConstants.CENTER); icone.setFont(new Font(FAMILIA, Font.PLAIN, 32)); icone.setForeground(TEXTO); icone.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(20)); p.add(icone); p.add(Box.createVerticalStrut(12)); JLabel titulo = new JLabel("Profissional a caminho"); titulo.setFont(FONTE_TITULO); titulo.setForeground(TEXTO); titulo.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(titulo); p.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Chegada estimada em 20 minutos."); sub.setFont(FONTE_PEQUENA); sub.setForeground(TEXTO_SECUNDARIO); sub.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(sub); p.add(Box.createVerticalStrut(24));
        JButton continuar = botaoPrimario("Continuar para pagamento", AZUL); continuar.setAlignmentX(Component.CENTER_ALIGNMENT); continuar.addActionListener(e -> clienteCards.show(clientePanel, "pagamento")); p.add(continuar); return p;
    }

    private JComponent criarPainelServicoLugarCerto() {
        final Image foto = carregarImagem("img/servico-lugar-certo.jpg", "img/servico-lugar-certo.png", "img/fundo_construcao_servifacil.jpg", "img/fundo_construcao_servifacil.png");
        JPanel painel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) { Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC); int w = getWidth(), h = getHeight(); g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 26, 26)); if (foto != null) { desenharCover(g2, foto, 0, 0, w, h); g2.setPaint(new GradientPaint(0, 0, new Color(13, 17, 35, 235), w * 0.85f, 0, new Color(13, 17, 35, 70))); g2.fillRect(0, 0, w, h); } else { g2.setPaint(new GradientPaint(0, 0, new Color(76, 44, 200), w, h, new Color(20, 130, 235))); g2.fillRect(0, 0, w, h); } g2.dispose(); }
        };
        painel.setOpaque(false); painel.setBorder(new EmptyBorder(0, 0, 0, 0)); JPanel texto = new JPanel(); texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS)); texto.setOpaque(false); texto.setBorder(new EmptyBorder(30, 28, 30, 24));
        JLabel icone = new JLabel("👷"); icone.setFont(new Font(FAMILIA, Font.PLAIN, 34)); icone.setAlignmentX(Component.LEFT_ALIGNMENT); texto.add(icone); texto.add(Box.createVerticalStrut(14)); JLabel titulo = new JLabel("<html>Seu serviço,<br>no lugar certo.</html>"); titulo.setFont(new Font(FAMILIA, Font.BOLD, 24)); titulo.setForeground(Color.WHITE); titulo.setAlignmentX(Component.LEFT_ALIGNMENT); texto.add(titulo); texto.add(Box.createVerticalStrut(10));
        JLabel sub = new JLabel("<html><div style='width:190px'>Profissionais qualificados para o que você precisa.</div></html>"); sub.setFont(FONTE_NORMAL); sub.setForeground(new Color(255, 255, 255, 210)); sub.setAlignmentX(Component.LEFT_ALIGNMENT); texto.add(sub); painel.add(texto, BorderLayout.SOUTH); return painel;
    }

    private JComponent telaDescricao() {
        JPanel raiz = new JPanel(new BorderLayout(24, 0)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 4, 4));
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        p.add(indicadorProgresso(2, "Descrição")); p.add(labelTitulo("Descreva o serviço")); p.add(Box.createVerticalStrut(4));
        descricaoCategoriaLabel = labelSecundario("Categoria: —"); p.add(descricaoCategoriaLabel); p.add(Box.createVerticalStrut(16));
        RoundedPanel formCard = new RoundedPanel(SUPERFICIE, BORDA, 20); formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS)); formCard.setBorder(new EmptyBorder(22, 22, 22, 22)); formCard.setAlignmentX(Component.LEFT_ALIGNMENT); formCard.setMaximumSize(new Dimension(560, 2000));
        formCard.add(labelCampo("📝 Descrição do serviço")); formCard.add(Box.createVerticalStrut(6));
        descricaoArea = new JTextArea(4, 20); estilizarAreaTexto(descricaoArea);
        JScrollPane scrollDesc = new JScrollPane(descricaoArea); scrollDesc.setBorder(new BordaCampo(14)); moderno(scrollDesc); scrollDesc.getViewport().setBackground(CAMPO); scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT); scrollDesc.setMaximumSize(new Dimension(520, 110)); formCard.add(scrollDesc); formCard.add(Box.createVerticalStrut(4));
        JLabel erro = new JLabel("Descreva o serviço antes de continuar."); erro.setForeground(VERMELHO_HOVER); erro.setFont(FONTE_PEQUENA); erro.setVisible(false); erro.setAlignmentX(Component.LEFT_ALIGNMENT); formCard.add(erro); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("📍 Cidade e UF (ex.: Sete Lagoas, MG)")); formCard.add(Box.createVerticalStrut(6));
        JPanel linhaLocal = new JPanel(new BorderLayout(8, 0)); linhaLocal.setOpaque(false); linhaLocal.setAlignmentX(Component.LEFT_ALIGNMENT); linhaLocal.setMaximumSize(new Dimension(520, 38));
        localizacaoField = new JTextField(); estilizarCampo(localizacaoField); localizacaoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton loc = botaoSecundario("📍 Usar meu endereço");
        loc.addActionListener(e -> preencherPedidoComMeuEndereco()); loc.setFont(FONTE_PEQUENA); linhaLocal.add(localizacaoField, BorderLayout.CENTER); linhaLocal.add(loc, BorderLayout.EAST); formCard.add(linhaLocal); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("🏘 Bairro (os profissionais veem)")); formCard.add(Box.createVerticalStrut(6));
        descBairroField = new JTextField(); estilizarCampo(descBairroField); descBairroField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        formCard.add(descBairroField); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("🏠 Rua, número e complemento")); formCard.add(Box.createVerticalStrut(6));
        descRuaField = new JTextField(); estilizarCampo(descRuaField); descRuaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        formCard.add(descRuaField);
        JLabel ruaDica = new JLabel("🔒 Só é enviado ao profissional depois que você contratar e pagar.");
        ruaDica.setFont(FONTE_PEQUENA); ruaDica.setForeground(VERDE_TEXTO); ruaDica.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(ruaDica); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("🏷 Categoria")); formCard.add(Box.createVerticalStrut(6));
        String[] nomesCategorias = new String[CATEGORIAS.length]; for (int i = 0; i < CATEGORIAS.length; i++) nomesCategorias[i] = CATEGORIAS[i].nome;
        categoriaCombo = new JComboBox<>(nomesCategorias); estilizarCombo(categoriaCombo); categoriaCombo.addActionListener(e -> { String selecionada = (String) categoriaCombo.getSelectedItem(); if (selecionada != null) { categoriaEscolhida = selecionada; descricaoCategoriaLabel.setText("Categoria: " + selecionada); } }); formCard.add(categoriaCombo); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("👤 Gênero do profissional")); formCard.add(Box.createVerticalStrut(6));
        JPanel linhaGenero = new JPanel(new GridLayout(1, 2, 10, 0)); linhaGenero.setOpaque(false); linhaGenero.setAlignmentX(Component.LEFT_ALIGNMENT); linhaGenero.setMaximumSize(new Dimension(520, 40));
        generoHomemBtn = criarToggleGenero("♂ Homem"); generoMulherBtn = criarToggleGenero("♀ Mulher");
        generoGrupoCliente = new ButtonGroup(); generoGrupoCliente.add(generoHomemBtn); generoGrupoCliente.add(generoMulherBtn);
        linhaGenero.add(generoHomemBtn); linhaGenero.add(generoMulherBtn); formCard.add(linhaGenero); formCard.add(Box.createVerticalStrut(4));
        final JLabel erroGenero = new JLabel("Escolha o gênero do profissional antes de continuar.");
        erroGenero.setForeground(VERMELHO_HOVER); erroGenero.setFont(FONTE_PEQUENA); erroGenero.setVisible(false); erroGenero.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(erroGenero); formCard.add(Box.createVerticalStrut(12));
        formCard.add(labelCampo("🏷 Título do pedido")); formCard.add(Box.createVerticalStrut(6));
        descTituloField = new JTextField(); estilizarCampo(descTituloField); descTituloField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38)); formCard.add(descTituloField);
        JLabel tituloDica = new JLabel("(Opcional) Ex.: Pintura de apartamento"); tituloDica.setFont(FONTE_PEQUENA); tituloDica.setForeground(TEXTO_SECUNDARIO); tituloDica.setAlignmentX(Component.LEFT_ALIGNMENT); formCard.add(tituloDica); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("📅 Prazo desejado")); formCard.add(Box.createVerticalStrut(6));
        descPrazoField = new JTextField(); estilizarCampo(descPrazoField); descPrazoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38)); formCard.add(descPrazoField);
        JLabel prazoDica = new JLabel("(Opcional) Ex.: Até sexta-feira"); prazoDica.setFont(FONTE_PEQUENA); prazoDica.setForeground(TEXTO_SECUNDARIO); prazoDica.setAlignmentX(Component.LEFT_ALIGNMENT); formCard.add(prazoDica); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("📷 Fotos do serviço")); formCard.add(Box.createVerticalStrut(6));
        JPanel linhaFotos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); linhaFotos.setOpaque(false); linhaFotos.setAlignmentX(Component.LEFT_ALIGNMENT); linhaFotos.setMaximumSize(new Dimension(520, 44));
        JButton addFotos = botaoSecundario("➕ Adicionar fotos"); addFotos.setFont(FONTE_PEQUENA); addFotos.addActionListener(e -> adicionarFotosSolicitacao());
        descFotosLabel = new JLabel("Nenhuma foto selecionada"); descFotosLabel.setFont(FONTE_PEQUENA); descFotosLabel.setForeground(TEXTO_SECUNDARIO);
        JLabel limparFotos = new JLabel("Limpar"); limparFotos.setFont(FONTE_PEQUENA); limparFotos.setForeground(VERMELHO_HOVER); limparFotos.setCursor(new Cursor(Cursor.HAND_CURSOR));
        limparFotos.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { descFotosSelecionadas.clear(); atualizarRotuloFotosSolicitacao(); } });
        linhaFotos.add(addFotos); linhaFotos.add(descFotosLabel); linhaFotos.add(limparFotos);
        formCard.add(linhaFotos); formCard.add(Box.createVerticalStrut(16));
        descUrgenteCk = new JCheckBox("⚡ É urgente? Preciso o quanto antes (tem taxa extra)"); descUrgenteCk.setOpaque(false); descUrgenteCk.setFocusPainted(false);
        descUrgenteCk.setForeground(TEXTO); descUrgenteCk.setFont(FONTE_NORMAL); descUrgenteCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(descUrgenteCk); formCard.add(Box.createVerticalStrut(8));
        descMatClienteCk = new JCheckBox("🧰 Já tenho os materiais (o orçamento será só de mão de obra)");
        descMatClienteCk.setOpaque(false); descMatClienteCk.setFocusPainted(false); descMatClienteCk.setForeground(TEXTO);
        descMatClienteCk.setFont(FONTE_NORMAL); descMatClienteCk.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(descMatClienteCk); formCard.add(Box.createVerticalStrut(16));
        formCard.add(labelCampo("✎ Profissional de preferência")); formCard.add(Box.createVerticalStrut(6));
        designerField = new JTextField(); estilizarCampo(designerField); designerField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38)); formCard.add(designerField);
        JLabel designerDica = new JLabel("(Opcional) Ex.: Carlos Silva, Top Pinturas, etc."); designerDica.setFont(FONTE_PEQUENA); designerDica.setForeground(TEXTO_SECUNDARIO); designerDica.setAlignmentX(Component.LEFT_ALIGNMENT); formCard.add(designerDica); formCard.add(Box.createVerticalStrut(20));
        JButton voltarCategoria = botaoSecundario("‹ Trocar categoria"); voltarCategoria.setAlignmentX(Component.LEFT_ALIGNMENT); voltarCategoria.addActionListener(e -> clienteCards.show(clientePanel, "categoria")); formCard.add(voltarCategoria); formCard.add(Box.createVerticalStrut(10));
        JButton solicitar = botaoPrimario("📨 Solicitar orçamento", AZUL);
        solicitar.setAlignmentX(Component.LEFT_ALIGNMENT);
        solicitar.addActionListener(e -> {
            if (descricaoArea.getText().trim().isEmpty()) { erro.setVisible(true); return; }
            erro.setVisible(false);
            if (!generoHomemBtn.isSelected() && !generoMulherBtn.isSelected()) { erroGenero.setVisible(true); return; }
            erroGenero.setVisible(false);
            if (registrarSolicitacaoDoCliente()) clienteCards.show(clientePanel, "aguardando");
        });
        formCard.add(solicitar);
        p.add(formCard); JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16); moderno(scroll);
        JComponent painelLateral = criarPainelServicoLugarCerto(); painelLateral.setPreferredSize(new Dimension(300, 10)); raiz.add(scroll, BorderLayout.CENTER); raiz.add(painelLateral, BorderLayout.EAST);
        raiz.addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { painelLateral.setVisible(raiz.getWidth() > 920); } }); painelLateral.setVisible(false); return raiz;
    }

    private JLabel labelCampo(String texto) { JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.BOLD, 13)); l.setForeground(TEXTO); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l; }

    private void estilizarCombo(JComboBox<String> combo) {
        combo.setFont(FONTE_NORMAL); combo.setBackground(CAMPO); combo.setForeground(TEXTO); combo.setBorder(BorderFactory.createCompoundBorder(new BordaCampo(12), new EmptyBorder(2, 8, 2, 8))); combo.setAlignmentX(Component.LEFT_ALIGNMENT); combo.setMaximumSize(new Dimension(520, 38)); combo.setFocusable(false);
        combo.setRenderer(new DefaultListCellRenderer() { @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); c.setBackground(isSelected ? AZUL_CLARO : SUPERFICIE); c.setForeground(TEXTO); ((JComponent) c).setBorder(new EmptyBorder(6, 10, 6, 10)); return c; } });
    }

    private JToggleButton criarToggleGenero(String texto) {
        JToggleButton b = new JToggleButton(texto) { @Override protected void paintComponent(Graphics g) { Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); int w = getWidth(), h = getHeight(); g2.setColor(isSelected() ? AZUL_CLARO : CAMPO); g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14); g2.setColor(isSelected() ? AZUL : BORDA); g2.setStroke(new BasicStroke(isSelected() ? 1.6f : 1f)); g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14); g2.dispose(); super.paintComponent(g); } };
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false); b.setFont(FONTE_NORMAL); b.setForeground(TEXTO); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }



    private JPanel linhaProfissionalStatus(String nome, String status) {
        JPanel linha = new JPanel(new BorderLayout(10, 0)); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT); linha.setMaximumSize(new Dimension(280, 40));
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); esquerda.setOpaque(false); esquerda.add(new CircleAvatar(obterIniciais(nome), 32));
        JLabel nomeLbl = new JLabel(nome); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 13)); nomeLbl.setForeground(TEXTO); esquerda.add(nomeLbl);
        linha.add(esquerda, BorderLayout.WEST); linha.add(chipStatus(status, VERDE_TEXTO), BorderLayout.EAST); return linha;
    }

    private void mostrarDetalhesSolicitacao() {
        String cat = (categoriaEscolhida == null || categoriaEscolhida.isEmpty()) ? "—" : categoriaEscolhida; String desc = (descricaoArea != null && !descricaoArea.getText().trim().isEmpty()) ? descricaoArea.getText().trim() : "—"; String local = (localizacaoField != null && !localizacaoField.getText().trim().isEmpty()) ? localizacaoField.getText().trim() : "Não informado";
        JOptionPane.showMessageDialog(this, "Categoria: " + cat + "\nLocalização: " + local + "\nDescrição: " + desc, "Detalhes da solicitação", JOptionPane.INFORMATION_MESSAGE);
    }

    private JComponent chipStatus(String texto, Color cor) {
        RoundedPanel pill = new RoundedPanel(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 32), cor, 30);
        pill.setLayout(new GridBagLayout()); pill.setBorder(new EmptyBorder(4, 12, 4, 12));
        JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.BOLD, 11)); l.setForeground(cor); pill.add(l); return pill;
    }



    private JPanel criarBreadcrumbFluxo(int atual) {
        JPanel container = new JPanel(); container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS)); container.setOpaque(false); container.setAlignmentX(Component.LEFT_ALIGNMENT); container.setBorder(new EmptyBorder(0, 0, 6, 0));
        JPanel topo = new JPanel(new BorderLayout()); topo.setOpaque(false); topo.setAlignmentX(Component.LEFT_ALIGNMENT); topo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26)); JLabel voltar = new JLabel("‹ Voltar"); voltar.setFont(new Font(FAMILIA, Font.BOLD, 13)); voltar.setForeground(TEXTO_SECUNDARIO); voltar.setCursor(new Cursor(Cursor.HAND_CURSOR)); voltar.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { clienteCards.show(clientePanel, "aguardando"); } @Override public void mouseEntered(MouseEvent e) { voltar.setForeground(TEXTO); } @Override public void mouseExited(MouseEvent e) { voltar.setForeground(TEXTO_SECUNDARIO); } });
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); direita.setOpaque(false); JLabel passoTxt = new JLabel("Passo " + atual + " de 6"); passoTxt.setFont(FONTE_PEQUENA); passoTxt.setForeground(TEXTO_SECUNDARIO); direita.add(passoTxt); direita.add(new BarraPassos(atual, 6)); topo.add(voltar, BorderLayout.WEST); topo.add(direita, BorderLayout.EAST); container.add(topo); container.add(Box.createVerticalStrut(10));
        EtapasOrcamento etapas = new EtapasOrcamento(new String[]{"Serviço", "Detalhes", "Aguardando orçamentos", "Orçamentos", "Conversa", "Pagamento"}, new String[]{"", "", "", "", "", ""}, atual); etapas.setAlignmentX(Component.LEFT_ALIGNMENT); etapas.setPreferredSize(new Dimension(900, 80)); etapas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80)); container.add(etapas); return container;
    }



    private JPanel criarBarraFiltrosOrcamento() {
        JPanel linha = new JPanel(); linha.setLayout(new BoxLayout(linha, BoxLayout.X_AXIS)); linha.setOpaque(false);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT); linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JComboBox<String> ordenar = new JComboBox<>(new String[]{"Menor preço", "Melhor avaliação", "Menor prazo"});
        estilizarCombo(ordenar); ordenar.setMaximumSize(new Dimension(190, 38)); ordenar.setSelectedIndex(orcOrdem);
        ordenar.addActionListener(e -> { orcOrdem = ordenar.getSelectedIndex(); atualizarTelaOrcamentos(true); });
        linha.add(ordenar); linha.add(Box.createHorizontalStrut(10));

        orcPills.clear();
        linha.add(pillOrcamento("Todos", 0)); linha.add(Box.createHorizontalStrut(8));
        linha.add(pillOrcamento("Disponível hoje", 1)); linha.add(Box.createHorizontalStrut(8));
        linha.add(pillOrcamento("Perfil completo", 2)); linha.add(Box.createHorizontalStrut(12));
        estilizarPillsOrcamento();

        final CampoBusca busca = new CampoBusca("Buscar profissional...");
        busca.setPreferredSize(new Dimension(260, 38)); busca.setMaximumSize(new Dimension(320, 38));
        busca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void mudou() { orcBusca = busca.getText().trim().toLowerCase(); atualizarTelaOrcamentos(true); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { mudou(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { mudou(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { mudou(); }
        });
        linha.add(busca); linha.add(Box.createHorizontalGlue());
        return linha;
    }

    private JComponent pillOrcamento(String texto, int tipo) {
        RoundedPanel pill = new RoundedPanel(SUPERFICIE, BORDA, 30); pill.setLayout(new GridBagLayout());
        pill.setBorder(new EmptyBorder(7, 16, 7, 16)); pill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.BOLD, 12)); l.setForeground(TEXTO_SECUNDARIO); pill.add(l);
        pill.putClientProperty("tipo", tipo);
        pill.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (tipo == 0) { orcSoDisponivel = false; orcSoCompleto = false; }
                else if (tipo == 1) orcSoDisponivel = !orcSoDisponivel;
                else orcSoCompleto = !orcSoCompleto;
                estilizarPillsOrcamento(); atualizarTelaOrcamentos(true);
            }
        });
        orcPills.add(pill);
        return pill;
    }

    private void estilizarPillsOrcamento() {
        for (RoundedPanel p : orcPills) {
            int tipo = (Integer) p.getClientProperty("tipo");
            boolean ativo = tipo == 0 ? (!orcSoDisponivel && !orcSoCompleto) : tipo == 1 ? orcSoDisponivel : orcSoCompleto;
            p.setFundo(ativo ? AZUL : SUPERFICIE); p.setBorda(ativo ? AZUL : BORDA);
            ((JLabel) p.getComponent(0)).setForeground(ativo ? Color.WHITE : TEXTO_SECUNDARIO);
        }
    }

    private JComponent pillFiltro(String texto, boolean ativo) {
        RoundedPanel pill = new RoundedPanel(ativo ? AZUL : SUPERFICIE, ativo ? AZUL : BORDA, 30); pill.setLayout(new GridBagLayout()); pill.setBorder(new EmptyBorder(7, 16, 7, 16)); pill.setCursor(new Cursor(Cursor.HAND_CURSOR)); JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.BOLD, 12)); l.setForeground(ativo ? Color.WHITE : TEXTO_SECUNDARIO); pill.add(l); return pill;
    }
    // ---- Pedido atual do cliente e profissionais compatíveis ----
    private int solicitacaoAtualId = -1;
    private int solicitacaoAtualDono = -1;
    private String solicitacaoAtualCategoria = "";
    private String solicitacaoAtualGenero = "";
    private String solicitacaoAtualLocal = "";
    private String solicitacaoAtualTitulo = "";
    private String solicitacaoAtualPrazo = "";
    private boolean solicitacaoAtualUrgente = false;

    private JPanel telaAguardandoRef, telaOrcamentosRef;
    private JPanel aguardandoCentro, aguardandoEtapasWrap;
    private JPanel orcListaPanel, orcTabelaWrap, orcResumoLinhas, orcIconeWrap, orcChipWrap, historicoPedidoWrap;
    private JLabel orcSubtituloLabel, orcMiniNomeLbl, orcMiniMetaLbl, orcAvisoTituloLabel, orcAvisoTextoLabel;
    private java.util.List<Candidato> orcCandidatos = new java.util.ArrayList<>();
    private int orcSelecionado = -1;
    private int orcSelecionadoId = -1;
    private String assinaturaAguardando = "", assinaturaOrcamentos = "";
    private javax.swing.Timer timerCliente;


    private JPanel linhaResumoIcone(String icone, String texto) {
        JPanel l = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); l.setOpaque(false); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel i = new JLabel(icone); i.setFont(FONTE_NORMAL); JLabel t = new JLabel(texto); t.setFont(FONTE_NORMAL); t.setForeground(TEXTO); l.add(i); l.add(t); return l;
    }
    private JLabel celulaTabela(String texto, boolean cabecalho) {
        JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, cabecalho ? Font.BOLD : Font.PLAIN, 11)); l.setForeground(cabecalho ? TEXTO_SECUNDARIO : TEXTO); return l;
    }
    private JPanel telaAguardando() {
        JPanel raizExterna = new JPanel(new BorderLayout()); raizExterna.setOpaque(false);
        telaAguardandoRef = raizExterna;
        JPanel conteudo = new JPanel(); conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setOpaque(false); conteudo.setBorder(new EmptyBorder(4, 4, 24, 4));
        conteudo.add(labelTitulo("Status do Orçamento Atual")); conteudo.add(Box.createVerticalStrut(20));

        aguardandoEtapasWrap = new JPanel(new BorderLayout()); aguardandoEtapasWrap.setOpaque(false);
        aguardandoEtapasWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        aguardandoEtapasWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        conteudo.add(aguardandoEtapasWrap); conteudo.add(Box.createVerticalStrut(24));

        aguardandoCentro = new JPanel(new GridBagLayout()); aguardandoCentro.setOpaque(false);
        aguardandoCentro.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(aguardandoCentro);

        JScrollPane scroll = new JScrollPane(conteudo); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        raizExterna.add(moderno(scroll), BorderLayout.CENTER);
        atualizarTelaAguardando(true);
        return raizExterna;
    }

    private void atualizarTelaAguardando(boolean forcar) {
        if (aguardandoCentro == null || aguardandoEtapasWrap == null) return;
        java.util.List<Candidato> cands = carregarCandidatos();
        String sig = assinatura(cands);
        if (!forcar && sig.equals(assinaturaAguardando)) return;
        assinaturaAguardando = sig;

        int total = cands.size(), rec = 0;
        for (Candidato c : cands) if (c.orcamento != null) rec++;
        final int recebidos = rec;

        // linha de etapas
        aguardandoEtapasWrap.removeAll();
        int etapa = total == 0 ? 1 : (recebidos > 0 ? 3 : 2);
        aguardandoEtapasWrap.add(new EtapasOrcamento(
                new String[]{"Profissionais Notificados", "Em Revisão", "Aguardando Sua Decisão"},
                new String[]{total + (total == 1 ? " profissional compatível" : " profissionais compatíveis"),
                        recebidos + " / " + total + " orçamentos recebidos", ""}, etapa), BorderLayout.CENTER);
        aguardandoEtapasWrap.revalidate(); aguardandoEtapasWrap.repaint();

        // cartão central
        aguardandoCentro.removeAll();
        RoundedPanel card = new RoundedPanel(SUPERFICIE, BORDA, 28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBorder(new EmptyBorder(36, 44, 30, 44));
        card.add(Box.createRigidArea(new Dimension(640, 0)));

        Font fEmoji = new Font(FAMILIA, Font.PLAIN, 54);
        Font fTitulo = new Font(FAMILIA, Font.BOLD, 26);
        String cat = solicitacaoAtualCategoria, gen = solicitacaoAtualGenero;
        String local = solicitacaoAtualLocal.isEmpty() ? "local não informado" : solicitacaoAtualLocal;

        if (solicitacaoAtualId <= 0) {
            card.add(textoCentral("📋", fEmoji, TEXTO)); card.add(Box.createVerticalStrut(10));
            card.add(textoCentral("Nenhuma solicitação em andamento", fTitulo, TEXTO)); card.add(Box.createVerticalStrut(8));
            card.add(textoCentral("Escolha uma categoria para pedir um serviço.", FONTE_NORMAL, TEXTO_SECUNDARIO)); card.add(Box.createVerticalStrut(22));
            JButton novo = botaoPrimario("Fazer um pedido", AZUL); novo.setAlignmentX(Component.CENTER_ALIGNMENT); novo.setMaximumSize(new Dimension(300, 46));
            novo.addActionListener(e -> clienteCards.show(clientePanel, "categoria"));
            card.add(novo); card.add(Box.createVerticalStrut(10));
            JButton meus = botaoSecundario("Ver meus serviços"); meus.setAlignmentX(Component.CENTER_ALIGNMENT); meus.setMaximumSize(new Dimension(300, 44));
            meus.addActionListener(e -> irParaServicos());
            card.add(meus);
        } else {
            if (total == 0) {
                card.add(textoCentral("🔎", fEmoji, TEXTO)); card.add(Box.createVerticalStrut(10));
                card.add(textoCentral("Nenhum profissional encontrado", fTitulo, TEXTO)); card.add(Box.createVerticalStrut(8));
                card.add(textoCentral("<html><div style='width:460px;text-align:center'>Ainda não há profissionais de " + escaparHtml(cat) + " (" + escaparHtml(gen)
                        + ") cadastrados na sua região. Assim que algum se cadastrar, ele aparece aqui.</div></html>", FONTE_NORMAL, TEXTO_SECUNDARIO));
            } else if (recebidos == 0) {
                SpinnerCarregando sp = new SpinnerCarregando(130); sp.setAlignmentX(Component.CENTER_ALIGNMENT);
                card.add(sp); card.add(Box.createVerticalStrut(18));
                card.add(textoCentral("Aguardando orçamentos...", fTitulo, TEXTO)); card.add(Box.createVerticalStrut(8));
                card.add(textoCentral("<html><div style='width:460px;text-align:center'>Estamos avisando " + total + (total == 1 ? " profissional" : " profissionais")
                        + " de " + escaparHtml(cat) + " perto de você. Você verá as propostas assim que elas chegarem.</div></html>", FONTE_NORMAL, TEXTO_SECUNDARIO));
            } else {
                card.add(textoCentral("✅", fEmoji, VERDE_TEXTO)); card.add(Box.createVerticalStrut(10));
                card.add(textoCentral("Você recebeu " + recebidos + (recebidos == 1 ? " orçamento!" : " orçamentos!"), fTitulo, TEXTO)); card.add(Box.createVerticalStrut(8));
                card.add(textoCentral("Compare as propostas e escolha o profissional ideal.", FONTE_NORMAL, TEXTO_SECUNDARIO));
            }

            card.add(Box.createVerticalStrut(12));
            card.add(textoCentral("🛠 " + cat + "   ·   " + ("Mulher".equals(gen) ? "♀ " : "♂ ") + gen + "   ·   📍 " + local, FONTE_PEQUENA, TEXTO_SECUNDARIO));
            card.add(Box.createVerticalStrut(22));

            // lista de profissionais reais
            int mostrados = 0;
            for (Candidato c : cands) {
                if (mostrados >= 5) break;
                card.add(linhaProfissionalReal(c)); card.add(Box.createVerticalStrut(8));
                mostrados++;
            }
            if (total > mostrados) {
                card.add(textoCentral("+ " + (total - mostrados) + " outros profissionais notificados", FONTE_PEQUENA, TEXTO_SECUNDARIO));
                card.add(Box.createVerticalStrut(8));
            }
            card.add(Box.createVerticalStrut(14));

            JButton acompanhar = botaoPrimario(recebidos > 0 ? "Ver orçamentos recebidos (" + recebidos + ")" : "Acompanhar Orçamentos", AZUL);
            acompanhar.setAlignmentX(Component.CENTER_ALIGNMENT); acompanhar.setMaximumSize(new Dimension(360, 46));
            acompanhar.addActionListener(e -> { atualizarTelaOrcamentos(true); clienteCards.show(clientePanel, "orcamentos"); });
            card.add(acompanhar); card.add(Box.createVerticalStrut(12));

            JLabel detalhes = new JLabel("Ver detalhes da solicitação", SwingConstants.CENTER); detalhes.setFont(FONTE_PEQUENA); detalhes.setForeground(AZUL_HOVER);
            detalhes.setCursor(new Cursor(Cursor.HAND_CURSOR)); detalhes.setAlignmentX(Component.CENTER_ALIGNMENT);
            detalhes.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { mostrarDetalhesSolicitacao(); }
                @Override public void mouseEntered(MouseEvent e) { detalhes.setForeground(AZUL); }
                @Override public void mouseExited(MouseEvent e) { detalhes.setForeground(AZUL_HOVER); }
            });
            card.add(detalhes); card.add(Box.createVerticalStrut(10));

            JLabel cancelar = new JLabel("Cancelar solicitação", SwingConstants.CENTER); cancelar.setFont(FONTE_PEQUENA); cancelar.setForeground(TEXTO_SECUNDARIO);
            cancelar.setCursor(new Cursor(Cursor.HAND_CURSOR)); cancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
            cancelar.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { cancelar.setForeground(VERMELHO_HOVER); }
                @Override public void mouseExited(MouseEvent e) { cancelar.setForeground(TEXTO_SECUNDARIO); }
                @Override public void mouseClicked(MouseEvent e) { cancelarPedidoAtual(); }
            });
            card.add(cancelar);
        }

        aguardandoCentro.add(card, new GridBagConstraints());
        aguardandoCentro.revalidate(); aguardandoCentro.repaint();
    }

    private JPanel linhaProfissionalReal(Candidato c) {
        RoundedPanel linha = new RoundedPanel(SUPERFICIE_ALTA, BORDA, 16);
        linha.setLayout(new BorderLayout(12, 0)); linha.setBorder(new EmptyBorder(10, 14, 10, 14));
        linha.setAlignmentX(Component.CENTER_ALIGNMENT); linha.setMaximumSize(new Dimension(560, 64));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nome = new JLabel(nomeProf(c.perfil)); nome.setFont(new Font(FAMILIA, Font.BOLD, 13)); nome.setForeground(TEXTO);
        JLabel esp = new JLabel(c.perfil.profissao + (c.perfil.localizacao.isEmpty() ? "" : "  ·  📍 " + c.perfil.localizacao));
        esp.setFont(FONTE_PEQUENA); esp.setForeground(TEXTO_SECUNDARIO);
        txt.add(nome); txt.add(esp);
        JPanel esq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)); esq.setOpaque(false);
        esq.add(avatarProfissional(c.perfil, 40)); esq.add(txt);
        JPanel dir = new JPanel(new GridBagLayout()); dir.setOpaque(false);
        dir.add(c.orcamento != null ? chipStatus("Orçamento recebido", VERDE_TEXTO) : chipStatus("Notificado", AZUL_HOVER));
        linha.add(esq, BorderLayout.WEST); linha.add(dir, BorderLayout.EAST);
        return linha;
    }


    private JPanel linhaResumo(String label, String valor) {
        JPanel linha = new JPanel(new BorderLayout()); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT); linha.setMaximumSize(new Dimension(500, 22));
        JLabel l = new JLabel(label); l.setFont(FONTE_NORMAL); l.setForeground(TEXTO); JLabel v = new JLabel(valor); v.setFont(new Font(FAMILIA, Font.BOLD, 14)); v.setForeground(TEXTO); linha.add(l, BorderLayout.WEST); linha.add(v, BorderLayout.EAST); return linha;
    }



    private void atualizarEstrelas() {
        for (int i = 0; i < estrelasLabels.length; i++) { estrelasLabels[i].setText(i < estrelasSelecionadas ? "★" : "☆"); }
    }


    // =====================================================================
    // ---------- TELA INICIAL DO PROFISSIONAL: SOLICITAÇÕES DE CLIENTES ----------
    // =====================================================================
    private JComponent criarTelaProfissional() {
        JPanel raiz = new JPanel(new BorderLayout(0, 14)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 8, 4));

        JPanel topo = new JPanel(); topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS)); topo.setOpaque(false);
        topo.add(labelTitulo("Solicitações de clientes"));
        topo.add(Box.createVerticalStrut(2));
        topo.add(labelSecundario("Encontre serviços na sua região e envie seu orçamento"));
        topo.add(Box.createVerticalStrut(14));

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0)); stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT); stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        profStatNovas = new JLabel("0"); profStatUrgentes = new JLabel("0"); profStatEnviados = new JLabel("0");
        stats.add(cartaoEstatistica("📋", AZUL, profStatNovas, "novas solicitações", () -> { profFiltro = "Todos"; atualizarListaProfissional(); }));
        stats.add(cartaoEstatistica("⚡", VERMELHO, profStatUrgentes, "urgentes", () -> { profFiltro = "Urgentes"; atualizarListaProfissional(); }));
        stats.add(cartaoEstatistica("📨", VERDE, profStatEnviados, "orçamentos enviados", () -> irParaServicos()));
        topo.add(stats); topo.add(Box.createVerticalStrut(14));

        JPanel filtros = new JPanel(); filtros.setLayout(new BoxLayout(filtros, BoxLayout.X_AXIS)); filtros.setOpaque(false);
        filtros.setAlignmentX(Component.LEFT_ALIGNMENT); filtros.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        profBuscaField = new CampoBusca("Buscar serviço ou localização");
        profBuscaField.setPreferredSize(new Dimension(340, 40)); profBuscaField.setMaximumSize(new Dimension(340, 40));
        profBuscaField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizarListaProfissional(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizarListaProfissional(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { atualizarListaProfissional(); }
        });
        filtros.add(profBuscaField); filtros.add(Box.createHorizontalStrut(14));
        profChips.clear(); profChipsNomes.clear();
        for (String nome : new String[]{"Todos", "Urgentes", "Mais próximos", "Recentes"}) {
            filtros.add(criarChipFiltroProf(nome)); filtros.add(Box.createHorizontalStrut(8));
        }
        filtros.add(Box.createHorizontalGlue());
        topo.add(filtros);

        profAvisoLabel = new JLabel(" "); profAvisoLabel.setFont(FONTE_PEQUENA); profAvisoLabel.setForeground(AMBAR);
        profAvisoLabel.setAlignmentX(Component.LEFT_ALIGNMENT); profAvisoLabel.setBorder(new EmptyBorder(8, 2, 0, 0));
        topo.add(profAvisoLabel);
        raiz.add(topo, BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(18, 0)); corpo.setOpaque(false);
        profListaPanel = new PainelScrollavel(); profListaPanel.setLayout(new BoxLayout(profListaPanel, BoxLayout.Y_AXIS));
        profListaPanel.setBackground(CINZA_FUNDO);
        JScrollPane scrollLista = new JScrollPane(profListaPanel); scrollLista.setBorder(null);
        scrollLista.getVerticalScrollBar().setUnitIncrement(16); moderno(scrollLista);

        profDetalhePanel = new PainelScrollavel(); profDetalhePanel.setLayout(new BorderLayout());
        profDetalhePanel.setBackground(CINZA_FUNDO);
        JScrollPane scrollDet = new JScrollPane(profDetalhePanel); scrollDet.setBorder(null);
        scrollDet.getVerticalScrollBar().setUnitIncrement(16); moderno(scrollDet);
        scrollDet.setPreferredSize(new Dimension(450, 10));

        corpo.add(scrollLista, BorderLayout.CENTER); corpo.add(scrollDet, BorderLayout.EAST);
        raiz.add(corpo, BorderLayout.CENTER);
        return raiz;
    }

    private JPanel cartaoEstatistica(String emoji, Color cor, JLabel numero, String texto, Runnable acao) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BorderLayout(14, 0));
        c.setBorder(new EmptyBorder(14, 16, 14, 16)); c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        RoundedPanel icone = new RoundedPanel(cor, cor, 14); icone.setLayout(new GridBagLayout()); icone.setPreferredSize(new Dimension(48, 48));
        JLabel e = new JLabel(emoji); e.setFont(new Font(FAMILIA, Font.PLAIN, 22)); e.setForeground(Color.WHITE); icone.add(e);
        JPanel iconeWrap = new JPanel(new GridBagLayout()); iconeWrap.setOpaque(false); iconeWrap.add(icone);
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        numero.setFont(new Font(FAMILIA, Font.BOLD, 24)); numero.setForeground(TEXTO); numero.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(texto); t.setFont(FONTE_PEQUENA); t.setForeground(TEXTO_SECUNDARIO); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(Box.createVerticalGlue()); txt.add(numero); txt.add(t); txt.add(Box.createVerticalGlue());
        JLabel seta = new JLabel("›"); seta.setFont(new Font(FAMILIA, Font.BOLD, 20)); seta.setForeground(TEXTO_SECUNDARIO);
        c.add(iconeWrap, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(seta, BorderLayout.EAST);
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent ev) { c.setFundo(SUPERFICIE_ALTA); c.setBorda(cor); }
            @Override public void mouseExited(MouseEvent ev) { c.setFundo(SUPERFICIE); c.setBorda(BORDA); }
            @Override public void mouseClicked(MouseEvent ev) { acao.run(); }
        });
        return c;
    }

    private JComponent criarChipFiltroProf(String nome) {
        RoundedPanel pill = new RoundedPanel(SUPERFICIE, BORDA, 30); pill.setLayout(new GridBagLayout());
        pill.setBorder(new EmptyBorder(8, 16, 8, 16)); pill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel l = new JLabel(nome); l.setFont(new Font(FAMILIA, Font.BOLD, 12)); l.setForeground(TEXTO_SECUNDARIO); pill.add(l);
        pill.setMaximumSize(new Dimension(160, 40));
        pill.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent ev) { profFiltro = nome; atualizarListaProfissional(); }
        });
        profChips.add(pill); profChipsNomes.add(nome);
        return pill;
    }

    private void estilizarChipsProfissional() {
        for (int i = 0; i < profChips.size(); i++) {
            boolean ativo = profChipsNomes.get(i).equals(profFiltro);
            RoundedPanel chip = profChips.get(i);
            chip.setFundo(ativo ? AZUL : SUPERFICIE); chip.setBorda(ativo ? AZUL : BORDA);
            ((JLabel) chip.getComponent(0)).setForeground(ativo ? Color.WHITE : TEXTO_SECUNDARIO);
        }
    }

    /** Recarrega as solicitações COMPATÍVEIS com o profissional logado (profissão, região e disponibilidade). */
    private void atualizarTelaProfissional() {
        if (profListaPanel == null || usuarioLogado == null || !"Profissional".equals(usuarioLogado.tipo)) return;
        PerfilDAO.Perfil pf = PerfilDAO.carregar(usuarioLogado.id);
        profLocalizacaoAtual = pf.localizacao;
        profCompativeis = SolicitacaoDAO.compativeis(usuarioLogado.id, pf.profissao, pf.genero, pf.localizacao, pf.disponivelHoje, pf.aceitaUrgencia);
        int urgentes = 0;
        for (SolicitacaoDAO.Solicitacao s : profCompativeis) if (s.urgente) urgentes++;
        profStatNovas.setText(String.valueOf(profCompativeis.size()));
        profStatUrgentes.setText(String.valueOf(urgentes));
        profStatEnviados.setText(String.valueOf(SolicitacaoDAO.contarOrcamentos(usuarioLogado.id)));
        if (pf.profissao.isEmpty() || pf.genero.isEmpty()) {
            profAvisoLabel.setText("⚠ Defina sua profissão e seu gênero em Configurações > Perfil profissional para ver só os pedidos destinados a você.");
        } else if (!pf.disponivelHoje || !pf.aceitaUrgencia) {
        profAvisoLabel.setText("Pedidos urgentes só aparecem se você ativar \"Atendo urgências\" e estiver disponível hoje.");
        } else {
            profAvisoLabel.setText(" ");
        }
        atualizarListaProfissional();
    }

    private void atualizarListaProfissional() {
        if (profListaPanel == null) return;
        estilizarChipsProfissional();
        String busca = profBuscaField == null ? "" : profBuscaField.getText().trim().toLowerCase();
        java.util.List<SolicitacaoDAO.Solicitacao> lista = new java.util.ArrayList<>();
        for (SolicitacaoDAO.Solicitacao s : profCompativeis) {
            if ("Urgentes".equals(profFiltro) && !s.urgente) continue;
            if (!busca.isEmpty() && !(s.titulo.toLowerCase().contains(busca) || s.localizacao.toLowerCase().contains(busca)
                    || s.clienteNome.toLowerCase().contains(busca) || s.categoria.toLowerCase().contains(busca))) continue;
            lista.add(s);
        }
        if ("Mais próximos".equals(profFiltro)) {
            lista.sort((a, b) -> Double.compare(chaveDistancia(a), chaveDistancia(b)));
        } else if ("Recentes".equals(profFiltro)) {
            lista.sort((a, b) -> Long.compare(b.criadoEm, a.criadoEm));
        }
        SolicitacaoDAO.Solicitacao sel = null;
        if (profSelecionada != null) for (SolicitacaoDAO.Solicitacao s : lista) if (s.id == profSelecionada.id) sel = s;
        if (sel == null && !lista.isEmpty()) sel = lista.get(0);
        profSelecionada = sel;

        profListaPanel.removeAll();
        if (lista.isEmpty()) {
            JLabel vazio = labelSecundario("Nenhuma solicitação por enquanto. Quando um cliente pedir um serviço da sua área e região, ele aparece aqui.");
            vazio.setBorder(new EmptyBorder(10, 4, 0, 0));
            profListaPanel.add(vazio);
        }
        for (SolicitacaoDAO.Solicitacao s : lista) {
            profListaPanel.add(cartaoSolicitacao(s, s == sel));
            profListaPanel.add(Box.createVerticalStrut(12));
        }
        profListaPanel.add(Box.createVerticalGlue());
        profListaPanel.revalidate(); profListaPanel.repaint();
        mostrarDetalheSolicitacao(sel);
    }

    // ---- apoio visual ----
    private JComponent iconeCategoria(String categoria, int tam) {
        for (Categoria c : CATEGORIAS) if (c.nome.equalsIgnoreCase(categoria)) return new IconeVetor(c.icone, c.cor, tam);
        return new IconeVetor("Ver todas", AZUL, tam);
    }

    private CircleAvatar avatarCliente(SolicitacaoDAO.Solicitacao s, int tam) {
        CircleAvatar av = new CircleAvatar(obterIniciais(s.clienteNome), tam);
        if (s.clienteId > 0) {
            String caminho = PerfilDAO.caminhoFotoPerfil(s.clienteId);
            if (caminho != null) { Image img = carregarImagem(caminho); if (img != null) av.setFoto(img); }
        }
        return av;
    }

    private String textoDistancia(SolicitacaoDAO.Solicitacao s) {
        if (s.distanciaKm != null) return "  ·  " + String.format("%.1f", s.distanciaKm).replace('.', ',') + " km";
        String c = SolicitacaoDAO.cidadeDe(s.localizacao);
        if (!c.isEmpty() && c.equals(SolicitacaoDAO.cidadeDe(profLocalizacaoAtual))) return "  ·  mesma cidade";
        return "";
    }

    private double chaveDistancia(SolicitacaoDAO.Solicitacao s) {
        if (s.distanciaKm != null) return s.distanciaKm;
        String c = SolicitacaoDAO.cidadeDe(s.localizacao);
        return (!c.isEmpty() && c.equals(SolicitacaoDAO.cidadeDe(profLocalizacaoAtual))) ? 0 : 1e9;
    }

    private void abrirFotoGrande(Image img) {
        if (img == null) return;
        int w = img.getWidth(null), h = img.getHeight(null);
        if (w <= 0 || h <= 0) return;
        double escala = Math.min(1.0, Math.min(760.0 / w, 560.0 / h));
        Image esc = img.getScaledInstance((int) (w * escala), (int) (h * escala), Image.SCALE_SMOOTH);
        JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(esc)), "Foto do serviço", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel cartaoSolicitacao(SolicitacaoDAO.Solicitacao s, boolean selecionada) {
        RoundedPanel c = new RoundedPanel(selecionada ? AZUL_CLARO : SUPERFICIE, selecionada ? AZUL : BORDA, 20);
        c.setLayout(new BorderLayout(14, 0)); c.setBorder(new EmptyBorder(14, 16, 14, 16));
        c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        c.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel av = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); av.setOpaque(false); av.add(avatarCliente(s, 60));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nome = new JLabel(s.clienteNome); nome.setFont(new Font(FAMILIA, Font.BOLD, 15)); nome.setForeground(TEXTO); nome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel serv = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); serv.setOpaque(false); serv.setAlignmentX(Component.LEFT_ALIGNMENT);
        serv.add(iconeCategoria(s.categoria, 26));
        JLabel servTxt = new JLabel(s.titulo); servTxt.setFont(new Font(FAMILIA, Font.PLAIN, 13)); servTxt.setForeground(TEXTO); serv.add(servTxt);
        JLabel loc = new JLabel("📍 " + (s.localizacao.isEmpty() ? "Local não informado" : s.localizacao) + textoDistancia(s)); loc.setFont(FONTE_PEQUENA); loc.setForeground(TEXTO_SECUNDARIO); loc.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hora = new JLabel("🕒 " + SolicitacaoDAO.tempoRelativo(s.criadoEm)); hora.setFont(FONTE_PEQUENA); hora.setForeground(TEXTO_SECUNDARIO); hora.setAlignmentX(Component.LEFT_ALIGNMENT);
        String resumo = s.descricao.length() > 70 ? s.descricao.substring(0, 70).trim() + "..." : s.descricao;
        JLabel desc = new JLabel("<html><div style='width:300px'>" + resumo + "</div></html>"); desc.setFont(FONTE_PEQUENA); desc.setForeground(TEXTO); desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel fotos = new JLabel("🖼 " + s.fotos + (s.fotos == 1 ? " foto" : " fotos")); fotos.setFont(FONTE_PEQUENA); fotos.setForeground(TEXTO_SECUNDARIO); fotos.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(nome); txt.add(Box.createVerticalStrut(2)); txt.add(serv); txt.add(loc); txt.add(hora); txt.add(Box.createVerticalStrut(4)); txt.add(desc); txt.add(Box.createVerticalStrut(4)); txt.add(fotos);

        JPanel dir = new JPanel(new BorderLayout()); dir.setOpaque(false);
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); badge.setOpaque(false);
        badge.add(s.urgente ? chipStatus("⚡ Urgente", VERMELHO_HOVER) : chipStatus("Normal", AZUL_HOVER));
        JLabel seta = new JLabel("›", SwingConstants.CENTER); seta.setFont(new Font(FAMILIA, Font.BOLD, 20)); seta.setForeground(TEXTO_SECUNDARIO);
        dir.add(badge, BorderLayout.NORTH); dir.add(seta, BorderLayout.CENTER);

        c.add(av, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(dir, BorderLayout.EAST);
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent ev) { profSelecionada = s; atualizarListaProfissional(); }
        });
        return c;
    }

    private void mostrarDetalheSolicitacao(SolicitacaoDAO.Solicitacao s) {
        if (profDetalhePanel == null) return;
        profDetalhePanel.removeAll();
        RoundedPanel card = new RoundedPanel(SUPERFICIE, BORDA, 20); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        if (s == null) {
            card.add(labelSecundario("Selecione uma solicitação para ver os detalhes."));
            profDetalhePanel.add(card, BorderLayout.NORTH);
            profDetalhePanel.revalidate(); profDetalhePanel.repaint();
            return;
        }

        JPanel cab = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)); cab.setOpaque(false); cab.setAlignmentX(Component.LEFT_ALIGNMENT);
        cab.add(avatarCliente(s, 78));
        JPanel cabTxt = new JPanel(); cabTxt.setLayout(new BoxLayout(cabTxt, BoxLayout.Y_AXIS)); cabTxt.setOpaque(false);
        JPanel linhaNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); linhaNome.setOpaque(false); linhaNome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nome = new JLabel(s.clienteNome); nome.setFont(new Font(FAMILIA, Font.BOLD, 20)); nome.setForeground(TEXTO); linhaNome.add(nome);
        linhaNome.add(s.urgente ? chipStatus("⚡ Urgente", VERMELHO_HOVER) : chipStatus("Normal", AZUL_HOVER));
        JLabel loc = new JLabel("📍 " + (s.localizacao.isEmpty() ? "Local não informado" : s.localizacao) + textoDistancia(s)); loc.setFont(FONTE_NORMAL); loc.setForeground(TEXTO); loc.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hora = new JLabel("🕒 " + SolicitacaoDAO.tempoRelativo(s.criadoEm)); hora.setFont(FONTE_NORMAL); hora.setForeground(TEXTO); hora.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabTxt.add(linhaNome); cabTxt.add(Box.createVerticalStrut(6)); cabTxt.add(loc); cabTxt.add(Box.createVerticalStrut(4)); cabTxt.add(hora);
        cab.add(cabTxt);
        card.add(cab); card.add(Box.createVerticalStrut(16)); card.add(separador()); card.add(Box.createVerticalStrut(16));

        JPanel tituloRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); tituloRow.setOpaque(false); tituloRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        tituloRow.add(iconeCategoria(s.categoria, 34));
        JLabel titulo = new JLabel(s.titulo); titulo.setFont(new Font(FAMILIA, Font.BOLD, 18)); titulo.setForeground(TEXTO); tituloRow.add(titulo);
        card.add(tituloRow); card.add(Box.createVerticalStrut(12));
        card.add(blocoDetalhe("📄 Descrição do serviço", "<html><div style='width:360px'>" + (s.descricao.isEmpty() ? "Sem descrição." : s.descricao) + "</div></html>"));
        card.add(Box.createVerticalStrut(12)); card.add(separador()); card.add(Box.createVerticalStrut(12));

        JPanel locRow = new JPanel(new BorderLayout()); locRow.setOpaque(false); locRow.setAlignmentX(Component.LEFT_ALIGNMENT); locRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        locRow.add(blocoDetalhe("📍 Localização aproximada", s.localizacao.isEmpty() ? "Não informada" : s.localizacao), BorderLayout.WEST);
        JLabel mapa = new JLabel("🗺"); mapa.setFont(new Font(FAMILIA, Font.PLAIN, 20)); mapa.setForeground(AZUL_HOVER); locRow.add(mapa, BorderLayout.EAST);
        card.add(locRow);
        card.add(Box.createVerticalStrut(12)); card.add(separador()); card.add(Box.createVerticalStrut(12));

        java.util.List<String> caminhos = SolicitacaoDAO.listarFotos(s.id);
        JPanel fotosCab = new JPanel(new BorderLayout()); fotosCab.setOpaque(false); fotosCab.setAlignmentX(Component.LEFT_ALIGNMENT); fotosCab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel fotosTit = new JLabel("📷 Fotos do serviço"); fotosTit.setFont(new Font(FAMILIA, Font.BOLD, 13)); fotosTit.setForeground(TEXTO);
        fotosCab.add(fotosTit, BorderLayout.WEST);
        fotosCab.add(chipStatus(caminhos.size() + (caminhos.size() == 1 ? " foto" : " fotos"), TEXTO_SECUNDARIO), BorderLayout.EAST);
        card.add(fotosCab); card.add(Box.createVerticalStrut(8));
        if (!caminhos.isEmpty()) {
            JPanel miniaturas = new JPanel(new GridLayout(0, 3, 8, 8)); miniaturas.setOpaque(false);
            miniaturas.setAlignmentX(Component.LEFT_ALIGNMENT); miniaturas.setMaximumSize(new Dimension(400, 500));
            for (String caminho : caminhos) {
                final Image img = carregarImagem(caminho);
                JPanel mini = criarMiniaturaFoto(img, null);
                mini.setCursor(new Cursor(Cursor.HAND_CURSOR));
                mini.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent ev) { abrirFotoGrande(img); } });
                miniaturas.add(mini);
            }
            card.add(miniaturas);
        } else {
            card.add(labelSecundario("Nenhuma foto anexada."));
        }
        card.add(Box.createVerticalStrut(12)); card.add(separador()); card.add(Box.createVerticalStrut(12));
        card.add(blocoDetalhe("📅 Prazo desejado", s.prazo.isEmpty() ? "A combinar" : s.prazo));
        if (s.materialCliente) { card.add(Box.createVerticalStrut(10)); card.add(blocoDetalhe("🧰 Materiais", "O cliente já tem os materiais: orçamento só de mão de obra")); }
        card.add(Box.createVerticalStrut(16));

        JButton enviar = botaoPrimario("📨 Enviar orçamento", AZUL); enviar.setAlignmentX(Component.LEFT_ALIGNMENT);
        enviar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        enviar.addActionListener(e -> abrirDialogoOrcamento(s));
        card.add(enviar); card.add(Box.createVerticalStrut(10));
        JButton completa = botaoSecundario("👁 Ver solicitação completa"); completa.setAlignmentX(Component.LEFT_ALIGNMENT);
        completa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        completa.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Cliente: " + s.clienteNome + "\nServiço: " + s.titulo + "\nCategoria: " + s.categoria
                        + "\nLocal: " + (s.localizacao.isEmpty() ? "não informado" : s.localizacao)
                        + "\nPrazo: " + (s.prazo.isEmpty() ? "a combinar" : s.prazo)
                        + "\nUrgente: " + (s.urgente ? "sim" : "não")
                        + "\n\nDescrição:\n" + s.descricao,
                "Solicitação completa", JOptionPane.INFORMATION_MESSAGE));
        card.add(completa); card.add(Box.createVerticalStrut(10));
        JButton conversar = botaoSecundario("💬 Conversar com o cliente"); conversar.setAlignmentX(Component.LEFT_ALIGNMENT);
        conversar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        conversar.addActionListener(e -> abrirChatComoProfissional(s.id, s.clienteId, s.clienteNome, s.titulo));
        card.add(conversar); card.add(Box.createVerticalStrut(12));
        JLabel nota = new JLabel("🔒 Os dados de contato ficam disponíveis conforme as regras da plataforma.");
        nota.setFont(new Font(FAMILIA, Font.PLAIN, 11)); nota.setForeground(TEXTO_SECUNDARIO); nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(nota);

        profDetalhePanel.add(card, BorderLayout.NORTH);
        profDetalhePanel.revalidate(); profDetalhePanel.repaint();
    }

    private JPanel blocoDetalhe(String titulo, String texto) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(titulo); t.setFont(new Font(FAMILIA, Font.BOLD, 13)); t.setForeground(TEXTO); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel x = new JLabel(texto); x.setFont(FONTE_NORMAL); x.setForeground(TEXTO_SECUNDARIO); x.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(x);
        return p;
    }

    private Double parseValor(String t) {
        if (t == null) return null;
        String s = t.replace("R$", "").replace(" ", "").trim();
        if (s.isEmpty()) return null;
        if (s.contains(",")) s = s.replace(".", "").replace(",", ".");
        try { return Double.parseDouble(s); } catch (NumberFormatException ex) { return null; }
    }

    private void abrirDialogoOrcamento(SolicitacaoDAO.Solicitacao s) {
        if (usuarioLogado == null) return;
        PerfilDAO.Perfil meu = PerfilDAO.carregar(usuarioLogado.id);
        final double taxa = SolicitacaoDAO.calcularTaxa(s.urgente, s.criadoEm, meu.taxaUrgencia, meu.taxaFds);
        final String taxaDesc = SolicitacaoDAO.descricaoTaxa(s.urgente, s.criadoEm, meu.taxaFds);

        JTextField mao = campoTexto(""), mat = campoTexto(""), prazo = campoTexto("");
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        if (s.materialCliente) {
            JLabel info = new JLabel("<html><div style='width:320px'>🧰 <b>O cliente já tem os materiais.</b> Informe apenas a mão de obra.</div></html>");
            info.setFont(FONTE_PEQUENA); info.setForeground(VERDE_TEXTO); info.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(info); form.add(Box.createVerticalStrut(10));
            mat.setEnabled(false);
        }
        if (taxa > 0) {
            JLabel info = new JLabel("<html><div style='width:320px'>⚡ " + taxaDesc + ": <b>" + formatarReais(taxa)
                    + "</b> será somada automaticamente ao seu orçamento.</div></html>");
            info.setFont(FONTE_PEQUENA); info.setForeground(AMBAR); info.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(info); form.add(Box.createVerticalStrut(12));
        }
        form.add(wrapCampo("Mão de obra (R$)", mao)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo(s.materialCliente ? "Materiais (fornecidos pelo cliente)" : "Materiais (R$), deixe em branco se não houver", mat));
        form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Prazo para concluir (ex.: 3 dias)", prazo));
        int r = JOptionPane.showConfirmDialog(this, form, "Orçamento para " + s.clienteNome, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        Double maoV = parseValor(mao.getText());
        Double matV = (s.materialCliente || mat.getText().trim().isEmpty()) ? Double.valueOf(0) : parseValor(mat.getText());
        if (maoV == null || maoV <= 0 || matV == null || matV < 0 || prazo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a mão de obra (maior que zero), os materiais (ou deixe em branco) e o prazo.", "Orçamento", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            SolicitacaoDAO.enviarOrcamento(s.id, usuarioLogado.id, maoV, matV, taxa, taxaDesc, prazo.getText().trim());
            SolicitacaoDAO.notificar(s.clienteId, "orcamento", "Novo orçamento recebido",
                    nomePublico(usuarioLogado.id) + " enviou um orçamento de " + formatarReais(maoV + matV + taxa) + " para \"" + s.titulo + "\".", s.id);
            JOptionPane.showMessageDialog(this, "Orçamento enviado para " + s.clienteNome + "!", "Orçamento", JOptionPane.INFORMATION_MESSAGE);
            atualizarTelaProfissional();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar o orçamento no banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    // ---- Meus serviços (profissional): orçamentos enviados ----
    private JComponent criarTelaServicosProfissional() {
        JPanel p = card();
        p.add(labelTitulo("Meus serviços"));
        p.add(Box.createVerticalStrut(2));
        p.add(labelSecundario("Orçamentos que você enviou e o status de cada um"));
        p.add(Box.createVerticalStrut(14));
        profServicosLista = new JPanel(); profServicosLista.setLayout(new BoxLayout(profServicosLista, BoxLayout.Y_AXIS));
        profServicosLista.setOpaque(false); profServicosLista.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(profServicosLista);
        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); return moderno(scroll);
    }


    // ---- Cliente: ao solicitar orçamento, a solicitação vai para os profissionais compatíveis ----
    private boolean registrarSolicitacaoDoCliente() {
        if (usuarioLogado == null) return false;
        if (SolicitacaoDAO.LIMITE_ABERTOS > 0 && SolicitacaoDAO.contarAbertas(usuarioLogado.id) >= SolicitacaoDAO.LIMITE_ABERTOS) {
            JOptionPane.showMessageDialog(this, "Você já tem " + SolicitacaoDAO.LIMITE_ABERTOS + " pedidos abertos.\n"
                    + "Cancele ou conclua algum em Meus serviços antes de abrir outro.", "Limite de pedidos", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        String cat = (categoriaEscolhida == null || categoriaEscolhida.isEmpty()) ? "Outros" : categoriaEscolhida;

        String cidadeUf = normalizarCidadeUf(localizacaoField == null ? "" : localizacaoField.getText());
        if (cidadeUf == null) {
            JOptionPane.showMessageDialog(this, "Informe a cidade e a UF neste formato: Sete Lagoas, MG\n(ou use o botão \"Usar meu endereço\").",
                    "Localização", JOptionPane.WARNING_MESSAGE);
            if (localizacaoField != null) localizacaoField.requestFocusInWindow();
            return false;
        }
        localizacaoField.setText(cidadeUf);
        String bairro = descBairroField == null ? "" : descBairroField.getText().trim().replace(",", " ");
        String rua = descRuaField == null ? "" : descRuaField.getText().trim();
        if (rua.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a rua, o número e o complemento do local do serviço.\nEle só é enviado ao profissional depois do pagamento.",
                    "Endereço", JOptionPane.WARNING_MESSAGE);
            if (descRuaField != null) descRuaField.requestFocusInWindow();
            return false;
        }
        String local = montarLocalAproximado(cidadeUf, bairro);
        String enderecoCompleto = rua + (bairro.isEmpty() ? "" : " - " + bairro) + " - " + cidadeUf;

        String titulo = descTituloField == null ? "" : descTituloField.getText().trim();
        String prazo = descPrazoField == null ? "" : descPrazoField.getText().trim();
        boolean urgente = descUrgenteCk != null && descUrgenteCk.isSelected();
        String generoPedido = (generoMulherBtn != null && generoMulherBtn.isSelected()) ? "Mulher"
                : (generoHomemBtn != null && generoHomemBtn.isSelected()) ? "Homem" : "";
        if (generoPedido.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escolha o gênero do profissional.", "Gênero", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int id = SolicitacaoDAO.criar(usuarioLogado.id, usuarioLogado.nome, cat, titulo, descricaoArea.getText().trim(),
                local, prazo, urgente, generoPedido, 0, descMatClienteCk != null && descMatClienteCk.isSelected(),
                enderecoCompleto, new java.util.ArrayList<>(descFotosSelecionadas));
        if (id <= 0) {
            JOptionPane.showMessageDialog(this, "Não foi possível registrar a solicitação.", "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        aplicarPedidoAtual(SolicitacaoDAO.buscar(id));
        notificarProfissionaisDoPedido(id);
        atualizarTelaAguardando(true);
        atualizarTelaOrcamentos(true);
        // limpa os campos extras para o próximo pedido
        if (descTituloField != null) descTituloField.setText("");
        if (descPrazoField != null) descPrazoField.setText("");
        if (descUrgenteCk != null) descUrgenteCk.setSelected(false);
        if (descMatClienteCk != null) descMatClienteCk.setSelected(false);
        descFotosSelecionadas.clear();
        if (generoGrupoCliente != null) generoGrupoCliente.clearSelection();
        atualizarRotuloFotosSolicitacao();
        return true;
    }

    private void adicionarFotosSolicitacao() {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Escolher fotos do serviço"); chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        for (File f : chooser.getSelectedFiles()) {
            if (descFotosSelecionadas.size() >= SolicitacaoDAO.MAX_FOTOS) {
                JOptionPane.showMessageDialog(this, "Máximo de " + SolicitacaoDAO.MAX_FOTOS + " fotos por pedido.", "Fotos", JOptionPane.WARNING_MESSAGE);
                break;
            }
            if (f.length() > PerfilDAO.MAX_BYTES) {
                JOptionPane.showMessageDialog(this, f.getName() + " passa de 5 MB e não foi adicionada.", "Fotos", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                if (ImageIO.read(f) == null) {
                    JOptionPane.showMessageDialog(this, f.getName() + " não é uma imagem válida.", "Fotos", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
            } catch (Exception ex) { continue; }
            descFotosSelecionadas.add(f);
        }
        atualizarRotuloFotosSolicitacao();
    }

    private void atualizarRotuloFotosSolicitacao() {
        if (descFotosLabel == null) return;
        descFotosLabel.setText(descFotosSelecionadas.isEmpty() ? "Nenhuma foto selecionada" : descFotosSelecionadas.size() + " foto(s) selecionada(s)");
    }

    private JPanel avaliacaoRecebidaCard(String nome, int nota, String comentario) {
        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS)); c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(520, 80));
        StringBuilder estrelasTexto = new StringBuilder(); for (int i = 0; i < 5; i++) estrelasTexto.append(i < nota ? "★" : "☆");
        JPanel linha = new JPanel(new BorderLayout()); linha.setOpaque(false); JLabel nomeLbl = new JLabel(nome); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 13)); nomeLbl.setForeground(TEXTO); JLabel notaLbl = new JLabel(estrelasTexto.toString()); notaLbl.setForeground(AMARELO_ESTRELA); notaLbl.setFont(new Font(FAMILIA, Font.PLAIN, 13)); linha.add(nomeLbl, BorderLayout.WEST); linha.add(notaLbl, BorderLayout.EAST); c.add(linha);
        JLabel texto = new JLabel(comentario); texto.setFont(FONTE_PEQUENA); texto.setForeground(TEXTO_SECUNDARIO); c.add(texto); return c;
    }

    private JPanel telaPerfilProfissional() {
        JPanel raiz = new JPanel(); raiz.setLayout(new BoxLayout(raiz, BoxLayout.Y_AXIS)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 24, 4));
        JLabel voltar = new JLabel("‹ Voltar"); voltar.setFont(new Font(FAMILIA, Font.BOLD, 13)); voltar.setForeground(TEXTO_SECUNDARIO); voltar.setCursor(new Cursor(Cursor.HAND_CURSOR)); voltar.setAlignmentX(Component.LEFT_ALIGNMENT); voltar.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { clienteCards.show(clientePanel, "orcamentos"); } @Override public void mouseEntered(MouseEvent e) { voltar.setForeground(TEXTO); } @Override public void mouseExited(MouseEvent e) { voltar.setForeground(TEXTO_SECUNDARIO); } }); raiz.add(voltar); raiz.add(Box.createVerticalStrut(18));
        JPanel headerRow = new JPanel(new BorderLayout(24, 0)); headerRow.setOpaque(false); headerRow.setAlignmentX(Component.LEFT_ALIGNMENT); headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        JPanel linhaAvatarNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0)); linhaAvatarNome.setOpaque(false); perfilAvatar = new CircleAvatar("CS", 84); linhaAvatarNome.add(perfilAvatar);
        JPanel textoNomeCol = new JPanel(); textoNomeCol.setLayout(new BoxLayout(textoNomeCol, BoxLayout.Y_AXIS)); textoNomeCol.setOpaque(false); JPanel linhaNomeCheck = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); linhaNomeCheck.setOpaque(false); perfilNomeLabel = new JLabel("Carlos Souza"); perfilNomeLabel.setFont(new Font(FAMILIA, Font.BOLD, 26)); perfilNomeLabel.setForeground(TEXTO); linhaNomeCheck.add(perfilNomeLabel);JLabel checkBadge = new JLabel("✔"); perfilCheckBadge = checkBadge; checkBadge.setFont(new Font(FAMILIA, Font.BOLD, 15)); checkBadge.setForeground(AZUL_HOVER); linhaNomeCheck.add(checkBadge); textoNomeCol.add(linhaNomeCheck); textoNomeCol.add(Box.createVerticalStrut(4));
        perfilNotaLabel = new JLabel("★ 4,9 (124 avaliações)"); perfilNotaLabel.setFont(FONTE_NORMAL); perfilNotaLabel.setForeground(TEXTO_SECUNDARIO); perfilNotaLabel.setAlignmentX(Component.LEFT_ALIGNMENT); textoNomeCol.add(perfilNotaLabel); textoNomeCol.add(Box.createVerticalStrut(6));
        perfilEspecialidadeLabel = new JLabel("🛠 Pintor"); perfilEspecialidadeLabel.setFont(FONTE_NORMAL); perfilEspecialidadeLabel.setForeground(TEXTO_SECUNDARIO); textoNomeCol.add(perfilEspecialidadeLabel); textoNomeCol.add(Box.createVerticalStrut(2));
        perfilLocalDistLabel = new JLabel("📍 Sete Lagoas, MG  ·  2,4 km"); perfilLocalDistLabel.setFont(FONTE_NORMAL); perfilLocalDistLabel.setForeground(TEXTO_SECUNDARIO); textoNomeCol.add(perfilLocalDistLabel); textoNomeCol.add(Box.createVerticalStrut(8));
        perfilDisponivelWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); perfilDisponivelWrap.setOpaque(false); perfilDisponivelWrap.add(chipStatus("Disponível hoje", VERDE_TEXTO)); textoNomeCol.add(perfilDisponivelWrap);
        linhaAvatarNome.add(textoNomeCol); headerRow.add(linhaAvatarNome, BorderLayout.CENTER); headerRow.add(criarCardPrecoPerfil(), BorderLayout.EAST); raiz.add(headerRow); raiz.add(Box.createVerticalStrut(26));
        JPanel abas = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0)); abas.setOpaque(false); abas.setAlignmentX(Component.LEFT_ALIGNMENT); abas.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA)); abas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        perfilTabSobreBtn = criarBotaoAbaPerfil("Sobre"); perfilTabPortfolioBtn = criarBotaoAbaPerfil("Portfólio"); abas.add(perfilTabSobreBtn); abas.add(perfilTabPortfolioBtn); raiz.add(abas); raiz.add(Box.createVerticalStrut(20));
        perfilTabsPanel.removeAll(); perfilTabsPanel.setOpaque(false); perfilTabsPanel.setAlignmentX(Component.LEFT_ALIGNMENT); perfilTabsPanel.add(criarAbaSobre(), "sobre"); perfilTabsPanel.add(criarAbaPortfolio(), "portfolio"); perfilTabsCardLayout.show(perfilTabsPanel, "sobre"); marcarAbaPerfilAtiva(perfilTabSobreBtn, perfilTabPortfolioBtn);
        perfilTabSobreBtn.addActionListener(e -> { perfilTabsCardLayout.show(perfilTabsPanel, "sobre"); marcarAbaPerfilAtiva(perfilTabSobreBtn, perfilTabPortfolioBtn); }); perfilTabPortfolioBtn.addActionListener(e -> { perfilTabsCardLayout.show(perfilTabsPanel, "portfolio"); marcarAbaPerfilAtiva(perfilTabPortfolioBtn, perfilTabSobreBtn); });
        raiz.add(perfilTabsPanel); raiz.add(Box.createVerticalStrut(24)); raiz.add(separador()); raiz.add(Box.createVerticalStrut(20));
        JPanel avalTitulo = new JPanel(new BorderLayout()); avalTitulo.setOpaque(false); avalTitulo.setAlignmentX(Component.LEFT_ALIGNMENT); avalTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); avalTitulo.add(labelTitulo("Avaliações"), BorderLayout.WEST); JLabel verTodas = new JLabel("Ver todas  →"); verTodas.setFont(FONTE_PEQUENA); verTodas.setForeground(AZUL_HOVER); verTodas.setCursor(new Cursor(Cursor.HAND_CURSOR));verTodas.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { mostrarTodasAvaliacoes(); } });
        avalTitulo.add(verTodas, BorderLayout.EAST); raiz.add(avalTitulo); raiz.add(Box.createVerticalStrut(6));
        perfilMediaAvaliacaoLabel = new JLabel("★ 4,9 (124 avaliações)"); perfilMediaAvaliacaoLabel.setFont(new Font(FAMILIA, Font.BOLD, 15)); perfilMediaAvaliacaoLabel.setForeground(TEXTO); perfilMediaAvaliacaoLabel.setAlignmentX(Component.LEFT_ALIGNMENT); raiz.add(perfilMediaAvaliacaoLabel); raiz.add(Box.createVerticalStrut(4));
        perfilEstrelasLabel = new JLabel(" "); perfilEstrelasLabel.setFont(new Font(FAMILIA, Font.PLAIN, 22)); perfilEstrelasLabel.setForeground(AMARELO_ESTRELA); perfilEstrelasLabel.setAlignmentX(Component.LEFT_ALIGNMENT); raiz.add(perfilEstrelasLabel); raiz.add(Box.createVerticalStrut(16));
        perfilAvaliacoesPanel = new JPanel(); perfilAvaliacoesPanel.setLayout(new BoxLayout(perfilAvaliacoesPanel, BoxLayout.Y_AXIS)); perfilAvaliacoesPanel.setOpaque(false); perfilAvaliacoesPanel.setAlignmentX(Component.LEFT_ALIGNMENT); raiz.add(perfilAvaliacoesPanel);
        JScrollPane scroll = new JScrollPane(raiz); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16); JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false); wrapper.add(moderno(scroll), BorderLayout.CENTER); return wrapper;
    }

    private JPanel criarCardPrecoPerfil() {
        RoundedPanel cardPreco = new RoundedPanel(SUPERFICIE, BORDA, 18); cardPreco.setLayout(new BoxLayout(cardPreco, BoxLayout.Y_AXIS)); cardPreco.setBorder(new EmptyBorder(18, 20, 18, 20)); cardPreco.setPreferredSize(new Dimension(300, 10)); cardPreco.setAlignmentY(Component.TOP_ALIGNMENT);
        perfilPrecoLabel = new JLabel("R$ 950"); perfilPrecoLabel.setFont(new Font(FAMILIA, Font.BOLD, 24)); perfilPrecoLabel.setForeground(TEXTO); perfilPrecoLabel.setAlignmentX(Component.LEFT_ALIGNMENT); cardPreco.add(perfilPrecoLabel); JLabel precoSub = new JLabel("Preço do serviço"); precoSub.setFont(FONTE_PEQUENA); precoSub.setForeground(TEXTO_SECUNDARIO); precoSub.setAlignmentX(Component.LEFT_ALIGNMENT); cardPreco.add(precoSub); cardPreco.add(Box.createVerticalStrut(16)); cardPreco.add(separador()); cardPreco.add(Box.createVerticalStrut(14));
        JPanel linhaFatos = new JPanel(new GridLayout(1, 2, 16, 0)); linhaFatos.setOpaque(false); linhaFatos.setAlignmentX(Component.LEFT_ALIGNMENT); linhaFatos.setMaximumSize(new Dimension(320, 50));
        JPanel prazoCol = new JPanel(); prazoCol.setLayout(new BoxLayout(prazoCol, BoxLayout.Y_AXIS)); prazoCol.setOpaque(false); perfilPrazoLabel = new JLabel("🕒 1 dia"); perfilPrazoLabel.setFont(new Font(FAMILIA, Font.BOLD, 13)); perfilPrazoLabel.setForeground(TEXTO); prazoCol.add(perfilPrazoLabel); JLabel prazoSub = new JLabel("Prazo estimado"); prazoSub.setFont(new Font(FAMILIA, Font.PLAIN, 10)); prazoSub.setForeground(TEXTO_SECUNDARIO); prazoCol.add(prazoSub);
        JPanel verifCol = new JPanel(); verifCol.setLayout(new BoxLayout(verifCol, BoxLayout.Y_AXIS)); verifCol.setOpaque(false); JLabel verifTop = new JLabel("🛡 Perfil completo"); perfilVerifTop = verifTop; verifTop.setFont(new Font(FAMILIA, Font.BOLD, 13)); verifTop.setForeground(TEXTO); verifCol.add(verifTop); JLabel verifSub = new JLabel("Mais segurança"); verifSub.setFont(new Font(FAMILIA, Font.PLAIN, 10)); verifSub.setForeground(TEXTO_SECUNDARIO); verifCol.add(verifSub);
        linhaFatos.add(prazoCol); linhaFatos.add(verifCol); cardPreco.add(linhaFatos); cardPreco.add(Box.createVerticalStrut(18));
        JButton conversarBtn = botaoSecundario("✉ Conversar"); conversarBtn.setAlignmentX(Component.LEFT_ALIGNMENT); conversarBtn.addActionListener(e -> conversarPeloPerfil());cardPreco.add(conversarBtn); cardPreco.add(Box.createVerticalStrut(10));
        JButton escolherBtn = botaoPrimario("✅ Escolher profissional", VERDE); escolherBtn.setAlignmentX(Component.LEFT_ALIGNMENT); escolherBtn.addActionListener(e -> escolherPeloPerfil());cardPreco.add(escolherBtn); cardPreco.add(Box.createVerticalStrut(10));
        perfilFavBtn = botaoSecundario("♡ Favoritar"); perfilFavBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        perfilFavBtn.addActionListener(e -> alternarFavoritoDoPerfil());
        cardPreco.add(perfilFavBtn); return cardPreco;
    }

    private JPanel criarAbaSobre() {
        JPanel linha = new JPanel(new BorderLayout(30, 0)); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel esquerda = new JPanel(); esquerda.setLayout(new BoxLayout(esquerda, BoxLayout.Y_AXIS)); esquerda.setOpaque(false); esquerda.add(labelTitulo("Sobre o profissional")); esquerda.add(Box.createVerticalStrut(10)); perfilBioLabel = new JLabel("<html><div style='width:380px'>Tenho experiência em serviços residenciais e acabamento de qualidade. Trabalho com capricho e pontualidade.</div></html>"); perfilBioLabel.setFont(FONTE_NORMAL); perfilBioLabel.setForeground(TEXTO); perfilBioLabel.setAlignmentX(Component.LEFT_ALIGNMENT); esquerda.add(perfilBioLabel); esquerda.add(Box.createVerticalStrut(16));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); chips.setOpaque(false); chips.setAlignmentX(Component.LEFT_ALIGNMENT); chips.add(chipTag("Serviços gerais")); chips.add(chipTag("Acabamento")); chips.add(chipTag("Qualidade")); esquerda.add(chips);
        perfilChipsPanel = chips;   // NOVO: guarda a referência para atualizar depois
        JPanel direita = new JPanel(); direita.setLayout(new BoxLayout(direita, BoxLayout.Y_AXIS)); direita.setOpaque(false); direita.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDA), new EmptyBorder(0, 24, 0, 0))); direita.add(linhaFatoPerfil("📅", "5 anos de experiência")); direita.add(Box.createVerticalStrut(12)); direita.add(linhaFatoPerfil("📍", "Sete Lagoas, MG")); direita.add(Box.createVerticalStrut(12)); direita.add(linhaFatoPerfil("🕒", "Atende de segunda a sábado")); direita.add(Box.createVerticalStrut(12)); direita.add(linhaFatoPerfil("💳", "Pix, cartão e dinheiro"));
        perfilFatosPanel = direita;   // NOVO
        linha.add(esquerda, BorderLayout.CENTER); linha.add(direita, BorderLayout.EAST); return linha;
    }

    private JPanel criarAbaPortfolio() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false); p.add(labelSecundario("Fotos de trabalhos anteriores")); p.add(Box.createVerticalStrut(10));
        JPanel grid = criarGrade(140, 110, 4); for (int i = 0; i < 6; i++) { RoundedPanel foto = new RoundedPanel(SUPERFICIE_ALTA, BORDA, 14); grid.add(foto); }
        perfilPortfolioGrid = grid;   // NOVO
        p.add(grid); return p;
    }

    private JComponent chipTag(String texto) {
        RoundedPanel pill = new RoundedPanel(AZUL_CLARO, BORDA, 14); pill.setLayout(new GridBagLayout()); pill.setBorder(new EmptyBorder(6, 12, 6, 12)); JLabel l = new JLabel(texto); l.setFont(new Font(FAMILIA, Font.PLAIN, 12)); l.setForeground(TEXTO); pill.add(l); return pill;
    }

    private JPanel linhaFatoPerfil(String icone, String texto) {
        JPanel l = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); l.setOpaque(false); l.setAlignmentX(Component.LEFT_ALIGNMENT); JLabel i = new JLabel(icone); JLabel t = new JLabel(texto); t.setFont(FONTE_NORMAL); t.setForeground(TEXTO); l.add(i); l.add(t); return l;
    }

    private JButton criarBotaoAbaPerfil(String texto) {
        JButton b = new JButton(texto); b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFont(new Font(FAMILIA, Font.BOLD, 14)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setBorder(new EmptyBorder(6, 2, 10, 2)); return b;
    }

    private void marcarAbaPerfilAtiva(JButton ativa, JButton inativa) {
        ativa.setForeground(TEXTO); ativa.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 2, 8, 2), BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL)));
        inativa.setForeground(TEXTO_SECUNDARIO); inativa.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 2, 8, 2), BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 0, 0, 0))));
    }

    // MODIFICADO: Agora consulta dinamicamente os dados do usuário profissional correspondente no banco (ou usa os parâmetros passados)
    // Abre a página pública. Se o nome bater com um profissional cadastrado, usa os dados reais do perfil dele.
    private void abrirPerfilProfissional(String nome, String especialidade, String distancia, String nota, String avaliacoes, String preco, String prazo, boolean disponivelHoje) {
        profissionalSelecionado = nome;

        String nomeExibido = nome;
        String bioStr = "Tenho experiência em serviços residenciais e acabamento de qualidade. Trabalho com capricho e pontualidade.";
        String enderecoStr = "Sete Lagoas, MG";
        String whatsapp = "", instagram = "", facebook = "";
        Image fotoProf = null;
        java.util.List<String> especialidades = new java.util.ArrayList<>();
        java.util.List<PerfilDAO.Foto> fotos = new java.util.ArrayList<>();

        int uid = perfilUidForcado > 0 ? perfilUidForcado : PerfilDAO.buscarUsuarioIdPorNome(nome);
        perfilUidForcado = -1;
        perfilAbertoUid = uid;
        if (uid > 0) {
            PerfilDAO.Perfil pf = PerfilDAO.carregar(uid);
            if (!pf.apelido.isEmpty()) nomeExibido = pf.apelido;
            else if (!pf.nomeUsuario.isEmpty()) nomeExibido = pf.nomeUsuario;
            if (!pf.sobre.isEmpty()) bioStr = pf.sobre;
            if (!pf.localizacao.isEmpty()) enderecoStr = pf.localizacao;
            if (!pf.profissao.isEmpty()) especialidade = pf.profissao;
            if (pf.precoACombinar) preco = "A combinar";
            else if (!pf.preco.isEmpty()) preco = pf.preco.matches("^\\d.*") ? "R$ " + pf.preco : pf.preco;
            prazo = pf.prazo;
            disponivelHoje = pf.disponivelHoje;
            whatsapp = pf.whatsapp; instagram = pf.instagram; facebook = pf.facebook;
            especialidades.addAll(pf.especialidades);
            String caminhoFoto = PerfilDAO.caminhoFotoPerfil(uid);
            if (caminhoFoto != null) fotoProf = carregarImagem(caminhoFoto);
            fotos = PerfilDAO.listarFotos(uid);
            SolicitacaoDAO.Media mediaReal = SolicitacaoDAO.mediaDoProfissional(uid);
            if (mediaReal.total > 0) { nota = notaFormatada(mediaReal.media); avaliacoes = mediaReal.total + (mediaReal.total == 1 ? " avaliação" : " avaliações"); }
            else { nota = "Novo"; avaliacoes = "sem avaliações"; }
        }

        if (perfilAvatar != null) {
            perfilAvatar.setIniciais(obterIniciais(nomeExibido));
            String chave = nome.split(" ")[0].toLowerCase();
            Image fotoDemo = carregarImagem("img/" + chave + ".jpg", "img/" + chave + ".png");
            perfilAvatar.setFoto(fotoProf != null ? fotoProf : fotoDemo);
        }

        if (perfilNomeLabel != null) perfilNomeLabel.setText(nomeExibido);
        if (perfilNotaLabel != null) perfilNotaLabel.setText("★ " + nota + " (" + avaliacoes + ")");
        if (perfilEspecialidadeLabel != null) perfilEspecialidadeLabel.setText("🛠 " + especialidade);
        if (perfilLocalDistLabel != null) perfilLocalDistLabel.setText("📍 " + enderecoStr + "  ·  " + distancia);
        if (perfilBioLabel != null) perfilBioLabel.setText("<html><div style='width:380px'>" + bioStr + "</div></html>");
        if (perfilDisponivelWrap != null) {
            perfilDisponivelWrap.removeAll();
            if (disponivelHoje) perfilDisponivelWrap.add(chipStatus("Disponível hoje", VERDE_TEXTO));
            perfilDisponivelWrap.revalidate();
            perfilDisponivelWrap.repaint();
        }
        if (perfilPrecoLabel != null) perfilPrecoLabel.setText(preco);
        if (perfilPrazoLabel != null) perfilPrazoLabel.setText("🕒 " + prazo);
        if (perfilMediaAvaliacaoLabel != null) perfilMediaAvaliacaoLabel.setText("★ " + nota + " (" + avaliacoes + ")");

        // especialidades
        if (perfilChipsPanel != null) {
            perfilChipsPanel.removeAll();
            if (!especialidades.isEmpty()) {
                for (String esp : especialidades) perfilChipsPanel.add(chipTag(esp));
            } else if (uid > 0) {
                perfilChipsPanel.add(chipTag(especialidade));
            } else {
                perfilChipsPanel.add(chipTag("Serviços gerais")); perfilChipsPanel.add(chipTag("Acabamento")); perfilChipsPanel.add(chipTag("Qualidade"));
            }
            perfilChipsPanel.revalidate(); perfilChipsPanel.repaint();
        }

        // fatos e contatos
        if (perfilFatosPanel != null) {
            perfilFatosPanel.removeAll();
            if (uid <= 0) {
                perfilFatosPanel.add(linhaFatoPerfil("📅", "5 anos de experiência")); perfilFatosPanel.add(Box.createVerticalStrut(12));
            }
            perfilFatosPanel.add(linhaFatoPerfil("📍", enderecoStr)); perfilFatosPanel.add(Box.createVerticalStrut(12));
            perfilFatosPanel.add(linhaFatoPerfil("💳", "Pix, cartão e dinheiro"));
            if (!whatsapp.isEmpty()) { perfilFatosPanel.add(Box.createVerticalStrut(12)); perfilFatosPanel.add(linhaFatoPerfil("📱", "WhatsApp: " + whatsapp)); }
            if (!instagram.isEmpty()) { perfilFatosPanel.add(Box.createVerticalStrut(12)); perfilFatosPanel.add(linhaFatoPerfil("📷", "Instagram: " + instagram)); }
            if (!facebook.isEmpty()) { perfilFatosPanel.add(Box.createVerticalStrut(12)); perfilFatosPanel.add(linhaFatoPerfil("👍", "Facebook: " + facebook)); }
            perfilFatosPanel.revalidate(); perfilFatosPanel.repaint();
        }

        // portfólio
        if (perfilPortfolioGrid != null) {
            perfilPortfolioGrid.removeAll();
            if (!fotos.isEmpty()) {
                for (PerfilDAO.Foto f : fotos) perfilPortfolioGrid.add(criarMiniaturaFoto(carregarImagem(f.caminho), null));
            } else {
                for (int i = 0; i < 6; i++) perfilPortfolioGrid.add(new RoundedPanel(SUPERFICIE_ALTA, BORDA, 14));
            }
            perfilPortfolioGrid.revalidate(); perfilPortfolioGrid.repaint();
        }

        preencherAvaliacoesPerfil(uid);
        // ← cole o bloco acima aqui
        atualizarBotaoFavoritoPerfil();
        clienteCards.show(clientePanel, "perfil");
    }



    private JPanel bolhaChat(String texto, boolean minha) {
        JPanel linha = new JPanel(new FlowLayout(minha ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0)); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT); linha.setMaximumSize(new Dimension(480, 70));
        Color fundo = minha ? new Color(58, 92, 196) : SUPERFICIE_ALTA; RoundedPanel bolha = new RoundedPanel(fundo, minha ? fundo : BORDA, 18); bolha.setLayout(new BorderLayout()); bolha.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel t = new JLabel("<html><body style='width:180px'>" + texto + "</body></html>"); t.setFont(FONTE_PEQUENA); t.setForeground(TEXTO); bolha.add(t, BorderLayout.CENTER); linha.add(bolha); return linha;
    }
    // =====================================================================
    // ---------- PEDIDO ATUAL DO CLIENTE: apoio ----------
    // =====================================================================
    private String nomeProf(PerfilDAO.Resumo r) { return !r.apelido.isEmpty() ? r.apelido : r.nome; }

    private CircleAvatar avatarProfissional(PerfilDAO.Resumo r, int tam) {
        CircleAvatar av = new CircleAvatar(obterIniciais(nomeProf(r)), tam);
        String caminho = PerfilDAO.caminhoFotoPerfil(r.usuarioId);
        if (caminho != null) { Image img = carregarImagem(caminho); if (img != null) av.setFoto(img); }
        return av;
    }

    private JLabel textoCentral(String texto, Font fonte, Color cor) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER); l.setFont(fonte); l.setForeground(cor);
        l.setAlignmentX(Component.CENTER_ALIGNMENT); return l;
    }

    private String formatarReais(double v) {
        java.util.Locale br = java.util.Locale.forLanguageTag("pt-BR");
        return (v == Math.floor(v)) ? String.format(br, "R$ %,.0f", v) : String.format(br, "R$ %,.2f", v);
    }

    private String escaparHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void aplicarPedidoAtual(SolicitacaoDAO.Solicitacao s) {
        if (s == null) {
            solicitacaoAtualId = -1; solicitacaoAtualDono = -1; solicitacaoAtualCategoria = ""; solicitacaoAtualGenero = "";
            solicitacaoAtualLocal = ""; solicitacaoAtualTitulo = ""; solicitacaoAtualPrazo = ""; solicitacaoAtualUrgente = false;
            solicitacaoAtualMatCliente = false;
            return;
        }
        solicitacaoAtualId = s.id; solicitacaoAtualDono = s.clienteId; solicitacaoAtualCategoria = s.categoria;
        solicitacaoAtualGenero = s.genero; solicitacaoAtualLocal = s.localizacao; solicitacaoAtualTitulo = s.titulo;
        solicitacaoAtualPrazo = s.prazo; solicitacaoAtualUrgente = s.urgente;
        solicitacaoAtualAlvo = 0;
        solicitacaoAtualMatCliente = s.materialCliente;

    }

    /** Profissionais cadastrados com a mesma profissão e gênero do pedido, na região, + orçamento de cada um. */
    /** Profissionais cadastrados com a mesma profissão e gênero do pedido, na região, + orçamento de cada um. */
    private java.util.List<Candidato> carregarCandidatos() {
        java.util.List<Candidato> out = new java.util.ArrayList<>();
        if (usuarioLogado == null || usuarioLogado.id != solicitacaoAtualDono) return out;
        if (solicitacaoAtualId <= 0 || solicitacaoAtualCategoria.isEmpty() || solicitacaoAtualGenero.isEmpty()) return out;
        String cidadePedido = SolicitacaoDAO.cidadeDe(solicitacaoAtualLocal);
        for (PerfilDAO.Resumo r : PerfilDAO.listarCompativeis(solicitacaoAtualCategoria, solicitacaoAtualGenero)) {
            String cidadeProf = SolicitacaoDAO.cidadeDe(r.localizacao);
            if (!cidadePedido.isEmpty() && !cidadeProf.isEmpty() && !cidadePedido.equals(cidadeProf)) continue;
            if (solicitacaoAtualAlvo > 0 && r.usuarioId != solicitacaoAtualAlvo) continue;
            if (solicitacaoAtualUrgente && !(r.disponivelHoje && r.aceitaUrgencia)) continue;
            Candidato c = new Candidato();
            c.perfil = r;
            c.orcamento = SolicitacaoDAO.orcamentoDe(solicitacaoAtualId, r.usuarioId);
            out.add(c);
        }
        return out;
    }

    private String assinatura(java.util.List<Candidato> cands) {
        StringBuilder sb = new StringBuilder().append(solicitacaoAtualId);
        for (Candidato c : cands) {
            sb.append('|').append(c.perfil.usuarioId);
            if (c.orcamento != null) sb.append(':').append(c.orcamento.maoObra).append(':').append(c.orcamento.material).append(':').append(c.orcamento.prazo);
        }
        return sb.toString();
    }

    private void iniciarTimerCliente() {
        timerCliente = new javax.swing.Timer(2000, e -> {
            if (solicitacaoAtualId <= 0) return;
            boolean aguardando = telaAguardandoRef != null && telaAguardandoRef.isShowing();
            boolean orcamentos = telaOrcamentosRef != null && telaOrcamentosRef.isShowing();
            if (!aguardando && !orcamentos) return;
            if (!bancoMudou(SLOT_CLIENTE)) return;
            if (aguardando) atualizarTelaAguardando(false);
            if (orcamentos) atualizarTelaOrcamentos(false);
        });
        timerCliente.start();
    }


    private void escolherCandidatoSelecionado() {
        if (orcSelecionado < 0 || orcSelecionado >= orcCandidatos.size()) return;
        confirmarEscolha(orcCandidatos.get(orcSelecionado));
    }



    // =====================================================================
    // ---------- CHAT ----------
    // =====================================================================
    private Image fotoDoUsuario(int usuarioId) {
        String caminho = PerfilDAO.caminhoFotoPerfil(usuarioId);
        return caminho == null ? null : carregarImagem(caminho);
    }

    private Candidato candidatoPorUsuario(int uid) {
        for (Candidato c : orcCandidatos) if (c.perfil.usuarioId == uid) return c;
        return null;
    }

    /** Cliente abre a conversa com um profissional do pedido atual. */
    private void abrirChatCom(Candidato c) {
        if (usuarioLogado == null || solicitacaoAtualId <= 0 || chatPanel == null) return;
        PerfilDAO.Resumo r = c.perfil;
        profissionalSelecionado = nomeProf(r);
        chatPanel.abrir(solicitacaoAtualId, usuarioLogado.id, r.usuarioId, nomeProf(r),
                r.profissao + (r.localizacao.isEmpty() ? "" : "  ·  📍 " + r.localizacao), fotoDoUsuario(r.usuarioId));
        clienteCards.show(clientePanel, "chat");
    }

    // =====================================================================
    // ---------- MENU DE CONVERSAS (cliente e profissional) ----------
    // =====================================================================
    private void irParaConversas() {
        atualizarConversas(true);
        mainCards.show(mainPanel, "conversas");
        marcarNavAtivo(sideConversas, bottomConversas);
    }

    /** Profissional (ou cliente) abre uma conversa direto no menu. */
    private void abrirChatComoProfissional(int solicitacaoId, int clienteId, String clienteNome, String assunto) {
        if (usuarioLogado == null || clienteId <= 0) return;
        irParaConversas();
        abrirConversaNoMenu(solicitacaoId, clienteId, clienteNome, "Pedido: " + assunto);
    }

    private void abrirConversaNoMenu(int solId, int outroId, String nome, String sub) {
        if (usuarioLogado == null || conversasChat == null) return;
        conversaAbertaSol = solId; conversaAbertaOutro = outroId;
        conversasChat.abrir(solId, usuarioLogado.id, outroId, nome, sub, fotoDoUsuario(outroId));
        conversasCards.show(conversasDireitaPanel, "chat");
        atualizarConversas(true);
    }

    private JComponent criarTelaConversas() {
        JPanel raiz = new JPanel(new BorderLayout(18, 0)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 8, 4));

        JPanel esquerda = new JPanel(new BorderLayout(0, 10)); esquerda.setOpaque(false);
        esquerda.setPreferredSize(new Dimension(360, 10));
        JPanel cab = new JPanel(); cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS)); cab.setOpaque(false);
        cab.add(labelTitulo("Conversas")); cab.add(Box.createVerticalStrut(2));
        cab.add(labelSecundario("Suas mensagens ficam salvas aqui")); cab.add(Box.createVerticalStrut(6));
        esquerda.add(cab, BorderLayout.NORTH);

        conversasListaPanel = new PainelScrollavel(); conversasListaPanel.setLayout(new BoxLayout(conversasListaPanel, BoxLayout.Y_AXIS));
        conversasListaPanel.setBackground(CINZA_FUNDO);
        JScrollPane sc = new JScrollPane(conversasListaPanel); sc.setBorder(null); sc.getVerticalScrollBar().setUnitIncrement(16); moderno(sc);
        esquerda.add(sc, BorderLayout.CENTER);

        conversasDireitaPanel = new JPanel(conversasCards); conversasDireitaPanel.setOpaque(false);
        JPanel vazio = new JPanel(new GridBagLayout()); vazio.setOpaque(false);
        JPanel caixa = new JPanel(); caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS)); caixa.setOpaque(false);
        caixa.add(textoCentral("💬", new Font(FAMILIA, Font.PLAIN, 54), TEXTO)); caixa.add(Box.createVerticalStrut(10));
        caixa.add(textoCentral("Selecione uma conversa", new Font(FAMILIA, Font.BOLD, 20), TEXTO)); caixa.add(Box.createVerticalStrut(6));
        caixa.add(textoCentral("Escolha alguém na lista para ver as mensagens.", FONTE_NORMAL, TEXTO_SECUNDARIO));
        vazio.add(caixa);
        conversasChat = new ChatPanel();
        conversasDireitaPanel.add(vazio, "vazio");
        conversasDireitaPanel.add(conversasChat, "chat");
        conversasCards.show(conversasDireitaPanel, "vazio");

        raiz.add(esquerda, BorderLayout.WEST);
        raiz.add(conversasDireitaPanel, BorderLayout.CENTER);

        timerConversas = new javax.swing.Timer(2000, e -> { if (raiz.isShowing() && bancoMudou(SLOT_CONVERSAS)) atualizarConversas(false); });
        timerConversas.start();
        return raiz;
    }

    private String cortar(String s, int n) {
        if (s == null) return "";
        s = s.replaceAll("\\s+", " ").trim();
        return s.length() > n ? s.substring(0, n).trim() + "..." : s;
    }

    private void atualizarConversas(boolean forcar) {
        if (conversasListaPanel == null || usuarioLogado == null) return;
        java.util.List<SolicitacaoDAO.Conversa> lista = SolicitacaoDAO.listarConversas(usuarioLogado.id);
        StringBuilder sig = new StringBuilder().append(usuarioLogado.id).append('#').append(conversaAbertaSol).append(':').append(conversaAbertaOutro);
        for (SolicitacaoDAO.Conversa c : lista) sig.append('|').append(c.solicitacaoId).append(':').append(c.outroId).append(':').append(c.ultimaEm)
                .append(':').append(SolicitacaoDAO.naoLidasDaConversa(c.solicitacaoId, usuarioLogado.id, c.outroId));
        if (!forcar && sig.toString().equals(assinaturaConversas)) return;
        assinaturaConversas = sig.toString();

        conversasListaPanel.removeAll();
        if (lista.isEmpty()) {
            JLabel vazio = labelSecundario("Nenhuma conversa ainda. Quando você trocar mensagens com alguém, ela aparece aqui.");
            vazio.setBorder(new EmptyBorder(10, 4, 0, 0));
            conversasListaPanel.add(vazio);
        }
        for (SolicitacaoDAO.Conversa c : lista) {
            conversasListaPanel.add(cartaoConversa(c)); conversasListaPanel.add(Box.createVerticalStrut(10));
        }
        conversasListaPanel.add(Box.createVerticalGlue());
        conversasListaPanel.revalidate(); conversasListaPanel.repaint();
    }

    private JPanel cartaoConversa(SolicitacaoDAO.Conversa c) {
        PerfilDAO.Perfil pf = PerfilDAO.carregar(c.outroId);
        final String nome = !pf.apelido.isEmpty() ? pf.apelido : (pf.nomeUsuario.isEmpty() ? "Usuário" : pf.nomeUsuario);
        final String sub = "Pedido: " + (c.titulo.isEmpty() ? "—" : c.titulo);
        boolean sel = c.solicitacaoId == conversaAbertaSol && c.outroId == conversaAbertaOutro;

        RoundedPanel card = new RoundedPanel(sel ? AZUL_CLARO : SUPERFICIE, sel ? AZUL : BORDA, 18);
        card.setLayout(new BorderLayout(12, 0)); card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setAlignmentX(Component.LEFT_ALIGNMENT); card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        CircleAvatar av = new CircleAvatar(obterIniciais(nome), 46);
        av.setFoto(fotoDoUsuario(c.outroId));
        JPanel avWrap = new JPanel(new GridBagLayout()); avWrap.setOpaque(false); avWrap.add(av);

        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nomeLbl = new JLabel(nome); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 14)); nomeLbl.setForeground(TEXTO); nomeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pedidoLbl = new JLabel("📌 " + cortar(c.titulo, 34)); pedidoLbl.setFont(new Font(FAMILIA, Font.PLAIN, 11)); pedidoLbl.setForeground(TEXTO_SECUNDARIO); pedidoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        String previa = (c.ultimoRemetenteId == usuarioLogado.id ? "Você: " : "") + cortar(c.ultimaMensagem, 38);
        JLabel msgLbl = new JLabel(previa); msgLbl.setFont(FONTE_PEQUENA); msgLbl.setForeground(TEXTO); msgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(nomeLbl); txt.add(Box.createVerticalStrut(1)); txt.add(pedidoLbl); txt.add(Box.createVerticalStrut(3)); txt.add(msgLbl);

        java.util.Date quando = new java.util.Date(c.ultimaEm);
        boolean hoje = new java.text.SimpleDateFormat("dd/MM/yyyy").format(quando).equals(new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        JLabel hora = new JLabel(new java.text.SimpleDateFormat(hoje ? "HH:mm" : "dd/MM").format(quando));
        hora.setFont(new Font(FAMILIA, Font.PLAIN, 11)); hora.setForeground(TEXTO_SECUNDARIO);
        JPanel horaWrap = new JPanel(new BorderLayout()); horaWrap.setOpaque(false); horaWrap.add(hora, BorderLayout.NORTH);
        int naoLidas = c.naoLidas;
        if (naoLidas > 0) {
            JLabel badge = new JLabel(String.valueOf(Math.min(naoLidas, 99)), SwingConstants.CENTER);
            badge.setOpaque(true); badge.setBackground(VERMELHO); badge.setForeground(Color.WHITE);
            badge.setFont(new Font(FAMILIA, Font.BOLD, 11)); badge.setBorder(new EmptyBorder(2, 7, 2, 7));
            JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); badgeWrap.setOpaque(false); badgeWrap.add(badge);
            horaWrap.add(badgeWrap, BorderLayout.SOUTH);
            msgLbl.setFont(new Font(FAMILIA, Font.BOLD, 12));
        }

        card.add(avWrap, BorderLayout.WEST); card.add(txt, BorderLayout.CENTER); card.add(horaWrap, BorderLayout.EAST);
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { abrirConversaNoMenu(c.solicitacaoId, c.outroId, nome, sub); }
        });
        return card;
    }

    private void conversarPeloPerfil() {
        Candidato c = candidatoPorUsuario(perfilAbertoUid);
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Você só pode conversar com os profissionais do seu pedido atual.", "Chat", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        abrirChatCom(c);
    }

    private void escolherPeloPerfil() {
        Candidato c = candidatoPorUsuario(perfilAbertoUid);
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Esse profissional não está entre os orçamentos do seu pedido atual.", "Escolher", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        confirmarEscolha(c);
    }

    private JPanel telaChat() {
        chatNomeLabel = new JLabel("Conversa");
        JPanel raiz = new JPanel(new BorderLayout(0, 12)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 16, 4));
        JLabel voltar = new JLabel("‹ Voltar aos orçamentos"); voltar.setFont(new Font(FAMILIA, Font.BOLD, 13)); voltar.setForeground(TEXTO_SECUNDARIO);
        voltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        voltar.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { atualizarTelaOrcamentos(true); clienteCards.show(clientePanel, "orcamentos"); }
            @Override public void mouseEntered(MouseEvent e) { voltar.setForeground(TEXTO); }
            @Override public void mouseExited(MouseEvent e) { voltar.setForeground(TEXTO_SECUNDARIO); }
        });
        raiz.add(voltar, BorderLayout.NORTH);
        chatPanel = new ChatPanel();
        raiz.add(chatPanel, BorderLayout.CENTER);
        return raiz;
    }

    // =====================================================================
    // ---------- PAGAMENTO COM DADOS REAIS ----------
    // =====================================================================
    private void confirmarEscolha(Candidato c) {
        if (c.orcamento == null) {
            JOptionPane.showMessageDialog(this, "Esse profissional ainda não enviou o orçamento.", "Orçamento", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        pagamentoCandidato = c;
        profissionalSelecionado = nomeProf(c.perfil);
        atualizarTelaPagamento();
        clienteCards.show(clientePanel, "pagamento");
    }

    private void atualizarTelaPagamento() {
        Candidato c = pagamentoCandidato;
        if (c == null || c.orcamento == null || pagTotalVal == null) return;
        PerfilDAO.Resumo r = c.perfil;
        pagAvatar.setIniciais(obterIniciais(nomeProf(r)));
        pagAvatar.setFoto(fotoDoUsuario(r.usuarioId));
        pagProfNome.setText(nomeProf(r));
        if (pagVerifLabel != null) pagVerifLabel.setText(perfilCompleto(r.usuarioId) ? "✔ Perfil completo" : " ");
        pagProfSub.setText((r.profissao.isEmpty() ? "Profissional" : r.profissao) + "  ·  Prazo: " + c.orcamento.prazo);
        pagMaoObraVal.setText(formatarReais(c.orcamento.maoObra));
        pagMaterialVal.setText(solicitacaoAtualMatCliente ? "Você fornece" : formatarReais(c.orcamento.material));
        if (pagTaxaLinha != null) {
            pagTaxaLinha.setVisible(c.orcamento.taxa > 0);
            pagTaxaTitulo.setText(c.orcamento.taxaDesc.isEmpty() ? "Taxa de urgência" : c.orcamento.taxaDesc);
            pagTaxaVal.setText(formatarReais(c.orcamento.taxa));
        }
        pagTotalVal.setText(formatarReais(c.orcamento.total()));
    }
    private void confirmarPagamento() {
        Candidato c = pagamentoCandidato;
        if (c == null || c.orcamento == null || solicitacaoAtualId <= 0 || usuarioLogado == null) {
            JOptionPane.showMessageDialog(this, "Escolha um orçamento antes de pagar.", "Pagamento", JOptionPane.INFORMATION_MESSAGE);
            clienteCards.show(clientePanel, "orcamentos");
            return;
        }
        String nome = nomeProf(c.perfil);
        double total = c.orcamento.total();
        JLabel resumo = new JLabel("<html><div style='width:360px'>Você vai pagar <b>" + formatarReais(total) + "</b> por <b>" + pagMetodo
                + "</b> a " + nome + ".<br><br>🔒 O valor fica retido e só é liberado a ele depois que você confirmar o serviço com o código que só você recebe"
                + (solicitacaoAtualMatCliente ? " (material fornecido por você)." : ", exceto o material, liberado quando ele iniciar o serviço.")
                + "<br><br><i>Pagamento simulado (demonstração).</i></div></html>");
        resumo.setFont(FONTE_NORMAL); resumo.setForeground(TEXTO);
        if (JOptionPane.showConfirmDialog(this, resumo, "Confirmar pagamento", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        int pagId;
        try {
            pagId = PagamentoDAO.registrar(solicitacaoAtualId, usuarioLogado.id, c.perfil.usuarioId, pagMetodo,
                    c.orcamento.maoObra, c.orcamento.material, c.orcamento.taxa);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar o pagamento no banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            SolicitacaoDAO.aceitarOrcamento(solicitacaoAtualId, c.perfil.usuarioId);
        } catch (SQLException ex) {
            PagamentoDAO.desfazer(pagId);
            JOptionPane.showMessageDialog(this, "Erro ao registrar a contratação no banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SolicitacaoDAO.notificar(c.perfil.usuarioId, "aceito", "Orçamento aceito! 🎉",
                usuarioLogado.nome + " contratou você para \"" + solicitacaoAtualTitulo + "\". Pagamento de " + formatarReais(total)
                        + " garantido (retido pelo app). Quando chegar, peça ao cliente o código de início para começar.", solicitacaoAtualId);
        for (Candidato outro : orcCandidatos) {
            if (outro.perfil.usuarioId != c.perfil.usuarioId && outro.orcamento != null)
                SolicitacaoDAO.notificar(outro.perfil.usuarioId, "recusado", "Orçamento não selecionado",
                        "O cliente escolheu outro profissional para \"" + solicitacaoAtualTitulo + "\".", solicitacaoAtualId);
        }
        if (concluidoSubLabel != null) concluidoSubLabel.setText(nome + " foi notificado e vai iniciar o serviço.");
        if (avaliacaoSubLabel != null) avaliacaoSubLabel.setText("Como foi o serviço com " + nome + "?");

        PagamentoDAO.Pagamento novoPg = PagamentoDAO.buscarPorId(pagId);
        if (concluidoCodigoLabel != null) concluidoCodigoLabel.setText(novoPg == null ? "----" : novoPg.codigoInicio);

        aplicarPedidoAtual(null);
        atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        clienteCards.show(clientePanel, "concluido");
    }

    private JPanel linhaResumoValor(String label, JLabel valor) {
        JPanel linha = new JPanel(new BorderLayout()); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT); linha.setMaximumSize(new Dimension(500, 24));
        JLabel l = new JLabel(label); l.setFont(FONTE_NORMAL); l.setForeground(TEXTO);
        valor.setFont(new Font(FAMILIA, Font.BOLD, 14)); valor.setForeground(TEXTO);
        linha.add(l, BorderLayout.WEST); linha.add(valor, BorderLayout.EAST);
        return linha;
    }

    private JPanel telaPagamento() {
        JPanel raiz = new JPanel(new BorderLayout(24, 0));
        raiz.setOpaque(false);
        raiz.setBorder(new EmptyBorder(4, 4, 24, 4));

        JPanel topo = new JPanel(); topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS)); topo.setOpaque(false);
        topo.add(indicadorProgresso(5, "Pagamento"));
        topo.add(labelTitulo("Pagamento"));
        topo.add(Box.createVerticalStrut(4));
        topo.add(labelSecundario("Como prefere pagar pelo serviço?"));
        topo.add(Box.createVerticalStrut(24));
        raiz.add(topo, BorderLayout.NORTH);

        JPanel colunas = new JPanel(new GridLayout(1, 2, 24, 0));
        colunas.setOpaque(false);

        final JPanel colEsq = new JPanel();
        colEsq.setLayout(new BoxLayout(colEsq, BoxLayout.Y_AXIS));
        colEsq.setOpaque(false);

        final RoundedPanel cardPix = new RoundedPanel(AZUL_CLARO, AZUL, 16);
        final RoundedPanel cardCartao = new RoundedPanel(SUPERFICIE, BORDA, 16);

        final JPanel formCartao = new JPanel();
        formCartao.setLayout(new BoxLayout(formCartao, BoxLayout.Y_AXIS));
        formCartao.setOpaque(false); formCartao.setVisible(false); formCartao.setBorder(new EmptyBorder(12, 0, 0, 0));
        formCartao.add(labelSecundario("Número do Cartão"));
        formCartao.add(Box.createVerticalStrut(4));
        formCartao.add(campoTexto(""));
        formCartao.add(Box.createVerticalStrut(8));

        JPanel linhaCartao = new JPanel(new GridLayout(1, 2, 10, 0)); linhaCartao.setOpaque(false);
        linhaCartao.setMaximumSize(new Dimension(800, 50));
        JPanel valWrap = new JPanel(); valWrap.setLayout(new BoxLayout(valWrap, BoxLayout.Y_AXIS)); valWrap.setOpaque(false);
        valWrap.add(labelSecundario("Validade")); valWrap.add(Box.createVerticalStrut(4)); valWrap.add(campoTexto("MM/AA"));
        JPanel cvvWrap = new JPanel(); cvvWrap.setLayout(new BoxLayout(cvvWrap, BoxLayout.Y_AXIS)); cvvWrap.setOpaque(false);
        cvvWrap.add(labelSecundario("CVV")); cvvWrap.add(Box.createVerticalStrut(4)); cvvWrap.add(campoTexto("***"));
        linhaCartao.add(valWrap); linhaCartao.add(cvvWrap);
        formCartao.add(linhaCartao);

        cardPix.setLayout(new BoxLayout(cardPix, BoxLayout.Y_AXIS));
        cardPix.setBorder(new EmptyBorder(16, 16, 16, 16));
        cardPix.setMaximumSize(new Dimension(800, 70));
        cardPix.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel linhaPix = new JPanel(new BorderLayout()); linhaPix.setOpaque(false);
        JLabel pixTitulo = new JLabel("🔹 PIX"); pixTitulo.setFont(new Font(FAMILIA, Font.BOLD, 15)); pixTitulo.setForeground(TEXTO);
        JLabel pixSub = new JLabel("Aprovação imediata. Sem taxas."); pixSub.setFont(FONTE_PEQUENA); pixSub.setForeground(TEXTO_SECUNDARIO);
        linhaPix.add(pixTitulo, BorderLayout.NORTH); linhaPix.add(pixSub, BorderLayout.SOUTH);
        cardPix.add(linhaPix);

        cardCartao.setLayout(new BoxLayout(cardCartao, BoxLayout.Y_AXIS));
        cardCartao.setBorder(new EmptyBorder(16, 16, 16, 16));
        cardCartao.setMaximumSize(new Dimension(800, 240));
        cardCartao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel linhaCC = new JPanel(new BorderLayout()); linhaCC.setOpaque(false);
        JLabel ccTitulo = new JLabel("💳 Cartão de Crédito"); ccTitulo.setFont(new Font(FAMILIA, Font.BOLD, 15)); ccTitulo.setForeground(TEXTO);
        JLabel ccSub = new JLabel("Até 3x sem juros."); ccSub.setFont(FONTE_PEQUENA); ccSub.setForeground(TEXTO_SECUNDARIO);
        linhaCC.add(ccTitulo, BorderLayout.NORTH); linhaCC.add(ccSub, BorderLayout.SOUTH);
        cardCartao.add(linhaCC);
        cardCartao.add(formCartao);

        MouseAdapter seletorPagamento = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                boolean isPix = e.getSource() == cardPix;
                pagMetodo = isPix ? "Pix" : "Cartão de crédito";
                cardPix.setFundo(isPix ? AZUL_CLARO : SUPERFICIE);
                cardPix.setBorda(isPix ? AZUL : BORDA);
                cardCartao.setFundo(!isPix ? AZUL_CLARO : SUPERFICIE);
                cardCartao.setBorda(!isPix ? AZUL : BORDA);
                formCartao.setVisible(!isPix);
                colEsq.revalidate(); colEsq.repaint();
            }
        };
        cardPix.addMouseListener(seletorPagamento);
        cardCartao.addMouseListener(seletorPagamento);

        colEsq.add(cardPix); colEsq.add(Box.createVerticalStrut(14));
        colEsq.add(cardCartao);
        colunas.add(colEsq);

        JPanel colDir = new JPanel();
        colDir.setLayout(new BoxLayout(colDir, BoxLayout.Y_AXIS));
        colDir.setOpaque(false);

        RoundedPanel cardResumo = new RoundedPanel(SUPERFICIE, BORDA, 20);
        cardResumo.setLayout(new BoxLayout(cardResumo, BoxLayout.Y_AXIS));
        cardResumo.setBorder(new EmptyBorder(24, 24, 24, 24));
        cardResumo.setAlignmentY(Component.TOP_ALIGNMENT);
        cardResumo.setMaximumSize(new Dimension(440, 520));

        JLabel tituloResumo = new JLabel("🛒 Resumo do Serviço"); tituloResumo.setFont(new Font(FAMILIA, Font.BOLD, 16)); tituloResumo.setForeground(TEXTO);
        tituloResumo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardResumo.add(tituloResumo); cardResumo.add(Box.createVerticalStrut(20));

        JPanel profLinha = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)); profLinha.setOpaque(false); profLinha.setAlignmentX(Component.LEFT_ALIGNMENT);
        profLinha.setMaximumSize(new Dimension(500, 76));
        pagAvatar = new CircleAvatar("?", 64);
        profLinha.add(pagAvatar);
        JPanel profTextos = new JPanel(); profTextos.setLayout(new BoxLayout(profTextos, BoxLayout.Y_AXIS)); profTextos.setOpaque(false);
        pagProfNome = new JLabel("—"); pagProfNome.setFont(new Font(FAMILIA, Font.BOLD, 16)); pagProfNome.setForeground(TEXTO);
        pagProfSub = new JLabel(" "); pagProfSub.setFont(FONTE_PEQUENA); pagProfSub.setForeground(TEXTO_SECUNDARIO);
        JLabel verif = new JLabel(" "); pagVerifLabel = verif; verif.setFont(new Font(FAMILIA, Font.BOLD, 11)); verif.setForeground(VERDE_TEXTO);
        profTextos.add(pagProfNome); profTextos.add(Box.createVerticalStrut(2)); profTextos.add(pagProfSub); profTextos.add(Box.createVerticalStrut(2)); profTextos.add(verif);
        profLinha.add(profTextos);
        cardResumo.add(profLinha); cardResumo.add(Box.createVerticalStrut(24));

        pagMaoObraVal = new JLabel("R$ 0"); pagMaterialVal = new JLabel("R$ 0");
        cardResumo.add(linhaResumoValor("Mão de obra", pagMaoObraVal)); cardResumo.add(Box.createVerticalStrut(8));
        cardResumo.add(linhaResumoValor("Material", pagMaterialVal)); cardResumo.add(Box.createVerticalStrut(8));
        pagTaxaTitulo = new JLabel("Taxa de urgência"); pagTaxaTitulo.setFont(FONTE_NORMAL); pagTaxaTitulo.setForeground(AMBAR);
        pagTaxaVal = new JLabel("R$ 0"); pagTaxaVal.setFont(new Font(FAMILIA, Font.BOLD, 14)); pagTaxaVal.setForeground(AMBAR);
        pagTaxaLinha = new JPanel(new BorderLayout()); pagTaxaLinha.setOpaque(false);
        pagTaxaLinha.setAlignmentX(Component.LEFT_ALIGNMENT); pagTaxaLinha.setMaximumSize(new Dimension(500, 24));
        pagTaxaLinha.add(pagTaxaTitulo, BorderLayout.WEST); pagTaxaLinha.add(pagTaxaVal, BorderLayout.EAST);
        pagTaxaLinha.setVisible(false);
        cardResumo.add(pagTaxaLinha); cardResumo.add(Box.createVerticalStrut(8));

        JSeparator sep = new JSeparator(); sep.setForeground(BORDA); sep.setBackground(SUPERFICIE); sep.setMaximumSize(new Dimension(800, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardResumo.add(sep); cardResumo.add(Box.createVerticalStrut(16));

        JPanel linhaTotal = new JPanel(new BorderLayout()); linhaTotal.setOpaque(false); linhaTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaTotal.setMaximumSize(new Dimension(500, 34));
        JLabel lblTotal = new JLabel("Total"); lblTotal.setFont(new Font(FAMILIA, Font.BOLD, 18)); lblTotal.setForeground(TEXTO);
        pagTotalVal = new JLabel("R$ 0"); pagTotalVal.setFont(new Font(FAMILIA, Font.BOLD, 22)); pagTotalVal.setForeground(AZUL_HOVER);
        linhaTotal.add(lblTotal, BorderLayout.WEST); linhaTotal.add(pagTotalVal, BorderLayout.EAST);
        cardResumo.add(linhaTotal); cardResumo.add(Box.createVerticalStrut(12));
        JLabel nota = new JLabel("<html><div style='width:300px'>🔒 O valor fica <b>retido</b> pelo ServiFácil. O material é liberado quando o profissional inicia o serviço, e o restante só depois que você confirmar a conclusão com o código que só você recebe..</div></html>");
        nota.setFont(FONTE_PEQUENA); nota.setForeground(TEXTO_SECUNDARIO); nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardResumo.add(nota); cardResumo.add(Box.createVerticalStrut(18));

        JButton confirmar = botaoPrimario("Confirmar pagamento", AZUL);
        confirmar.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmar.addActionListener(e -> confirmarPagamento());
        cardResumo.add(confirmar); cardResumo.add(Box.createVerticalStrut(12));

        JLabel seloSeguranca = new JLabel("🔒 Pagamento 100% seguro"); seloSeguranca.setFont(FONTE_PEQUENA); seloSeguranca.setForeground(VERDE_TEXTO);
        seloSeguranca.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardResumo.add(seloSeguranca); cardResumo.add(Box.createVerticalStrut(10));

        JLabel voltar = new JLabel("‹ Voltar aos orçamentos"); voltar.setFont(FONTE_PEQUENA); voltar.setForeground(TEXTO_SECUNDARIO);
        voltar.setCursor(new Cursor(Cursor.HAND_CURSOR)); voltar.setAlignmentX(Component.CENTER_ALIGNMENT);
        voltar.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { clienteCards.show(clientePanel, "orcamentos"); }
            @Override public void mouseEntered(MouseEvent e) { voltar.setForeground(TEXTO); }
            @Override public void mouseExited(MouseEvent e) { voltar.setForeground(TEXTO_SECUNDARIO); }
        });
        cardResumo.add(voltar);

        colDir.add(cardResumo);
        colunas.add(colDir);
        raiz.add(colunas, BorderLayout.CENTER);

        return raiz;
    }

    // =====================================================================
    // ---------- MEUS SERVIÇOS (profissional) ----------
    // =====================================================================
    // =====================================================================
    // ---------- NOTIFICAÇÕES E NÃO LIDAS ----------
    // =====================================================================
    private String nomePublico(int uid) {
        PerfilDAO.Perfil pf = PerfilDAO.carregar(uid);
        return !pf.apelido.isEmpty() ? pf.apelido : (pf.nomeUsuario.isEmpty() ? "Profissional" : pf.nomeUsuario);
    }

    private void iniciarTimerNotificacoes() {
        timerNotif = new javax.swing.Timer(2000, e -> {
            if (usuarioLogado == null) return;
            if (bancoMudou(SLOT_NOTIF)) atualizarIndicadores();
            if (historicoListaWrap != null && historicoListaWrap.isShowing() && bancoMudou(SLOT_HIST)) { atualizarPedidoEmAndamento(); atualizarHistoricoCliente(); }
            if (profServicosLista != null && profServicosLista.isShowing() && bancoMudou(SLOT_PROFSERV)) atualizarServicosProfissional();
            if (telaNotificacoesRef != null && telaNotificacoesRef.isShowing() && bancoMudou(SLOT_NOTIF_LISTA)) atualizarNotificacoes(false);
        });
        timerPagamentos = new javax.swing.Timer(60_000, e -> { if (usuarioLogado != null) verificarLiberacoesAutomaticas(); });
        timerPagamentos.start();
        timerNotif.start();
    }

    /** Atualiza a bolinha do sino e os números do menu; mostra um aviso quando chega algo novo. */
    private void atualizarIndicadores() {
        if (usuarioLogado == null) { if (sinoRef != null) sinoRef.setContagem(0); return; }
        int notif = SolicitacaoDAO.contarNotificacoesNaoLidas(usuarioLogado.id);
        int msgs = SolicitacaoDAO.contarMensagensNaoLidas(usuarioLogado.id);
        if (sinoRef != null) sinoRef.setContagem(notif);
        if (sideNotificacoes != null) sideNotificacoes.setText("🔔  Notificações" + (notif > 0 ? "  (" + notif + ")" : ""));
        if (sideConversas != null) sideConversas.setText("💬  Conversas" + (msgs > 0 ? "  (" + msgs + ")" : ""));

        boolean primeira = indicadoresUsuario != usuarioLogado.id;
        indicadoresUsuario = usuarioLogado.id;
        if (!primeira) {
            if (notif > ultimoNotif) {
                java.util.List<SolicitacaoDAO.Notificacao> l = SolicitacaoDAO.listarNotificacoes(usuarioLogado.id, 1);
                if (!l.isEmpty()) mostrarToast(l.get(0).titulo, l.get(0).texto);
            } else if (msgs > ultimoMsgs && !(conversasListaPanel != null && conversasListaPanel.isShowing())) {
                mostrarToast("💬 Nova mensagem", "Você tem " + msgs + (msgs == 1 ? " mensagem não lida." : " mensagens não lidas."));
            }
        }
        ultimoNotif = notif; ultimoMsgs = msgs;
    }

    private void mostrarToast(String titulo, String texto) {
        try {
            JWindow w = new JWindow(this);
            JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBackground(SUPERFICIE_ALTA);
            p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(AZUL, 1), new EmptyBorder(12, 16, 12, 16)));
            JLabel tit = new JLabel(titulo); tit.setFont(new Font(FAMILIA, Font.BOLD, 13)); tit.setForeground(TEXTO);
            JLabel det = new JLabel("<html><div style='width:240px'>" + escaparHtml(cortar(texto, 90)) + "</div></html>");
            det.setFont(FONTE_PEQUENA); det.setForeground(TEXTO_SECUNDARIO);
            p.add(tit); p.add(Box.createVerticalStrut(3)); p.add(det);
            w.setContentPane(p); w.pack();
            Point loc = getLocationOnScreen();
            w.setLocation(loc.x + getWidth() - w.getWidth() - 24, loc.y + getHeight() - w.getHeight() - 48);
            w.setAlwaysOnTop(true); w.setVisible(true);
            javax.swing.Timer fecha = new javax.swing.Timer(4000, e -> w.dispose()); fecha.setRepeats(false); fecha.start();
        } catch (Exception ignored) {}
    }

    // ---- avisos de pedido novo para os profissionais compatíveis ----
    private void notificarProfissionaisDoPedido(int solId) {
        SolicitacaoDAO.Solicitacao s = SolicitacaoDAO.buscar(solId);
        if (s == null) return;
        String cidadePedido = SolicitacaoDAO.cidadeDe(s.localizacao);
        for (PerfilDAO.Resumo r : PerfilDAO.listarCompativeis(s.categoria, s.genero)) {
            String cidadeProf = SolicitacaoDAO.cidadeDe(r.localizacao);
            if (!cidadePedido.isEmpty() && !cidadeProf.isEmpty() && !cidadePedido.equals(cidadeProf)) continue;
            if (s.alvoId > 0 && r.usuarioId != s.alvoId) continue;
            if (s.urgente && !(r.disponivelHoje && r.aceitaUrgencia)) continue;
            SolicitacaoDAO.notificar(r.usuarioId, "pedido", (s.urgente ? "⚡ Pedido urgente" : "Novo pedido") + " de " + s.categoria,
                    s.clienteNome + ": " + s.titulo, solId);
        }
    }

    // ---- tela Notificações ----
    private JComponent criarTelaNotificacoes() {
        JPanel p = card();
        JPanel cab = new JPanel(new BorderLayout()); cab.setOpaque(false); cab.setAlignmentX(Component.LEFT_ALIGNMENT);
        cab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cab.add(labelTitulo("Notificações"), BorderLayout.WEST);
        JLabel todas = new JLabel("Marcar todas como lidas"); todas.setFont(new Font(FAMILIA, Font.BOLD, 12)); todas.setForeground(AZUL_HOVER);
        todas.setCursor(new Cursor(Cursor.HAND_CURSOR));
        todas.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (usuarioLogado == null) return;
                SolicitacaoDAO.marcarTodasLidas(usuarioLogado.id);
                atualizarNotificacoes(true); atualizarIndicadores();
            }
        });
        cab.add(todas, BorderLayout.EAST);
        p.add(cab); p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Avisos de pedidos, orçamentos e serviços")); p.add(Box.createVerticalStrut(14));
        notifListaPanel = new JPanel(); notifListaPanel.setLayout(new BoxLayout(notifListaPanel, BoxLayout.Y_AXIS));
        notifListaPanel.setOpaque(false); notifListaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(notifListaPanel);
        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16); moderno(scroll);
        telaNotificacoesRef = scroll;
        iniciarTimerNotificacoes();
        return scroll;
    }

    private void atualizarNotificacoes(boolean forcar) {
        if (notifListaPanel == null || usuarioLogado == null) return;
        java.util.List<SolicitacaoDAO.Notificacao> lista = SolicitacaoDAO.listarNotificacoes(usuarioLogado.id, 50);
        StringBuilder sig = new StringBuilder().append(usuarioLogado.id);
        for (SolicitacaoDAO.Notificacao n : lista) sig.append('|').append(n.id).append(n.lida ? 'r' : 'n');
        if (!forcar && sig.toString().equals(assinaturaNotif)) return;
        assinaturaNotif = sig.toString();

        notifListaPanel.removeAll();
        if (lista.isEmpty()) notifListaPanel.add(labelSecundario("Você não tem notificações por enquanto."));
        for (SolicitacaoDAO.Notificacao n : lista) {
            notifListaPanel.add(cartaoNotificacao(n)); notifListaPanel.add(Box.createVerticalStrut(8));
        }
        notifListaPanel.revalidate(); notifListaPanel.repaint();
    }

    private JPanel cartaoNotificacao(SolicitacaoDAO.Notificacao n) {
        RoundedPanel c = new RoundedPanel(n.lida ? SUPERFICIE : AZUL_CLARO, n.lida ? BORDA : AZUL, 18);
        c.setLayout(new BorderLayout(14, 0)); c.setBorder(new EmptyBorder(12, 16, 12, 16));
        c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(780, 96)); c.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String emoji;
        switch (n.tipo) {
            case "pedido": emoji = "📋"; break;
            case "orcamento": emoji = "💰"; break;
            case "aceito": emoji = "🎉"; break;
            case "recusado": emoji = "📭"; break;
            case "concluido": emoji = "✅"; break;
            case "avaliacao": emoji = "⭐"; break;
            default: emoji = "🔔";
        }
        JLabel ic = new JLabel(emoji, SwingConstants.CENTER); ic.setFont(new Font(FAMILIA, Font.PLAIN, 24)); ic.setForeground(TEXTO);
        ic.setPreferredSize(new Dimension(42, 42));

        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel tit = new JLabel(n.titulo); tit.setFont(new Font(FAMILIA, n.lida ? Font.PLAIN : Font.BOLD, 14)); tit.setForeground(TEXTO); tit.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel det = new JLabel(cortar(n.texto, 110)); det.setFont(FONTE_PEQUENA); det.setForeground(TEXTO_SECUNDARIO); det.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hora = new JLabel(SolicitacaoDAO.tempoRelativo(n.criadoEm)); hora.setFont(new Font(FAMILIA, Font.PLAIN, 11)); hora.setForeground(TEXTO_SECUNDARIO); hora.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(tit); txt.add(Box.createVerticalStrut(2)); txt.add(det); txt.add(Box.createVerticalStrut(2)); txt.add(hora);

        JLabel ponto = new JLabel(n.lida ? " " : "●"); ponto.setFont(new Font(FAMILIA, Font.BOLD, 14)); ponto.setForeground(AZUL_HOVER);
        JPanel pontoWrap = new JPanel(new GridBagLayout()); pontoWrap.setOpaque(false); pontoWrap.add(ponto);

        c.add(ic, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(pontoWrap, BorderLayout.EAST);
        c.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { abrirNotificacao(n); } });
        return c;
    }

    private void abrirNotificacao(SolicitacaoDAO.Notificacao n) {
        SolicitacaoDAO.marcarNotificacaoLida(n.id);
        if (usuarioLogado != null) {
            boolean ehCliente = "Cliente".equals(usuarioLogado.tipo);
            switch (n.tipo) {
                case "pedido":
                    profSelecionada = SolicitacaoDAO.buscar(n.solicitacaoId);
                    irParaInicio();
                    break;
                case "orcamento":
                    if (ehCliente) abrirPedido(n.solicitacaoId); else irParaServicos();
                    break;
                default:
                    irParaServicos();
            }
        }
        atualizarNotificacoes(true); atualizarIndicadores();
    }
    // =====================================================================
    // ---------- FAVORITOS ----------
    // =====================================================================
    private JComponent criarTelaFavoritos() {
        JPanel p = card();
        p.add(labelTitulo("Favoritos")); p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Os profissionais que você salvou para contratar de novo")); p.add(Box.createVerticalStrut(14));
        favoritosListaPanel = new JPanel(); favoritosListaPanel.setLayout(new BoxLayout(favoritosListaPanel, BoxLayout.Y_AXIS));
        favoritosListaPanel.setOpaque(false); favoritosListaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(favoritosListaPanel);
        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        return moderno(scroll);
    }

    private void atualizarFavoritos() {
        if (favoritosListaPanel == null || usuarioLogado == null) return;
        favoritosListaPanel.removeAll();
        java.util.List<PerfilDAO.Resumo> lista = PerfilDAO.listarFavoritos(usuarioLogado.id);
        if (lista.isEmpty()) {
            favoritosListaPanel.add(labelSecundario("Você ainda não favoritou ninguém. Toque no ♡ de um profissional para salvá-lo aqui."));
        }
        for (PerfilDAO.Resumo r : lista) {
            favoritosListaPanel.add(cartaoFavorito(r)); favoritosListaPanel.add(Box.createVerticalStrut(10));
        }
        favoritosListaPanel.revalidate(); favoritosListaPanel.repaint();
    }

    private JPanel cartaoFavorito(PerfilDAO.Resumo r) {
        final String nome = nomeProf(r);
        final String especialidade = r.profissao.isEmpty() ? "Profissional" : r.profissao;

        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BorderLayout(14, 0));
        c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(780, 96));

        JPanel avWrap = new JPanel(new GridBagLayout()); avWrap.setOpaque(false); avWrap.add(avatarProfissional(r, 56));

        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel nomeLbl = new JLabel(nome + (perfilCompleto(r.usuarioId) ? "  ✔" : "")); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 15)); nomeLbl.setForeground(TEXTO); nomeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel meta = new JLabel(especialidade + (r.localizacao.isEmpty() ? "" : "   ·   📍 " + r.localizacao));
        meta.setFont(FONTE_PEQUENA); meta.setForeground(TEXTO_SECUNDARIO); meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        SolicitacaoDAO.Media mm = SolicitacaoDAO.mediaDoProfissional(r.usuarioId);
        JLabel nota = new JLabel(mm.total > 0 ? "★ " + notaFormatada(mm.media) + " (" + mm.total + (mm.total == 1 ? " avaliação)" : " avaliações)") : "Novo na plataforma");
        nota.setFont(FONTE_PEQUENA); nota.setForeground(mm.total > 0 ? AMARELO_ESTRELA : TEXTO_SECUNDARIO); nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(nomeLbl); txt.add(Box.createVerticalStrut(2)); txt.add(meta); txt.add(Box.createVerticalStrut(2)); txt.add(nota);

        JPanel acoes = new JPanel(new GridBagLayout()); acoes.setOpaque(false);
        JPanel botoes = new JPanel(new GridLayout(1, 2, 8, 0)); botoes.setOpaque(false);
        JButton ver = botaoPrimario("Ver perfil", AZUL); ver.setFont(new Font(FAMILIA, Font.BOLD, 12)); ver.setBorder(new EmptyBorder(8, 14, 8, 14));
        ver.addActionListener(e -> {
            perfilUidForcado = r.usuarioId;
            mainCards.show(mainPanel, "cliente");
            abrirPerfilProfissional(nome, especialidade, "—", "Novo", "sem avaliações", "A combinar", "A combinar", r.disponivelHoje);
            marcarNavAtivo(sideFavoritos, bottomFavoritos);
        });
        JButton remover = botaoSecundario("♥ Remover"); remover.setFont(FONTE_PEQUENA); remover.setForeground(VERMELHO_HOVER); remover.setBorder(new EmptyBorder(8, 12, 8, 12));
        remover.addActionListener(e -> {
            if (usuarioLogado == null) return;
            PerfilDAO.alternarFavorito(usuarioLogado.id, r.usuarioId);
            atualizarFavoritos(); preencherProfissionaisDestaque();
        });
        botoes.add(ver); botoes.add(remover); acoes.add(botoes);

        c.add(avWrap, BorderLayout.WEST); c.add(txt, BorderLayout.CENTER); c.add(acoes, BorderLayout.EAST);
        return c;
    }

    private void alternarFavoritoDoPerfil() {
        if (usuarioLogado == null || perfilAbertoUid <= 0) return;
        PerfilDAO.alternarFavorito(usuarioLogado.id, perfilAbertoUid);
        boolean completo = perfilAbertoUid > 0 && perfilCompleto(perfilAbertoUid);
        if (perfilCheckBadge != null) perfilCheckBadge.setVisible(completo);
        if (perfilVerifTop != null) perfilVerifTop.setText(completo ? "🛡 Perfil completo" : "🛡 Perfil incompleto");
        atualizarBotaoFavoritoPerfil(); atualizarFavoritos(); preencherProfissionaisDestaque();
    }

    private void atualizarBotaoFavoritoPerfil() {
        if (perfilFavBtn == null) return;
        boolean fav = usuarioLogado != null && perfilAbertoUid > 0 && PerfilDAO.ehFavorito(usuarioLogado.id, perfilAbertoUid);
        perfilFavBtn.setText(fav ? "♥ Favoritado" : "♡ Favoritar");
        perfilFavBtn.setEnabled(perfilAbertoUid > 0);
    }

    // =====================================================================
    // ---------- ENDEREÇO (campos separados, CEP automático, privacidade) ----------
    // =====================================================================
    private static String formatarCep(String bruto) {
        String d = bruto == null ? "" : bruto.replaceAll("[^0-9]", "");
        return d.length() == 8 ? d.substring(0, 5) + "-" + d.substring(5) : d;
    }

    /** Devolve "Cidade, UF" padronizado, ou null se estiver fora desse formato. */
    private String normalizarCidadeUf(String txt) {
        if (txt == null) return null;
        String[] p = txt.trim().split("\\s*,\\s*");
        if (p.length != 2) return null;
        String cidade = p[0].trim(), uf = p[1].trim();
        if (cidade.isEmpty() || !uf.matches("[A-Za-z]{2}")) return null;
        return cidade + ", " + uf.toUpperCase();
    }

    /** O que os profissionais veem antes da contratação: "Bairro, Cidade, UF". */
    private String montarLocalAproximado(String cidadeUf, String bairro) {
        return (bairro == null || bairro.trim().isEmpty()) ? cidadeUf : bairro.trim() + ", " + cidadeUf;
    }

    private JPanel criarCardEnderecoCliente() {
        RoundedPanel card = new RoundedPanel(SUPERFICIE, BORDA, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT); card.setMaximumSize(new Dimension(800, 2000));
        configEnderecoCard = card;

        JLabel t = new JLabel("📍 Meu endereço"); t.setFont(new Font(FAMILIA, Font.BOLD, 16)); t.setForeground(TEXTO); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel info = new JLabel("<html><div style='width:560px'>🔒 Seu endereço completo só é enviado ao profissional <b>depois que você contratar e pagar</b>. "
                + "Antes disso, ele vê apenas o bairro e a cidade.</div></html>");
        info.setFont(FONTE_PEQUENA); info.setForeground(VERDE_TEXTO); info.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(t); card.add(Box.createVerticalStrut(4)); card.add(info); card.add(Box.createVerticalStrut(14));

        endCepField = campoTexto(""); endRuaField = campoTexto(""); endComplField = campoTexto("");
        endBairroField = campoTexto(""); endCidadeField = campoTexto(""); endUfField = campoTexto("");

        JPanel linhaCep = new JPanel(new GridLayout(1, 3, 12, 0)); linhaCep.setOpaque(false);
        linhaCep.setAlignmentX(Component.LEFT_ALIGNMENT); linhaCep.setMaximumSize(new Dimension(800, 70));
        JButton buscar = botaoSecundario("🔎 Buscar CEP"); buscar.addActionListener(e -> buscarCepNoForm());
        JPanel btnWrap = new JPanel(new BorderLayout()); btnWrap.setOpaque(false); btnWrap.add(buscar, BorderLayout.SOUTH);
        JPanel vazio = new JPanel(); vazio.setOpaque(false);
        linhaCep.add(wrapCampo("CEP (opcional, preenche o resto)", endCepField)); linhaCep.add(btnWrap); linhaCep.add(vazio);
        card.add(linhaCep); card.add(Box.createVerticalStrut(10));

        JPanel linhaRua = new JPanel(new GridLayout(1, 2, 12, 0)); linhaRua.setOpaque(false);
        linhaRua.setAlignmentX(Component.LEFT_ALIGNMENT); linhaRua.setMaximumSize(new Dimension(800, 70));
        linhaRua.add(wrapCampo("Rua e número", endRuaField)); linhaRua.add(wrapCampo("Complemento (apto, bloco...)", endComplField));
        card.add(linhaRua); card.add(Box.createVerticalStrut(10));

        JPanel linhaCidade = new JPanel(new GridLayout(1, 3, 12, 0)); linhaCidade.setOpaque(false);
        linhaCidade.setAlignmentX(Component.LEFT_ALIGNMENT); linhaCidade.setMaximumSize(new Dimension(800, 70));
        linhaCidade.add(wrapCampo("Bairro", endBairroField)); linhaCidade.add(wrapCampo("Cidade", endCidadeField)); linhaCidade.add(wrapCampo("UF (ex.: MG)", endUfField));
        card.add(linhaCidade); card.add(Box.createVerticalStrut(8));

        endErroLabel = new JLabel(" "); endErroLabel.setForeground(VERMELHO_HOVER); endErroLabel.setFont(FONTE_PEQUENA); endErroLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(endErroLabel); card.add(Box.createVerticalStrut(6));
        JButton salvar = botaoPrimario("Salvar endereço", AZUL); salvar.setAlignmentX(Component.LEFT_ALIGNMENT);
        salvar.addActionListener(e -> salvarEnderecoCliente());
        card.add(salvar);
        return card;
    }

    private void carregarEnderecoNoForm() {
        if (usuarioLogado == null || endCepField == null) return;
        PerfilDAO.Endereco e = PerfilDAO.carregarEndereco(usuarioLogado.id);
        endCepField.setText(formatarCep(e.cep)); endRuaField.setText(e.rua); endComplField.setText(e.complemento);
        endBairroField.setText(e.bairro); endCidadeField.setText(e.cidade); endUfField.setText(e.uf);
        // contas antigas: aproveita a cidade que já estava cadastrada
        if (e.cidade.isEmpty() && usuarioLogado.endereco != null && !usuarioLogado.endereco.trim().isEmpty()) {
            String[] p = usuarioLogado.endereco.split("\\s*,\\s*");
            endCidadeField.setText(p[0].trim());
            if (p.length > 1 && p[1].trim().matches("[A-Za-z]{2}")) endUfField.setText(p[1].trim().toUpperCase());
        }
        endErroLabel.setText(" ");
    }

    private void buscarCepNoForm() {
        final String cep = endCepField.getText();
        endErroLabel.setForeground(TEXTO_SECUNDARIO); endErroLabel.setText("Buscando CEP...");
        new SwingWorker<ViaCep.Resultado, Void>() {
            @Override protected ViaCep.Resultado doInBackground() { return ViaCep.buscar(cep); }
            @Override protected void done() {
                try {
                    ViaCep.Resultado r = get();
                    if (!r.ok) { endErroLabel.setForeground(VERMELHO_HOVER); endErroLabel.setText(r.erro); return; }
                    endCepField.setText(formatarCep(r.cep));
                    if (!r.rua.isEmpty()) endRuaField.setText(r.rua + ", ");
                    if (!r.bairro.isEmpty()) endBairroField.setText(r.bairro);
                    endCidadeField.setText(r.cidade); endUfField.setText(r.uf);
                    endErroLabel.setText(" ");
                    endRuaField.requestFocusInWindow(); endRuaField.setCaretPosition(endRuaField.getText().length());
                } catch (Exception ex) {
                    endErroLabel.setForeground(VERMELHO_HOVER); endErroLabel.setText("Não foi possível buscar o CEP. Preencha manualmente.");
                }
            }
        }.execute();
    }

    private void salvarEnderecoCliente() {
        if (usuarioLogado == null) return;
        endErroLabel.setForeground(VERMELHO_HOVER);
        PerfilDAO.Endereco e = new PerfilDAO.Endereco();
        String cepDig = endCepField.getText().replaceAll("[^0-9]", "");
        if (!cepDig.isEmpty() && cepDig.length() != 8) { endErroLabel.setText("CEP inválido: informe 8 dígitos."); return; }
        e.cep = cepDig;
        e.rua = endRuaField.getText().trim();
        e.complemento = endComplField.getText().trim();
        e.bairro = endBairroField.getText().trim().replace(",", " ");
        e.cidade = endCidadeField.getText().trim().replace(",", " ");
        e.uf = endUfField.getText().trim().toUpperCase();
        if (e.rua.isEmpty()) { endErroLabel.setText("Informe a rua e o número."); return; }
        if (e.bairro.isEmpty()) { endErroLabel.setText("Informe o bairro."); return; }
        if (e.cidade.isEmpty()) { endErroLabel.setText("Informe a cidade."); return; }
        if (!e.uf.matches("[A-Z]{2}")) { endErroLabel.setText("Informe a UF com 2 letras (ex.: MG)."); return; }
        try {
            PerfilDAO.salvarEndereco(usuarioLogado.id, e);
        } catch (SQLException ex) {
            endErroLabel.setText("Erro ao salvar no banco de dados."); return;
        }
        usuarioLogado.endereco = e.cidade + ", " + e.uf;
        if (configEnderecoField != null) configEnderecoField.setText(usuarioLogado.endereco);
        endErroLabel.setText(" ");
        JOptionPane.showMessageDialog(this, "Endereço salvo!\nOs profissionais verão só \"" + montarLocalAproximado(usuarioLogado.endereco, e.bairro)
                + "\" até você contratar e pagar.", "Endereço", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Botão "Usar meu endereço" do pedido: preenche cidade, bairro e rua com o endereço cadastrado. */
    private void preencherPedidoComMeuEndereco() {
        if (usuarioLogado == null) return;
        PerfilDAO.Endereco e = PerfilDAO.carregarEndereco(usuarioLogado.id);
        if (!e.preenchido()) {
            JOptionPane.showMessageDialog(this, "Você ainda não cadastrou seu endereço completo.\nPreencha em Configurações > Meu Perfil.",
                    "Endereço", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        localizacaoField.setText(e.cidade + ", " + e.uf);
        descBairroField.setText(e.bairro);
        descRuaField.setText(e.ruaComComplemento());
    }
    private JPanel card() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBackground(CINZA_FUNDO); p.setBorder(new EmptyBorder(4, 4, 4, 4)); return p;
    }
    private JPanel telaOrcamentos() {
        JPanel raiz = new JPanel(new BorderLayout(0, 16)); raiz.setOpaque(false); raiz.setBorder(new EmptyBorder(4, 4, 24, 4));
        raiz.add(criarBreadcrumbFluxo(4), BorderLayout.NORTH);
        JPanel meio = new JPanel(new BorderLayout(22, 0)); meio.setOpaque(false);
        meio.add(criarColunaOrcamentos(), BorderLayout.CENTER);
        meio.add(criarResumoLateralOrcamentos(), BorderLayout.EAST);
        raiz.add(meio, BorderLayout.CENTER);
        JScrollPane scroll = new JScrollPane(raiz); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false); wrapper.add(moderno(scroll), BorderLayout.CENTER);
        telaOrcamentosRef = wrapper;
        atualizarTelaOrcamentos(true);
        return wrapper;
    }

    private JPanel criarColunaOrcamentos() {
        JPanel col = new JPanel(); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS)); col.setOpaque(false); col.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(criarCabecalhoOrcamentos());
        orcListaPanel = new JPanel(); orcListaPanel.setLayout(new BoxLayout(orcListaPanel, BoxLayout.Y_AXIS));
        orcListaPanel.setOpaque(false); orcListaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(orcListaPanel);
        return col;
    }

    private JPanel criarCabecalhoOrcamentos() {
        JPanel col = new JPanel(); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS)); col.setOpaque(false); col.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel linhaTitulo = new JPanel(new BorderLayout(14, 0)); linhaTitulo.setOpaque(false); linhaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        orcIconeWrap = new JPanel(new GridBagLayout()); orcIconeWrap.setOpaque(false); linhaTitulo.add(orcIconeWrap, BorderLayout.WEST);
        JPanel textos = new JPanel(); textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS)); textos.setOpaque(false); textos.setBorder(new EmptyBorder(2, 12, 0, 0));
        JLabel titulo = new JLabel("Orçamentos recebidos"); titulo.setFont(FONTE_TITULO); titulo.setForeground(TEXTO); titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(titulo); textos.add(Box.createVerticalStrut(2));
        orcSubtituloLabel = labelSecundario(" "); textos.add(orcSubtituloLabel);
        linhaTitulo.add(textos, BorderLayout.CENTER); col.add(linhaTitulo); col.add(Box.createVerticalStrut(16));

        RoundedPanel miniCard = new RoundedPanel(SUPERFICIE, BORDA, 18); miniCard.setLayout(new BorderLayout(14, 0));
        miniCard.setBorder(new EmptyBorder(14, 16, 14, 16)); miniCard.setAlignmentX(Component.LEFT_ALIGNMENT); miniCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        JPanel esquerdaMini = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)); esquerdaMini.setOpaque(false);
        RoundedPanel thumb = new RoundedPanel(SUPERFICIE_ALTA, BORDA, 10); thumb.setPreferredSize(new Dimension(46, 46)); esquerdaMini.add(thumb);
        JPanel textoServico = new JPanel(); textoServico.setLayout(new BoxLayout(textoServico, BoxLayout.Y_AXIS)); textoServico.setOpaque(false);
        orcMiniNomeLbl = new JLabel(" "); orcMiniNomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 14)); orcMiniNomeLbl.setForeground(TEXTO);
        orcMiniMetaLbl = new JLabel(" "); orcMiniMetaLbl.setFont(FONTE_PEQUENA); orcMiniMetaLbl.setForeground(TEXTO_SECUNDARIO);
        textoServico.add(orcMiniNomeLbl); textoServico.add(orcMiniMetaLbl); esquerdaMini.add(textoServico);
        miniCard.add(esquerdaMini, BorderLayout.WEST);
        orcChipWrap = new JPanel(new GridBagLayout()); orcChipWrap.setOpaque(false); miniCard.add(orcChipWrap, BorderLayout.EAST);
        col.add(miniCard); col.add(Box.createVerticalStrut(18)); col.add(criarBarraFiltrosOrcamento()); col.add(Box.createVerticalStrut(16));
        return col;
    }

    private JPanel criarResumoLateralOrcamentos() {
        RoundedPanel side = new RoundedPanel(SUPERFICIE, BORDA, 20); side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(18, 18, 18, 18)); side.setPreferredSize(new Dimension(300, 10)); side.setMaximumSize(new Dimension(300, 3000)); side.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel tituloLinha = new JPanel(new BorderLayout()); tituloLinha.setOpaque(false); tituloLinha.setAlignmentX(Component.LEFT_ALIGNMENT); tituloLinha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel t = new JLabel("🧰 Resumo do seu serviço"); t.setFont(new Font(FAMILIA, Font.BOLD, 15)); t.setForeground(TEXTO); tituloLinha.add(t, BorderLayout.WEST);
        JLabel editar = new JLabel("✎ Editar"); editar.setFont(FONTE_PEQUENA); editar.setForeground(AZUL_HOVER); editar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editar.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) {editarPedido(solicitacaoAtualId); } });
        tituloLinha.add(editar, BorderLayout.EAST); side.add(tituloLinha); side.add(Box.createVerticalStrut(14));

        orcResumoLinhas = new JPanel(); orcResumoLinhas.setLayout(new BoxLayout(orcResumoLinhas, BoxLayout.Y_AXIS));
        orcResumoLinhas.setOpaque(false); orcResumoLinhas.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(orcResumoLinhas); side.add(Box.createVerticalStrut(16));

        RoundedPanel aviso = new RoundedPanel(AZUL_CLARO, AZUL, 16); aviso.setLayout(new BoxLayout(aviso, BoxLayout.Y_AXIS));
        aviso.setBorder(new EmptyBorder(12, 14, 12, 14)); aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        orcAvisoTituloLabel = new JLabel(" "); orcAvisoTituloLabel.setFont(new Font(FAMILIA, Font.BOLD, 12)); orcAvisoTituloLabel.setForeground(TEXTO); orcAvisoTituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        orcAvisoTextoLabel = new JLabel(" "); orcAvisoTextoLabel.setFont(FONTE_PEQUENA); orcAvisoTextoLabel.setForeground(TEXTO_SECUNDARIO); orcAvisoTextoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.add(orcAvisoTituloLabel); aviso.add(Box.createVerticalStrut(4)); aviso.add(orcAvisoTextoLabel); side.add(aviso); side.add(Box.createVerticalStrut(18));

        JLabel comparacaoTitulo = new JLabel("Comparação rápida"); comparacaoTitulo.setFont(new Font(FAMILIA, Font.BOLD, 13)); comparacaoTitulo.setForeground(TEXTO); comparacaoTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(comparacaoTitulo); side.add(Box.createVerticalStrut(8));
        orcTabelaWrap = new JPanel(new BorderLayout()); orcTabelaWrap.setOpaque(false); orcTabelaWrap.setAlignmentX(Component.LEFT_ALIGNMENT); orcTabelaWrap.setMaximumSize(new Dimension(280, 400));
        side.add(orcTabelaWrap); side.add(Box.createVerticalStrut(18));

        resumoContinuarBtn = botaoPrimario("Continuar", AZUL); resumoContinuarBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumoContinuarBtn.addActionListener(e -> escolherCandidatoSelecionado());
        side.add(resumoContinuarBtn); side.add(Box.createVerticalStrut(4));
        resumoContinuarSubLabel = new JLabel(" "); resumoContinuarSubLabel.setFont(FONTE_PEQUENA); resumoContinuarSubLabel.setForeground(TEXTO_SECUNDARIO); resumoContinuarSubLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(resumoContinuarSubLabel);
        return side;
    }

    // =====================================================================
    // ---------- CICLO DO SERVIÇO: concluir, avaliar, histórico real ----------
    // =====================================================================
    private String notaFormatada(double v) { return String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f", v); }

    private String estrelasTexto(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }

    // ---- Meus serviços (cliente) ----
    private JComponent criarTelaHistorico() {
        JPanel p = card(); p.add(labelTitulo("Seus serviços")); p.add(Box.createVerticalStrut(4));
        p.add(labelSecundario("Acompanhe seus pedidos, converse e avalie quem atendeu você")); p.add(Box.createVerticalStrut(12));
        historicoPedidoWrap = new JPanel(); historicoPedidoWrap.setLayout(new BoxLayout(historicoPedidoWrap, BoxLayout.Y_AXIS));
        historicoPedidoWrap.setOpaque(false); historicoPedidoWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(historicoPedidoWrap);
        historicoListaWrap = new JPanel(); historicoListaWrap.setLayout(new BoxLayout(historicoListaWrap, BoxLayout.Y_AXIS));
        historicoListaWrap.setOpaque(false); historicoListaWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(historicoListaWrap);
        JScrollPane scroll = new JScrollPane(p); scroll.setBorder(null); return moderno(scroll);
    }



    // =====================================================================
    // ---------- VÁRIOS PEDIDOS ABERTOS ----------
    // =====================================================================
    /** Abre (ou volta a) um pedido aberto: carrega aguardando/orçamentos daquele pedido. */
    private void abrirPedido(int solicitacaoId) {
        if (usuarioLogado == null) return;
        SolicitacaoDAO.Solicitacao s = SolicitacaoDAO.buscar(solicitacaoId);
        if (s == null || s.clienteId != usuarioLogado.id || !"Aberta".equals(s.status)) { irParaServicos(); return; }
        aplicarPedidoAtual(s);
        pagamentoCandidato = null; orcSelecionadoId = -1;
        assinaturaAguardando = ""; assinaturaOrcamentos = "";
        atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        int recebidos = SolicitacaoDAO.contarOrcamentosDoPedido(s.id);
        mainCards.show(mainPanel, "cliente");
        clienteCards.show(clientePanel, recebidos > 0 ? "orcamentos" : "aguardando");
        marcarNavAtivo(sideCategorias, bottomCategorias);
    }

    private void cancelarPedidoAberto(int solId, String titulo) {
        if (usuarioLogado == null) return;
        java.util.Set<Integer> profs = new java.util.HashSet<>(SolicitacaoDAO.orcamentosDaSolicitacao(solId).keySet());
        String msg = "Deseja cancelar este pedido?";
        if (!profs.isEmpty()) msg += "\n" + profs.size() + (profs.size() == 1 ? " profissional já enviou orçamento e será avisado." : " profissionais já enviaram orçamento e serão avisados.");
        if (JOptionPane.showConfirmDialog(this, msg, "Cancelar pedido", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!SolicitacaoDAO.cancelarAberta(solId, usuarioLogado.id)) {
            JOptionPane.showMessageDialog(this, "Este pedido não pode mais ser cancelado.", "Cancelar", JOptionPane.INFORMATION_MESSAGE);
            atualizarHistoricoCliente();
            return;
        }
        for (int pid : profs)
            SolicitacaoDAO.notificar(pid, "recusado", "Pedido cancelado", "O cliente cancelou o pedido \"" + titulo + "\".", solId);
        if (solId == solicitacaoAtualId) {
            aplicarPedidoAtual(null);
            atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        }
        atualizarHistoricoCliente(); atualizarIndicadores();
    }

    /** Cancelar pelo botão da tela "Aguardando" (o pedido que está aberto na tela). */
    private void cancelarPedidoAtual() {
        if (solicitacaoAtualId <= 0) return;
        cancelarPedidoAberto(solicitacaoAtualId, solicitacaoAtualTitulo);
        if (solicitacaoAtualId <= 0) clienteCards.show(clientePanel, "categoria");
    }

    private void editarPedido(int solId) {
        if (usuarioLogado == null) return;
        SolicitacaoDAO.Solicitacao s = SolicitacaoDAO.buscar(solId);
        if (s == null || s.clienteId != usuarioLogado.id || !"Aberta".equals(s.status)) return;
        if (SolicitacaoDAO.contarOrcamentosDoPedido(solId) > 0) {
            JOptionPane.showMessageDialog(this, "Este pedido já recebeu orçamentos e não pode mais ser editado,\npara não alterar o que os profissionais orçaram.\n"
                    + "Se precisar mudar algo, cancele e faça um novo pedido.", "Editar pedido", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JTextField tit = campoTexto(s.titulo), prazo = campoTexto(s.prazo);
        JTextArea desc = new JTextArea(s.descricao, 4, 28); estilizarAreaTexto(desc);
        JScrollPane sp = new JScrollPane(desc); sp.setBorder(new BordaCampo(12)); moderno(sp); sp.getViewport().setBackground(CAMPO);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        form.add(wrapCampo("Título do pedido", tit)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Descrição do serviço", sp)); form.add(Box.createVerticalStrut(10));
        form.add(wrapCampo("Prazo desejado", prazo));
        if (JOptionPane.showConfirmDialog(this, form, "Editar pedido", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        String novaDesc = desc.getText().trim();
        if (novaDesc.isEmpty()) { JOptionPane.showMessageDialog(this, "Descreva o serviço antes de salvar.", "Editar pedido", JOptionPane.WARNING_MESSAGE); return; }
        String novoTit = tit.getText().trim();
        if (novoTit.isEmpty()) novoTit = s.categoria + ": " + cortar(novaDesc, 40);
        String novoPrazo = prazo.getText().trim().isEmpty() ? "A combinar" : prazo.getText().trim();
        if (!SolicitacaoDAO.editarPedido(solId, usuarioLogado.id, novoTit, novaDesc, novoPrazo)) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar: o pedido já recebeu um orçamento.", "Editar pedido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (solId == solicitacaoAtualId) {
            aplicarPedidoAtual(SolicitacaoDAO.buscar(solId));
            atualizarTelaAguardando(true); atualizarTelaOrcamentos(true);
        }
        atualizarHistoricoCliente();
        JOptionPane.showMessageDialog(this, "Pedido atualizado!", "Editar pedido", JOptionPane.INFORMATION_MESSAGE);
    }

    /** O cartão "Pedido em andamento" foi substituído pela lista completa em Meus serviços. */
    private void atualizarPedidoEmAndamento() {
        if (historicoPedidoWrap == null) return;
        historicoPedidoWrap.removeAll();
        historicoPedidoWrap.revalidate(); historicoPedidoWrap.repaint();
    }

    private JLabel cabecalhoLista(String texto) {
        JLabel h = new JLabel(texto); h.setFont(new Font(FAMILIA, Font.BOLD, 14)); h.setForeground(TEXTO);
        h.setAlignmentX(Component.LEFT_ALIGNMENT); h.setBorder(new EmptyBorder(6, 0, 8, 0));
        return h;
    }

    private void atualizarHistoricoCliente() {
        if (historicoListaWrap == null || usuarioLogado == null) return;
        historicoListaWrap.removeAll();
        java.util.List<SolicitacaoDAO.ServicoCliente> lista = SolicitacaoDAO.listarServicosDoCliente(usuarioLogado.id);
        if (lista.isEmpty()) historicoListaWrap.add(labelSecundario("Você ainda não pediu nenhum serviço."));

        java.util.List<SolicitacaoDAO.ServicoCliente> ativos = new java.util.ArrayList<>(), historico = new java.util.ArrayList<>();
        for (SolicitacaoDAO.ServicoCliente s : lista) {
            boolean ativo = "Aberta".equals(s.status) || "Contratada".equals(s.status) || ("Concluida".equals(s.status) && s.nota == 0);
            (ativo ? ativos : historico).add(s);
        }
        if (!ativos.isEmpty()) {
            historicoListaWrap.add(cabecalhoLista("Em andamento (" + ativos.size() + ")"));
            for (SolicitacaoDAO.ServicoCliente s : ativos) { historicoListaWrap.add(cartaoServicoCliente(s)); historicoListaWrap.add(Box.createVerticalStrut(8)); }
        }
        if (!historico.isEmpty()) {
            historicoListaWrap.add(Box.createVerticalStrut(8)); historicoListaWrap.add(cabecalhoLista("Histórico"));
            for (SolicitacaoDAO.ServicoCliente s : historico) { historicoListaWrap.add(cartaoServicoCliente(s)); historicoListaWrap.add(Box.createVerticalStrut(8)); }
        }
        historicoListaWrap.revalidate(); historicoListaWrap.repaint();
    }

    private JPanel cartaoServicoCliente(SolicitacaoDAO.ServicoCliente s) {
        final String profNome = s.profissionalId > 0 ? nomePublico(s.profissionalId) : "";
        final PagamentoDAO.Pagamento pg = s.profissionalId > 0 ? PagamentoDAO.buscarPorSolicitacao(s.solicitacaoId) : null;
        final boolean aberta = "Aberta".equals(s.status);
        final int recebidos = aberta ? SolicitacaoDAO.contarOrcamentosDoPedido(s.solicitacaoId) : 0;

        String rotulo; Color cor;
        if ("Cancelada".equals(s.status)) {
            rotulo = (pg != null && pg.reembolso > 0) ? "Cancelado · reembolso " + formatarReais(pg.reembolso) : "Cancelado"; cor = TEXTO_SECUNDARIO;
        } else if (pg != null && "EmDisputa".equals(pg.status)) { rotulo = "Em disputa"; cor = VERMELHO_HOVER; }
        else if (pg != null && "Concluido".equals(pg.status)) { rotulo = "Confirme o serviço"; cor = AMBAR; }
        else if ("Contratada".equals(s.status)) { rotulo = (pg != null && pg.iniciadoEm > 0) ? "Em andamento" : "Pagamento retido"; cor = AMBAR; }
        else if ("Concluida".equals(s.status)) { rotulo = s.nota > 0 ? "Concluído" : "Concluído · avalie"; cor = VERDE_TEXTO; }
        else if (aberta) {
            rotulo = recebidos > 0 ? recebidos + (recebidos == 1 ? " orçamento recebido" : " orçamentos recebidos") : "Aguardando orçamentos";
            cor = recebidos > 0 ? VERDE_TEXTO : AZUL_HOVER;
        } else { rotulo = s.status; cor = TEXTO_SECUNDARIO; }

        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BorderLayout(12, 0));
        c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(860, 330));

        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tit = new JLabel(s.titulo); tit.setFont(new Font(FAMILIA, Font.BOLD, 14)); tit.setForeground(TEXTO);
        linha.add(tit); linha.add(chipStatus(rotulo, cor));
        String data = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date(s.criadoEm));
        String det = s.profissionalId > 0
                ? "Profissional: " + profNome + "  ·  Total " + formatarReais(s.total()) + "  ·  Prazo " + s.prazo + "  ·  " + data
                : s.categoria + "  ·  " + data;
        JLabel detLbl = new JLabel(det); detLbl.setFont(FONTE_PEQUENA); detLbl.setForeground(TEXTO_SECUNDARIO); detLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(linha); txt.add(Box.createVerticalStrut(2)); txt.add(detLbl);
        if (aberta && recebidos == 0) { txt.add(Box.createVerticalStrut(3)); txt.add(rotuloLink("✎ Editar pedido", () -> editarPedido(s.solicitacaoId))); }

        if (pg != null && "Retido".equals(pg.status)) {
            txt.add(Box.createVerticalStrut(3));
            txt.add(rotuloInfo("🔒 Pagamento retido: " + formatarReais(pg.total()) + " (só é liberado ao profissional com a sua confirmação)", VERDE_TEXTO));
            boolean iniciado = pg.iniciadoEm > 0;
            JPanel codigos = new JPanel(new GridLayout(1, 2, 10, 0)); codigos.setOpaque(false);
            codigos.setAlignmentX(Component.LEFT_ALIGNMENT); codigos.setMaximumSize(new Dimension(520, 120));
            codigos.add(caixaCodigo("🔑 Código de início", pg.codigoInicio,
                    iniciado ? "✔ Já utilizado: o serviço começou." : "Informe ao profissional quando ele chegar.", !iniciado));
            codigos.add(caixaCodigo("🏁 Código de conclusão", iniciado ? pg.codigoFim : null,
                    iniciado ? "Só informe depois de conferir o serviço: libera o pagamento." : "🔒 Aparece quando o profissional iniciar o serviço.", iniciado));
            txt.add(Box.createVerticalStrut(6)); txt.add(codigos);
        } else if (pg != null && "Concluido".equals(pg.status)) {
            long horas = Math.max(0, (pg.liberaEm() - System.currentTimeMillis() + 3_599_999L) / 3_600_000L);
            txt.add(Box.createVerticalStrut(3));
            txt.add(rotuloInfo("⏳ O profissional concluiu sem o seu código. Confirme ou abra uma disputa. Liberação automática em " + horas + " h.", AMBAR));
            int nf = PagamentoDAO.listarFotos(pg.id).size();
            if (nf > 0) { txt.add(Box.createVerticalStrut(3)); txt.add(rotuloLink("🖼 Ver fotos enviadas pelo profissional (" + nf + ")", () -> mostrarFotosConclusao(pg))); }
        } else if (pg != null && "EmDisputa".equals(pg.status)) {
            txt.add(Box.createVerticalStrut(3));
            txt.add(rotuloInfo("⚠ Valor congelado. Converse com o profissional para resolver.", VERMELHO_HOVER));
        }
        if (pg != null) { txt.add(Box.createVerticalStrut(3)); txt.add(rotuloLink("📜 Histórico do pagamento", () -> mostrarHistoricoPagamento(pg.id))); }
        if (s.nota > 0) {
            JLabel est = new JLabel("Sua avaliação: " + estrelasTexto(s.nota)); est.setFont(FONTE_PEQUENA); est.setForeground(AMARELO_ESTRELA);
            est.setAlignmentX(Component.LEFT_ALIGNMENT); txt.add(Box.createVerticalStrut(3)); txt.add(est);
        }
        c.add(txt, BorderLayout.CENTER);

        JPanel acoes = new JPanel(); acoes.setLayout(new BoxLayout(acoes, BoxLayout.Y_AXIS)); acoes.setOpaque(false);
        acoes.add(Box.createVerticalGlue());
        if (aberta) {
            acoes.add(botaoCartao(recebidos > 0 ? "📂 Ver orçamentos" : "📂 Abrir", true, () -> abrirPedido(s.solicitacaoId)));
            acoes.add(Box.createVerticalStrut(6));
            acoes.add(botaoCartao("Cancelar pedido", false, () -> cancelarPedidoAberto(s.solicitacaoId, s.titulo)));
        } else if (pg != null && "Retido".equals(pg.status)) {
            if (pg.iniciadoEm > 0) {
                acoes.add(botaoCartao("✅ Confirmar conclusão", true, () -> confirmarConclusaoCliente(s, pg, profNome)));
                acoes.add(Box.createVerticalStrut(6));
            }
            acoes.add(botaoCartao("💬 Conversar", false, () -> abrirChatComoProfissional(s.solicitacaoId, s.profissionalId, profNome, s.titulo)));
            acoes.add(Box.createVerticalStrut(6));
            acoes.add(botaoCartao("Cancelar serviço", false, () -> cancelarServicoComoCliente(s, pg, profNome)));
        } else if (pg != null && "Concluido".equals(pg.status)) {
            acoes.add(botaoCartao("✅ Confirmar e liberar", true, () -> confirmarLiberacao(s, pg, profNome)));
            acoes.add(Box.createVerticalStrut(6));
            acoes.add(botaoCartao("⚠ Abrir disputa", false, () -> abrirDisputa(s, pg, profNome)));
        } else if (pg != null && "EmDisputa".equals(pg.status)) {
            acoes.add(botaoCartao("💬 Conversar", false, () -> abrirChatComoProfissional(s.solicitacaoId, s.profissionalId, profNome, s.titulo)));
            acoes.add(Box.createVerticalStrut(6));
            acoes.add(botaoCartao("Encerrar disputa e liberar", false, () -> confirmarLiberacao(s, pg, profNome)));
        } else if ("Concluida".equals(s.status) && s.nota == 0 && s.profissionalId > 0) {
            acoes.add(botaoCartao("⭐ Avaliar", true, () -> abrirAvaliacao(s.solicitacaoId, s.profissionalId, profNome)));
        }
        acoes.add(Box.createVerticalGlue());
        c.add(acoes, BorderLayout.EAST);
        return c;
    }

    private JButton botaoCartao(String texto, boolean primario, Runnable acao) {
        JButton b = primario ? botaoPrimario(texto, VERDE) : botaoSecundario(texto);
        b.setFont(new Font(FAMILIA, primario ? Font.BOLD : Font.PLAIN, 12));
        b.setBorder(new EmptyBorder(8, 14, 8, 14)); b.setAlignmentX(Component.RIGHT_ALIGNMENT);
        b.setMaximumSize(new Dimension(210, 36));
        b.addActionListener(e -> acao.run());
        return b;
    }

    private void confirmarLiberacao(SolicitacaoDAO.ServicoCliente s, PagamentoDAO.Pagamento pg, String profNome) {
        if (JOptionPane.showConfirmDialog(this, "Confirmar que o serviço foi feito e liberar o pagamento a " + profNome + "?",
                "Liberar pagamento", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (PagamentoDAO.resolver(pg.id, 0)) {
            SolicitacaoDAO.notificar(pg.profissionalId, "aceito", "Pagamento liberado 💰",
                    "O cliente confirmou \"" + s.titulo + "\". O valor foi para a sua carteira.", s.solicitacaoId);
            atualizarHistoricoCliente(); atualizarIndicadores();
            if (s.nota == 0 && JOptionPane.showConfirmDialog(this, "Pagamento liberado! Quer avaliar o serviço agora?", "Avaliar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) abrirAvaliacao(s.solicitacaoId, s.profissionalId, profNome);
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível liberar o pagamento.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirDisputa(SolicitacaoDAO.ServicoCliente s, PagamentoDAO.Pagamento pg, String profNome) {
        JTextArea motivo = new JTextArea(4, 28); estilizarAreaTexto(motivo);
        JScrollPane sp = new JScrollPane(motivo); sp.setBorder(new BordaCampo(12)); moderno(sp); sp.getViewport().setBackground(CAMPO);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        form.add(labelSecundario("Descreva o problema. O valor fica congelado e a liberação automática é pausada.")); form.add(Box.createVerticalStrut(8));
        form.add(sp);
        if (JOptionPane.showConfirmDialog(this, form, "Abrir disputa", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String texto = motivo.getText().trim();
        if (texto.isEmpty()) { JOptionPane.showMessageDialog(this, "Descreva o problema para abrir a disputa.", "Disputa", JOptionPane.WARNING_MESSAGE); return; }
        if (PagamentoDAO.abrirDisputa(pg.id, texto)) {
            SolicitacaoDAO.notificar(pg.profissionalId, "recusado", "Disputa aberta ⚠",
                    "O cliente abriu uma disputa em \"" + s.titulo + "\": " + cortar(texto, 80), s.solicitacaoId);
            atualizarHistoricoCliente(); atualizarIndicadores();
        }
    }

    private void cancelarServicoComoCliente(SolicitacaoDAO.ServicoCliente s, PagamentoDAO.Pagamento pg, String profNome) {
        double fee = PagamentoDAO.taxaCancelamentoCliente(pg);
        String msg = fee <= 0
                ? "O profissional ainda não iniciou o serviço. Você será reembolsado integralmente: " + formatarReais(pg.total()) + "."
                : "O profissional já iniciou o serviço.\nTaxa de cancelamento: " + formatarReais(fee) + " (fica com ele).\nVocê recebe de volta: "
                + formatarReais(pg.retido() - fee) + ".\n(O material já liberado não é devolvido.)";
        if (JOptionPane.showConfirmDialog(this, msg + "\n\nCancelar o serviço?", "Cancelar serviço", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        PagamentoDAO.ResultadoCancelamento r = PagamentoDAO.cancelar(s.solicitacaoId, true);
        if (!r.ok) { JOptionPane.showMessageDialog(this, r.msg, "Cancelar", JOptionPane.WARNING_MESSAGE); return; }
        SolicitacaoDAO.notificar(pg.profissionalId, "recusado", "Serviço cancelado pelo cliente",
                "\"" + s.titulo + "\" foi cancelado." + (r.taxaRetida > 0 ? " Você recebeu a taxa de cancelamento." : ""), s.solicitacaoId);
        JOptionPane.showMessageDialog(this, "Serviço cancelado. Reembolso: " + formatarReais(r.reembolso) + ".", "Cancelado", JOptionPane.INFORMATION_MESSAGE);
        atualizarHistoricoCliente(); atualizarIndicadores();
    }
    // ---- Avaliação ----
    private void abrirAvaliacao(int solId, int profId, String nomeProf) {
        avaliacaoSolId = solId; avaliacaoProfId = profId;
        estrelasSelecionadas = 0; if (estrelasLabels != null) atualizarEstrelas();
        if (estrelasErro != null) estrelasErro.setVisible(false);
        if (avaliacaoComentarioArea != null) avaliacaoComentarioArea.setText("");
        if (avaliacaoSubLabel != null) avaliacaoSubLabel.setText("Como foi o serviço com " + nomeProf + "?");
        mainCards.show(mainPanel, "cliente"); clienteCards.show(clientePanel, "avaliacao");
        marcarNavAtivo(sideServicos, bottomServicos);
    }

    private JPanel telaAvaliacao() {
        JPanel p = card(); p.add(labelTitulo("Avalie o serviço")); p.add(Box.createVerticalStrut(4));
        avaliacaoSubLabel = labelSecundario("Como foi o serviço?"); p.add(avaliacaoSubLabel); p.add(Box.createVerticalStrut(16));
        JPanel estrelas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); estrelas.setOpaque(false); estrelas.setAlignmentX(Component.LEFT_ALIGNMENT); estrelasLabels = new JLabel[5];
        for (int i = 0; i < 5; i++) {
            final int valor = i + 1; JLabel estrela = new JLabel("☆"); estrela.setFont(new Font(FAMILIA, Font.PLAIN, 30)); estrela.setForeground(AMARELO_ESTRELA);
            estrela.setCursor(new Cursor(Cursor.HAND_CURSOR));
            estrela.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { estrelasSelecionadas = valor; atualizarEstrelas(); } });
            estrelasLabels[i] = estrela; estrelas.add(estrela);
        }
        p.add(estrelas); p.add(Box.createVerticalStrut(12));
        JTextArea comentario = new JTextArea(3, 20); estilizarAreaTexto(comentario); avaliacaoComentarioArea = comentario;
        JScrollPane scroll = new JScrollPane(comentario); scroll.setBorder(new BordaCampo(14)); moderno(scroll); scroll.getViewport().setBackground(CAMPO);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT); scroll.setMaximumSize(new Dimension(520, 100));
        p.add(labelSecundario("Comentário (opcional)")); p.add(Box.createVerticalStrut(6)); p.add(scroll); p.add(Box.createVerticalStrut(8));
        estrelasErro = new JLabel("Selecione uma nota antes de enviar."); estrelasErro.setForeground(VERMELHO_HOVER); estrelasErro.setFont(FONTE_PEQUENA);
        estrelasErro.setVisible(false); estrelasErro.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(estrelasErro); p.add(Box.createVerticalStrut(8));
        JButton enviar = botaoPrimario("Enviar avaliação", AZUL); enviar.setAlignmentX(Component.LEFT_ALIGNMENT);
        enviar.addActionListener(e -> {
            if (estrelasSelecionadas == 0) { estrelasErro.setVisible(true); return; }
            estrelasErro.setVisible(false);
            if (avaliacaoSolId <= 0 || avaliacaoProfId <= 0 || usuarioLogado == null) { irParaServicos(); return; }
            try {
                SolicitacaoDAO.salvarAvaliacao(avaliacaoSolId, avaliacaoProfId, usuarioLogado.id, estrelasSelecionadas, comentario.getText().trim());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage() == null ? "Erro ao salvar a avaliação." : ex.getMessage(), "Avaliação", JOptionPane.ERROR_MESSAGE);
                return;
            }
            clienteCards.show(clientePanel, "obrigado");
            SolicitacaoDAO.notificar(avaliacaoProfId, "avaliacao", "Você recebeu uma avaliação ⭐",
                    usuarioLogado.nome + " avaliou seu serviço com " + estrelasSelecionadas + (estrelasSelecionadas == 1 ? " estrela." : " estrelas."), avaliacaoSolId);
        });
        p.add(enviar); return p;
    }

    private JPanel telaConcluido() {
        JPanel fora = new JPanel(new GridBagLayout()); fora.setOpaque(false);
        JPanel col = new JPanel(); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS)); col.setOpaque(false);
        col.setBorder(new EmptyBorder(24, 0, 24, 0));
        col.add(Box.createRigidArea(new Dimension(560, 0)));

        JLabel passo = new JLabel("Passo 6 de 6 · Concluído", SwingConstants.CENTER);
        passo.setFont(FONTE_PEQUENA); passo.setForeground(TEXTO_SECUNDARIO); passo.setAlignmentX(Component.CENTER_ALIGNMENT);
        BarraPassos barra = new BarraPassos(6, 6); barra.setAlignmentX(Component.CENTER_ALIGNMENT);
        col.add(passo); col.add(Box.createVerticalStrut(8)); col.add(barra); col.add(Box.createVerticalStrut(22));

        JLabel icone = new JLabel("✅", SwingConstants.CENTER); icone.setFont(new Font(FAMILIA, Font.PLAIN, 40)); icone.setForeground(VERDE_TEXTO);
        icone.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titulo = new JLabel("Serviço contratado", SwingConstants.CENTER); titulo.setFont(new Font(FAMILIA, Font.BOLD, 24));
        titulo.setForeground(TEXTO); titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = new JLabel("O profissional foi notificado e vai iniciar o serviço.", SwingConstants.CENTER); concluidoSubLabel = sub;
        sub.setFont(FONTE_PEQUENA); sub.setForeground(TEXTO_SECUNDARIO); sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        col.add(icone); col.add(Box.createVerticalStrut(8)); col.add(titulo); col.add(Box.createVerticalStrut(4)); col.add(sub); col.add(Box.createVerticalStrut(20));

        RoundedPanel caixa = new RoundedPanel(AZUL_CLARO, AZUL, 20) {
            @Override public Dimension getMaximumSize() { return new Dimension(520, getPreferredSize().height); }
        };
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS)); caixa.setBorder(new EmptyBorder(18, 24, 18, 24)); caixa.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel cTit = new JLabel("🔑 Seu código de início", SwingConstants.CENTER); cTit.setFont(new Font(FAMILIA, Font.BOLD, 14));
        cTit.setForeground(TEXTO); cTit.setAlignmentX(Component.CENTER_ALIGNMENT);
        concluidoCodigoLabel = new JLabel("----", SwingConstants.CENTER); concluidoCodigoLabel.setFont(new Font(FAMILIA, Font.BOLD, 44));
        concluidoCodigoLabel.setForeground(AMBAR); concluidoCodigoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel cInfo = new JLabel("<html><div style='width:420px;text-align:center'>Quando o profissional chegar, informe este código a ele. "
                + "Isso confirma que ele está no local e libera o valor do material. <b>Não passe o código antes disso.</b></div></html>", SwingConstants.CENTER);
        cInfo.setFont(FONTE_PEQUENA); cInfo.setForeground(TEXTO_SECUNDARIO); cInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        caixa.add(cTit); caixa.add(Box.createVerticalStrut(4)); caixa.add(concluidoCodigoLabel); caixa.add(Box.createVerticalStrut(4)); caixa.add(cInfo);
        col.add(caixa); col.add(Box.createVerticalStrut(16));

        JLabel dica = new JLabel("<html><div style='width:460px;text-align:center'>🔒 Seu pagamento fica retido com segurança.<br>"
                + "O <b>código de conclusão</b> aparece em <b>Meus serviços</b> assim que o profissional iniciar o serviço. "
                + "Seus códigos ficam salvos lá, mesmo que você saia do app.</div></html>", SwingConstants.CENTER);
        dica.setFont(FONTE_PEQUENA); dica.setForeground(TEXTO_SECUNDARIO); dica.setAlignmentX(Component.CENTER_ALIGNMENT);
        col.add(dica); col.add(Box.createVerticalStrut(22));

        JButton ver = botaoPrimario("Ver meus serviços", AZUL); ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        ver.setMaximumSize(new Dimension(320, 44));
        ver.addActionListener(e -> irParaServicos());
        col.add(ver);

        GridBagConstraints gbc = new GridBagConstraints(); gbc.anchor = GridBagConstraints.NORTH; gbc.weightx = 1; gbc.weighty = 1;
        fora.add(col, gbc);
        return fora;
    }
    private JPanel telaObrigado() {
        JPanel p = card(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel icone = new JLabel("🙏", SwingConstants.CENTER); icone.setFont(new Font(FAMILIA, Font.PLAIN, 32)); icone.setForeground(AMBAR); icone.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(20)); p.add(icone); p.add(Box.createVerticalStrut(12));
        JLabel titulo = new JLabel("Obrigado pela avaliação!"); titulo.setFont(FONTE_TITULO); titulo.setForeground(TEXTO); titulo.setAlignmentX(Component.CENTER_ALIGNMENT); p.add(titulo); p.add(Box.createVerticalStrut(24));
        JButton ver = botaoPrimario("Ver meus serviços", AZUL); ver.setAlignmentX(Component.CENTER_ALIGNMENT); ver.addActionListener(e -> irParaServicos());
        p.add(ver); return p;
    }

    // ---- Meus serviços (profissional): concluir e ver contato do cliente ----
    private void atualizarServicosProfissional() {
        if (profServicosLista == null || usuarioLogado == null) return;
        profServicosLista.removeAll();
        profServicosLista.add(cartaoCarteira()); profServicosLista.add(Box.createVerticalStrut(14));

        java.util.List<SolicitacaoDAO.OrcamentoEnviado> lista = SolicitacaoDAO.orcamentosDoProfissional(usuarioLogado.id);
        if (lista.isEmpty()) profServicosLista.add(labelSecundario("Você ainda não enviou orçamentos."));
        for (SolicitacaoDAO.OrcamentoEnviado o : lista) {
            boolean aceito = "Aceito".equals(o.status);
            final PagamentoDAO.Pagamento pg = aceito ? PagamentoDAO.buscarPorSolicitacao(o.solicitacaoId) : null;

            String rotulo; Color cor;
            if ("Cancelada".equals(o.statusPedido)) { rotulo = "Cancelado"; cor = TEXTO_SECUNDARIO; }
            else if (pg != null && "EmDisputa".equals(pg.status)) { rotulo = "Em disputa"; cor = VERMELHO_HOVER; }
            else if (pg != null && "Concluido".equals(pg.status)) { rotulo = "Aguardando liberação"; cor = AMBAR; }
            else if (pg != null && "Retido".equals(pg.status)) { rotulo = pg.iniciadoEm > 0 ? "Em andamento" : "Pagamento garantido"; cor = AMBAR; }
            else if (pg != null && ("Liberado".equals(pg.status) || "Parcial".equals(pg.status))) { rotulo = "Pago"; cor = VERDE_TEXTO; }
            else if (pg != null && "Reembolsado".equals(pg.status)) { rotulo = "Reembolsado"; cor = TEXTO_SECUNDARIO; }
            else if ("Recusado".equals(o.status)) { rotulo = "Recusado"; cor = VERMELHO_HOVER; }
            else { rotulo = o.status; cor = AZUL_HOVER; }

            RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 18); c.setLayout(new BorderLayout(12, 0));
            c.setBorder(new EmptyBorder(12, 16, 12, 16)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(860, 260));

            JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
            JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); linha.setOpaque(false); linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel tit = new JLabel(o.titulo); tit.setFont(new Font(FAMILIA, Font.BOLD, 14)); tit.setForeground(TEXTO);
            linha.add(tit); linha.add(chipStatus(rotulo, cor));
            String data = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date(o.criadoEm));
            JLabel det = new JLabel("Cliente: " + o.clienteNome + "  ·  Total " + formatarReais(o.total())
                    + "  ·  Prazo " + o.prazo + "  ·  Enviado em " + data);
            det.setFont(FONTE_PEQUENA); det.setForeground(TEXTO_SECUNDARIO); det.setAlignmentX(Component.LEFT_ALIGNMENT);
            txt.add(linha); txt.add(Box.createVerticalStrut(2)); txt.add(det);

            if (pg != null && ("Retido".equals(pg.status) || "Concluido".equals(pg.status) || "EmDisputa".equals(pg.status))) {
                double liquido = pg.retido() * (1 - PagamentoDAO.COMISSAO) + pg.material;
                txt.add(Box.createVerticalStrut(3));
                txt.add(rotuloInfo("🔒 Garantido pelo app: você recebe " + formatarReais(liquido) + " (comissão de "
                        + (int) Math.round(PagamentoDAO.COMISSAO * 100) + "% sobre mão de obra e taxa)", VERDE_TEXTO));
                String[] ct = SolicitacaoDAO.contatoDoCliente(o.clienteId);
                JLabel contato = new JLabel("📞 " + (ct[0].isEmpty() ? "telefone não informado" : ct[0]));
                contato.setFont(FONTE_PEQUENA); contato.setForeground(TEXTO); contato.setAlignmentX(Component.LEFT_ALIGNMENT);
                txt.add(Box.createVerticalStrut(3)); txt.add(contato);
                if ("Retido".equals(pg.status)) {
                    String endLib = PagamentoDAO.enderecoLiberado(o.solicitacaoId, usuarioLogado.id);
                    JLabel endLbl = new JLabel(endLib.isEmpty() ? "📍 Endereço não informado: combine com o cliente pelo chat."
                            : "📍 Endereço do serviço: " + endLib);
                    endLbl.setFont(new Font(FAMILIA, Font.BOLD, 12)); endLbl.setForeground(endLib.isEmpty() ? TEXTO_SECUNDARIO : VERDE_TEXTO);
                    endLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                    txt.add(Box.createVerticalStrut(3)); txt.add(endLbl);
                }
                if ("Retido".equals(pg.status)) {
                    txt.add(Box.createVerticalStrut(3));
                    txt.add(rotuloInfo(pg.iniciadoEm > 0
                            ? "🔑 Ao terminar, peça ao cliente o código de conclusão (4 dígitos) para receber o pagamento."
                            : "🔑 Quando chegar, peça ao cliente o código de início (4 dígitos) para começar e liberar o material.", AMBAR));
                    if (pg.bloqueadoAte > System.currentTimeMillis()) {
                        long min = (pg.bloqueadoAte - System.currentTimeMillis() + 59_999L) / 60_000L;
                        txt.add(Box.createVerticalStrut(3));
                        txt.add(rotuloInfo("🚫 Muitas tentativas erradas. Tente de novo em " + min + " min.", VERMELHO_HOVER));
                    }
                }
                if ("Concluido".equals(pg.status)) {
                    long horas = Math.max(0, (pg.liberaEm() - System.currentTimeMillis() + 3_599_999L) / 3_600_000L);
                    txt.add(Box.createVerticalStrut(3));
                    txt.add(rotuloInfo("⏳ Aguardando o cliente confirmar. Sem contestação, o valor é liberado em " + horas + " h.", AMBAR));
                    int nf = PagamentoDAO.listarFotos(pg.id).size();
                    if (nf > 0) { txt.add(Box.createVerticalStrut(3)); txt.add(rotuloLink("🖼 Fotos enviadas (" + nf + ")", () -> mostrarFotosConclusao(pg))); }
                }
                if ("EmDisputa".equals(pg.status) && !pg.motivo.isEmpty()) {
                    txt.add(Box.createVerticalStrut(3));
                    txt.add(rotuloInfo("⚠ Motivo da disputa: " + cortar(pg.motivo, 90), VERMELHO_HOVER));
                }
            }
            if (pg != null) { txt.add(Box.createVerticalStrut(3)); txt.add(rotuloLink("📜 Histórico do pagamento", () -> mostrarHistoricoPagamento(pg.id))); }

            JPanel acoes = new JPanel(); acoes.setLayout(new BoxLayout(acoes, BoxLayout.Y_AXIS)); acoes.setOpaque(false);
            acoes.add(Box.createVerticalGlue());
            acoes.add(botaoCartao("💬 Chat", false, () -> abrirChatComoProfissional(o.solicitacaoId, o.clienteId, o.clienteNome, o.titulo)));
            if (pg != null && "Retido".equals(pg.status)) {
                acoes.add(Box.createVerticalStrut(6));
                if (pg.iniciadoEm == 0) {
                    acoes.add(botaoCartao("🔑 Código de início", true, () -> iniciarServicoComCodigo(o)));
                } else {
                    acoes.add(botaoCartao("🔑 Código de conclusão", true, () -> concluirServicoComCodigo(o)));
                    acoes.add(Box.createVerticalStrut(6));
                    acoes.add(botaoCartao("Concluir sem código", false, () -> concluirServicoSemCodigo(o)));
                }
                acoes.add(Box.createVerticalStrut(6));
                acoes.add(botaoCartao("Cancelar serviço", false, () -> cancelarServicoComoProfissional(o)));
            } else if (pg != null && "EmDisputa".equals(pg.status)) {
                acoes.add(Box.createVerticalStrut(6));
                acoes.add(botaoCartao("💸 Reembolsar cliente", false, () -> reembolsarDisputa(o, pg)));
            }
            acoes.add(Box.createVerticalGlue());

            c.add(txt, BorderLayout.CENTER); c.add(acoes, BorderLayout.EAST);
            profServicosLista.add(c); profServicosLista.add(Box.createVerticalStrut(8));
        }
        profServicosLista.revalidate(); profServicosLista.repaint();
    }

    private JPanel cartaoCarteira() {
        PagamentoDAO.Carteira cw = PagamentoDAO.carteira(usuarioLogado.id);
        RoundedPanel c = new RoundedPanel(AZUL_CLARO, AZUL, 18); c.setLayout(new BorderLayout(14, 0));
        c.setBorder(new EmptyBorder(14, 18, 14, 18)); c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(820, 104));
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS)); txt.setOpaque(false);
        JLabel t = new JLabel("💰 Sua carteira"); t.setFont(new Font(FAMILIA, Font.BOLD, 14)); t.setForeground(TEXTO); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel disp = new JLabel(formatarReais(cw.disponivel) + " disponível"); disp.setFont(new Font(FAMILIA, Font.BOLD, 22)); disp.setForeground(VERDE_TEXTO); disp.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ret = new JLabel("🔒 " + formatarReais(cw.aLiberar) + " a liberar (retido até a conclusão)");
        ret.setFont(FONTE_PEQUENA); ret.setForeground(TEXTO_SECUNDARIO); ret.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.add(t); txt.add(Box.createVerticalStrut(2)); txt.add(disp); txt.add(Box.createVerticalStrut(2)); txt.add(ret);

        JButton sacar = botaoSecundario("Sacar (simulado)"); sacar.setFont(FONTE_PEQUENA); sacar.setBorder(new EmptyBorder(8, 14, 8, 14));
        sacar.addActionListener(e -> {
            double v = PagamentoDAO.sacar(usuarioLogado.id);
            JOptionPane.showMessageDialog(this, v <= 0 ? "Você não tem saldo disponível para sacar." : "Saque simulado de " + formatarReais(v) + " realizado.",
                    "Saque", JOptionPane.INFORMATION_MESSAGE);
            atualizarServicosProfissional();
        });
        JButton extrato = botaoSecundario("📄 Extrato"); extrato.setFont(FONTE_PEQUENA); extrato.setBorder(new EmptyBorder(8, 14, 8, 14));
        extrato.addActionListener(e -> mostrarExtrato());
        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 6)); botoes.setOpaque(false); botoes.add(sacar); botoes.add(extrato);
        JPanel btnWrap = new JPanel(new GridBagLayout()); btnWrap.setOpaque(false); btnWrap.add(botoes);
        c.add(txt, BorderLayout.CENTER); c.add(btnWrap, BorderLayout.EAST);
        return c;
    }

    private void mostrarExtrato() {
        StringBuilder sb = new StringBuilder();
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd/MM HH:mm");
        for (PagamentoDAO.Movimento m : PagamentoDAO.listarMovimentos(usuarioLogado.id, 20))
            sb.append(f.format(new java.util.Date(m.criadoEm))).append("   ").append(m.valor >= 0 ? "+" : "").append(formatarReais(m.valor))
                    .append("   ").append(m.descricao).append("\n");
        if (sb.length() == 0) sb.append("Nenhuma movimentação ainda.");
        JTextArea area = new JTextArea(sb.toString(), 12, 42); area.setEditable(false); estilizarAreaTexto(area);
        JScrollPane sp = new JScrollPane(area); sp.setBorder(new BordaCampo(12)); moderno(sp);
        JOptionPane.showMessageDialog(this, sp, "Extrato da carteira", JOptionPane.PLAIN_MESSAGE);
    }

    private void cancelarServicoComoProfissional(SolicitacaoDAO.OrcamentoEnviado o) {
        if (JOptionPane.showConfirmDialog(this, "O cliente será reembolsado integralmente e você perde esse serviço.\nCancelamentos frequentes prejudicam o seu perfil.\n\nCancelar mesmo assim?",
                "Cancelar serviço", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        PagamentoDAO.ResultadoCancelamento r = PagamentoDAO.cancelar(o.solicitacaoId, false);
        if (!r.ok) { JOptionPane.showMessageDialog(this, r.msg, "Cancelar", JOptionPane.WARNING_MESSAGE); return; }
        SolicitacaoDAO.notificar(o.clienteId, "recusado", "Serviço cancelado pelo profissional",
                nomePublico(usuarioLogado.id) + " cancelou \"" + o.titulo + "\". Você foi reembolsado: " + formatarReais(r.reembolso) + ".", o.solicitacaoId);
        atualizarServicosProfissional(); atualizarIndicadores();
    }

    private void reembolsarDisputa(SolicitacaoDAO.OrcamentoEnviado o, PagamentoDAO.Pagamento pg) {
        String in = JOptionPane.showInputDialog(this, "Quanto reembolsar ao cliente? (0 a 100 %)\n100 = devolve tudo, 0 = não reembolsa e libera o pagamento.", "100");
        if (in == null) return;
        double pct;
        try { pct = Double.parseDouble(in.trim().replace(",", ".").replace("%", "")); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Valor inválido.", "Reembolso", JOptionPane.WARNING_MESSAGE); return; }
        if (pct < 0 || pct > 100) { JOptionPane.showMessageDialog(this, "Informe um valor entre 0 e 100.", "Reembolso", JOptionPane.WARNING_MESSAGE); return; }
        if (PagamentoDAO.resolver(pg.id, pct / 100.0)) {
            SolicitacaoDAO.notificar(o.clienteId, "aceito", "Disputa resolvida",
                    nomePublico(usuarioLogado.id) + " reembolsou " + (int) Math.round(pct) + "% do valor retido de \"" + o.titulo + "\".", o.solicitacaoId);
            atualizarServicosProfissional(); atualizarIndicadores();
        }
    }

    // ---- Avaliações reais na página pública do profissional ----
    private void preencherAvaliacoesPerfil(int uid) {
        if (perfilAvaliacoesPanel == null) return;
        perfilAvaliacoesPanel.removeAll();
        SolicitacaoDAO.Media m = uid > 0 ? SolicitacaoDAO.mediaDoProfissional(uid) : new SolicitacaoDAO.Media();
        if (perfilEstrelasLabel != null) perfilEstrelasLabel.setText(m.total > 0 ? estrelasTexto((int) Math.round(m.media)) : " ");
        if (perfilMediaAvaliacaoLabel != null)
            perfilMediaAvaliacaoLabel.setText(m.total > 0 ? "★ " + notaFormatada(m.media) + " (" + m.total + (m.total == 1 ? " avaliação)" : " avaliações)") : "Ainda sem avaliações");
        if (m.total == 0) {
            perfilAvaliacoesPanel.add(labelSecundario("Este profissional ainda não recebeu avaliações."));
        } else {
            for (SolicitacaoDAO.Avaliacao a : SolicitacaoDAO.listarAvaliacoes(uid, 10)) {
                String com = a.comentario.isEmpty() ? "Sem comentário." : a.comentario;
                if (com.length() > 120) com = com.substring(0, 120) + "...";
                perfilAvaliacoesPanel.add(avaliacaoRecebidaCard(a.clienteNome, a.nota, "\u200B" + com));
                perfilAvaliacoesPanel.add(Box.createVerticalStrut(8));
            }
        }
        perfilAvaliacoesPanel.revalidate(); perfilAvaliacoesPanel.repaint();
    }

    private JPanel criarTabelaComparacao(java.util.List<Candidato> lista) {
        JPanel wrap = new JPanel(new BorderLayout()); wrap.setOpaque(false);
        int n = Math.min(3, lista.size());
        if (n == 0) { wrap.add(labelSecundario("Sem profissionais para comparar."), BorderLayout.CENTER); return wrap; }
        JPanel tabela = new JPanel(new GridLayout(4, n + 1, 6, 8)); tabela.setOpaque(false);
        tabela.add(celulaTabela("", true));
        for (int i = 0; i < n; i++) tabela.add(celulaTabela(nomeProf(lista.get(i).perfil).split(" ")[0], true));
        tabela.add(celulaTabela("Preço", false));
        for (int i = 0; i < n; i++) { Candidato c = lista.get(i); tabela.add(celulaTabela(c.orcamento == null ? "—" : formatarReais(c.orcamento.total()), false)); }
        tabela.add(celulaTabela("Prazo", false));
        for (int i = 0; i < n; i++) { Candidato c = lista.get(i); tabela.add(celulaTabela(c.orcamento == null ? "—" : c.orcamento.prazo, false)); }
        tabela.add(celulaTabela("Local", false));
        for (int i = 0; i < n; i++) { String loc = lista.get(i).perfil.localizacao; tabela.add(celulaTabela(loc.isEmpty() ? "—" : loc.split(",")[0].trim(), false)); }
        wrap.add(tabela, BorderLayout.CENTER);
        return wrap;
    }

    /** "Perfil completo": foto, sobre, cidade e profissão preenchidos. */
    private boolean perfilCompleto(int uid) {
        if (uid <= 0) return false;
        PerfilDAO.Perfil pf = PerfilDAO.carregar(uid);
        return PerfilDAO.caminhoFotoPerfil(uid) != null && !pf.sobre.isEmpty() && !pf.localizacao.isEmpty() && !pf.profissao.isEmpty();
    }

    /** Converte "2 dias", "3 semanas", "5 horas" em dias, para ordenar por prazo. */
    private double prazoEmDias(String p) {
        if (p == null) return 9999;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+[\\.,]?\\d*)").matcher(p);
        if (!m.find()) return 9999;
        double n;
        try { n = Double.parseDouble(m.group(1).replace(',', '.')); } catch (NumberFormatException e) { return 9999; }
        String s = p.toLowerCase();
        if (s.contains("semana")) return n * 7;
        if (s.contains("mes") || s.contains("mês")) return n * 30;
        if (s.contains("hora")) return n / 24.0;
        return n;
    }

    /** Recarrega a tela de orçamentos: contas reais compatíveis, com filtros, busca e ordenação. */
    private void atualizarTelaOrcamentos(boolean forcar) {
        if (orcListaPanel == null || orcResumoLinhas == null || orcTabelaWrap == null || orcIconeWrap == null) return;
        java.util.List<Candidato> todos = carregarCandidatos();
        String sig = assinatura(todos) + "|" + orcOrdem + orcSoDisponivel + orcSoCompleto + orcBusca;
        if (!forcar && sig.equals(assinaturaOrcamentos)) return;
        assinaturaOrcamentos = sig;
        orcTodos = todos;

        int totalGeral = todos.size(), recebidos = 0;
        for (Candidato c : todos) if (c.orcamento != null) recebidos++;

        // filtros
        java.util.List<Candidato> cands = new java.util.ArrayList<>();
        for (Candidato c : todos) {
            if (orcSoDisponivel && !c.perfil.disponivelHoje) continue;
            if (orcSoCompleto && !perfilCompleto(c.perfil.usuarioId)) continue;
            if (!orcBusca.isEmpty() && !(nomeProf(c.perfil).toLowerCase().contains(orcBusca)
                    || c.perfil.profissao.toLowerCase().contains(orcBusca))) continue;
            cands.add(c);
        }

        // ordenação (quem já enviou orçamento vem primeiro)
        final java.util.Map<Integer, Double> notas = new java.util.HashMap<>();
        if (orcOrdem == 1) for (Candidato c : cands) {
            SolicitacaoDAO.Media m = SolicitacaoDAO.mediaDoProfissional(c.perfil.usuarioId);
            notas.put(c.perfil.usuarioId, m.total > 0 ? m.media : 0.0);
        }
        cands.sort((a, b) -> {
            boolean ao = a.orcamento != null, bo = b.orcamento != null;
            if (ao != bo) return ao ? -1 : 1;
            if (ao) {
                int r;
                if (orcOrdem == 1) r = Double.compare(notas.get(b.perfil.usuarioId), notas.get(a.perfil.usuarioId));
                else if (orcOrdem == 2) r = Double.compare(prazoEmDias(a.orcamento.prazo), prazoEmDias(b.orcamento.prazo));
                else r = Double.compare(a.orcamento.total(), b.orcamento.total());
                if (r != 0) return r;
                return Double.compare(a.orcamento.total(), b.orcamento.total());
            }
            return nomeProf(a.perfil).compareToIgnoreCase(nomeProf(b.perfil));
        });
        int total = cands.size();
        int selAnterior = orcSelecionadoId;

        String cat = solicitacaoAtualCategoria.isEmpty() ? "Serviço" : solicitacaoAtualCategoria;
        String gen = solicitacaoAtualGenero;
        String local = solicitacaoAtualLocal.isEmpty() ? "Local não informado" : solicitacaoAtualLocal;
        String prazoPed = solicitacaoAtualPrazo.isEmpty() ? "A combinar" : solicitacaoAtualPrazo;

        // cabeçalho
        orcIconeWrap.removeAll(); orcIconeWrap.add(new IconeVetor(cat, AZUL, 52)); orcIconeWrap.revalidate(); orcIconeWrap.repaint();
        orcSubtituloLabel.setText(totalGeral + (totalGeral == 1 ? " profissional" : " profissionais") + " de " + cat
                + (gen.isEmpty() ? "" : " (" + gen + ")") + " na sua região");
        orcMiniNomeLbl.setText(solicitacaoAtualTitulo.isEmpty() ? "Serviço solicitado" : solicitacaoAtualTitulo);
        orcMiniMetaLbl.setText("📍 " + local + "   ·   🛠 " + cat + (gen.isEmpty() ? "" : "   ·   " + gen) + "   ·   📅 " + prazoPed);
        orcChipWrap.removeAll();
        orcChipWrap.add(chipStatus(recebidos + (recebidos == 1 ? " orçamento recebido" : " orçamentos recebidos"), AZUL_HOVER));
        orcChipWrap.revalidate(); orcChipWrap.repaint();

        // lateral
        orcResumoLinhas.removeAll();
        orcResumoLinhas.add(linhaResumoIcone("🛠", cat)); orcResumoLinhas.add(Box.createVerticalStrut(6));
        orcResumoLinhas.add(linhaResumoIcone("📍", local)); orcResumoLinhas.add(Box.createVerticalStrut(6));
        orcResumoLinhas.add(linhaResumoIcone("👤", gen.isEmpty() ? "Qualquer gênero" : "Profissional: " + gen)); orcResumoLinhas.add(Box.createVerticalStrut(6));
        orcResumoLinhas.add(linhaResumoIcone("📅", prazoPed));
        orcResumoLinhas.revalidate(); orcResumoLinhas.repaint();
        orcAvisoTituloLabel.setText("👥 " + recebidos + " de " + totalGeral + " responderam");
        orcAvisoTextoLabel.setText("<html><div style='width:220px'>Você pode comparar e conversar com os profissionais.</div></html>");
        orcTabelaWrap.removeAll(); orcTabelaWrap.add(criarTabelaComparacao(cands), BorderLayout.CENTER);
        orcTabelaWrap.revalidate(); orcTabelaWrap.repaint();

        // lista de cartões
        orcamentoCardsRefs.clear(); orcamentoRadiosRefs.clear();
        orcCandidatos = cands;
        orcamentoNomesRefs = new String[total]; orcamentoPrecosRefs = new String[total];
        orcListaPanel.removeAll();
        if (total == 0) {
            boolean filtrando = totalGeral > 0;
            RoundedPanel vazio = new RoundedPanel(SUPERFICIE, BORDA, 20); vazio.setLayout(new BoxLayout(vazio, BoxLayout.Y_AXIS));
            vazio.setBorder(new EmptyBorder(26, 26, 26, 26)); vazio.setAlignmentX(Component.LEFT_ALIGNMENT); vazio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            JLabel a = new JLabel(filtrando ? "Nenhum profissional com esses filtros" : "Nenhum profissional encontrado");
            a.setFont(new Font(FAMILIA, Font.BOLD, 16)); a.setForeground(TEXTO); a.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel b = new JLabel(filtrando
                    ? "<html><div style='width:520px'>Clique em \"Todos\" ou limpe a busca para ver os " + totalGeral + " profissionais.</div></html>"
                    : "<html><div style='width:520px'>Não há profissionais de " + escaparHtml(cat) + (gen.isEmpty() ? "" : " (" + escaparHtml(gen) + ")")
                    + " cadastrados na sua região. Tente outra categoria ou volte mais tarde.</div></html>");
            b.setFont(FONTE_NORMAL); b.setForeground(TEXTO_SECUNDARIO); b.setAlignmentX(Component.LEFT_ALIGNMENT);
            vazio.add(a); vazio.add(Box.createVerticalStrut(6)); vazio.add(b); orcListaPanel.add(vazio);
            orcSelecionado = -1; orcSelecionadoId = -1;
            if (resumoContinuarBtn != null) { resumoContinuarBtn.setText("Continuar"); resumoContinuarBtn.setEnabled(false); }
            if (resumoContinuarSubLabel != null) resumoContinuarSubLabel.setText(" ");
        } else {
            int idxSel = 0;
            for (int i = 0; i < total; i++) {
                Candidato c = cands.get(i);
                orcamentoNomesRefs[i] = nomeProf(c.perfil);
                orcamentoPrecosRefs[i] = c.orcamento != null ? "Orçamento de " + formatarReais(c.orcamento.total()) : "Aguardando o orçamento";
                if (c.perfil.usuarioId == selAnterior) idxSel = i;
                orcListaPanel.add(cartaoOrcamentoReal(i, c)); orcListaPanel.add(Box.createVerticalStrut(14));
            }
            selecionarOrcamento(idxSel);
        }
        orcListaPanel.revalidate(); orcListaPanel.repaint();
    }

    private void selecionarOrcamento(int index) {
        if (index < 0 || index >= orcamentoCardsRefs.size() || index >= orcCandidatos.size()) return;
        for (int i = 0; i < orcamentoCardsRefs.size(); i++) {
            boolean sel = (i == index);
            RoundedPanel c = orcamentoCardsRefs.get(i);
            c.setFundo(sel ? AZUL_CLARO : SUPERFICIE); c.setBorda(sel ? AZUL : BORDA);
            orcamentoRadiosRefs.get(i).setSelected(sel);
        }
        Candidato cand = orcCandidatos.get(index);
        orcSelecionado = index; orcSelecionadoId = cand.perfil.usuarioId;
        orcamentoEscolhido = orcamentoNomesRefs[index]; profissionalSelecionado = orcamentoEscolhido;
        if (resumoContinuarBtn != null) {
            resumoContinuarBtn.setText("Continuar com " + orcamentoEscolhido + "  →");
            resumoContinuarBtn.setEnabled(cand.orcamento != null);
        }
        if (resumoContinuarSubLabel != null) resumoContinuarSubLabel.setText(orcamentoPrecosRefs[index]);
    }

    private JPanel cartaoOrcamentoReal(int index, Candidato cand) {
        final PerfilDAO.Resumo r = cand.perfil;
        final String nome = nomeProf(r);
        final boolean temOrc = cand.orcamento != null;
        final String especialidade = r.profissao.isEmpty() ? "Profissional" : r.profissao;

        RoundedPanel c = new RoundedPanel(SUPERFICIE, BORDA, 20);
        c.setLayout(new BorderLayout(14, 0)); c.setBorder(new EmptyBorder(16, 18, 16, 18));
        c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        orcamentoCardsRefs.add(c);
        c.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { selecionarOrcamento(index); } });

        // esquerda: seletor + foto
        JPanel esquerda = new JPanel(); esquerda.setLayout(new BoxLayout(esquerda, BoxLayout.Y_AXIS)); esquerda.setOpaque(false);
        JRadioButton radio = new JRadioButton(); radio.setOpaque(false); radio.setFocusPainted(false);
        radio.setAlignmentX(Component.CENTER_ALIGNMENT); radio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        radio.addActionListener(e -> selecionarOrcamento(index)); orcamentoRadiosRefs.add(radio);
        CircleAvatar av = avatarProfissional(r, 56); av.setAlignmentX(Component.CENTER_ALIGNMENT);
        esquerda.add(radio); esquerda.add(Box.createVerticalStrut(10)); esquerda.add(av);
        c.add(esquerda, BorderLayout.WEST);

        // centro
        JPanel centro = new JPanel(); centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS)); centro.setOpaque(false); centro.setBorder(new EmptyBorder(0, 16, 0, 16));
        JPanel linhaNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); linhaNome.setOpaque(false); linhaNome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nomeLbl = new JLabel(nome); nomeLbl.setFont(new Font(FAMILIA, Font.BOLD, 15)); nomeLbl.setForeground(TEXTO); linhaNome.add(nomeLbl);
        JLabel check = new JLabel(perfilCompleto(r.usuarioId) ? "✔" : " "); check.setForeground(AZUL_HOVER); check.setFont(new Font(FAMILIA, Font.BOLD, 13)); linhaNome.add(check);
        centro.add(linhaNome);
        SolicitacaoDAO.Media mm = SolicitacaoDAO.mediaDoProfissional(r.usuarioId);
        String notaTxt = mm.total > 0 ? "★ " + notaFormatada(mm.media) + " (" + mm.total + ")   ·   " : "";
        String meta = notaTxt + especialidade + (r.localizacao.isEmpty() ? "" : "   ·   📍 " + r.localizacao) + (r.genero.isEmpty() ? "" : "   ·   " + r.genero);
        JLabel metaLbl = new JLabel(meta); metaLbl.setFont(FONTE_PEQUENA); metaLbl.setForeground(TEXTO_SECUNDARIO); metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(metaLbl); centro.add(Box.createVerticalStrut(6));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); chips.setOpaque(false); chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(temOrc ? chipStatus("Orçamento recebido", VERDE_TEXTO) : chipStatus("Aguardando orçamento", AMBAR));
        if (r.disponivelHoje) chips.add(chipStatus("Disponível hoje", AZUL_HOVER));
        centro.add(chips); centro.add(Box.createVerticalStrut(8));
        if (!r.sobre.isEmpty()) {
            String bio = r.sobre.length() > 110 ? r.sobre.substring(0, 110).trim() + "..." : r.sobre;
            JLabel quote = new JLabel("<html><div style='width:300px'>“" + escaparHtml(bio) + "”</div></html>");
            quote.setFont(FONTE_PEQUENA); quote.setForeground(TEXTO_SECUNDARIO); quote.setAlignmentX(Component.LEFT_ALIGNMENT); centro.add(quote);
        }
        c.add(centro, BorderLayout.CENTER);

        // direita: preço + ações
        JPanel direita = new JPanel(); direita.setLayout(new BoxLayout(direita, BoxLayout.Y_AXIS)); direita.setOpaque(false);
        JLabel precoLbl = new JLabel(temOrc ? formatarReais(cand.orcamento.total()) : "Sem orçamento");
        precoLbl.setFont(new Font(FAMILIA, Font.BOLD, temOrc ? 19 : 14)); precoLbl.setForeground(temOrc ? TEXTO : TEXTO_SECUNDARIO); precoLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        direita.add(precoLbl);
        if (temOrc) {
            JLabel prazoLbl = new JLabel("🕒 " + cand.orcamento.prazo); prazoLbl.setFont(FONTE_PEQUENA); prazoLbl.setForeground(TEXTO_SECUNDARIO); prazoLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
            String textoDet = "Mão de obra " + formatarReais(cand.orcamento.maoObra) + " · Material " + formatarReais(cand.orcamento.material)
                    + (cand.orcamento.taxa > 0 ? " · " + (cand.orcamento.taxaDesc.isEmpty() ? "Taxa" : cand.orcamento.taxaDesc) + " " + formatarReais(cand.orcamento.taxa) : "");
            JLabel detalhe = new JLabel(textoDet);
            detalhe.setFont(new Font(FAMILIA, Font.PLAIN, 10)); detalhe.setForeground(TEXTO_SECUNDARIO); detalhe.setAlignmentX(Component.RIGHT_ALIGNMENT);
            direita.add(prazoLbl); direita.add(Box.createVerticalStrut(2)); direita.add(detalhe);
        }
        direita.add(Box.createVerticalStrut(10));
        JButton escolher = botaoPrimario(temOrc ? "✅ Escolher " + nome.split(" ")[0] : "Aguardando orçamento", temOrc ? VERDE : SUPERFICIE_ALTA);
        escolher.setFont(new Font(FAMILIA, Font.BOLD, 13)); escolher.setAlignmentX(Component.RIGHT_ALIGNMENT); escolher.setMaximumSize(new Dimension(190, 40));
        escolher.setEnabled(temOrc);
        escolher.addActionListener(e -> { selecionarOrcamento(index); confirmarEscolha(cand); });
        direita.add(escolher); direita.add(Box.createVerticalStrut(8));
        JPanel acoes = new JPanel(new GridLayout(1, 2, 6, 0)); acoes.setOpaque(false); acoes.setAlignmentX(Component.RIGHT_ALIGNMENT); acoes.setMaximumSize(new Dimension(190, 32));
        JButton verPerfil = botaoSecundario("Perfil"); verPerfil.setFont(FONTE_PEQUENA); verPerfil.setBorder(new EmptyBorder(6, 6, 6, 6));
        verPerfil.addActionListener(e -> {
            perfilUidForcado = r.usuarioId;
            abrirPerfilProfissional(nome, especialidade, "—", "Novo", "sem avaliações", "A combinar", "A combinar", r.disponivelHoje);
        });
        acoes.add(verPerfil);
        JButton conversar = botaoSecundario("💬 Chat"); conversar.setFont(FONTE_PEQUENA); conversar.setBorder(new EmptyBorder(6, 6, 6, 6));
        conversar.addActionListener(e -> { selecionarOrcamento(index); abrirChatCom(cand); });
        acoes.add(conversar);
        direita.add(acoes);
        c.add(direita, BorderLayout.EAST);
        return c;
    }
    private JPanel indicadorProgresso(int passoAtual, String rotulo) {
        JPanel container = new JPanel(); container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS)); container.setOpaque(false); container.setAlignmentX(Component.LEFT_ALIGNMENT); container.setMaximumSize(new Dimension(520, 50));
        JLabel texto = new JLabel("Passo " + passoAtual + " de 6 · " + rotulo); texto.setFont(FONTE_PEQUENA); texto.setForeground(TEXTO_SECUNDARIO); texto.setAlignmentX(Component.LEFT_ALIGNMENT); container.add(texto); container.add(Box.createVerticalStrut(8)); container.add(new BarraPassos(passoAtual, 6)); container.add(Box.createVerticalStrut(14)); return container;
    }

    private JLabel labelTitulo(String texto) { JLabel l = new JLabel(texto); l.setFont(FONTE_TITULO); l.setForeground(TEXTO); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l; }
    private JLabel labelSecundario(String texto) { JLabel l = new JLabel(texto); l.setFont(FONTE_PEQUENA); l.setForeground(TEXTO_SECUNDARIO); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l; }

    private JButton botaoPrimario(String texto, Color cor) {
        RoundButton b = new RoundButton(texto, 18);
        b.setFont(new Font(FAMILIA, Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(11, 18, 11, 18));
        b.setMaximumSize(new Dimension(520, 44));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setGradiente(cor.equals(AZUL));
        Color hover = cor.equals(AZUL) ? AZUL_HOVER : cor.equals(VERDE) ? VERDE_HOVER : cor.equals(VERMELHO) ? VERMELHO_HOVER : cor.brighter();
        aplicarHover(b, cor, hover);
        return b;
    }

    private JButton botaoSecundario(String texto) {
        RoundButton b = new RoundButton(texto, 18);
        b.setOutline(true);
        b.setFont(FONTE_NORMAL);
        b.setForeground(TEXTO);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setMaximumSize(new Dimension(520, 42));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aplicarHover(b, SUPERFICIE, AZUL_CLARO);
        return b;
    }

    public static void main(String[] args) {
        try {
            MetalLookAndFeel.setCurrentTheme(new TemaEscuro());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
            aplicarTemaGlobal();
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new ServiFacilApp().setVisible(true));
    }
    private final long[] versoesVistas = {-1, -1, -1, -1, -1, -1};
    private static final int SLOT_CLIENTE = 0, SLOT_NOTIF = 1, SLOT_CONVERSAS = 2, SLOT_NOTIF_LISTA = 3, SLOT_HIST = 4, SLOT_PROFSERV = 5;
    private String assinaturaVitrine = "";

    /** true se o banco mudou desde a última vez que esse "slot" olhou. */
    private boolean bancoMudou(int slot) {
        long v = DatabaseHelper.versaoDados();
        if (v == versoesVistas[slot]) return false;
        versoesVistas[slot] = v;
        return true;
    }

    private final java.util.Map<String, Image> cacheImagens = new java.util.LinkedHashMap<String, Image>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(java.util.Map.Entry<String, Image> e) { return size() > 60; }
    };

    /** Libera sozinho os pagamentos que o cliente não confirmou em 48 horas. */
    private void verificarLiberacoesAutomaticas() {
        for (PagamentoDAO.Pagamento p : PagamentoDAO.liberarVencidos()) {
            SolicitacaoDAO.notificar(p.profissionalId, "aceito", "Pagamento liberado 💰",
                    "Passaram 72 horas sem contestação do cliente: o valor do serviço foi liberado na sua carteira.", p.solicitacaoId);
            SolicitacaoDAO.notificar(p.clienteId, "concluido", "Pagamento liberado",
                    "Passaram 72 horas desde a conclusão sem contestação, então o pagamento foi liberado ao profissional. Avalie o serviço!", p.solicitacaoId);
        }
    }

    // =====================================================================
    // ---------- CÓDIGOS DE CONFIRMAÇÃO ----------
    // =====================================================================
    private JLabel rotuloInfo(String texto, Color cor) {
        JLabel l = new JLabel(texto); l.setFont(FONTE_PEQUENA); l.setForeground(cor); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }

    private JLabel rotuloLink(String texto, Runnable acao) {
        JLabel l = new JLabel(texto); l.setFont(FONTE_PEQUENA); l.setForeground(AZUL_HOVER);
        l.setCursor(new Cursor(Cursor.HAND_CURSOR)); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { acao.run(); }
            @Override public void mouseEntered(MouseEvent e) { l.setForeground(AZUL); }
            @Override public void mouseExited(MouseEvent e) { l.setForeground(AZUL_HOVER); }
        });
        return l;
    }

    /** Pede um código de 4 dígitos. Devolve null se cancelou. */
    private String pedirCodigo(String titulo, String instrucao) {
        JTextField campo = new JTextField(); estilizarCampo(campo);
        campo.setFont(new Font(FAMILIA, Font.BOLD, 28)); campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setPreferredSize(new Dimension(180, 54)); campo.setMaximumSize(new Dimension(180, 54)); campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel info = new JLabel("<html><div style='width:320px;text-align:center'>" + instrucao + "</div></html>");
        info.setFont(FONTE_NORMAL); info.setForeground(TEXTO); info.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setOpaque(false);
        form.add(info); form.add(Box.createVerticalStrut(12)); form.add(campo);
        SwingUtilities.invokeLater(campo::requestFocusInWindow);
        if (JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        return campo.getText().trim();
    }

    private void iniciarServicoComCodigo(SolicitacaoDAO.OrcamentoEnviado o) {
        String cod = pedirCodigo("Código de início", "Peça ao cliente o <b>código de início</b> (4 dígitos) que aparece no app dele.");
        if (cod == null) return;
        if (!cod.matches("\\d{4}")) { JOptionPane.showMessageDialog(this, "O código tem 4 dígitos.", "Código", JOptionPane.WARNING_MESSAGE); return; }
        PagamentoDAO.ResultadoCodigo r = PagamentoDAO.iniciarComCodigo(o.solicitacaoId, cod);
        if (!r.ok) { JOptionPane.showMessageDialog(this, r.msg, "Código", JOptionPane.WARNING_MESSAGE); atualizarServicosProfissional(); return; }
        PagamentoDAO.Pagamento pg = PagamentoDAO.buscarPorSolicitacao(o.solicitacaoId);
        SolicitacaoDAO.notificar(o.clienteId, "aceito", "Serviço iniciado 🚗",
                nomePublico(usuarioLogado.id) + " iniciou \"" + o.titulo + "\". Quando terminar, o seu código de conclusão estará em Meus serviços.", o.solicitacaoId);
        String extra = (pg != null && pg.material > 0) ? "\nO valor do material (" + formatarReais(pg.material) + ") foi liberado na sua carteira." : "";
        JOptionPane.showMessageDialog(this, "Serviço iniciado!" + extra, "Iniciado", JOptionPane.INFORMATION_MESSAGE);
        atualizarServicosProfissional(); atualizarIndicadores();
    }

    private void concluirServicoComCodigo(SolicitacaoDAO.OrcamentoEnviado o) {
        String cod = pedirCodigo("Código de conclusão", "Peça ao cliente o <b>código de conclusão</b> (4 dígitos) depois que ele conferir o serviço.");
        if (cod == null) return;
        if (!cod.matches("\\d{4}")) { JOptionPane.showMessageDialog(this, "O código tem 4 dígitos.", "Código", JOptionPane.WARNING_MESSAGE); return; }
        PagamentoDAO.ResultadoCodigo r = PagamentoDAO.concluirComCodigo(o.solicitacaoId, cod);
        if (!r.ok) { JOptionPane.showMessageDialog(this, r.msg, "Código", JOptionPane.WARNING_MESSAGE); atualizarServicosProfissional(); return; }
        SolicitacaoDAO.notificar(o.clienteId, "concluido", "Serviço concluído ✅",
                "\"" + o.titulo + "\" foi concluído e o pagamento foi liberado a " + nomePublico(usuarioLogado.id) + ". Avalie o atendimento em Meus serviços!", o.solicitacaoId);
        JOptionPane.showMessageDialog(this, "Serviço concluído! O pagamento foi liberado na sua carteira.", "Concluído", JOptionPane.INFORMATION_MESSAGE);
        atualizarServicosProfissional(); atualizarIndicadores();
    }

    private void concluirServicoSemCodigo(SolicitacaoDAO.OrcamentoEnviado o) {
        JLabel aviso = new JLabel("<html><div style='width:380px'>Use somente se o cliente <b>não puder informar o código</b>.<br><br>"
                + "Anexe fotos do serviço pronto. O cliente terá <b>72 horas</b> para confirmar ou abrir uma disputa. "
                + "Sem contestação, o valor é liberado automaticamente.</div></html>");
        aviso.setFont(FONTE_NORMAL); aviso.setForeground(TEXTO);
        if (JOptionPane.showConfirmDialog(this, aviso, "Concluir sem código", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Fotos do serviço concluído"); chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.util.List<File> validos = new java.util.ArrayList<>();
        for (File f : chooser.getSelectedFiles()) {
            if (validos.size() >= PagamentoDAO.MAX_FOTOS) break;
            if (f.length() > PerfilDAO.MAX_BYTES) { JOptionPane.showMessageDialog(this, f.getName() + " passa de 5 MB e foi ignorada.", "Fotos", JOptionPane.WARNING_MESSAGE); continue; }
            try { if (ImageIO.read(f) == null) continue; } catch (Exception ex) { continue; }
            validos.add(f);
        }
        if (validos.isEmpty()) { JOptionPane.showMessageDialog(this, "Anexe ao menos uma foto válida do serviço concluído.", "Fotos", JOptionPane.WARNING_MESSAGE); return; }

        PagamentoDAO.ResultadoCodigo r = PagamentoDAO.concluirSemCodigo(o.solicitacaoId, validos);
        if (!r.ok) { JOptionPane.showMessageDialog(this, r.msg, "Concluir", JOptionPane.WARNING_MESSAGE); return; }
        SolicitacaoDAO.notificar(o.clienteId, "concluido", "Serviço concluído, confirme ✅",
                nomePublico(usuarioLogado.id) + " concluiu \"" + o.titulo + "\" e enviou fotos. Confirme ou abra uma disputa em até 72 horas; sem contestação, o pagamento é liberado.", o.solicitacaoId);
        JOptionPane.showMessageDialog(this, "Conclusão enviada. O cliente tem 72 horas para confirmar ou contestar.", "Enviado", JOptionPane.INFORMATION_MESSAGE);
        atualizarServicosProfissional(); atualizarIndicadores();
    }

    private void confirmarConclusaoCliente(SolicitacaoDAO.ServicoCliente s, PagamentoDAO.Pagamento pg, String profNome) {
        if (JOptionPane.showConfirmDialog(this, "Confirmar que o serviço foi concluído e liberar o pagamento a " + profNome
                + "?\nDepois disso não é possível abrir disputa.", "Confirmar conclusão", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!PagamentoDAO.concluirPeloCliente(s.solicitacaoId)) {
            JOptionPane.showMessageDialog(this, "Não foi possível confirmar a conclusão.", "Erro", JOptionPane.ERROR_MESSAGE); return;
        }
        SolicitacaoDAO.notificar(pg.profissionalId, "aceito", "Pagamento liberado 💰",
                "O cliente confirmou \"" + s.titulo + "\". O valor foi para a sua carteira.", s.solicitacaoId);
        atualizarHistoricoCliente(); atualizarIndicadores();
        if (s.nota == 0 && JOptionPane.showConfirmDialog(this, "Pagamento liberado! Quer avaliar o serviço agora?", "Avaliar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) abrirAvaliacao(s.solicitacaoId, s.profissionalId, profNome);
    }

    private void mostrarFotosConclusao(PagamentoDAO.Pagamento pg) {
        java.util.List<String> caminhos = PagamentoDAO.listarFotos(pg.id);
        if (caminhos.isEmpty()) { JOptionPane.showMessageDialog(this, "Nenhuma foto enviada.", "Fotos", JOptionPane.INFORMATION_MESSAGE); return; }
        JPanel grid = new JPanel(new GridLayout(0, 3, 8, 8)); grid.setOpaque(false);
        for (String cam : caminhos) {
            final Image img = carregarImagem(cam);
            JPanel mini = criarMiniaturaFoto(img, null);
            mini.setPreferredSize(new Dimension(160, 120)); mini.setCursor(new Cursor(Cursor.HAND_CURSOR));
            mini.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { abrirFotoGrande(img); } });
            grid.add(mini);
        }
        JScrollPane sp = new JScrollPane(grid); sp.setPreferredSize(new Dimension(540, 320)); sp.setBorder(null); moderno(sp);
        JOptionPane.showMessageDialog(this, sp, "Fotos do serviço concluído", JOptionPane.PLAIN_MESSAGE);
    }

    private void mostrarHistoricoPagamento(int pagId) {
        StringBuilder sb = new StringBuilder();
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (PagamentoDAO.Evento e : PagamentoDAO.listarEventos(pagId))
            sb.append(f.format(new java.util.Date(e.criadoEm))).append("   ").append(e.descricao).append("\n");
        if (sb.length() == 0) sb.append("Nenhum registro ainda.");
        JTextArea area = new JTextArea(sb.toString(), 12, 54); area.setEditable(false); estilizarAreaTexto(area);
        JScrollPane sp = new JScrollPane(area); sp.setBorder(new BordaCampo(12)); moderno(sp);
        JOptionPane.showMessageDialog(this, sp, "Histórico do pagamento", JOptionPane.PLAIN_MESSAGE);
    }
    /** Caixinha de código. codigo == null mostra o código ainda bloqueado. */
    private JComponent caixaCodigo(String titulo, String codigo, String info, boolean ativo) {
        RoundedPanel c = new RoundedPanel(ativo ? AZUL_CLARO : SUPERFICIE_ALTA, ativo ? AZUL : BORDA, 12);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS)); c.setBorder(new EmptyBorder(8, 12, 8, 12));
        JLabel t = new JLabel(titulo); t.setFont(new Font(FAMILIA, Font.BOLD, 11)); t.setForeground(TEXTO_SECUNDARIO); t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel n = new JLabel(codigo == null ? "• • • •" : codigo); n.setFont(new Font(FAMILIA, Font.BOLD, 24));
        n.setForeground(ativo ? AMBAR : TEXTO_SECUNDARIO); n.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel i = new JLabel("<html><div style='width:190px'>" + info + "</div></html>"); i.setFont(new Font(FAMILIA, Font.PLAIN, 11));
        i.setForeground(TEXTO_SECUNDARIO); i.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(t); c.add(n); c.add(i);
        return c;
    }
    private void mostrarTodasAvaliacoes() {
        if (perfilAbertoUid <= 0) return;
        SolicitacaoDAO.Media m = SolicitacaoDAO.mediaDoProfissional(perfilAbertoUid);
        JPanel lista = new JPanel(); lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS)); lista.setOpaque(false);
        if (m.total == 0) lista.add(labelSecundario("Este profissional ainda não recebeu avaliações."));
        for (SolicitacaoDAO.Avaliacao a : SolicitacaoDAO.listarAvaliacoes(perfilAbertoUid, 100)) {
            lista.add(avaliacaoRecebidaCard(a.clienteNome, a.nota, a.comentario.isEmpty() ? "Sem comentário." : cortar(a.comentario, 140)));
            lista.add(Box.createVerticalStrut(8));
        }
        JScrollPane sp = new JScrollPane(lista); sp.setBorder(null); sp.setPreferredSize(new Dimension(560, 380)); moderno(sp);
        JOptionPane.showMessageDialog(this, sp,
                m.total > 0 ? "Avaliações (" + notaFormatada(m.media) + " · " + m.total + ")" : "Avaliações", JOptionPane.PLAIN_MESSAGE);
    }
}