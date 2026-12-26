package dev.runelink.rune;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;

/** Chama: funde o primeiro item que tem receita de fornalha, no tempo da fornalha. Enquanto não há mana, não gasta nada. */
final class FlameRune {
    private FlameRune() {}

    static Report cast(ServerLevel level, BlockPos pos, Spell spell) {
        if (spell.offers().isEmpty()) {
            return Report.of(Report.Mood.WAITING, "nothing_arrived");
        }
        for (Spell.Offer offer : spell.offers()) {
            SingleRecipeInput input = new SingleRecipeInput(offer.result());
            Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
            ItemStack smelted = recipe.map(found -> found.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
            if (!smelted.isEmpty()) {
                spell.offer(spell.source(), List.of(new Spell.Offer(offer.slot(), offer.taken(), smelted)));
                spell.take(recipe.get().value().getCookingTime());
                level.playSound(null, pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1, 1);
                return Report.of(Report.Mood.WORKING, "flame.smelting", offer.result().getHoverName(), smelted.getHoverName());
            }
        }
        spell.clear();
        return Report.of(Report.Mood.BLOCKED, "flame.no_recipe");
    }
}
