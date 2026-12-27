package rpg.view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class ViewTest {
    @Test
    void everyNeighbourhoodHasAPicture() {
        for (int mask = 0; mask < 256; mask++) {
            int neighbours = mask;
            assertNotNull(Edges.picture(1, 1, (column, row) -> {
                int index = row * 3 + column;
                return index == 4 || (neighbours >> (index > 4 ? index - 1 : index) & 1) == 1;
            }), "neighbours " + mask);
        }
    }

    @Test
    void theMiddleOfAnAreaHasNoBorder() {
        assertArrayEquals(new int[] {1, 1}, Edges.picture(5, 5, (column, row) -> true));
    }

    @Test
    void linesAreNotWiderThanAllowed() {
        for (String line : Text.wrap("Something came out of the old mine and carried the flame away.", 100)) {
            assertTrue(Text.width(line) <= 100, line);
        }
    }

    @Test
    void theWidthsOfTheLettersFitTheirPictures() {
        BufferedImage font = Images.get("ui/font");
        for (char c = '!'; c < 127; c++) {
            int first = 8;
            int last = -1;
            for (int i = 0; i < 64; i++) {
                if (font.getRGB(Text.cellX(c) + i % 8, Text.cellY(c) + i / 8) >>> 24 == 0) continue;
                first = Math.min(first, i % 8);
                last = Math.max(last, i % 8);
            }
            assertEquals(Math.max(0, last - first + 1), Text.width(String.valueOf(c)), "width of " + c);
            if (last >= 0) assertEquals(first, Text.left(c), "beginning of " + c);
        }
    }

    @Test
    void aTintedPictureKeepsItsShape() {
        BufferedImage picture = Images.get("actors/slime");
        BufferedImage white = Images.white(picture);
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                int alpha = picture.getRGB(x, y) >>> 24;
                assertEquals(alpha == 0 ? 0 : alpha << 24 | 0xFFFFFF, white.getRGB(x, y));
            }
        }
    }
}
