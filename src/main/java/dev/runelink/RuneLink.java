package dev.runelink;

import com.mojang.logging.LogUtils;
import dev.runelink.block.ChalkItem;
import dev.runelink.block.ChalkLineBlock;
import dev.runelink.block.RuneBlock;
import dev.runelink.block.RuneBlockEntity;
import dev.runelink.block.RuneItem;
import dev.runelink.rune.Rune;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

/** Ponto de entrada do mod. O ID precisa ser igual ao {@code mod_id} em gradle.properties. */
@Mod(RuneLink.MOD_ID)
public final class RuneLink {
    public static final String MOD_ID = "runelink";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final int CHALK_USES = 64;
    /** Luz da runa enquanto ela age. */
    private static final int CASTING_LIGHT = 7;

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredBlock<ChalkLineBlock> CHALK_LINE = BLOCKS.registerBlock("chalk_line", ChalkLineBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.NONE).noCollission().instabreak().noLootTable().sound(SoundType.CALCITE)
                    .pushReaction(PushReaction.DESTROY)
                    .emissiveRendering((state, level, pos) -> state.getValue(ChalkLineBlock.LIT)));
    public static final DeferredItem<ChalkItem> CHALK = ITEMS.registerItem("chalk", ChalkItem::new, new Item.Properties().durability(CHALK_USES));

    private static final Map<Rune, DeferredBlock<RuneBlock>> RUNES = new EnumMap<>(Rune.class);

    static {
        for (Rune rune : Rune.values()) {
            String name = rune.getSerializedName() + "_rune";
            DeferredBlock<RuneBlock> block = BLOCKS.registerBlock(name, properties -> new RuneBlock(rune, properties),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1).sound(SoundType.STONE).noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
                            .lightLevel(state -> state.getValue(RuneBlock.LIT) ? CASTING_LIGHT : 0));
            RUNES.put(rune, block);
            ITEMS.registerItem(name, properties -> new RuneItem(block.get(), properties));
        }
        TABS.register(MOD_ID, () -> CreativeModeTab.builder()
                .title(Component.translatable("runelink.name"))
                .icon(() -> rune(Rune.EYE).asItem().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(CHALK);
                    RUNES.values().forEach(output::accept);
                })
                .build());
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RuneBlockEntity>> RUNE_ENTITY = BLOCK_ENTITIES.register("rune",
            () -> BlockEntityType.Builder.of(RuneBlockEntity::new, RUNES.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public RuneLink(IEventBus modBus, ModContainer container) {
        LOGGER.info("RuneLink {} loaded", container.getModInfo().getVersion());
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        TABS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(CHALK);
            }
        });
    }

    public static RuneBlock rune(Rune rune) {
        return RUNES.get(rune).get();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
