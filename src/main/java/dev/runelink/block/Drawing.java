package dev.runelink.block;

import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** O que linhas e runas têm em comum: as duas fazem parte do desenho e ficam sobre um piso firme. */
public final class Drawing {
    /** Avisa os clientes sem acordar os vizinhos: o brilho não muda o desenho. */
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Drawing() {}

    public static boolean isDrawing(BlockState state) {
        return state.getBlock() instanceof ChalkLineBlock || state.getBlock() instanceof RuneBlock;
    }

    static boolean hasFloor(LevelReader level, BlockPos pos) {
        BlockPos floor = pos.below();
        return level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    /** Acende ou apaga as linhas. As runas acendem uma a uma, quando agem. */
    public static void light(Level level, Collection<BlockPos> cells, boolean lit) {
        for (BlockPos pos : cells) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChalkLineBlock && state.getValue(ChalkLineBlock.LIT) != lit) {
                level.setBlock(pos, state.setValue(ChalkLineBlock.LIT, lit), QUIET);
            }
        }
    }

    public static void lightRune(Level level, BlockPos pos, boolean lit) {
        BlockState state = level.isLoaded(pos) ? level.getBlockState(pos) : null;
        if (state != null && state.getBlock() instanceof RuneBlock && state.getValue(RuneBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(RuneBlock.LIT, lit), QUIET);
        }
    }
}
