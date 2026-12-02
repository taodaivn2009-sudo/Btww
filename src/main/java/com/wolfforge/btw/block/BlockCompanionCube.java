package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/**
 * Iconic BTW Companion Cube: warm beacon catalyst & alchemy block.
 */
public class BlockCompanionCube extends Block {
    public BlockCompanionCube() {
        super(Material.CLOTH);
        setHardness(1.0f);
        setLightLevel(0.35f);
    }
}
