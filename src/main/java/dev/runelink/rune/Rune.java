package dev.runelink.rune;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;

/** As runas que existem. Cada uma lê o feitiço que chegou, faz a sua parte e passa adiante. */
public enum Rune implements StringRepresentable {
    EYE("eye", Family.SENSOR, ParticleTypes.ENCHANT, EyeRune::cast),
    FLAME("flame", Family.ACTION, ParticleTypes.SMALL_FLAME, FlameRune::cast),
    WIND("wind", Family.TRANSPORT, ParticleTypes.CLOUD, WindRune::cast);

    public static final Codec<Rune> CODEC = StringRepresentable.fromEnum(Rune::values);

    private enum Family {
        SENSOR,
        ACTION,
        TRANSPORT
    }

    @FunctionalInterface
    private interface Action {
        Report cast(ServerLevel level, BlockPos pos, Spell spell);
    }

    private final String name;
    private final Family family;
    private final ParticleOptions particle;
    private final Action action;

    Rune(String name, Family family, ParticleOptions particle, Action action) {
        this.name = name;
        this.family = family;
        this.particle = particle;
        this.action = action;
    }

    /** Age uma vez e conta o que fez ou por que parou. */
    public Report cast(ServerLevel level, BlockPos pos, Spell spell) {
        return action.cast(level, pos, spell);
    }

    /** O programa começa em um sensor. */
    public boolean isSensor() {
        return family == Family.SENSOR;
    }

    public boolean isDelivery() {
        return family == Family.TRANSPORT;
    }

    public ParticleOptions particle() {
        return particle;
    }

    /** O nome curto, para listar a ordem do círculo. */
    public Component displayName() {
        return Component.translatable("runelink.rune." + name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
