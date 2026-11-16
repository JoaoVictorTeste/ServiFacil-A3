import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.*;

// =====================================================================
// Componentes visuais reutilizáveis do ServiFácil
// =====================================================================

class FundoObrasPanel extends JPanel {
    FundoObrasPanel() { setOpaque(true); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint bg = new GradientPaint(0, 0, new Color(9, 12, 30), getWidth(), getHeight(), new Color(34, 26, 80));
        g2.setPaint(bg); g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(255, 255, 255, 8)); g2.setStroke(new BasicStroke(2f));
        for (int i = -getHeight(); i < getWidth() * 2; i += 35) g2.drawLine(i, 0, i + getHeight(), getHeight());
        GradientPaint safetyStripe = new GradientPaint(0, getHeight() - 150, new Color(255, 120, 30, 0), 0, getHeight(), new Color(255, 120, 30, 60));
        g2.setPaint(safetyStripe); g2.fillRect(0, getHeight() - 150, getWidth(), 150);
        RadialGradientPaint rgp = new RadialGradientPaint(getWidth() / 2f, getHeight() / 2f, Math.max(1, getWidth()),
                new float[]{0.0f, 1.0f}, new Color[]{new Color(80, 100, 240, 70), new Color(0, 0, 0, 0)});
        g2.setPaint(rgp); g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}

class PainelGlass extends JPanel {
    PainelGlass() { setOpaque(false); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(255, 255, 255, 20)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);
        g2.setColor(new Color(255, 255, 255, 45)); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 35, 35);
        g2.dispose(); super.paintComponent(g);
    }
}

class TransparentTextField extends JTextField implements Tema {
    private final String placeholder;
    private static final Color COR_PLACEHOLDER = new Color(255, 255, 255, 140);
    public TransparentTextField(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        setOpaque(false); setForeground(Color.WHITE); setCaretColor(Color.WHITE);
        setBorder(null); setFont(new Font(FAMILIA, Font.PLAIN, 14));
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COR_PLACEHOLDER); g2.setFont(getFont()); FontMetrics fm = g2.getFontMetrics();
            int x = getInsets().left; int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, x, y); g2.dispose();
        }
    }
}

class TransparentPasswordField extends JPasswordField implements Tema {
    private final String placeholder;
    private static final Color COR_PLACEHOLDER = new Color(255, 255, 255, 140);
    public TransparentPasswordField(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        setOpaque(false); setForeground(Color.WHITE); setCaretColor(Color.WHITE);
        setBorder(null); setFont(new Font(FAMILIA, Font.PLAIN, 14));
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0 && !placeholder.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COR_PLACEHOLDER); g2.setFont(getFont()); FontMetrics fm = g2.getFontMetrics();
            int x = getInsets().left; int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, x, y); g2.dispose();
        }
    }
}

class CircleAvatar extends JPanel implements Tema {
    private static final Color[] PALETA = {
            new Color(79, 140, 255), new Color(34, 180, 130), new Color(240, 130, 60),
            new Color(150, 90, 230), new Color(230, 70, 120)
    };
    private String iniciais;
    private Image foto;
    CircleAvatar(String iniciais) { this(iniciais, 34); }
    CircleAvatar(String iniciais, int tamanho) {
        this.iniciais = iniciais == null ? "U" : iniciais;
        setOpaque(false); Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
    }
    void setIniciais(String s) { this.iniciais = s; repaint(); }
    void setFoto(Image img) { this.foto = img; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int w = getWidth(), h = getHeight();
        if (foto != null) {
            g2.setClip(new Ellipse2D.Float(0, 0, w - 1, h - 1));
            Tema.desenharCover(g2, foto, 0, 0, w, h);
            g2.setClip(null); g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(1.5f)); g2.drawOval(0, 0, w - 1, h - 1);
        } else {
            Color base = PALETA[Math.abs(iniciais.hashCode()) % PALETA.length];
            g2.setPaint(new GradientPaint(0, 0, base.brighter(), w, h, base.darker()));
            g2.fillOval(0, 0, w - 1, h - 1); g2.setColor(Color.WHITE);
            g2.setFont(new Font(FAMILIA, Font.BOLD, Math.max(11, (int) (h * 0.36))));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(iniciais, (w - fm.stringWidth(iniciais)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}

class RoundedPanel extends JPanel {
    private Color fundo, borda;
    private final int arco;
    RoundedPanel(Color fundo, Color borda, int arco) {
        this.fundo = fundo; this.borda = borda; this.arco = arco; setOpaque(false);
    }
    void setFundo(Color c) { fundo = c; repaint(); }
    void setBorda(Color c) { borda = c; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fundo); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        g2.setColor(borda); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        g2.dispose(); super.paintComponent(g);
    }
}

class RoundButton extends JButton implements Tema {
    private final int arco;
    private boolean outline, gradiente;
    RoundButton(String texto, int arco) {
        super(texto); this.arco = arco; setOpaque(false); setContentAreaFilled(false);
        setBorderPainted(false); setFocusPainted(false); setRolloverEnabled(false);
    }
    void setOutline(boolean o) { outline = o; }
    void setGradiente(boolean g) { gradiente = g; }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(); Color b = getBackground();
        if (b != null && b.getAlpha() > 0) {
            Color fim = gradiente ? Tema.mix(b, VIOLETA, 0.55) : Tema.mix(b, Color.BLACK, 0.14);
            g2.setPaint(gradiente ? new GradientPaint(0, 0, b, w, h, fim) : new GradientPaint(0, 0, b, 0, h, fim));
            g2.fillRoundRect(0, 0, w - 1, h - 1, arco, arco);
        }
        if (outline) {
            g2.setColor(BORDA); g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arco, arco);
        }
        g2.dispose(); super.paintComponent(g);
    }
}

