package net.pedroksl.advanced_ae.gui;

import java.util.ArrayList;
import java.util.List;

import appeng.api.stacks.GenericStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.pedroksl.advanced_ae.common.definitions.AAEMenus;
import net.pedroksl.advanced_ae.common.entities.ReactionChamberEntity;
import net.pedroksl.advanced_ae.recipes.ReactionChamberRecipes;
import net.pedroksl.advanced_ae.api.IFluidTankHandler;
import net.pedroksl.advanced_ae.network.LibNetworkHandler;
import net.pedroksl.advanced_ae.network.clientPacket.FluidTankStackUpdatePacket;

import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.stacks.AEFluidKey;
import appeng.api.util.IConfigManager;
import appeng.helpers.externalstorage.GenericStackInv;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;

public class ReactionChamberMenu extends UpgradeableMenu<ReactionChamberEntity>
        implements IProgressProvider, IFluidTankHandler {

    @GuiSync(10)
    public int maxProcessingTime = -1;

    @GuiSync(11)
    public int processingTime = -1;

    @GuiSync(12)
    public YesNo autoExport = YesNo.NO;

    @GuiSync(13)
    public boolean showWarning = false;

    public final int INPUT_FLUID_SIZE = 16;
    public final int OUTPUT_FLUID_SIZE = 16;

    private static final String FLUSH_FLUID = "flushFluid";
    private static final String FLUSH_FLUID_OUT = "flushFluidOut";
    private static final String CONFIGURE_OUTPUT = "configureOutput";

    private final List<Slot> inputs = new ArrayList<>(9);
    
    // Cached fluid states to prevent packet spamming every tick
    private FluidStack lastInputFluid = null;
    private FluidStack lastOutputFluid = null;

    public ReactionChamberMenu(int id, Inventory ip, ReactionChamberEntity host) {
        super(AAEMenus.REACTION_CHAMBER.get(), id, ip, host);

        var inputs = host.getInput();

        for (var x = 0; x < inputs.size(); x++) {
            this.inputs.add(x, this.addSlot(new AppEngSlot(inputs, x), SlotSemantics.MACHINE_INPUT));
        }

        var output = new OutputSlot(host.getOutput(), 0, null);
        this.addSlot(output, SlotSemantics.MACHINE_OUTPUT);

        registerClientAction(FLUSH_FLUID, this::clearFluid);
        registerClientAction(FLUSH_FLUID_OUT, this::clearFluidOut);
        registerClientAction(CONFIGURE_OUTPUT, this::configureOutput);
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        if (cm.hasSetting(Settings.REDSTONE_CONTROLLED)) {
            this.setRedStoneMode(cm.getSetting(Settings.REDSTONE_CONTROLLED));
        }
        if (cm.hasSetting(Settings.CRAFT_ONLY)) {
            this.setCraftingMode(cm.getSetting(Settings.CRAFT_ONLY));
        }
//        if (cm.hasSetting(Settings.AUTO_EXPORT)) {
//            this.autoExport = (YesNo) cm.getSetting(Settings.AUTO_EXPORT);
//        }
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if (isServerSide()) {
            ServerPlayer player = getServerPlayer();
            this.maxProcessingTime = getHost().getMaxProcessingTime();
            this.processingTime = getHost().getProcessingTime();
            this.showWarning = getHost().showWarning();

            var genInput = this.getHost().getTank().getStack(1);
            FluidStack inputFluid = FluidStack.EMPTY;
            if (genInput != null && genInput.what() != null) {
                inputFluid = ((AEFluidKey) genInput.what()).toStack(((int) genInput.amount()));
            }
            if (!inputFluid.equals(lastInputFluid)) {
                lastInputFluid = inputFluid;
                LibNetworkHandler.INSTANCE.sendTo(new FluidTankStackUpdatePacket(1, inputFluid), player);
            }

            var genOutput = this.getHost().getTank().getStack(0);
            FluidStack outputFluid = FluidStack.EMPTY;
            if (genOutput != null && genOutput.what() != null) {
                outputFluid = ((AEFluidKey) genOutput.what()).toStack(((int) genOutput.amount()));
            }
            if (!outputFluid.equals(lastOutputFluid)) {
                lastOutputFluid = outputFluid;
                LibNetworkHandler.INSTANCE.sendTo(new FluidTankStackUpdatePacket(0, outputFluid), player);
            }
        }
        super.standardDetectAndSendChanges();
    }

    @Override
    public boolean isValidForSlot(Slot s, ItemStack is) {
        if (this.inputs.contains(s)) {
            return ReactionChamberRecipes.isValidIngredient(is, this.getHost().getLevel());
        }
        return true;
    }

    @Override
    public int getCurrentProgress() {
        return this.processingTime;
    }

    @Override
    public int getMaxProgress() {
        return this.maxProcessingTime;
    }

    public YesNo getAutoExport() {
        return autoExport;
    }

    public boolean getShowWarning() {
        return this.showWarning;
    }

    public void clearFluid() {
        if (isClientSide()) {
            sendClientAction(FLUSH_FLUID);
            return;
        }

        this.getHost().clearFluid();
    }

    public void clearFluidOut() {
        if (isClientSide()) {
            sendClientAction(FLUSH_FLUID_OUT);
            return;
        }

        this.getHost().clearFluidOut();
    }

    public void configureOutput() {
        if (isClientSide()) {
            sendClientAction(CONFIGURE_OUTPUT);
            return;
        }

        var locator = getLocator();
        if (locator != null && isServerSide()) {
            // Ensure OutputDirectionMenu exists in your 1.18 library packages
            net.pedroksl.advanced_ae.gui.OutputDirectionMenu.open(
                    ((ServerPlayer) this.getPlayer()),
                    getLocator(),
                    this.getHost().getAllowedOutputs());
        }
    }

    @Override
    public ServerPlayer getServerPlayer() {
        if (isClientSide()) {
            return null;
        }
        return ((ServerPlayer) getPlayer());
    }

    @Override
    public ItemStack getCarriedItem() {
        return getCarried();
    }

    @Override
    public void setCarriedItem(ItemStack stack) {
        setCarried(stack);
    }

    @Override
    public boolean canExtractFromTank(int index) {
        return true;
    }

    @Override
    public boolean canInsertInto(int index) {
        return index == 1;
    }

    private final GenericStackInv clientTank = new GenericStackInv(null, GenericStackInv.Mode.STORAGE, 2);

    @Override
    public GenericStackInv getTank() {
        if (isClientSide()) {
            return this.clientTank;
        }
        return this.getHost().getTank();
    }

    public void setClientFluid(int index, FluidStack stack) {
        if (stack.isEmpty()) {
            this.clientTank.setStack(index, null);
        } else {
            this.clientTank.setStack(index, new GenericStack(AEFluidKey.of(stack.getFluid()), stack.getAmount()));
        }
    }
}