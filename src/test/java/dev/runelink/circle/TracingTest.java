package dev.runelink.circle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

/** Os mapas são vistos de cima, com o norte no alto: {@code #} é desenho e {@code ?}, chunk não carregado. */
class TracingTest {
    @Test
    void followsAClosedCircleClockwise() {
        Tracing tracing = follow(1, 0, "###", "#.#", "###");
        assertNull(tracing.fault());
        assertEquals(List.of(cell(1, 0), cell(2, 0), cell(2, 1), cell(2, 2), cell(1, 2), cell(0, 2), cell(0, 1), cell(0, 0)), tracing.ring());
    }

    @Test
    void goesClockwiseFromAnyCell() {
        String[] map = {".####", "##..#", "#..##", "####."};
        for (int z = 0; z < map.length; z++) {
            for (int x = 0; x < map[z].length(); x++) {
                if (map[z].charAt(x) == '#') {
                    List<BlockPos> ring = follow(x, z, map).ring();
                    assertEquals(14, ring.size());
                    assertEquals(cell(x, z), ring.getFirst());
                    assertEquals(ring.get((ring.indexOf(cell(2, 0)) + 1) % ring.size()), cell(3, 0));
                }
            }
        }
    }

    @Test
    void pointsToTheLooseEnd() {
        Tracing tracing = follow(0, 0, "###", "#.#", "##.");
        assertEquals(Fault.OPEN, tracing.fault());
        assertTrue(List.of(cell(2, 1), cell(1, 2)).contains(tracing.at()));
        assertTrue(tracing.ring().isEmpty());
        assertEquals(7, tracing.cells().size());
    }

    @Test
    void pointsToTheBranch() {
        Tracing tracing = follow(0, 0, "####", "#.#.", "###.");
        assertEquals(Fault.BRANCH, tracing.fault());
        assertEquals(cell(2, 0), tracing.at());
    }

    @Test
    void rejectsLoneAndFilledDrawings() {
        assertEquals(Fault.OPEN, follow(0, 0, "#").fault());
        assertEquals(Fault.TOO_SMALL, follow(0, 0, "##", "##").fault());
    }

    @Test
    void limitsTheSize() {
        // 33 por 33 tem 128 células; 33 por 34 tem 130.
        assertEquals(Tracing.MAX_CELLS, follow(5, 0, rectangle(33, 33)).ring().size());
        assertEquals(Fault.TOO_LONG, follow(5, 0, rectangle(33, 34)).fault());
    }

    @Test
    void doesNotGuessUnloadedChunks() {
        Tracing tracing = follow(0, 0, "##?", "#.?", "##?");
        assertEquals(Fault.UNLOADED, tracing.fault());
    }

    private static String[] rectangle(int width, int length) {
        String[] map = new String[length];
        for (int z = 0; z < length; z++) {
            map[z] = z == 0 || z == length - 1 ? "#".repeat(width) : "#" + ".".repeat(width - 2) + "#";
        }
        return map;
    }

    private static Tracing follow(int x, int z, String... map) {
        return Tracing.follow(pos -> {
            boolean inside = pos.getZ() >= 0 && pos.getZ() < map.length && pos.getX() >= 0 && pos.getX() < map[pos.getZ()].length();
            return switch (inside ? map[pos.getZ()].charAt(pos.getX()) : '.') {
                case '#' -> Tracing.Cell.DRAWN;
                case '?' -> Tracing.Cell.UNLOADED;
                default -> Tracing.Cell.EMPTY;
            };
        }, cell(x, z));
    }

    private static BlockPos cell(int x, int z) {
        return new BlockPos(x, 0, z);
    }
}
