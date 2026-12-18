package software.ulpgc.chess.frontend.ui;

import software.ulpgc.chess.frontend.model.RoomView;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

final class BoardPanel extends JPanel {
    private String board = RoomView.INITIAL_BOARD;
    private boolean flipped;
    private String selected;
    private List<String> targets = List.of();
    private String lastFrom;
    private String lastTo;
    private String checkedKing;
    private Consumer<String> onSquareClicked = square -> { };

    BoardPanel() {
        setPreferredSize(new Dimension(560, 560));
        setMinimumSize(new Dimension(320, 320));
        setBackground(Theme.BACKGROUND);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                String square = squareAt(event.getX(), event.getY());
                if (square != null) onSquareClicked.accept(square);
            }
        });
    }

    void onSquareClicked(Consumer<String> listener) {
        this.onSquareClicked = listener;
    }

    void show(String board, String lastFrom, String lastTo, boolean kingInCheck, char sideToMove) {
        this.board = board;
        this.lastFrom = lastFrom;
        this.lastTo = lastTo;
        this.checkedKing = kingInCheck ? findKing(sideToMove == 'W' ? 'K' : 'k') : null;
        repaint();
    }

    void setFlipped(boolean flipped) {
        this.flipped = flipped;
        repaint();
    }

    void setSelection(String selected, List<String> targets) {
        this.selected = selected;
        this.targets = targets;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int cell = cellSize();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                paintSquare(g, squareName(row, column), originX() + column * cell, originY() + row * cell, cell, (row + column) % 2 == 1);
            }
        }
        paintCoordinates(g, cell);
    }

    private void paintSquare(Graphics2D g, String square, int x, int y, int cell, boolean dark) {
        g.setColor(dark ? Theme.DARK_SQUARE : Theme.LIGHT_SQUARE);
        g.fillRect(x, y, cell, cell);
        if (square.equals(lastFrom) || square.equals(lastTo)) fill(g, Theme.LAST_MOVE, x, y, cell);
        if (square.equals(selected)) fill(g, Theme.SELECTED, x, y, cell);
        if (square.equals(checkedKing)) fill(g, Theme.CHECK, x, y, cell);
        char piece = RoomView.pieceAt(board, square);
        PiecePainter.paint(g, piece, x, y, cell);
        if (targets.contains(square)) {
            g.setColor(Theme.TARGET);
            int dot = piece == '.' ? cell / 4 : cell - 8;
            if (piece == '.') g.fillOval(x + (cell - dot) / 2, y + (cell - dot) / 2, dot, dot);
            else {
                g.setStroke(new java.awt.BasicStroke(4));
                g.drawOval(x + 4, y + 4, dot, dot);
            }
        }
    }

    private void fill(Graphics2D g, Color color, int x, int y, int cell) {
        g.setColor(color);
        g.fillRect(x, y, cell, cell);
    }

    private void paintCoordinates(Graphics2D g, int cell) {
        g.setFont(Theme.SMALL);
        for (int i = 0; i < 8; i++) {
            String file = squareName(7, i).substring(0, 1);
            String rank = squareName(i, 0).substring(1);
            g.setColor(i % 2 == 0 ? Theme.LIGHT_SQUARE : Theme.DARK_SQUARE);
            g.drawString(file, originX() + i * cell + cell - 10, originY() + 8 * cell - 4);
            g.setColor(i % 2 == 0 ? Theme.DARK_SQUARE : Theme.LIGHT_SQUARE);
            g.drawString(rank, originX() + 3, originY() + i * cell + 13);
        }
    }

    private String squareAt(int x, int y) {
        int cell = cellSize();
        int column = (x - originX()) / cell;
        int row = (y - originY()) / cell;
        if (x < originX() || y < originY() || column > 7 || row > 7) return null;
        return squareName(row, column);
    }

    private String squareName(int row, int column) {
        int file = flipped ? 7 - column : column;
        int rank = flipped ? row : 7 - row;
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    private String findKing(char king) {
        int index = board.indexOf(king);
        if (index < 0) return null;
        return "" + (char) ('a' + index % 8) + (char) ('8' - index / 8);
    }

    private int cellSize() {
        return Math.max(1, Math.min(getWidth(), getHeight()) / 8);
    }

    private int originX() {
        return (getWidth() - cellSize() * 8) / 2;
    }

    private int originY() {
        return (getHeight() - cellSize() * 8) / 2;
    }
}
