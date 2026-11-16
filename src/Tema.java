import java.awt.*;

/** Cores, fontes e utilitários visuais compartilhados por todo o app. */
public interface Tema {

    String FAMILIA = "SansSerif";

    Color CINZA_FUNDO = new Color(13, 17, 35);
    Color SUPERFICIE = new Color(22, 28, 56);
    Color SUPERFICIE_ALTA = new Color(32, 40, 80);
    Color SUPERFICIE_TOPO = new Color(16, 21, 44);
    Color CAMPO = new Color(18, 23, 48);

    Color TEXTO = new Color(232, 236, 255);
    Color TEXTO_SECUNDARIO = new Color(152, 162, 200);
    Color BORDA = new Color(46, 56, 104);

    Color AZUL = new Color(79, 140, 255);
    Color AZUL_HOVER = new Color(112, 162, 255);
    Color AZUL_CLARO = new Color(34, 46, 98);
    Color VIOLETA = new Color(139, 92, 246);
    Color AMBAR = new Color(255, 184, 48);
    Color AMBAR_HOVER = new Color(255, 205, 96);
    Color VERDE = new Color(34, 180, 130);
    Color VERDE_HOVER = new Color(52, 204, 151);
    Color VERDE_TEXTO = new Color(74, 222, 164);
    Color VERMELHO = new Color(239, 68, 68);
    Color VERMELHO_HOVER = new Color(248, 100, 100);
    Color AMARELO_ESTRELA = new Color(255, 200, 60);

    Color SIDE_NORMAL = new Color(0, 0, 0, 0);
    Color SIDE_HOVER = new Color(255, 255, 255, 16);
    Color SIDE_ATIVO = new Color(79, 140, 255, 72);

    Font FONTE_TITULO = new Font(FAMILIA, Font.BOLD, 20);
    Font FONTE_NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    Font FONTE_PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);

    static Color mix(Color a, Color b, double t) {
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl, a.getAlpha());
    }

    static void desenharCover(Graphics2D g2, Image img, int x, int y, int w, int h) {
        int iw = img.getWidth(null), ih = img.getHeight(null);
        if (iw <= 0 || ih <= 0) return;
        double escala = Math.max((double) w / iw, (double) h / ih);
        int dw = (int) Math.round(iw * escala), dh = (int) Math.round(ih * escala);
        g2.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
    }
}