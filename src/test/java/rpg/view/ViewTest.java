package rpg.view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
