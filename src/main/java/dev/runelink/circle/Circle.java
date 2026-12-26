package dev.runelink.circle;

import dev.runelink.block.Drawing;
import dev.runelink.block.RuneBlock;
import dev.runelink.block.RuneBlockEntity;
import dev.runelink.rune.Report;
import dev.runelink.rune.Rune;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Um desenho lido do mundo. Os blocos são a única fonte: nada do círculo é guardado à parte, só a runa que o mantém
 * ligado, em {@link RuneBlockEntity}.
 *
 * @param runes as runas do desenho; no sentido horário se o círculo está fechado
 */
public record Circle(Tracing tracing, List<BlockPos> runes, @Nullable Fault fault) {
    public static final int MAX_RUNES = 16;

    public static Circle read(ServerLevel level, BlockPos start) {
        Tracing tracing = Tracing.follow(pos -> !level.isLoaded(pos) ? Tracing.Cell.UNLOADED
                : Drawing.isDrawing(level.getBlockState(pos)) ? Tracing.Cell.DRAWN : Tracing.Cell.EMPTY, start);
        Stream<BlockPos> cells = tracing.fault() == null ? tracing.ring().stream() : tracing.cells().stream();
        List<BlockPos> runes = cells.filter(pos -> runeAt(level, pos) != null).toList();
        Fault fault = tracing.fault();
        if (fault == null) {
            fault = runes.size() > MAX_RUNES ? Fault.TOO_MANY_RUNES
                    : runes.stream().noneMatch(pos -> runeAt(level, pos).isSensor()) ? Fault.NO_SENSOR
                    : runes.stream().noneMatch(pos -> runeAt(level, pos).isDelivery()) ? Fault.NO_DELIVERY : null;
        }
        return new Circle(tracing, runes, fault);
    }

    /** Lê de novo um desenho que mudou, mostra o resultado nas runas e acerta o brilho e o programa em execução. */
    public static void refresh(ServerLevel level, BlockPos start) {
        Circle circle = read(level, start);
        List<RuneBlockEntity> runes = circle.runes.stream().map(pos -> RuneBlockEntity.at(level, pos)).toList();
        // Dois círculos ligados podem virar um só: quem fica é a runa mais próxima da mudança.
        List<RuneBlockEntity> keepers = runes.stream().filter(RuneBlockEntity::isKeeper).toList();
        keepers.stream().skip(1).forEach(RuneBlockEntity::release);

        boolean running = circle.fault == null && !keepers.isEmpty();
        Drawing.light(level, circle.tracing.cells(), running);
        if (!running) {
            // A guardiã pode ter sido quebrada com outra runa acesa.
            circle.runes.forEach(pos -> Drawing.lightRune(level, pos, false));
        }
        if (circle.fault != null) {
            Report problem = Report.blocked(circle.problem());
            runes.forEach(rune -> rune.show(problem));
            keepers.stream().limit(1).forEach(keeper -> keeper.halt(circle.fault == Fault.UNLOADED));
        } else if (keepers.isEmpty()) {
            for (RuneBlockEntity rune : runes) {
                rune.show(Report.idle(Component.translatable("runelink.circle.ready", circle.describe(level, rune.getBlockPos()))));
            }
        } else {
            keepers.getFirst().run(circle.program(level, keepers.getFirst().getBlockPos()));
        }
    }

    /** Liga ou desliga o círculo da runa tocada e devolve o que contar ao jogador. */
    public static Component toggle(ServerLevel level, BlockPos touched) {
        Circle circle = read(level, touched);
        List<RuneBlockEntity> keepers = circle.runes.stream().map(pos -> RuneBlockEntity.at(level, pos)).filter(RuneBlockEntity::isKeeper).toList();
        if (!keepers.isEmpty()) {
            keepers.forEach(RuneBlockEntity::release);
            refresh(level, touched);
            play(level, touched, SoundEvents.BEACON_DEACTIVATE);
            return Component.translatable("runelink.circle.off");
        }
        if (circle.fault != null) {
            refresh(level, touched);
            return circle.problem();
        }
        RuneBlockEntity.at(level, touched).keep();
        refresh(level, touched);
        play(level, touched, SoundEvents.BEACON_ACTIVATE);
        return Component.translatable("runelink.circle.on", circle.describe(level, touched));
    }

    /** As runas na ordem em que agem: a partir do primeiro sensor, contando da runa dada no sentido horário. */
    public List<BlockPos> program(ServerLevel level, BlockPos from) {
        List<BlockPos> order = rotate(runes, runes.indexOf(from));
        for (int i = 0; i < order.size(); i++) {
            if (runeAt(level, order.get(i)).isSensor()) {
                return rotate(order, i);
            }
        }
        throw new IllegalStateException("The circle has no sensor");
    }

    private Component problem() {
        return fault.at(tracing.at());
    }

    private Component describe(ServerLevel level, BlockPos from) {
        return ComponentUtils.formatList(program(level, from), Component.literal(" → "), pos -> runeAt(level, pos).displayName());
    }

    private static List<BlockPos> rotate(List<BlockPos> runes, int first) {
        return Stream.concat(runes.stream().skip(first), runes.stream().limit(first)).toList();
    }

    private static Rune runeAt(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof RuneBlock block ? block.rune() : null;
    }

    private static void play(ServerLevel level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.5F, 1.5F);
    }
}
