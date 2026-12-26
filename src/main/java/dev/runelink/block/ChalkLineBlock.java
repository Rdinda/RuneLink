package dev.runelink.block;

import com.mojang.serialization.MapCodec;
import dev.runelink.RuneLink;
import dev.runelink.circle.Circle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A linha de giz. As ligações nos quatro lados existem só para a aparência: quem lê o círculo olha quais blocos estão lá,
 * então uma linha posta por comando ou por outro mod vale igual.
 */
public final class ChalkLineBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final MapCodec<ChalkLineBlock> CODEC = simpleCodec(ChalkLineBlock::new);
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 1, 16);

    public ChalkLineBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState().setValue(LIT, false);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(side(direction), false);
        }
        registerDefaultState(state);
    }

    /** Quantos lados da linha estão ligados. */
    public static long links(BlockState state) {
        return Direction.Plane.HORIZONTAL.stream().filter(direction -> state.getValue(side(direction))).count();
    }

    BlockState connected(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(side(direction), Drawing.isDrawing(level.getBlockState(pos.relative(direction))));
        }
        return state;
    }

    private static BooleanProperty side(Direction direction) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
    }

    @Override
    protected MapCodec<ChalkLineBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Drawing.hasFloor(level, pos);
    }

    /** Uma runa entra no lugar da linha, sem apagá-la antes. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().getItem() instanceof RuneItem;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction.getAxis().isHorizontal() && state.getValue(side(direction)) != Drawing.isDrawing(neighbor)) {
            level.scheduleTick(pos, this, 1);
            return state.setValue(side(direction), Drawing.isDrawing(neighbor));
        }
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** As mudanças esperam um tick: assim, uma explosão que apaga várias linhas gera uma leitura por vizinho, não por linha. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, connected(state, level, pos), Block.UPDATE_CLIENTS);
        Circle.refresh(level, pos);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return RuneLink.CHALK.toStack();
    }
}
