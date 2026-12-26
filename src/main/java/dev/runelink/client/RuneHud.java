package dev.runelink.client;

import dev.runelink.RuneLink;
import dev.runelink.block.ChalkLineBlock;
import dev.runelink.block.RuneBlockEntity;
import dev.runelink.rune.Report;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Ao olhar para uma runa, mostra embaixo da mira o que ela está fazendo ou por que parou. */
@EventBusSubscriber(modid = RuneLink.MOD_ID, value = Dist.CLIENT)
public final class RuneHud {
    private static final int WIDTH = 200;
    private static final int MARGIN = 4;
    private static final int BELOW_CROSSHAIR = 14;
    private static final int BACKGROUND = 0xA0101018;
    private static final int TITLE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF7A6B;

    private RuneHud() {}

    @SubscribeEvent
    static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, RuneLink.id("report"), RuneHud::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.level == null
                || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockState state = minecraft.level.getBlockState(hit.getBlockPos());
        if (minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof RuneBlockEntity rune) {
            draw(graphics, minecraft, state.getBlock().getName(), rune.report().text(), color(rune.report().mood()));
        } else if (state.getBlock() instanceof ChalkLineBlock && ChalkLineBlock.links(state) != 2) {
            draw(graphics, minecraft, state.getBlock().getName(),
                    Component.translatable(ChalkLineBlock.links(state) < 2 ? "runelink.line.open" : "runelink.line.branch"), RED);
        }
    }

    private static int color(Report.Mood mood) {
        return switch (mood) {
            case IDLE -> 0xFFB8BCC8;
            case WORKING -> 0xFF7FF0D8;
            case WAITING -> 0xFFFFD98A;
            case BLOCKED -> RED;
        };
    }

    private static void draw(GuiGraphics graphics, Minecraft minecraft, Component title, Component text, int color) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(title.getVisualOrderText());
        lines.addAll(minecraft.font.split(text, WIDTH));
        int width = lines.stream().mapToInt(minecraft.font::width).max().orElse(0);
        int center = graphics.guiWidth() / 2;
        int top = graphics.guiHeight() / 2 + BELOW_CROSSHAIR;
        graphics.fill(center - width / 2 - MARGIN, top - MARGIN, center + (width + 1) / 2 + MARGIN,
                top + lines.size() * minecraft.font.lineHeight + MARGIN - 1, BACKGROUND);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawCenteredString(minecraft.font, lines.get(i), center, top + i * minecraft.font.lineHeight, i == 0 ? TITLE : color);
        }
    }
}
