package dev.runelink.block;

import dev.runelink.RuneLink;
import dev.runelink.circle.Circle;
import dev.runelink.rune.Report;
import dev.runelink.rune.Spell;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O que a runa está fazendo, para quem olha. Em cada círculo ligado, uma das runas também é a guardiã: ela roda o programa
 * de todas. Só isso é salvo; o ciclo recomeça ao reabrir o mundo, porque nenhum item fica com as runas.
 */
public final class RuneBlockEntity extends BlockEntity {
    /** Descanso entre dois ciclos. */
    private static final int REST_TICKS = 20;
    private static final int RETRY_TICKS = 20;
    private static final String KEEPER = "keeper";
    private static final String REPORT = "report";

    private Report report = Report.EMPTY;
    private boolean keeper;
    /** Nulo enquanto o desenho não foi lido ou tem uma falha. */
    @Nullable
    private List<BlockPos> program;
    private Spell spell = new Spell();
    private int step;
    private int wait;

    public RuneBlockEntity(BlockPos pos, BlockState state) {
        super(RuneLink.RUNE_ENTITY.get(), pos, state);
    }

    public static RuneBlockEntity at(ServerLevel level, BlockPos pos) {
        return (RuneBlockEntity) level.getBlockEntity(pos);
    }

    public Report report() {
        return report;
    }

    public boolean isKeeper() {
        return keeper;
    }

    /** Assume o círculo; quem chama lê o desenho em seguida. */
    public void keep() {
        keeper = true;
        wait = 0;
        setChanged();
    }

    public void release() {
        stop();
        keeper = false;
        setChanged();
    }

    /** Para sem desligar: o círculo volta sozinho quando o desenho for consertado. */
    public void halt(boolean retry) {
        stop();
        wait = retry ? RETRY_TICKS : Integer.MAX_VALUE;
    }

    /** Começa o programa, ou segue no mesmo ponto se ele não mudou. */
    public void run(List<BlockPos> runes) {
        if (runes.equals(program)) {
            return;
        }
        stop();
        runes.forEach(pos -> {
            Drawing.lightRune(level, pos, false);
            at((ServerLevel) level, pos).show(Report.STARTING);
        });
        program = runes;
        wait = 0;
    }

    private void stop() {
        if (program != null) {
            program.forEach(pos -> Drawing.lightRune(level, pos, false));
        }
        program = null;
        spell = new Spell();
        step = 0;
    }

    void tick(ServerLevel level) {
        if (!keeper || --wait > 0) {
            return;
        }
        if (program == null) {
            Circle.refresh(level, worldPosition);
            return;
        }
        if (step > 0) {
            Drawing.lightRune(level, program.get(step - 1), false);
        }
        if (step == program.size()) {
            step = 0;
            spell = new Spell();
            wait = REST_TICKS;
            return;
        }
        BlockPos pos = program.get(step);
        if (!level.isLoaded(pos)) {
            wait = RETRY_TICKS;
            return;
        }
        if (!(level.getBlockState(pos).getBlock() instanceof RuneBlock block)) {
            // A runa saiu neste instante; o desenho é relido no próximo tick.
            stop();
            return;
        }
        Report result = block.rune().cast(level, pos, spell);
        at(level, pos).show(result);
        Drawing.lightRune(level, pos, true);
        wait = spell.takeTicks();
        step++;
    }

    public void show(Report report) {
        if (report.equals(this.report)) {
            return;
        }
        this.report = report;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(KEEPER, keeper);
        tag.put(REPORT, report.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        keeper = tag.getBoolean(KEEPER);
        report = Report.load(tag.getCompound(REPORT), registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
