package software.ulpgc.chess.frontend.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.util.Arrays;
import java.util.List;

final class PiecePainter {
    private static final String SYMBOLS = "kqrbnp";
    private static final String GLYPHS = "♚♛♜♝♞♟";
    private static final List<String> PREFERRED_FONTS = List.of("Segoe UI Symbol", "DejaVu Sans", "Arial Unicode MS", "Apple Symbols");
    private static final String FONT_NAME = chooseFont();

    private PiecePainter() {
    }

    static void paint(Graphics2D g, char piece, int x, int y, int size) {
        int index = SYMBOLS.indexOf(Character.toLowerCase(piece));
        if (index < 0) return;
        Font font = new Font(FONT_NAME, Font.PLAIN, (int) (size * 0.8));
        Shape glyph = font.createGlyphVector(g.getFontRenderContext(), String.valueOf(GLYPHS.charAt(index))).getOutline();
        Rectangle2D bounds = glyph.getBounds2D();
        double dx = x + (size - bounds.getWidth()) / 2 - bounds.getX();
        double dy = y + (size - bounds.getHeight()) / 2 - bounds.getY();

        Graphics2D copy = (Graphics2D) g.create();
        copy.translate(dx, dy);
        boolean white = Character.isUpperCase(piece);
        copy.setColor(white ? new Color(250, 250, 247) : new Color(40, 38, 36));
        copy.fill(glyph);
        copy.setStroke(new BasicStroke(Math.max(1f, size / 40f)));
        copy.setColor(white ? new Color(40, 38, 36) : new Color(10, 10, 10));
        copy.draw(glyph);
        copy.dispose();
    }

    private static String chooseFont() {
        List<String> installed = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        return PREFERRED_FONTS.stream()
                .filter(installed::contains)
                .filter(name -> new Font(name, Font.PLAIN, 12).canDisplay(GLYPHS.charAt(0)))
                .findFirst()
                .orElse(Font.SERIF);
    }
}
