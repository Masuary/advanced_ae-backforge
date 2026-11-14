package net.pedroksl.advanced_ae.gui;

import appeng.menu.SlotSemantic;
import appeng.menu.slot.FakeSlot;
import appeng.menu.slot.OptionalFakeSlot;
import appeng.util.ConfigMenuInventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.pedroksl.advanced_ae.common.definitions.AAEMenus;
import net.pedroksl.advanced_ae.common.parts.StockExportBusPart;
import net.pedroksl.advanced_ae.api.ISetAmountMenuHost;
import appeng.api.stacks.GenericStack;
import appeng.menu.MenuOpener;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.UpgradeableMenu;

public class StockExportBusMenu extends UpgradeableMenu<StockExportBusPart> implements ISetAmountMenuHost {

    private static final String OPEN_AMOUNT_MENU = "open_amount_menu";

    public StockExportBusMenu(int id, Inventory ip, StockExportBusPart host) {
        this(AAEMenus.STOCK_EXPORT_BUS.get(), id, ip, host);
    }

    public StockExportBusMenu(
            MenuType<? extends StockExportBusMenu> menuType, int id, Inventory ip, StockExportBusPart host) {
        super(menuType, id, ip, host);
        registerClientAction(OPEN_AMOUNT_MENU, Integer.class, this::openAmountMenu);
    }

    @Override
    protected void setupConfig() {
        ConfigMenuInventory inv = this.getHost().getConfig().createMenuWrapper();
        SlotSemantic s = SlotSemantics.CONFIG;
        this.addSlot(new FakeSlot(inv, 0), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 1, 1), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 2, 1), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 3, 1), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 4, 1), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 5, 2), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 6, 2), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 7, 2), s);
        this.addSlot(new OptionalFakeSlot(inv, this, 8, 2), s);
    }

    public void openAmountMenu(int slotIndex) {
        if (isClientSide()) {
            sendClientAction(OPEN_AMOUNT_MENU, slotIndex);
            return;
        }
        var slot = this.getSlot(slotIndex);

        GenericStack currentStack = GenericStack.fromItemStack(slot.getItem());
        if (currentStack != null) {
            var locator = getLocator();
            if (locator != null && isServerSide()) {
                SetAmountMenu.open(
                        ((ServerPlayer) this.getPlayer()),
                        getLocator(),
                        currentStack,
                        (newStack) -> this.setFilter(slot.index, GenericStack.wrapInItemStack(newStack)),
                        this,
                        slot.getMaxStackSize());
            }
        }
    }

    @Override
    public void returnFromSetAmountMenu() {
        Player player = getPlayerInventory().player;
        if (player instanceof ServerPlayer serverPlayer) {
            MenuOpener.open(AAEMenus.STOCK_EXPORT_BUS.get(), serverPlayer, getLocator(), true);
        }
    }
}