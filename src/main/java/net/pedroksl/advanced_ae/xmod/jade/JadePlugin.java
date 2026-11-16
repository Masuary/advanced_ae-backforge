package net.pedroksl.advanced_ae.xmod.jade;

import mcp.mobius.waila.api.*;
import mcp.mobius.waila.api.config.IPluginConfig;
import net.minecraft.resources.ResourceLocation;
import net.pedroksl.advanced_ae.common.blocks.AdvPatternProviderBlock;
import net.pedroksl.advanced_ae.common.blocks.ReactionChamberBlock;
import net.pedroksl.advanced_ae.common.entities.ReactionChamberEntity;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerComponentProvider(
               JadeChemicalRemover.INSTANCE,
                TooltipPosition.BODY,
                AdvPatternProviderBlock.class
        );
        registration.registerComponentProvider(
                JadeChemicalRemover.INSTANCE,
                TooltipPosition.BODY,
                ReactionChamberBlock.class
        );
    }


    public enum JadeChemicalRemover implements IComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var target = accessor.getBlockEntity();

            if (target instanceof AdvPatternProviderLogicHost || target instanceof ReactionChamberEntity) {
                tooltip.remove(new ResourceLocation("mekanism", "gas"));
                tooltip.remove(new ResourceLocation("mekanism", "infuse_type"));
                tooltip.remove(new ResourceLocation("mekanism", "pigment"));
                tooltip.remove(new ResourceLocation("mekanism", "slurry"));
            }
        }
    }
}