package dev.runelink.rune;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** O que a runa conta a quem olha para ela. O texto é traduzido no idioma de cada jogador. */
public record Report(Mood mood, Component text) {
    public static final Report EMPTY = idle(CommonComponents.EMPTY);
    public static final Report STARTING = new Report(Mood.WORKING, Component.translatable("runelink.circle.starting"));

    public enum Mood {
        /** Desligada. */
        IDLE,
        WORKING,
        /** Parada, mas sem nada errado: falta chegar item. */
        WAITING,
        /** Só o jogador resolve. */
        BLOCKED
    }

    public static Report idle(Component text) {
        return new Report(Mood.IDLE, text);
    }

    public static Report blocked(Component text) {
        return new Report(Mood.BLOCKED, text);
    }

    /** Os textos das runas são as chaves {@code runelink.report.*} dos arquivos de idioma. */
    static Report of(Mood mood, String name, Object... details) {
        return new Report(mood, Component.translatable("runelink.report." + name, details));
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("mood", mood.name());
        tag.putString("text", Component.Serializer.toJson(text, registries));
        return tag;
    }

    public static Report load(CompoundTag tag, HolderLookup.Provider registries) {
        for (Mood mood : Mood.values()) {
            if (mood.name().equals(tag.getString("mood"))) {
                Component text = Component.Serializer.fromJson(tag.getString("text"), registries);
                return text == null ? EMPTY : new Report(mood, text);
            }
        }
        return EMPTY;
    }
}
