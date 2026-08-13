package com.nythicalnorm.swiftstone.common;

import com.nythicalnorm.swiftstone.Swiftstone;
import com.nythicalnorm.swiftstone.blocks.SwiftstoneBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SwiftstoneCreativeTab {
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Swiftstone.MODID);

    // Creates a creative tab with the id "examplemod:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SWIFTSTONE_TAB = CREATIVE_MODE_TABS.register("swiftstone_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.swiftstone")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(SwiftstoneBlocks.SWIFTSTONE_WIRE::toStack)
            .displayItems((parameters, output) -> {
                output.accept(SwiftstoneBlocks.SWIFTSTONE_WIRE.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
            }).build());

    // Add the example block item to the building blocks tab
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(SwiftstoneBlocks.SWIFTSTONE_WIRE);
        }
    }
}
