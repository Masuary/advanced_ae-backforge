package net.pedroksl.advanced_ae.network;

import net.minecraft.resources.ResourceLocation;
import net.pedroksl.advanced_ae.AdvancedAE;
import net.pedroksl.advanced_ae.network.clientPacket.FluidTankClientAudioPacket;
import net.pedroksl.advanced_ae.network.clientPacket.FluidTankStackUpdatePacket;
import net.pedroksl.advanced_ae.network.clientPacket.OutputDirectionUpdatePacket;
import net.pedroksl.advanced_ae.network.serverPacket.AddonConfigButtonPacket;
import net.pedroksl.advanced_ae.network.serverPacket.AddonHotkeyPacket;
import net.pedroksl.advanced_ae.network.serverPacket.FluidTankItemUsePacket;

/**
 * The lib's network handler. Registers the lib's packets.
 */
public class LibNetworkHandler extends NetworkHandler {

    /**
     * The handler's singleton instance.
     */
    public static final LibNetworkHandler INSTANCE = new LibNetworkHandler();

    LibNetworkHandler() {
        super("ae2addonlib");
    }

    @Override
    public void init() {
        registerPacket(FluidTankClientAudioPacket.class, FluidTankClientAudioPacket::new);
        registerPacket(FluidTankStackUpdatePacket.class, FluidTankStackUpdatePacket::new);
        registerPacket(OutputDirectionUpdatePacket.class, OutputDirectionUpdatePacket::new);

        registerPacket(AddonConfigButtonPacket.class, AddonConfigButtonPacket::new);
        registerPacket(FluidTankItemUsePacket.class, FluidTankItemUsePacket::new);
        registerPacket(AddonHotkeyPacket.class, stream -> new AddonHotkeyPacket(stream));
    }
}
