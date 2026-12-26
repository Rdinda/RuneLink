package dev.runelink.rune;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Vento: tira o item da origem e o entrega no baú ao lado, já transformado. É a única runa que mexe nos baús. */
final class WindRune {
    private static final int MAX_TRAIL = 32;

    private WindRune() {}

    static Report cast(ServerLevel level, BlockPos pos, Spell spell) {
        List<Chest> chests = Chest.beside(level, pos);
        if (chests.size() != 1) {
            return Chest.missing(chests);
        }
        if (spell.offers().isEmpty()) {
            return Report.of(Report.Mood.WAITING, "nothing_arrived");
        }
        Chest chest = chests.getFirst();
        Chest origin = spell.source();
        IItemHandler source = origin.items(level);
        IItemHandler target = chest.items(level);
        boolean gone = true;
        for (Spell.Offer offer : spell.offers()) {
            // O baú pode ter mudado desde que o Olho o leu.
            if (source == null || !ItemStack.matches(source.extractItem(offer.slot(), 1, true), offer.taken())) {
                continue;
            }
            if (chest.pos().equals(origin.pos()) && ItemStack.isSameItemSameComponents(offer.taken(), offer.result())) {
                return Report.of(Report.Mood.BLOCKED, "wind.same_chest");
            }
            gone = false;
            if (ItemHandlerHelper.insertItemStacked(target, offer.result().copy(), true).isEmpty()) {
                source.extractItem(offer.slot(), 1, false);
                ItemStack left = ItemHandlerHelper.insertItemStacked(target, offer.result().copy(), false);
                // Só um baú que aceita na simulação e recusa depois deixa sobra.
                Block.popResource(level, pos, left);
                spell.clear();
                blow(level, origin.pos(), chest.pos());
                return Report.of(Report.Mood.WORKING, "wind.delivered", offer.result().getHoverName(), chest.name(level));
            }
        }
        return gone ? Report.of(Report.Mood.WAITING, "wind.gone") : Report.of(Report.Mood.BLOCKED, "wind.full", chest.name(level));
    }

    private static void blow(ServerLevel level, BlockPos from, BlockPos to) {
        Vec3 start = from.getCenter().add(0, 0.6, 0);
        Vec3 path = to.getCenter().add(0, 0.6, 0).subtract(start);
        int steps = Math.min(MAX_TRAIL, (int) Math.ceil(path.length() * 2));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = start.add(path.scale((double) i / Math.max(1, steps)));
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0);
        }
        level.playSound(null, to, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 0.8F);
    }
}