class BordaCampo extends AbstractBorder implements Tema {
    private final int raio;
    BordaCampo(int raio) { this.raio = raio; }
    @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape redondo = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, raio, raio);
        Area fora = new Area(new Rectangle2D.Float(x, y, w, h)); fora.subtract(new Area(redondo));
        g2.setColor(CINZA_FUNDO); g2.fill(fora);
        g2.setColor(c.hasFocus() ? AZUL : BORDA); g2.setStroke(new BasicStroke(c.hasFocus() ? 1.6f : 1f));
        g2.draw(redondo); g2.dispose();
    }
    @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
}

class ScrollFino extends BasicScrollBarUI implements Tema {
    @Override protected void configureScrollBarColors() { thumbColor = new Color(74, 88, 156); trackColor = CINZA_FUNDO; }
    private JButton botaoZero() {
        JButton b = new JButton(); Dimension d = new Dimension(0, 0);
        b.setPreferredSize(d); b.setMinimumSize(d); b.setMaximumSize(d); return b;
    }
    @Override protected JButton createDecreaseButton(int orientation) { return botaoZero(); }
    @Override protected JButton createIncreaseButton(int orientation) { return botaoZero(); }
    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { g.setColor(CINZA_FUNDO); g.fillRect(r.x, r.y, r.width, r.height); }
    @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isDragging ? AZUL : thumbColor); g2.fillRoundRect(r.x + 3, r.y + 2, r.width - 6, r.height - 4, 8, 8); g2.dispose();
    }
    @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(12, 12); }
}

class BarraPassos extends JComponent implements Tema {
    private final int atual, total;
    BarraPassos(int atual, int total) {
        this.atual = atual; this.total = total; Dimension d = new Dimension(total * 28, 8);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d); setOpaque(false); setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < total; i++) {
            g2.setColor(i < atual ? Tema.mix(AZUL, VIOLETA, total <= 1 ? 0 : i / (double) (total - 1)) : BORDA);
            g2.fillRoundRect(i * 28, 0, 22, 6, 6, 6);
        }
        g2.dispose();
    }
}

