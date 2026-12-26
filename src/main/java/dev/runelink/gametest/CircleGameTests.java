package dev.runelink.gametest;

import dev.runelink.RuneLink;
import dev.runelink.block.ChalkLineBlock;
import dev.runelink.block.RuneBlock;
import dev.runelink.block.RuneBlockEntity;
import dev.runelink.rune.Report;
import dev.runelink.rune.Rune;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Todos os testes usam o mesmo desenho, um anel de 5 por 5 visto de cima, no sentido horário a partir do oeste: Olho com o
 * baú de origem, Chama ao norte e Vento com o baú de destino, a leste.
 */
@GameTestHolder(RuneLink.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CircleGameTests {
    private static final String TEMPLATE = "gametest_empty";
    private static final int SIZE = 9;
    private static final int Y = 2;
    private static final int FIRST = 2;
    private static final int LAST = 6;

    private static final BlockPos SOURCE = new BlockPos(1, Y, 4);
    private static final BlockPos EYE = new BlockPos(2, Y, 4);
    private static final BlockPos FLAME = new BlockPos(4, Y, 2);
    private static final BlockPos WIND = new BlockPos(6, Y, 4);
    private static final BlockPos TARGET = new BlockPos(7, Y, 4);
    /** Uma linha comum, longe das runas. */
    private static final BlockPos GAP = new BlockPos(4, Y, 6);

    private CircleGameTests() {}

    /** O protótipo de ponta a ponta: três minérios viram três lingotes no outro baú, sem ninguém mexer. */
    @GameTest(template = TEMPLATE, timeoutTicks = 1200)
    public static void smeltsOreFromOneChestToTheOther(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON, 3));
        helper.runAfterDelay(5, () -> helper.useBlock(EYE));
        helper.succeedWhen(() -> {
            expect(helper, TARGET, Items.IRON_INGOT, 3);
            expect(helper, SOURCE, Items.RAW_IRON, 0);
            expectReport(helper, EYE, Report.Mood.WAITING, "runelink.report.eye.empty");
            expectReport(helper, WIND, Report.Mood.WAITING, "runelink.report.nothing_arrived");
            expectLit(helper, true);
        });
    }

    /** A runa tocada não muda a ordem, e o que não funde fica no baú. */
    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void skipsWhatDoesNotSmelt(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.STICK, 5), new ItemStack(Items.RAW_GOLD));
        helper.runAfterDelay(5, () -> helper.useBlock(WIND));
        helper.succeedWhen(() -> {
            expect(helper, TARGET, Items.GOLD_INGOT, 1);
            expect(helper, SOURCE, Items.STICK, 5);
            expectReport(helper, FLAME, Report.Mood.BLOCKED, "runelink.report.flame.no_recipe");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void keepsTheOreWhenTheTargetIsFull(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON, 2));
        put(helper, TARGET, IntStream.range(0, 27).mapToObj(slot -> new ItemStack(Items.DIRT, 64)).toArray(ItemStack[]::new));
        helper.runAfterDelay(5, () -> helper.useBlock(EYE));
        helper.succeedWhen(() -> {
            expectReport(helper, WIND, Report.Mood.BLOCKED, "runelink.report.wind.full");
            expect(helper, SOURCE, Items.RAW_IRON, 2);
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void saysWhichChestIsMissing(GameTestHelper helper) {
        draw(helper);
        helper.setBlock(SOURCE, Blocks.AIR);
        helper.setBlock(WIND.west(), Blocks.BARREL);
        helper.runAfterDelay(5, () -> helper.useBlock(EYE));
        helper.succeedWhen(() -> {
            expectReport(helper, EYE, Report.Mood.BLOCKED, "runelink.report.no_chest");
            expectReport(helper, WIND, Report.Mood.BLOCKED, "runelink.report.many_chests");
        });
    }

    /** O círculo aberto diz onde está a ponta, não liga e fica pronto ao ser fechado. */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void explainsAnOpenCircle(GameTestHelper helper) {
        draw(helper);
        helper.setBlock(GAP, Blocks.AIR);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.useBlock(EYE);
                    expectReport(helper, EYE, Report.Mood.BLOCKED, "runelink.circle.open");
                    helper.assertFalse(rune(helper, EYE).isKeeper(), "um círculo aberto não liga");
                    helper.setBlock(GAP, RuneLink.CHALK_LINE.get());
                })
                .thenExecuteAfter(5, () -> {
                    expectReport(helper, EYE, Report.Mood.IDLE, "runelink.circle.ready");
                    expectReport(helper, WIND, Report.Mood.IDLE, "runelink.circle.ready");
                    expectLit(helper, false);
                })
                .thenSucceed();
    }

    /** Apagar uma linha no meio do ciclo não perde o minério, e o círculo volta sozinho ao ser consertado. */
    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void resumesAfterRepair(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON));
        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.useBlock(EYE))
                .thenExecuteAfter(30, () -> {
                    expectReport(helper, FLAME, Report.Mood.WORKING, "runelink.report.flame.smelting");
                    helper.assertBlockProperty(FLAME, RuneBlock.LIT, true);
                    helper.destroyBlock(GAP);
                })
                .thenExecuteAfter(5, () -> {
                    expectReport(helper, FLAME, Report.Mood.BLOCKED, "runelink.circle.open");
                    helper.assertBlockProperty(FLAME, RuneBlock.LIT, false);
                    expectLit(helper, false);
                })
                .thenExecuteAfter(230, () -> {
                    expect(helper, SOURCE, Items.RAW_IRON, 1);
                    expect(helper, TARGET, Items.IRON_INGOT, 0);
                    helper.setBlock(GAP, RuneLink.CHALK_LINE.get());
                })
                .thenWaitUntil(() -> {
                    expect(helper, SOURCE, Items.RAW_IRON, 0);
                    expect(helper, TARGET, Items.IRON_INGOT, 1);
                })
                .thenSucceed();
    }

    /** Sem a runa que ligou o círculo, ele se desliga por inteiro, inclusive a runa que estava agindo. */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void breakingTheKeeperTurnsEverythingOff(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON));
        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.useBlock(EYE))
                .thenExecuteAfter(30, () -> {
                    helper.assertBlockProperty(FLAME, RuneBlock.LIT, true);
                    helper.destroyBlock(EYE);
                })
                .thenExecuteAfter(5, () -> {
                    helper.assertBlockProperty(FLAME, RuneBlock.LIT, false);
                    expectLit(helper, false);
                    expect(helper, SOURCE, Items.RAW_IRON, 1);
                    expect(helper, TARGET, Items.IRON_INGOT, 0);
                })
                .thenSucceed();
    }

    /** Um arquivo de receita ou de saque com erro só aparece no log. */
    @GameTest(template = TEMPLATE)
    public static void recipesAndDropsLoad(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(RuneLink.id("chalk")).isPresent(), "receita do giz");
        for (Rune rune : Rune.values()) {
            RuneBlock block = RuneLink.rune(rune);
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(BuiltInRegistries.BLOCK.getKey(block)).isPresent(), "receita de " + block);
            List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(EYE), null);
            helper.assertTrue(drops.size() == 1 && drops.getFirst().is(block.asItem()), "saque de " + block);
        }
        helper.succeed();
    }

    /** O minério retirado durante a fusão não vira lingote. */
    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void doesNotDuplicateWhatLeftTheChest(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON));
        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.useBlock(EYE))
                .thenExecuteAfter(30, () -> put(helper, SOURCE, ItemStack.EMPTY))
                .thenWaitUntil(() -> expectReport(helper, WIND, Report.Mood.WAITING, "runelink.report.wind.gone"))
                .thenExecute(() -> expect(helper, TARGET, Items.IRON_INGOT, 0))
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void secondTouchStops(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON));
        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.useBlock(EYE))
                .thenExecuteAfter(30, () -> {
                    expectLit(helper, true);
                    helper.useBlock(WIND);
                    expectLit(helper, false);
                })
                .thenExecuteAfter(250, () -> {
                    expect(helper, SOURCE, Items.RAW_IRON, 1);
                    expect(helper, TARGET, Items.IRON_INGOT, 0);
                    expectReport(helper, FLAME, Report.Mood.IDLE, "runelink.circle.ready");
                })
                .thenSucceed();
    }

    /** Ao reabrir o mundo, a runa guardiã volta ligada e recomeça o ciclo. */
    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void continuesAfterReload(GameTestHelper helper) {
        draw(helper);
        put(helper, SOURCE, new ItemStack(Items.RAW_IRON));
        helper.startSequence()
                .thenExecuteAfter(5, () -> helper.useBlock(EYE))
                .thenExecuteAfter(30, () -> {
                    BlockPos pos = helper.absolutePos(EYE);
                    CompoundTag saved = rune(helper, EYE).saveWithFullMetadata(helper.getLevel().registryAccess());
                    helper.getLevel().removeBlockEntity(pos);
                    BlockEntity loaded = BlockEntity.loadStatic(pos, helper.getLevel().getBlockState(pos), saved, helper.getLevel().registryAccess());
                    helper.getLevel().setBlockEntity(loaded);
                    expectReport(helper, EYE, Report.Mood.WORKING, "runelink.report.eye.sees");
                })
                .thenWaitUntil(() -> {
                    expect(helper, SOURCE, Items.RAW_IRON, 0);
                    expect(helper, TARGET, Items.IRON_INGOT, 1);
                })
                .thenSucceed();
    }

    /** O jogador desenha o anel com o giz e troca três linhas por runas. */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void playerDrawsTheCircle(GameTestHelper helper) {
        floor(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack chalk = RuneLink.CHALK.toStack();
        ring().forEach(pos -> use(helper, player, chalk, pos.below()));
        helper.assertValueEqual(chalk.getDamageValue(), 16, "desgaste do giz");
        for (Rune rune : Rune.values()) {
            use(helper, player, new ItemStack(RuneLink.rune(rune)), place(rune));
            helper.assertBlockPresent(RuneLink.rune(rune), place(rune));
        }
        helper.runAfterDelay(5, () -> {
            ring().map(helper::getBlockState).filter(state -> state.getBlock() instanceof ChalkLineBlock)
                    .forEach(state -> helper.assertValueEqual(ChalkLineBlock.links(state), 2L, "lados ligados"));
            expectReport(helper, EYE, Report.Mood.IDLE, "runelink.circle.ready");
            // Com o giz na mão, tocar na runa não liga o círculo.
            use(helper, player, chalk, EYE);
            helper.assertFalse(rune(helper, EYE).isKeeper(), "o giz não liga o círculo");
            helper.setBlock(GAP.below(), Blocks.AIR);
            helper.assertBlockPresent(Blocks.AIR, GAP);
            helper.succeed();
        });
    }

    private static void draw(GameTestHelper helper) {
        floor(helper);
        ring().forEach(pos -> helper.setBlock(pos, RuneLink.CHALK_LINE.get()));
        for (Rune rune : Rune.values()) {
            helper.setBlock(place(rune), RuneLink.rune(rune));
        }
        helper.setBlock(SOURCE, Blocks.CHEST);
        helper.setBlock(TARGET, Blocks.CHEST);
    }

    private static void floor(GameTestHelper helper) {
        BlockPos.betweenClosed(0, Y - 1, 0, SIZE - 1, Y - 1, SIZE - 1).forEach(pos -> helper.setBlock(pos, Blocks.STONE));
    }

    private static Stream<BlockPos> ring() {
        return BlockPos.betweenClosedStream(FIRST, Y, FIRST, LAST, Y, LAST).map(BlockPos::immutable)
                .filter(pos -> pos.getX() == FIRST || pos.getX() == LAST || pos.getZ() == FIRST || pos.getZ() == LAST);
    }

    private static BlockPos place(Rune rune) {
        return switch (rune) {
            case EYE -> EYE;
            case FLAME -> FLAME;
            case WIND -> WIND;
        };
    }

    /** Usa o item na face de cima do bloco, como o jogador faria. */
    private static void use(GameTestHelper helper, Player player, ItemStack stack, BlockPos relative) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = helper.absolutePos(relative);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        BlockState state = helper.getLevel().getBlockState(pos);
        if (!state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
            stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        }
    }

    private static void put(GameTestHelper helper, BlockPos chest, ItemStack... stacks) {
        Container container = helper.getBlockEntity(chest);
        for (int slot = 0; slot < stacks.length; slot++) {
            container.setItem(slot, stacks[slot]);
        }
    }

    private static void expect(GameTestHelper helper, BlockPos chest, Item item, int count) {
        Container container = helper.getBlockEntity(chest);
        helper.assertValueEqual(container.countItem(item), count, item + " em " + chest.toShortString());
    }

    private static void expectReport(GameTestHelper helper, BlockPos pos, Report.Mood mood, String key) {
        Report report = rune(helper, pos).report();
        Component text = report.text();
        helper.assertValueEqual(text.getContents() instanceof TranslatableContents contents ? contents.getKey() : text.getString(), key, "aviso");
        helper.assertValueEqual(report.mood(), mood, "situação");
    }

    private static void expectLit(GameTestHelper helper, boolean lit) {
        ring().filter(pos -> helper.getBlockState(pos).getBlock() instanceof ChalkLineBlock)
                .forEach(pos -> helper.assertBlockProperty(pos, ChalkLineBlock.LIT, lit));
    }

    private static RuneBlockEntity rune(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos);
    }
}
