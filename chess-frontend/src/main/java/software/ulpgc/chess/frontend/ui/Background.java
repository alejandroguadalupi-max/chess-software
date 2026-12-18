package software.ulpgc.chess.frontend.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class Background {
    private Background() {
    }

    static <T> void run(Component parent, Supplier<T> task, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return task.get();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException failure) {
                    showError(parent, failure.getCause());
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    static void run(Component parent, Runnable task) {
        run(parent, () -> {
            task.run();
            return null;
        }, ignored -> { });
    }

    static void showError(Component parent, Throwable error) {
        String message = error.getMessage() == null ? "Se produjo un error inesperado." : error.getMessage();
        JOptionPane.showMessageDialog(parent, message, "No se pudo completar la acción", JOptionPane.WARNING_MESSAGE);
    }
}
