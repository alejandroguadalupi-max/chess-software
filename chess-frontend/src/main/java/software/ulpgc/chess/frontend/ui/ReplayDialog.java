package software.ulpgc.chess.frontend.ui;

import software.ulpgc.chess.frontend.model.MoveView;
import software.ulpgc.chess.frontend.model.RoomView;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

final class ReplayDialog {
    private final RoomView room;
    private final JDialog dialog;
    private final BoardPanel board = new BoardPanel();
    private final JSlider slider;
    private final JLabel caption = Theme.label(" ", Theme.HEADING, Theme.TEXT);

    ReplayDialog(JFrame owner, RoomView room) {
        this.room = room;
        this.dialog = new JDialog(owner, "Historial de la sala " + room.code(), false);
        this.slider = new JSlider(0, room.moves().size(), room.moves().size());
    }

    void show() {
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        content.add(caption, BorderLayout.NORTH);
        content.add(board, BorderLayout.CENTER);
        content.add(controls(), BorderLayout.SOUTH);
        slider.addChangeListener(event -> showStep(slider.getValue()));
        dialog.setContentPane(content);
        dialog.setMinimumSize(new Dimension(560, 680));
        dialog.setLocationRelativeTo(dialog.getOwner());
        showStep(slider.getValue());
        dialog.setVisible(true);
    }

    private JPanel controls() {
        JPanel controls = new JPanel(new BorderLayout(0, 6));
        controls.setOpaque(false);
        slider.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.setOpaque(false);
        buttons.add(step("⏮ Inicio", () -> 0));
        buttons.add(step("◀ Anterior", () -> slider.getValue() - 1));
        buttons.add(step("Siguiente ▶", () -> slider.getValue() + 1));
        buttons.add(step("Final ⏭", slider::getMaximum));
        controls.add(slider, BorderLayout.NORTH);
        controls.add(buttons, BorderLayout.SOUTH);
        return controls;
    }

    private JButton step(String text, java.util.function.IntSupplier target) {
        JButton button = Theme.button(text);
        button.addActionListener(event -> slider.setValue(Math.max(0, Math.min(slider.getMaximum(), target.getAsInt()))));
        return button;
    }

    private void showStep(int step) {
        if (step == 0) {
            caption.setText("Posición inicial · " + room.moves().size() + " jugadas registradas");
            board.show(RoomView.INITIAL_BOARD, null, null, false, 'W');
            return;
        }
        MoveView move = room.moves().get(step - 1);
        caption.setText("Jugada " + move.number() + " · " + move.player() + " (" + Texts.color(move.color()) + "): "
                + move.notation() + " · " + Texts.time(move.playedAt()));
        board.show(move.boardAfter(), move.from(), move.to(), false, 'W');
    }
}
