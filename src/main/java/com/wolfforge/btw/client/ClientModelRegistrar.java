package com.wolfforge.btw.client;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientModelRegistrar {
    @SubscribeEvent
    public void onModelRegister(ModelRegistryEvent event) {
        for (Item item : BtwRegistry.getRegisteredItems()) {
            if (item.getRegistryName() != null) {
                ModelLoader.setCustomModelResourceLocation(
                    item,
                    0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            }
        }
    }
}