class EtapasOrcamento extends JComponent implements Tema {
    private final String[] titulos; private final String[] subtitulos; private final int etapaAtual;
    EtapasOrcamento(String[] titulos, String[] subtitulos, int etapaAtual) { this.titulos = titulos; this.subtitulos = subtitulos; this.etapaAtual = etapaAtual; setOpaque(false); }
    @Override public Dimension getPreferredSize() { return new Dimension(680, 110); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int n = titulos.length; int w = getWidth(); int circleY = 28; int raio = 22; int[] xs = new int[n];
        for (int i = 0; i < n; i++) xs[i] = (int) Math.round(w * (i + 0.5) / n);
        g2.setStroke(new BasicStroke(3f));
        for (int i = 0; i < n - 1; i++) {
            boolean concluido = (i + 1) < etapaAtual; g2.setColor(concluido ? VERDE : BORDA);
            g2.drawLine(xs[i] + raio, circleY, xs[i + 1] - raio, circleY);
        }
        for (int i = 0; i < n; i++) {
            int passo = i + 1; int cx = xs[i];
            if (passo < etapaAtual) {
                g2.setColor(VERDE); g2.fillOval(cx - raio, circleY - raio, raio * 2, raio * 2);
                g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 9, circleY, cx - 2, circleY + 7); g2.drawLine(cx - 2, circleY + 7, cx + 10, circleY - 8);
            } else if (passo == etapaAtual) {
                g2.setColor(new Color(AZUL.getRed(), AZUL.getGreen(), AZUL.getBlue(), 45));
                g2.fillOval(cx - raio - 12, circleY - raio - 12, (raio + 12) * 2, (raio + 12) * 2);
                g2.setPaint(new GradientPaint(cx - raio, circleY - raio, AZUL_HOVER, cx + raio, circleY + raio, AZUL));
                g2.fillOval(cx - raio, circleY - raio, raio * 2, raio * 2);
                g2.setColor(Color.WHITE); g2.fillOval(cx - 7, circleY - 7, 14, 14);
            } else {
                g2.setColor(SUPERFICIE); g2.fillOval(cx - raio, circleY - raio, raio * 2, raio * 2);
                g2.setColor(BORDA); g2.setStroke(new BasicStroke(2f)); g2.drawOval(cx - raio, circleY - raio, raio * 2, raio * 2);
            }
        }
        g2.setFont(new Font(FAMILIA, Font.BOLD, 13)); FontMetrics fmT = g2.getFontMetrics(); int yTitulo = circleY + raio + 22;
        for (int i = 0; i < n; i++) { g2.setColor(i + 1 <= etapaAtual ? TEXTO : TEXTO_SECUNDARIO); String t = titulos[i]; g2.drawString(t, xs[i] - fmT.stringWidth(t) / 2, yTitulo); }
        g2.setFont(new Font(FAMILIA, Font.PLAIN, 11)); FontMetrics fmS = g2.getFontMetrics(); int ySub = yTitulo + 17;
        for (int i = 0; i < n; i++) { String s = subtitulos[i]; if (s == null || s.isEmpty()) continue; g2.setColor(i == 0 ? VERDE_TEXTO : TEXTO_SECUNDARIO); g2.drawString(s, xs[i] - fmS.stringWidth(s) / 2, ySub); }
        g2.dispose();
    }
}

