package dev.runelink.circle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * O resultado de seguir um desenho a partir de uma célula. Um círculo fechado é um anel: todas as células ligadas têm
 * exatamente dois vizinhos, na mesma altura, e há algo dentro.
 *
 * @param cells as células ligadas, da mais próxima do início à mais distante
 * @param ring  o anel no sentido horário, visto de cima, a partir do início; vazio se houver falha
 * @param fault a falha mais próxima do início, ou nulo se o círculo está fechado
 * @param at    onde está a falha
 */
public record Tracing(Set<BlockPos> cells, List<BlockPos> ring, @Nullable Fault fault, BlockPos at) {
    public static final int MAX_CELLS = 128;
    /** O menor anel com algo dentro tem 3 por 3. */
    private static final int MIN_CELLS = 8;
    /** Em um anel de tamanho permitido, nenhuma célula fica mais longe do que isto de outra. */
    private static final int MAX_DISTANCE = MAX_CELLS / 2;

    public enum Cell {
        EMPTY,
        DRAWN,
        UNLOADED
    }

    public static Tracing follow(Function<BlockPos, Cell> drawing, BlockPos start) {
        Map<BlockPos, Integer> distances = new LinkedHashMap<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        distances.put(start, 0);
        queue.add(start);
        Fault fault = null;
        BlockPos at = start;
        BlockPos unloaded = null;
        boolean cut = false;
        while (!queue.isEmpty()) {
            BlockPos cell = queue.remove();
            int distance = distances.get(cell);
            int links = 0;
            boolean known = true;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos neighbor = cell.relative(direction);
                switch (drawing.apply(neighbor)) {
                    case EMPTY -> {}
                    case UNLOADED -> {
                        known = false;
                        unloaded = neighbor;
                    }
                    case DRAWN -> {
                        links++;
                        if (distances.containsKey(neighbor)) {
                            continue;
                        }
                        if (distance == MAX_DISTANCE) {
                            cut = true;
                        } else {
                            distances.put(neighbor, distance + 1);
                            queue.add(neighbor);
                        }
                    }
                }
            }
            if (fault == null && (links > 2 || links < 2 && known)) {
                fault = links > 2 ? Fault.BRANCH : Fault.OPEN;
                at = cell;
            }
        }
        Set<BlockPos> cells = Collections.unmodifiableSet(distances.keySet());
        if (fault == null && unloaded != null) {
            fault = Fault.UNLOADED;
            at = unloaded;
        } else if (fault == null && (cut || cells.size() > MAX_CELLS)) {
            fault = Fault.TOO_LONG;
        } else if (fault == null && cells.size() < MIN_CELLS) {
            fault = Fault.TOO_SMALL;
        }
        return new Tracing(cells, fault == null ? clockwise(cells, start) : List.of(), fault, at);
    }

    private static List<BlockPos> clockwise(Set<BlockPos> cells, BlockPos start) {
        List<BlockPos> ring = new ArrayList<>(cells.size());
        BlockPos previous = null;
        BlockPos cell = start;
        do {
            ring.add(cell);
            BlockPos next = null;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos neighbor = cell.relative(direction);
                if (cells.contains(neighbor) && !neighbor.equals(previous)) {
                    next = neighbor;
                    break;
                }
            }
            previous = cell;
            cell = next;
        } while (!start.equals(cell));

        // Área com sinal: positiva no sentido horário, porque o Z do jogo cresce para o sul.
        long area = 0;
        for (int i = 0; i < ring.size(); i++) {
            BlockPos from = ring.get(i).subtract(start);
            BlockPos to = ring.get((i + 1) % ring.size()).subtract(start);
            area += (long) from.getX() * to.getZ() - (long) to.getX() * from.getZ();
        }
        if (area < 0) {
            Collections.reverse(ring.subList(1, ring.size()));
        }
        return List.copyOf(ring);
    }
}
