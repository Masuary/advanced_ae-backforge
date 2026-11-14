package net.pedroksl.advanced_ae.network.clientPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fluids.FluidStack;
import net.pedroksl.advanced_ae.api.IFluidTankScreen;
import net.pedroksl.advanced_ae.client.widgets.FluidTankSlot;
import net.pedroksl.advanced_ae.gui.ReactionChamberMenu;
import net.pedroksl.advanced_ae.network.AddonPacket;

/**
 * Class used to define a packet used to update the client's {@link FluidTankSlot} with
 * the appropriate amount of fluid,
 */
public class FluidTankStackUpdatePacket extends AddonPacket {

    private final int index;
    private final FluidStack stack;

    /**
     * Constructs the packet from data in the stream.
     * @param stream The data stream.
     */
    public FluidTankStackUpdatePacket(FriendlyByteBuf stream) {
        this.index = stream.readInt();
        this.stack = stream.readFluidStack();
    }

    /**
     * Constructs the packet to send to the stream.
     * @param index The tank slot index.
     * @param stack The tank's current {@link FluidStack}.
     */
    public FluidTankStackUpdatePacket(int index, FluidStack stack) {
        this.index = index;
        this.stack = stack;
    }

    @Override
    protected void write(FriendlyByteBuf stream) {
        stream.writeInt(index);
        stream.writeFluidStack(stack);
    }

    @Override
    public void clientPacketData(Player player) {
        Minecraft.getInstance().execute(() -> {
            if (player.containerMenu instanceof ReactionChamberMenu menu) {
                menu.setClientFluid(index, stack);
            }
            if (Minecraft.getInstance().screen instanceof IFluidTankScreen screen) {
                screen.updateFluidTankContents(index, stack);
            }
        });
    }
}
