package com.nythicalnorm.swiftstone.datagen;


import com.nythicalnorm.swiftstone.Swiftstone;
import com.nythicalnorm.swiftstone.blocks.SwiftstoneBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Swiftstone.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        generateWireBlockStates(SwiftstoneBlocks.SWIFTSTONE_WIRE);
        //simpleBlockItem(SwiftstoneBlocks.SWIFTSTONE_WIRE.get(), Cub);
    }

    private void generateWireBlockStates(DeferredBlock<?> deferredBlock) {
        final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
        final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
        final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
        final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;

        ModelFile dot = models().getExistingFile(
                modLoc("block/swiftstone_wire_dot")
        );
        ModelFile cross = models().getExistingFile(
                modLoc("block/swiftstone_wire_cross")
        );
        ModelFile line = models().getExistingFile(
                modLoc("block/swiftstone_wire_line")
        );
        ModelFile turn = models().getExistingFile(
                modLoc("block/swiftstone_wire_turn")
        );
        ModelFile junction = models().getExistingFile(
                modLoc("block/swiftstone_wire_junction")
        );
        ModelFile vertical = models().getExistingFile(
                modLoc("block/swiftstone_wire_vertical")
        );

        MultiPartBlockStateBuilder builder = getMultipartBuilder(deferredBlock.get());

        //Cross

        builder.part()
                .modelFile(cross)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        //DOT
        builder.part()
                .modelFile(dot)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        // LINES
        // LINES NORTH-SOUTH
        builder.part()
                .modelFile(line)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        builder.part()
                .modelFile(line)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        builder.part()
                .modelFile(line)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        // LINES WEST-EAST
        builder.part()
                .modelFile(line)
                .rotationY(90)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(line)
                .rotationY(90)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        builder.part()
                .modelFile(line)
                .rotationY(90)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        // TURNS
        builder.part()
                .modelFile(turn)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        builder.part()
                .modelFile(turn)
                .rotationY(90)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(turn)
                .rotationY(180)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(turn)
                .rotationY(270)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        // JUNCTIONS
        builder.part()
                .modelFile(junction)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.NONE)
                .end();

        builder.part()
                .modelFile(junction)
                .rotationY(90)
                .addModel()
                .condition(NORTH, RedstoneSide.NONE)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(junction)
                .rotationY(180)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(EAST, RedstoneSide.NONE)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(junction)
                .rotationY(270)
                .addModel()
                .condition(NORTH, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(SOUTH, RedstoneSide.NONE)
                .condition(EAST, RedstoneSide.SIDE, RedstoneSide.UP)
                .condition(WEST, RedstoneSide.SIDE, RedstoneSide.UP)
                .end();

        // VERTICAL
        builder.part()
                .modelFile(vertical)
                .rotationY(0)
                .addModel()
                .condition(NORTH, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(vertical)
                .rotationY(90)
                .addModel()
                .condition(EAST, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(vertical)
                .rotationY(180)
                .addModel()
                .condition(SOUTH, RedstoneSide.UP)
                .end();

        builder.part()
                .modelFile(vertical)
                .rotationY(270)
                .addModel()
                .condition(WEST, RedstoneSide.UP)
                .end();
    }
}
