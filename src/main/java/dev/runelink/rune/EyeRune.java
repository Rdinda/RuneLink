package dev.runelink.rune;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Olho: lê o baú ao lado e aponta um item de cada tipo que dá para tirar. */
final class EyeRune {
    /** Depósitos de outros mods podem ter milhares de espaços. */
    private static final int MAX_SLOTS = 256;

    private EyeRune() {}

    static Report cast(ServerLevel level, BlockPos pos, Spell spell) {
        spell.clear();
        List<Chest> chests = Chest.beside(level, pos);
        if (chests.size() != 1) {
            return Chest.missing(chests);
        }
        Chest chest = chests.getFirst();
        IItemHandler items = chest.items(level);
        List<Spell.Offer> offers = new ArrayList<>();
        int count = 0;
        for (int slot = 0; slot < Math.min(items.getSlots(), MAX_SLOTS); slot++) {
            ItemStack taken = items.extractItem(slot, 1, true);
            if (taken.isEmpty()) {
                continue;
            }
            count += items.getStackInSlot(slot).getCount();
            if (offers.stream().noneMatch(offer -> ItemStack.isSameItemSameComponents(offer.taken(), taken))) {
                offers.add(new Spell.Offer(slot, taken, taken));
            }
        }
        if (offers.isEmpty()) {
            return Report.of(Report.Mood.WAITING, "eye.empty", chest.name(level));
        }
        spell.offer(chest, offers);
        return Report.of(Report.Mood.WORKING, "eye.sees", count, chest.name(level));
    }
}
