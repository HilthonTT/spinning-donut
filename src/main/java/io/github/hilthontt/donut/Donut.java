package io.github.hilthontt.donut;

import java.util.Arrays;

/**
 * Renders frames of a spinning ASCII torus.
 *
 * Based on Andy Sloane's "Donut math: how donut.c works":
 * https://www.a1k0n.net/2011/07/20/donut-math.html
 */
public final class Donut {

    private static final double THETA_SPACING = 0.07;
    private static final double PHI_SPACING = 0.02;

    /**
     * Radius of the tube.
     */
    private static final double R1 = 1;
    /**
     * Distance from the torus centre to the centre of the tube.
     */
    private static final double R2 = 2;
    /**
     * Distance from the viewer to the torus.
     */
    private static final double K2 = 5;

    /**
     * Terminal cells are roughly twice as tall as they are wide, so use twice
     * as many columns.
     */
    public static final int SCREEN_HEIGHT = 35;
    public static final int SCREEN_WIDTH = SCREEN_HEIGHT * 2;
    private static final double CHAR_ASPECT = 2.0;

    /**
     * Projection scale chosen so the torus fills about 3/4 of the screen
     * height.
     */
    private static final double K1 = SCREEN_HEIGHT * K2 * 3 / (8 * (R1 + R2));

    static final String LUMINANCE = ".,-~:;=!*#$@";

    private final char[][] output = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
    private final double[][] zBuffer = new double[SCREEN_HEIGHT][SCREEN_WIDTH];
    private final StringBuilder frame = new StringBuilder(SCREEN_HEIGHT * (SCREEN_WIDTH + 1));

    /**
     * Renders one frame with rotation {@code a} about the x-axis and {@code b}
     * about the z-axis.
     *
     * @return {@link #SCREEN_HEIGHT} lines of {@link #SCREEN_WIDTH} characters,
     *         separated by {@code '\n'}, with no newline after the last line so
     *         the frame fits in exactly {@link #SCREEN_HEIGHT} terminal rows.
     *         The returned buffer is reused by the next call.
     */
    public CharSequence render(final double a, final double b) {
        final double cosA = Math.cos(a);
        final double sinA = Math.sin(a);
        final double cosB = Math.cos(b);
        final double sinB = Math.sin(b);

        for (int row = 0; row < SCREEN_HEIGHT; row++) {
            Arrays.fill(output[row], ' ');
            Arrays.fill(zBuffer[row], 0);
        }

        for (double theta = 0; theta < 2 * Math.PI; theta += THETA_SPACING) {
            final double cosTheta = Math.cos(theta);
            final double sinTheta = Math.sin(theta);

            // Point on the circle that is swept around the y-axis to form the torus.
            final double circleX = R2 + R1 * cosTheta;
            final double circleY = R1 * sinTheta;

            for (double phi = 0; phi < 2 * Math.PI; phi += PHI_SPACING) {
                final double cosPhi = Math.cos(phi);
                final double sinPhi = Math.sin(phi);

                // Surface normal · light direction (0, 1, -1); only lit surfaces are drawn.
                final double luminance = cosPhi * cosTheta * sinB
                        - cosA * cosTheta * sinPhi
                        - sinA * sinTheta
                        + cosB * (cosA * sinTheta - cosTheta * sinA * sinPhi);
                if (luminance <= 0) {
                    continue;
                }

                final double x = circleX * (cosB * cosPhi + sinA * sinB * sinPhi) - circleY * cosA * sinB;
                final double y = circleX * (sinB * cosPhi - sinA * cosB * sinPhi) + circleY * cosA * cosB;
                final double z = K2 + cosA * circleX * sinPhi + circleY * sinA;
                final double ooz = 1 / z;

                // Math.floor (not an int cast) so points just left/above the screen are not
                // truncated toward zero onto column/row 0.
                final int column = (int) Math.floor(SCREEN_WIDTH / 2.0 + CHAR_ASPECT * K1 * ooz * x);
                final int row = (int) Math.floor(SCREEN_HEIGHT / 2.0 - K1 * ooz * y);

                if (column < 0 || column >= SCREEN_WIDTH || row < 0 || row >= SCREEN_HEIGHT) {
                    continue;
                }

                if (ooz > zBuffer[row][column]) {
                    zBuffer[row][column] = ooz;
                    // luminance is at most sqrt(2), so * 8 maps it to 0..11.
                    final int index = Math.min((int) (luminance * 8), LUMINANCE.length() - 1);
                    output[row][column] = LUMINANCE.charAt(index);
                }
            }
        }

        frame.setLength(0);
        for (int row = 0; row < SCREEN_HEIGHT; row++) {
            if (row > 0) {
                frame.append('\n');
            }
            frame.append(output[row]);
        }
        return frame;
    }
}
