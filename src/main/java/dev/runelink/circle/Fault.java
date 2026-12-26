package dev.runelink.circle;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Por que um desenho não é um programa. Os textos são as chaves {@code runelink.circle.*} dos arquivos de idioma. */
public enum Fault {
    /** Uma ponta solta: a célula tem menos de dois vizinhos. */
    OPEN,
    /** Uma célula com mais de dois vizinhos. */
    BRANCH,
    /** Um quadrado cheio, sem nada dentro. */
    TOO_SMALL,
    TOO_LONG,
    /** Parte do desenho está em chunks que o jogo não carregou. */
    UNLOADED,
    TOO_MANY_RUNES,
    NO_SENSOR,
    /** Sem uma runa de entrega, o círculo trabalharia à toa. */
    NO_DELIVERY;

    public Component at(BlockPos pos) {
        return Component.translatable("runelink.circle." + name().toLowerCase(Locale.ROOT), pos.getX(), pos.getY(), pos.getZ());
    }
}
