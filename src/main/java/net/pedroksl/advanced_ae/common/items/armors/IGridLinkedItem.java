package net.pedroksl.advanced_ae.common.items.armors;

import appeng.api.features.Locatables;
import appeng.api.networking.security.IActionHost;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.Util;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.features.IGridLinkableHandler;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.core.localization.PlayerMessages;
import appeng.util.Platform;

import java.util.OptionalLong;

public interface IGridLinkedItem {

    Logger LOG = LoggerFactory.getLogger(IGridLinkedItem.class);

    IGridLinkableHandler LINKABLE_HANDLER = new LinkableHandler();

    String TAG_ACCESS_POINT_POS = "accessPoint";

    default void updateStatus() {}

    default OptionalLong getGridKey(ItemStack item) {
        CompoundTag tag = item.getTag();

        return tag != null && tag.contains("gridKey", Tag.TAG_LONG)
                ? OptionalLong.of(tag.getLong("gridKey"))
                : OptionalLong.empty();
    }

    default @Nullable IGrid getLinkedGrid(ItemStack stack, Level level) {
        return getLinkedGrid(stack, level, null);
    }

    @Nullable
    default IGrid getLinkedGrid(ItemStack item, Level level, @Nullable Player sendMessagesTo) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }

        OptionalLong key = getGridKey(item);

        if (key.isEmpty()) {
            if (sendMessagesTo != null) {
                sendMessagesTo.displayClientMessage(
                        PlayerMessages.DeviceNotLinked.text(), true);
            }
            return null;
        }

        IActionHost securityStation = (IActionHost) Locatables.securityStations()
                .get(serverLevel, key.getAsLong());

        if (securityStation == null) {
            if (sendMessagesTo != null) {
                sendMessagesTo.displayClientMessage(
                        PlayerMessages.CommunicationError.text(), true);
            }
            return null;
        }

        if(securityStation.getActionableNode() == null) {
            if (sendMessagesTo != null) {
                sendMessagesTo.displayClientMessage(
                        PlayerMessages.CommunicationError.text(), true);
            }
            return null;
        }

        return securityStation.getActionableNode().getGrid();
    }

    class LinkableHandler implements IGridLinkableHandler {

        @Override
        public boolean canLink(ItemStack stack) {
            return stack.getItem() instanceof IGridLinkedItem;
        }

        @Override
        public void link(ItemStack itemStack, long securityKey) {
            itemStack.getOrCreateTag().putLong("gridKey", securityKey);
        }

        @Override
        public void unlink(ItemStack itemStack) {
            itemStack.removeTagKey("gridKey");
        }
    }
}
