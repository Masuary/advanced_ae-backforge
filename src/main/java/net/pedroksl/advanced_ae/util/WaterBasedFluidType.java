package net.pedroksl.advanced_ae.util;

import net.minecraft.resources.ResourceLocation;
import net.pedroksl.advanced_ae.AdvancedAE;

/**
 * <p>Simple implementation of a water-based fluid.</p>
 * This class provides the basic components to render a fluid that uses the same textures as water.
 * The class can be extended to be customized by adding a tint and changing fluid properties.
 */
public class WaterBasedFluidType {

    private final ResourceLocation UNDERWATER_LOCATION = new ResourceLocation("textures/misc/underwater.png");
    private final ResourceLocation WATER_STILL = AdvancedAE.makeId("block/water_still");
    private final ResourceLocation WATER_FLOW = AdvancedAE.makeId("block/water_flowing");
    private final ResourceLocation WATER_OVERLAY = AdvancedAE.makeId("block/water_overlay");

    /**
     * The color used to tint the fluid.
     */
    protected int tintColor = -1;

    /**
     * Constructs a water-based fluid with given properties.
     * @param properties The properties to use in fluid construction.
     */
    public WaterBasedFluidType() {
    }

}
