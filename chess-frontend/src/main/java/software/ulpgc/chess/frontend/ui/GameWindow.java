package software.ulpgc.chess.frontend.ui;

import software.ulpgc.chess.frontend.application.GameSession;
import software.ulpgc.chess.frontend.model.ChatLine;
import software.ulpgc.chess.frontend.model.MoveView;
import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

final class GameWindow implements GameSession.Listener {
    private static final String[] PROMOTION_NAMES = {"Dama", "Torre", "Alfil", "Caballo"};
    private static final String[] PROMOTION_LETTERS = {"Q", "R", "B", "N"};

    private final GameSession session;
    private final JFrame frame;
    private final BoardPanel board = new BoardPanel();
    private final JLabel headline = Theme.label(" ", Theme.HEADING, Theme.TEXT);
    private final JLabel role = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private final JLabel whitePlayer = Theme.label(" ", Theme.BOLD, Theme.TEXT);
    private final JLabel blackPlayer = Theme.label(" ", Theme.BOLD, Theme.TEXT);
    private final JLabel spectators = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final DefaultListModel<String> moves = new DefaultListModel<>();
    private final JList<String> moveList = new JList<>(moves);
    private final JTextArea chat = new JTextArea();
    private final JTextField chatInput = new JTextField();
    private final JButton resignButton = Theme.button("Abandonar");
    private final JLabel connection = Theme.label(" ", Theme.SMALL, Theme.MUTED);

    GameWindow(GameSession session) {
        this.session = session;
        this.frame = new JFrame("Sala " + session.room().code());
    }

