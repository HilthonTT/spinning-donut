package io.github.hilthontt.donut;

/**
 * Spins the donut in the terminal until the program is stopped.
 */
public final class Main {

    private static final long FRAME_MILLIS = 30;

    private static final String CLEAR_SCREEN = "\u001b[2J";
    private static final String CURSOR_HOME = "\u001b[H";
    private static final String HIDE_CURSOR = "\u001b[?25l";
    private static final String SHOW_CURSOR = "\u001b[?25h";

    private Main() {
    }

    public static void main(final String[] args) throws InterruptedException {
        // When stopped with Ctrl+C, move below the last frame and restore the cursor.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.print("\n" + SHOW_CURSOR);
            System.out.flush();
        }));

        System.out.print(CLEAR_SCREEN + HIDE_CURSOR);

        final Donut donut = new Donut();
        double a = 1.0;
        double b = 1.0;

        while (true) {
            final long start = System.nanoTime();

            // One print call per frame, so the shutdown hook cannot interleave with it.
            System.out.print(CURSOR_HOME + donut.render(a, b));
            System.out.flush();

            // Keep the angles bounded so precision never degrades on long runs.
            a = (a + 0.08) % (2 * Math.PI);
            b = (b + 0.03) % (2 * Math.PI);

            final long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
            final long sleep = FRAME_MILLIS - elapsedMillis;
            if (sleep > 0) {
                Thread.sleep(sleep);
            }
        }
    }
}
