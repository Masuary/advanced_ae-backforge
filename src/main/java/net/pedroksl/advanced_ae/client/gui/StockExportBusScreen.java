package net.pedroksl.advanced_ae.client.gui;

import java.util.ArrayList;

import com.mojang.blaze3d.vertex.PoseStack;
import net.pedroksl.advanced_ae.mixins.AbstractContainerScreenAccessor;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.pedroksl.advanced_ae.common.definitions.AAEText;
import net.pedroksl.advanced_ae.gui.StockExportBusMenu;

import appeng.api.config.RedstoneMode;
import appeng.api.config.SchedulingMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.Color;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.core.definitions.AEItems;
import appeng.core.localization.ButtonToolTips;
import appeng.core.localization.Tooltips;

public class StockExportBusScreen<M extends StockExportBusMenu> extends UpgradeableScreen<M> {

    private final SettingToggleButton<RedstoneMode> redstoneMode;
    private final SettingToggleButton<YesNo> craftMode;
    private final SettingToggleButton<SchedulingMode> schedulingMode;

    public StockExportBusScreen(M menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        this.redstoneMode = new ServerSettingToggleButton<>(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.addToLeftToolbar(this.redstoneMode);

        if ((menu.getHost()).getConfigManager().hasSetting(Settings.CRAFT_ONLY)) {
            this.craftMode = new ServerSettingToggleButton<>(Settings.CRAFT_ONLY, YesNo.NO);
            this.addToLeftToolbar(this.craftMode);
        } else {
            this.craftMode = null;
        }

        if ((menu.getHost()).getConfigManager().hasSetting(Settings.SCHEDULING_MODE)) {
            this.schedulingMode = new ServerSettingToggleButton<>(Settings.SCHEDULING_MODE, SchedulingMode.DEFAULT);
            this.addToLeftToolbar(this.schedulingMode);
        } else {
            this.schedulingMode = null;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.redstoneMode.set((this.menu).getRedStoneMode());
        this.redstoneMode.setVisibility(this.menu.hasUpgrade(AEItems.REDSTONE_CARD));

        if (this.craftMode != null) {
            this.craftMode.set(this.menu.getCraftingMode());
            this.craftMode.setVisibility(this.menu.hasUpgrade(AEItems.CRAFTING_CARD));
        }

        if (this.schedulingMode != null) {
            this.schedulingMode.set(this.menu.getSchedulingMode());
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft != null && this.minecraft.options.keyPickItem.matches(keyCode, scanCode)) {
            if (hoveredSlot != null) {
                this.menu.openAmountMenu(this.hoveredSlot.index);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double xCoord, double yCoord, int btn) {
        if (this.minecraft != null && this.minecraft.options.keyPickItem.matchesMouse(btn)) {
            Slot slot = ((AbstractContainerScreenAccessor)this).invokeFindSlot(xCoord, yCoord);
            if (slot != null) {
                this.menu.openAmountMenu(slot.index);
                return true;
            }
        }

        return super.mouseClicked(xCoord, yCoord, btn);
    }

//
//    @Override
//    protected void slotClicked(@NotNull Slot slot, int slotId, int mouseButton, @NotNull ClickType type) {
//        System.out.println("Slot pressed");
//        if(this.minecraft != null) {
//            System.out.println(type == ClickType.CLONE);
//        }
//        System.out.println(this.isValidSlot(this.hoveredSlot));
//        if (type == ClickType.CLONE && this.isValidSlot(slot)) {
//            this.menu.openAmountMenu(slot.index);
//            return;
//        }
//        super.slotClicked(slot, slotId, mouseButton, type);
//    }

    @Override
    protected void renderTooltip(@NotNull PoseStack guiGraphics, int x, int y) {
        if (this.menu.getCarried().isEmpty() && this.isValidSlot(this.hoveredSlot)) {
            ArrayList<Component> itemTooltip =
                    new ArrayList<>(this.getTooltipFromItem(this.hoveredSlot.getItem()));
            GenericStack unwrapped = GenericStack.fromItemStack(this.hoveredSlot.getItem());
            if (unwrapped != null) {
                itemTooltip.add(Tooltips.getAmountTooltip(ButtonToolTips.Amount, unwrapped));
            }

            itemTooltip.add(Tooltips.getSetAmountTooltip());
            this.drawTooltip(guiGraphics, x, y, itemTooltip);
        } else {
            super.renderTooltip(guiGraphics, x, y);
        }
    }

    @Override
    public void drawFG(PoseStack poseStack, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(poseStack, offsetX, offsetY, mouseX, mouseY);
        poseStack.pushPose();
        poseStack.translate(10.0F, 17.0F, 0.0F);
        poseStack.scale(0.7F, 0.7F, 1.0F);
        Color color = this.style.getColor(PaletteColor.DEFAULT_TEXT_COLOR);
        this.font.draw(poseStack, AAEText.SetAmountButtonHint.text(), 0, 0, color.toARGB());
        poseStack.popPose();
    }

    boolean isValidSlot(Slot slot) {
        return slot != null && slot.isActive() && slot.hasItem() && this.menu.isSlotEnabled(slot.index);
    }
}