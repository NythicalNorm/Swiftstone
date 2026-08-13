package com.nythicalnorm.swiftstone.datagen;

import com.nythicalnorm.swiftstone.Swiftstone;
import com.nythicalnorm.swiftstone.blocks.SwiftstoneBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output,ExistingFileHelper existingFileHelper) {
        super(output, Swiftstone.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent(SwiftstoneBlocks.SWIFTSTONE_WIRE.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", modLoc("item/swiftstone_wire_item"));
    }
}