class IconeVetor extends JComponent {
    private final String tipo; private final Color cor;
    IconeVetor(String tipo, Color cor, int tamanho) {
        this.tipo = tipo; this.cor = cor; Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d); setOpaque(false);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), d = Math.min(w, h);
        g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 46)); g2.fillOval((w - d) / 2, (h - d) / 2, d, d);
        float s = d * 0.5f; g2.translate((w - s) / 2f, (h - s) / 2f); g2.setColor(cor);
        desenhar(g2, tipo, s); g2.dispose();
    }
    private static RoundRectangle2D rr(float x, float y, float w, float h, float a) { return new RoundRectangle2D.Float(x, y, w, h, a, a); }
    static void desenhar(Graphics2D g2, String tipo, float s) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(Math.max(1.6f, s * 0.09f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        AffineTransform old = g2.getTransform();
        switch (tipo) {
            case "Pintura": {
                g2.fill(rr(s * 0.08f, s * 0.08f, s * 0.64f, s * 0.26f, s * 0.08f));
                Path2D.Float alca = new Path2D.Float();
                alca.moveTo(s * 0.72f, s * 0.21f); alca.lineTo(s * 0.90f, s * 0.21f); alca.lineTo(s * 0.90f, s * 0.52f);
                alca.lineTo(s * 0.50f, s * 0.52f); alca.lineTo(s * 0.50f, s * 0.62f);
                g2.draw(alca);
                g2.fill(rr(s * 0.42f, s * 0.62f, s * 0.16f, s * 0.32f, s * 0.06f));
                break;
            }
            case "Elétrica": {
                Path2D.Float raio = new Path2D.Float();
                raio.moveTo(s * 0.58f, s * 0.04f); raio.lineTo(s * 0.20f, s * 0.56f); raio.lineTo(s * 0.46f, s * 0.56f);
                raio.lineTo(s * 0.38f, s * 0.96f); raio.lineTo(s * 0.80f, s * 0.38f); raio.lineTo(s * 0.54f, s * 0.38f);
                raio.lineTo(s * 0.66f, s * 0.04f); raio.closePath();
                g2.fill(raio); g2.draw(raio);
                break;
            }
            case "Hidráulica": {
                Path2D.Float gota = new Path2D.Float();
                gota.moveTo(s * 0.5f, s * 0.06f);
                gota.curveTo(s * 0.5f, s * 0.06f, s * 0.18f, s * 0.45f, s * 0.18f, s * 0.64f);
                gota.curveTo(s * 0.18f, s * 0.83f, s * 0.32f, s * 0.94f, s * 0.5f, s * 0.94f);
                gota.curveTo(s * 0.68f, s * 0.94f, s * 0.82f, s * 0.83f, s * 0.82f, s * 0.64f);
                gota.curveTo(s * 0.82f, s * 0.45f, s * 0.5f, s * 0.06f, s * 0.5f, s * 0.06f);
                gota.closePath(); g2.fill(gota);
                break;
            }
            case "Pedreiro": {
                float bh = s * 0.22f, gap = s * 0.07f;
                for (int r = 0; r < 3; r++) {
                    float y = s * 0.10f + r * (bh + gap);
                    if (r % 2 == 0) {
                        g2.fill(rr(s * 0.04f, y, s * 0.43f, bh, s * 0.05f));
                        g2.fill(rr(s * 0.53f, y, s * 0.43f, bh, s * 0.05f));
                    } else {
                        g2.fill(rr(s * 0.04f, y, s * 0.20f, bh, s * 0.05f));
                        g2.fill(rr(s * 0.30f, y, s * 0.40f, bh, s * 0.05f));
                        g2.fill(rr(s * 0.76f, y, s * 0.20f, bh, s * 0.05f));
                    }
                }
                break;
            }
            case "Marcenaria": {
                g2.rotate(Math.toRadians(35), s / 2, s / 2);
                g2.fill(rr(s * 0.44f, s * 0.26f, s * 0.12f, s * 0.68f, s * 0.05f));
                g2.fill(rr(s * 0.18f, s * 0.06f, s * 0.64f, s * 0.24f, s * 0.08f));
                g2.setTransform(old);
                break;
            }
            case "Limpeza": {
                Path2D.Float estrela = new Path2D.Float();
                estrela.moveTo(s * 0.5f, s * 0.05f); estrela.lineTo(s * 0.62f, s * 0.38f); estrela.lineTo(s * 0.95f, s * 0.5f);
                estrela.lineTo(s * 0.62f, s * 0.62f); estrela.lineTo(s * 0.5f, s * 0.95f); estrela.lineTo(s * 0.38f, s * 0.62f);
                estrela.lineTo(s * 0.05f, s * 0.5f); estrela.lineTo(s * 0.38f, s * 0.38f); estrela.closePath();
                g2.fill(estrela);
                g2.fill(new Ellipse2D.Float(s * 0.80f, s * 0.02f, s * 0.14f, s * 0.14f));
                break;
            }
            case "Ar-condicionado": {
                g2.translate(s / 2, s / 2);
                for (int i = 0; i < 3; i++) {
                    g2.rotate(Math.PI / 3);
                    g2.draw(new Line2D.Float(0, -s * 0.44f, 0, s * 0.44f));
                    Path2D.Float pontas = new Path2D.Float();
                    pontas.moveTo(-s * 0.11f, -s * 0.30f); pontas.lineTo(0, -s * 0.19f); pontas.lineTo(s * 0.11f, -s * 0.30f);
                    pontas.moveTo(-s * 0.11f, s * 0.30f); pontas.lineTo(0, s * 0.19f); pontas.lineTo(s * 0.11f, s * 0.30f);
                    g2.draw(pontas);
                }
                g2.setTransform(old);
                break;
            }
            case "Ver todas": {
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.12f, s * 0.5f, s * 0.88f));
                g2.draw(new Line2D.Float(s * 0.12f, s * 0.5f, s * 0.88f, s * 0.5f));
                break;
            }
            default: g2.fill(new Ellipse2D.Float(s * 0.15f, s * 0.15f, s * 0.7f, s * 0.7f));
        }
    }
}

