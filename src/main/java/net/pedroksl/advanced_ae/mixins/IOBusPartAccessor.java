package net.pedroksl.advanced_ae.mixins;

import org.spongepowered.asm.mixin.Mixin;

import appeng.parts.automation.IOBusPart;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(IOBusPart.class)
public interface IOBusPartAccessor {

    @Invoker("updateState")
    void callUpdateState();
}
