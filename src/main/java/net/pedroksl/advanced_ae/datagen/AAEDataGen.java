package net.pedroksl.advanced_ae.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.forge.event.lifecycle.GatherDataEvent;
import net.pedroksl.advanced_ae.AdvancedAE;

import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = AdvancedAE.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AAEDataGen {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
//        DataGenerator gen = event.getGenerator();
//        Path out = gen.getOutputFolder();
//        ExistingFileHelper fileHelper = event.getExistingFileHelper();
//        AAELanguageProvider languageProvider = new AAELanguageProvider(gen);
//
//        gen.addProvider(new AAEModelProvider(gen, fileHelper));
//        gen.addProvider(new AAERecipeProvider(gen));
//        gen.addProvider(new AAELootTableProvider(gen));
//
//        var blockTags = new AAETagProvider.AAEBlockTagProvider(gen, lookup, fileHelper);
//        var itemTags = new AAETagProvider.AAEItemTagProvider(gen, lookup, blockTags.contentsGetter(), fileHelper);
//        gen.addProvider(event.includeServer(), blockTags);
//        gen.addProvider(event.includeServer(), itemTags);
//
//        gen.addProvider(event.includeClient(), languageProvider);
    }
}
