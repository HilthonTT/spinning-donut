package io.github.hilthontt.donut;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Spins the donut in the terminal until the program is stopped.
 */
public final class Main {

    private static final long FRAME_MILLIS = 30;

    private static final String CLEAR_SCREEN = "\u001b[2J";
    private static final String CURSOR_HOME = "\u001b[H";
    private static final String HIDE_CURSOR = "\u001b[?25l";
    private static final String SHOW_CURSOR = "\u001b[?25h";

    private final Donut donut = new Donut();
    private double a = 1.0;
    private double b = 1.0;

    private Main() {
    }

    public static void main(final String[] args) throws InterruptedException, ExecutionException {
        // When stopped with Ctrl+C, move below the last frame and restore the cursor.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.print("\n" + SHOW_CURSOR);
            System.out.flush();
        }));

        System.out.print(CLEAR_SCREEN + HIDE_CURSOR);

        final Main main = new Main();
        final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            // Runs until the program is stopped; get() only returns by throwing,
            // which surfaces any exception thrown while drawing a frame.
            scheduler.scheduleAtFixedRate(main::drawFrame, 0, FRAME_MILLIS, TimeUnit.MILLISECONDS).get();
        } finally {
            scheduler.shutdownNow();
        }
    }

    private void drawFrame() {
        // One print call per frame, so the shutdown hook cannot interleave with it.
        System.out.print(CURSOR_HOME + donut.render(a, b));
        System.out.flush();

        // Keep the angles bounded so precision never degrades on long runs.
        a = (a + 0.08) % (2 * Math.PI);
        b = (b + 0.03) % (2 * Math.PI);
    }
}
