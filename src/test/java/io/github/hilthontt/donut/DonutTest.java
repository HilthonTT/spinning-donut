package io.github.hilthontt.donut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DonutTest {

    @Test
    void frameHasScreenDimensionsAndNoTrailingNewline() {
        String frame = new Donut().render(1.0, 1.0).toString();
        String[] lines = frame.split("\n", -1);

        assertEquals(Donut.SCREEN_HEIGHT, lines.length);
        for (String line : lines) {
            assertEquals(Donut.SCREEN_WIDTH, line.length());
        }
    }

    @Test
    void frameUsesOnlyBlanksAndLuminanceCharacters() {
        String frame = new Donut().render(0.4, 2.1).toString();

        frame.chars()
                .filter(c -> c != '\n' && c != ' ')
                .forEach(c -> assertTrue(Donut.LUMINANCE.indexOf(c) >= 0, "unexpected character: " + (char) c));
    }

    @Test
    void donutIsDrawnAndFitsInsideTheScreen() {
        Donut donut = new Donut();
        // Sweep a full turn of both angles; the torus must never touch the border,
        // otherwise it would be clipped.
        for (double angle = 0; angle < 2 * Math.PI; angle += 0.3) {
            String[] lines = donut.render(angle, angle * 1.7).toString().split("\n", -1);

            assertTrue(lines[0].isBlank(), "top row drawn at angle " + angle);
            assertTrue(lines[lines.length - 1].isBlank(), "bottom row drawn at angle " + angle);
            for (String line : lines) {
                assertEquals(' ', line.charAt(0), "left column drawn at angle " + angle);
                assertEquals(' ', line.charAt(line.length() - 1), "right column drawn at angle " + angle);
            }
            assertTrue(String.join("", lines).contains("@"), "brightest shade missing at angle " + angle);
        }
    }
}
