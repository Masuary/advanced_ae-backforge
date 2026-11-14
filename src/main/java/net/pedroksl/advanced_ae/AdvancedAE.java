package net.pedroksl.advanced_ae;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ScreenEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.RegistryEvent;
import net.pedroksl.advanced_ae.common.definitions.*;
import net.pedroksl.advanced_ae.common.items.armors.IGridLinkedItem;
import net.pedroksl.advanced_ae.common.patterns.AdvPatternDetailsDecoder;
import net.pedroksl.advanced_ae.events.AAEPlayerEvents;
import net.pedroksl.advanced_ae.network.AAENetworkHandler;
import net.pedroksl.advanced_ae.network.LibNetworkHandler; // From lib
import net.pedroksl.advanced_ae.registry.helpers.LibMenus; // From lib
import net.pedroksl.advanced_ae.recipes.InitRecipeSerializers;
import net.pedroksl.advanced_ae.recipes.InitRecipeTypes;
import net.pedroksl.advanced_ae.util.LibAddons; // From lib

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.features.GridLinkables;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;

public class AdvancedAE {
    public static final String MOD_ID = "advanced_ae";

    static AdvancedAE INSTANCE;

    public AdvancedAE() {
        if (INSTANCE != null) {
            throw new IllegalStateException();
        }
        INSTANCE = this;

        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();

        AAEConfig.register(MOD_ID);

        // Register registries from both AdvancedAE and Lib
        AAEItems.INSTANCE.register(eventBus);
        AAEBlocks.INSTANCE.register(eventBus);
        AAEBlockEntities.INSTANCE.register(eventBus);
        AAEFluids.INSTANCE.register(eventBus);
        AAEMenus.INSTANCE.register(eventBus);

        LibMenus.INSTANCE.register(eventBus);

        eventBus.addListener(this::commonSetup);
        eventBus.addListener(this::imc); // Added IMC event listener
        MinecraftForge.EVENT_BUS.register(this);

        eventBus.addListener(AdvancedAE::initUpgrades);
        eventBus.addGenericListener(RecipeType.class, (RegistryEvent.Register event) -> {
            InitRecipeTypes.init(event.getRegistry());
        });
        eventBus.addGenericListener(RecipeSerializer.class, (RegistryEvent.Register<RecipeSerializer<?>> event) -> {
            InitRecipeSerializers.init(event.getRegistry());
        });

        AAEHotkeysRegistry.INSTANCE.init();
        AAENbt.init();
    }

    public static AdvancedAE instance() {
        return INSTANCE;
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        AAENetworkHandler.INSTANCE.init();
        LibNetworkHandler.INSTANCE.init();
        PatternDetailsHelper.registerDecoder(AdvPatternDetailsDecoder.INSTANCE);
        initGridLinkables();
        AAEPlayerEvents.init();
    }

    private void imc(InterModEnqueueEvent event) {
        if (LibAddons.DARKMODEEVERYWHERE.isLoaded()) {
            InterModComms.sendTo(
                    LibAddons.DARKMODEEVERYWHERE.getModId(),
                    "dme-shaderblacklist",
                    () -> "net.pedroksl.advanced_ae.client.");
        }
    }

    public static void initGridLinkables() {
        GridLinkables.register(AAEItems.QUANTUM_HELMET, IGridLinkedItem.LINKABLE_HANDLER);
        GridLinkables.register(AAEItems.QUANTUM_CHESTPLATE, IGridLinkedItem.LINKABLE_HANDLER);
        GridLinkables.register(AAEItems.QUANTUM_LEGGINGS, IGridLinkedItem.LINKABLE_HANDLER);
        GridLinkables.register(AAEItems.QUANTUM_BOOTS, IGridLinkedItem.LINKABLE_HANDLER);
    }

    private static void initUpgrades(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Upgrades.add(AEItems.SPEED_CARD, AAEBlocks.REACTION_CHAMBER, 4);
            Upgrades.add(AEItems.SPEED_CARD, AAEBlocks.QUANTUM_CRAFTER, 4);
            Upgrades.add(AEItems.REDSTONE_CARD, AAEBlocks.QUANTUM_CRAFTER, 1);
            Upgrades.add(AEItems.SPEED_CARD, AAEItems.STOCK_EXPORT_BUS.get(), 4);
            Upgrades.add(AEItems.CAPACITY_CARD, AAEItems.STOCK_EXPORT_BUS.get(), 4);
            Upgrades.add(AEItems.REDSTONE_CARD, AAEItems.STOCK_EXPORT_BUS.get(), 1);
            Upgrades.add(AEItems.SPEED_CARD, AAEItems.IMPORT_EXPORT_BUS.get(), 4);
            Upgrades.add(AEItems.CAPACITY_CARD, AAEItems.IMPORT_EXPORT_BUS.get(), 4);
            Upgrades.add(AEItems.REDSTONE_CARD, AAEItems.IMPORT_EXPORT_BUS.get(), 1);
            Upgrades.add(AEItems.SPEED_CARD, AAEItems.ADVANCED_IO_BUS.get(), 4);
            Upgrades.add(AEItems.CAPACITY_CARD, AAEItems.ADVANCED_IO_BUS.get(), 4);
            Upgrades.add(AEItems.REDSTONE_CARD, AAEItems.ADVANCED_IO_BUS.get(), 1);
        });
    }

    public static ResourceLocation makeId(String id) {
        return new ResourceLocation(MOD_ID, id);
    }

    @SubscribeEvent
    public void onAdvancedAEScreenOpened(ScreenEvent.InitScreenEvent.Post event) {
        Object screen = event.getScreen();
        if (screen == null) return;
        try {
            Class<?> aeBase = Class.forName("appeng.client.gui.AEBaseScreen");
            if (!aeBase.isInstance(screen)) return;
            Field toolbarField = aeBase.getDeclaredField("verticalToolbar");
            toolbarField.setAccessible(true);
            Object toolbar = toolbarField.get(screen);
            if (toolbar == null) return;
            Field posField = toolbar.getClass().getDeclaredField("position");
            posField.setAccessible(true);
            if (posField.get(toolbar) != null) return;
            Field styleField = aeBase.getDeclaredField("style");
            styleField.setAccessible(true);
            Object style = styleField.get(screen);
            if (style == null) return;
            Method getBounds = aeBase.getDeclaredMethod("getBounds", boolean.class);
            getBounds.setAccessible(true);
            Object bounds = getBounds.invoke(screen, Boolean.TRUE);
            Method getWidget = style.getClass().getMethod("getWidget", String.class);
            Object widgetStyle = getWidget.invoke(style, "verticalToolbar");
            if (widgetStyle == null) return;
            Method resolve = widgetStyle.getClass().getMethod("resolve", bounds.getClass());
            Object point = resolve.invoke(widgetStyle, bounds);
            if (point != null) posField.set(toolbar, point);
        } catch (Throwable ignored) {
        }
    }
}