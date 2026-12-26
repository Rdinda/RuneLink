package dev.runelink.rune;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Um bloco que guarda itens, encostado em uma runa. Pode ser de qualquer mod.
 *
 * @param side o lado do bloco voltado para a runa
 */
record Chest(BlockPos pos, Direction side) {
    static List<Chest> beside(ServerLevel level, BlockPos rune) {
        List<Chest> chests = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Chest chest = new Chest(rune.relative(direction), direction.getOpposite());
            if (chest.items(level) != null) {
                chests.add(chest);
            }
        }
        return chests;
    }

    /** O motivo de não haver exatamente um baú, que é o que a runa precisa. */
    static Report missing(List<Chest> chests) {
        return Report.of(Report.Mood.BLOCKED, chests.isEmpty() ? "no_chest" : "many_chests");
    }

    /** Nulo se o bloco não existe mais ou está longe demais. */
    @Nullable
    IItemHandler items(ServerLevel level) {
        return level.isLoaded(pos) ? level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side) : null;
    }

    Component name(ServerLevel level) {
        return level.getBlockState(pos).getBlock().getName();
    }
}