class GradeResponsiva implements LayoutManager {
    private final int larguraMin, alturaCelula, espaco, maxColunas;
    private int colunasUsadas = -1;
    GradeResponsiva(int larguraMin, int alturaCelula, int espaco, int maxColunas) {
        this.larguraMin = larguraMin; this.alturaCelula = alturaCelula;
        this.espaco = espaco; this.maxColunas = maxColunas;
    }
    private int colunas(int largura, int n) {
        int limite = Math.max(1, Math.min(maxColunas, n));
        if (largura <= 0) return limite;
        return Math.max(1, Math.min(limite, (largura + espaco) / (larguraMin + espaco)));
    }
    @Override public void addLayoutComponent(String nome, Component c) {}
    @Override public void removeLayoutComponent(Component c) {}
    @Override public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets(); int n = parent.getComponentCount();
        int cols = colunas(parent.getWidth() - in.left - in.right, n); colunasUsadas = cols;
        int linhas = (int) Math.ceil(n / (double) cols);
        int h = linhas * alturaCelula + Math.max(0, linhas - 1) * espaco + in.top + in.bottom;
        return new Dimension(larguraMin + in.left + in.right, h);
    }
    @Override public Dimension minimumLayoutSize(Container parent) { return new Dimension(larguraMin, alturaCelula); }
    @Override public void layoutContainer(Container parent) {
        Insets in = parent.getInsets(); int n = parent.getComponentCount();
        int largura = parent.getWidth() - in.left - in.right; int cols = colunas(largura, n);
        if (cols != colunasUsadas) {
            colunasUsadas = cols; SwingUtilities.invokeLater(() -> { if (parent instanceof JComponent) ((JComponent) parent).revalidate(); });
        }
        int larguraCelula = (largura - espaco * (cols - 1)) / cols;
        for (int i = 0; i < n; i++) {
            int linha = i / cols, coluna = i % cols;
            parent.getComponent(i).setBounds(in.left + coluna * (larguraCelula + espaco), in.top + linha * (alturaCelula + espaco), larguraCelula, alturaCelula);
        }
    }
}

class PainelScrollavel extends JPanel implements Scrollable {
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(60, r.height - 40); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}

class CampoBusca extends JTextField implements Tema {
    private final String placeholder;
    CampoBusca(String placeholder) {
        this.placeholder = placeholder; setOpaque(false);
        setFont(FONTE_NORMAL); setForeground(TEXTO); setCaretColor(TEXTO);
        setSelectionColor(AZUL); setBorder(new EmptyBorder(8, 44, 8, 16));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(); boolean foco = hasFocus();
        g2.setColor(foco ? SUPERFICIE : CAMPO); g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(foco ? AZUL : BORDA); g2.setStroke(new BasicStroke(foco ? 1.8f : 1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(foco ? AZUL_HOVER : TEXTO_SECUNDARIO);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int ox = 17, oy = h / 2 - 7;
        g2.drawOval(ox, oy, 12, 12); g2.drawLine(ox + 10, oy + 10, ox + 15, oy + 15);
        g2.dispose(); super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g3.setColor(new Color(115, 126, 170)); g3.setFont(getFont());
            FontMetrics fm = g3.getFontMetrics();
            g3.drawString(placeholder, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
            g3.dispose();
        }
    }
}

class SidebarPanel extends JPanel implements Tema {
    SidebarPanel() { setOpaque(true); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, new Color(12, 16, 40), 0, getHeight(), new Color(26, 20, 62)));
        g2.fillRect(0, 0, getWidth(), getHeight()); g2.setColor(BORDA);
        g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight()); g2.dispose();
    }
}

/** Círculo girando ("carregando"). */
class SpinnerCarregando extends JComponent implements Tema {
    private int angulo = 0;
    private final javax.swing.Timer t;
    SpinnerCarregando(int tamanho) {
        Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d); setOpaque(false);
        t = new javax.swing.Timer(40, e -> { if (isShowing()) { angulo = (angulo + 12) % 360; repaint(); } });
    }
    @Override public void addNotify() { super.addNotify(); t.start(); }
    @Override public void removeNotify() { t.stop(); super.removeNotify(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int d = Math.min(getWidth(), getHeight()) - 14;
        int x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
        g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(BORDA); g2.drawOval(x, y, d, d);
        g2.setPaint(new GradientPaint(x, y, AZUL_HOVER, x + d, y + d, VIOLETA));
        g2.drawArc(x, y, d, d, -angulo, 100);
        g2.dispose();
    }
}

/** Sino do topo com bolinha vermelha de não lidas. */
class SinoBadge extends JComponent implements Tema {
    private int n = 0;
    SinoBadge() {
        Dimension d = new Dimension(36, 30);
        setPreferredSize(d); setMinimumSize(d); setMaximumSize(d); setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    void setContagem(int n) { this.n = n; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font(FAMILIA, Font.PLAIN, 19)); g2.setColor(n > 0 ? TEXTO : TEXTO_SECUNDARIO);
        g2.drawString("🔔", 4, 23);
        if (n > 0) {
            String t = n > 9 ? "9+" : String.valueOf(n);
            int d = 17, x = getWidth() - d - 1, y = 0;
            g2.setColor(VERMELHO); g2.fillOval(x, y, d, d);
            g2.setColor(Color.WHITE); g2.setFont(new Font(FAMILIA, Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(t, x + (d - fm.stringWidth(t)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}