package dev.runelink.rune;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;

/**
 * O que passa de runa em runa durante um ciclo. É só um plano: os itens continuam no baú até o Vento trocar a origem pelo
 * destino em um único tick. Assim, interromper o círculo em qualquer ponto não perde nem duplica nada.
 */
public final class Spell {
    private static final int STEP_TICKS = 8;

    /**
     * @param slot   de onde sai, no baú de origem
     * @param taken  o que sai
     * @param result o que chega
     */
    record Offer(int slot, ItemStack taken, ItemStack result) {}

    @Nullable
    private Chest source;
    private List<Offer> offers = List.of();
    private int ticks = STEP_TICKS;

    void offer(Chest source, List<Offer> offers) {
        this.source = source;
        this.offers = List.copyOf(offers);
    }

    void clear() {
        offers = List.of();
    }

    Chest source() {
        return source;
    }

    List<Offer> offers() {
        return offers;
    }

    /** Faz a runa atual demorar mais do que o normal. */
    void take(int ticks) {
        this.ticks = Math.max(STEP_TICKS, ticks);
    }

    public int takeTicks() {
        int taken = ticks;
        ticks = STEP_TICKS;
        return taken;
    }
}
