package software.ulpgc.chess.frontend.ui;

import software.ulpgc.chess.frontend.application.GameSession;
import software.ulpgc.chess.frontend.application.LobbyService;
import software.ulpgc.chess.frontend.model.RoomSummary;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Supplier;

public final class LobbyWindow {
    private static final String[] COLUMNS = {"Código", "Blancas", "Negras", "Estado", "Jugadas", "Creada"};

    private final LobbyService lobby;
    private final String serverUrl;
    private final JFrame frame = new JFrame("Salas de ajedrez");
    private final JTextField nameField = new JTextField(14);
    private final JTextField codeField = new JTextField(8);
    private final JCheckBox privateRoom = new JCheckBox("Sala privada (no aparece en la lista)");
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel statusBar = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private List<RoomSummary> rooms = List.of();

    public LobbyWindow(LobbyService lobby, String serverUrl) {
        this.lobby = lobby;
        this.serverUrl = serverUrl;
    }

    public void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 12, 18));
        content.add(header(), BorderLayout.NORTH);
        content.add(actions(), BorderLayout.WEST);
        content.add(roomList(), BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);
        frame.setContentPane(content);
        frame.setMinimumSize(new Dimension(900, 520));
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
        refreshRooms();
        new Timer(5000, event -> refreshRooms()).start();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("♞  Salas de ajedrez", Theme.TITLE, Theme.TEXT), BorderLayout.WEST);
        JPanel name = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        name.setOpaque(false);
        name.add(Theme.label("Tu nombre:", Theme.BOLD, Theme.TEXT));
        name.add(nameField);
        header.add(name, BorderLayout.EAST);
        return header;
    }

    private JPanel actions() {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JPanel create = Theme.card(new JPanel(new GridLayout(0, 1, 6, 6)), "Crear una sala");
        privateRoom.setOpaque(false);
        JButton createButton = Theme.primaryButton("Crear sala y jugar con blancas");
        createButton.addActionListener(event -> openSession(() -> lobby.create(nameField.getText(), privateRoom.isSelected())));
        create.add(Theme.label("Comparte el código con tu rival.", Theme.BODY, Theme.MUTED));
        create.add(privateRoom);
        create.add(createButton);

        JPanel join = Theme.card(new JPanel(new GridLayout(0, 1, 6, 6)), "Entrar con un código");
        JButton joinButton = Theme.button("Unirme como jugador");
        joinButton.addActionListener(event -> openSession(() -> lobby.enter(codeField.getText(), nameField.getText())));
        JButton watchButton = Theme.button("Ver como espectador");
        watchButton.addActionListener(event -> openSession(() -> lobby.watch(codeField.getText(), nameField.getText())));
        join.add(codeField);
        join.add(joinButton);
        join.add(watchButton);

        column.add(create);
        column.add(Box.createVerticalStrut(14));
        column.add(join);
        column.add(Box.createVerticalGlue());
        column.setPreferredSize(new Dimension(300, 0));
        return column;
    }

    private JPanel roomList() {
        JPanel panel = Theme.card(new JPanel(new BorderLayout(0, 8)), "Salas públicas");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setFont(Theme.BODY);
        table.getSelectionModel().addListSelectionListener(event -> {
            RoomSummary room = selectedRoom();
            if (room != null) codeField.setText(room.code());
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && selectedRoom() != null) {
                    openSession(() -> lobby.enter(selectedRoom().code(), nameField.getText()));
                }
            }
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton history = Theme.button("Ver historial");
        history.addActionListener(event -> showHistory());
        JButton refresh = Theme.button("Actualizar");
        refresh.addActionListener(event -> refreshRooms());
        buttons.add(Theme.label("Doble clic para entrar", Theme.SMALL, Theme.MUTED));
        buttons.add(history);
        buttons.add(refresh);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshRooms() {
        Background.run(frame, lobby::rooms, this::showRooms);
    }

    private void showRooms(List<RoomSummary> rooms) {
        String selected = selectedRoom() == null ? null : selectedRoom().code();
        this.rooms = rooms;
        tableModel.setRowCount(0);
        for (RoomSummary room : rooms) {
            tableModel.addRow(new Object[]{room.code(), room.whitePlayer(), room.blackPlayer() == null ? "—" : room.blackPlayer(),
                    Texts.status(room.status()), room.moveCount(), Texts.dateTime(room.createdAt())});
            if (room.code().equals(selected)) table.setRowSelectionInterval(tableModel.getRowCount() - 1, tableModel.getRowCount() - 1);
        }
        statusBar.setText("Conectado a " + serverUrl + " · " + rooms.size() + " salas públicas");
    }

    private void showHistory() {
        String code = codeField.getText();
        Background.run(frame, () -> lobby.watch(code, null).room(), room -> new ReplayDialog(frame, room).show());
    }

    private void openSession(Supplier<GameSession> action) {
        Background.run(frame, action::get, session -> {
            new GameWindow(session).show();
            refreshRooms();
        });
    }

    private RoomSummary selectedRoom() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rooms.size() ? null : rooms.get(row);
    }
}
