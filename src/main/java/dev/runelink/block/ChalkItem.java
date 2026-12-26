package dev.runelink.block;

import dev.runelink.RuneLink;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** O giz rúnico: cada uso desenha uma linha e gasta um pouco. */
public final class ChalkItem extends Item {
    public ChalkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPlaceContext place = new BlockPlaceContext(context);
        Level level = place.getLevel();
        BlockPos pos = place.getClickedPos();
        Player player = place.getPlayer();
        ChalkLineBlock line = RuneLink.CHALK_LINE.get();
        BlockState state = line.connected(line.defaultBlockState(), level, pos);
        if (!place.canPlace() || !level.getFluidState(pos).isEmpty() || !state.canSurvive(level, pos)) {
            return InteractionResult.FAIL;
        }
        if (!level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) {
            return InteractionResult.FAIL;
        }
        SoundType sound = state.getSoundType(level, pos, player);
        level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.5F, 1.4F);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        if (player != null) {
            place.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(place.getHand()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