    void show() {
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                session.close();
            }
        });
        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));
        content.add(board, BorderLayout.CENTER);
        content.add(sidebar(), BorderLayout.EAST);
        content.add(connection, BorderLayout.SOUTH);
        frame.setContentPane(content);
        frame.setMinimumSize(new Dimension(980, 640));
        frame.setLocationByPlatform(true);

        board.setFlipped(session.side() == Side.BLACK);
        board.onSquareClicked(this::clickSquare);
        session.addListener(this);
        render(session.room());
        frame.setVisible(true);
        session.startLiveUpdates();
    }

    @Override
    public void roomUpdated(RoomView room) {
        SwingUtilities.invokeLater(() -> render(room));
    }

    @Override
    public void connectionChanged(boolean connected) {
        SwingUtilities.invokeLater(() -> {
            connection.setText(connected ? "● Conectado en tiempo real" : "○ Sin conexión con el servidor, reintentando…");
            connection.setForeground(connected ? Theme.ONLINE : Theme.DANGER);
        });
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(360, 0));
        JPanel[] cards = {roomCard(), movesCard(), chatCard()};
        for (JPanel card : cards) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (sidebar.getComponentCount() > 0) sidebar.add(Box.createVerticalStrut(10));
            sidebar.add(card);
        }
        return sidebar;
    }

    private JPanel roomCard() {
        JPanel card = Theme.card(new JPanel(), "Sala " + session.room().code());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        JButton copy = Theme.button("Copiar código");
        copy.addActionListener(event -> Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(session.room().code()), null));
        JButton replay = Theme.button("Reproducir");
        replay.addActionListener(event -> new ReplayDialog(frame, session.room()).show());
        resignButton.setForeground(Theme.DANGER);
        resignButton.addActionListener(event -> resign());
        buttons.add(copy);
        buttons.add(replay);
        buttons.add(resignButton);
        buttons.add(new JLabel());
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JLabel label : new JLabel[]{headline, role, whitePlayer, blackPlayer, spectators}) {
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(label);
        }
        card.add(Box.createVerticalStrut(8));
        card.add(buttons);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel movesCard() {
        JPanel card = Theme.card(new JPanel(new BorderLayout()), "Jugadas");
        moveList.setFont(Theme.MONO);
        JScrollPane scroll = new JScrollPane(moveList);
        scroll.setPreferredSize(new Dimension(300, 150));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel chatCard() {
        JPanel card = Theme.card(new JPanel(new BorderLayout(0, 6)), "Chat de la sala");
        chat.setEditable(false);
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        chat.setFont(Theme.BODY);
        JScrollPane scroll = new JScrollPane(chat);
        scroll.setPreferredSize(new Dimension(300, 150));
        JPanel input = new JPanel(new BorderLayout(6, 0));
        input.setOpaque(false);
        JButton send = Theme.button("Enviar");
        send.addActionListener(event -> sendMessage());
        chatInput.addActionListener(event -> sendMessage());
        input.add(chatInput, BorderLayout.CENTER);
        input.add(send, BorderLayout.EAST);
        card.add(scroll, BorderLayout.CENTER);
        card.add(input, BorderLayout.SOUTH);
        return card;
    }

    private void render(RoomView room) {
        Side me = session.side();
        headline.setText(Texts.headline(room, me));
        headline.setForeground(room.inCheck() ? Theme.DANGER : Theme.TEXT);
        role.setText(Texts.role(me));
        RoomView.Presence presence = room.presence();
        whitePlayer.setText(presenceDot(presence.whiteOnline()) + " Blancas: " + room.whitePlayer());
        blackPlayer.setText(presenceDot(presence.blackOnline()) + " Negras: " + (room.blackPlayer() == null ? "(esperando…)" : room.blackPlayer()));
        spectators.setText(presence.spectators() + " espectador(es) conectados");
        resignButton.setEnabled(me != Side.SPECTATOR && room.isInProgress());

        MoveView last = room.lastMove();
        board.show(room.board(), last == null ? null : last.from(), last == null ? null : last.to(),
                room.inCheck(), "WHITE".equals(room.turn()) ? 'W' : 'B');
        board.setSelection(session.selected(), session.targets());
        renderMoves(room);
        renderChat(room);
    }

    private void renderMoves(RoomView room) {
        moves.clear();
        for (int i = 0; i < room.moves().size(); i += 2) {
            String white = room.moves().get(i).notation();
            String black = i + 1 < room.moves().size() ? room.moves().get(i + 1).notation() : "";
            moves.addElement(String.format("%3d. %-10s %s", i / 2 + 1, white, black));
        }
        if (!moves.isEmpty()) SwingUtilities.invokeLater(() -> moveList.ensureIndexIsVisible(moves.size() - 1));
    }

    private void renderChat(RoomView room) {
        StringBuilder text = new StringBuilder();
        for (ChatLine line : room.chat()) {
            text.append('[').append(Texts.time(line.sentAt())).append("] ").append(line.author()).append(": ").append(line.text()).append('\n');
        }
        chat.setText(text.toString());
        chat.setCaretPosition(chat.getDocument().getLength());
    }

    private void clickSquare(String square) {
        Background.run(frame, () -> session.click(square), result -> {
            if (result == GameSession.ClickResult.NEEDS_PROMOTION) askPromotion();
            render(session.room());
        });
    }

    private void askPromotion() {
        int choice = JOptionPane.showOptionDialog(frame, "¿En qué pieza quieres convertir el peón?", "Promoción",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, PROMOTION_NAMES, PROMOTION_NAMES[0]);
        if (choice < 0) {
            session.cancelSelection();
            render(session.room());
            return;
        }
        Background.run(frame, () -> session.promote(PROMOTION_LETTERS[choice]));
    }

    private void resign() {
        int answer = JOptionPane.showConfirmDialog(frame, "¿Seguro que quieres abandonar la partida?", "Abandonar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) Background.run(frame, session::resign);
    }

    private void sendMessage() {
        String text = chatInput.getText();
        if (text.isBlank()) return;
        chatInput.setText("");
        Background.run(frame, () -> session.say(text));
    }

    private String presenceDot(boolean online) {
        return online ? "●" : "○";
    }
}
