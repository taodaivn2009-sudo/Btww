package com.wolfforge.btw.block;

import net.minecraft.block.BlockTorch;

/**
 * Permanent Nethercoal Torch: never burns out under BTW Hardcore Torches.
 */
public class BlockNethercoalTorch extends BlockTorch {
    public BlockNethercoalTorch() {
        super();
        setLightLevel(0.95f);
    }
}
