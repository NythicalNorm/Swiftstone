package com.nythicalnorm.swiftstone.blocks;

import com.nythicalnorm.swiftstone.Swiftstone;
import com.nythicalnorm.swiftstone.blocks.wires.SwiftstoneWireBlock;
import com.nythicalnorm.swiftstone.items.SwiftstoneItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class SwiftstoneBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Swiftstone.MODID);

    // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
    public static final DeferredBlock<Block> SWIFTSTONE_WIRE = registerBlockWithItem("swiftstone_wire",
            (properties) -> new SwiftstoneWireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_WIRE)));

    public static  <B extends Block> DeferredBlock<B> registerBlockWithItem(String blockName, Function<BlockBehaviour.Properties, ? extends B> blockFunc) {
        DeferredBlock<B> block = BLOCKS.registerBlock(blockName, blockFunc);
        SwiftstoneItems.ITEMS.registerSimpleBlockItem(blockName, block);
        return block;
    }
}
