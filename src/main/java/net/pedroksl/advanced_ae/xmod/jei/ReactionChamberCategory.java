package net.pedroksl.advanced_ae.xmod.jei;

import java.util.Arrays;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.pedroksl.advanced_ae.AdvancedAE;
import net.pedroksl.advanced_ae.client.widgets.FluidTankSlot;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEText;
import net.pedroksl.advanced_ae.recipes.ReactionChamberRecipe;

import appeng.core.AppEng;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

public class ReactionChamberCategory implements IRecipeCategory<ReactionChamberRecipe> {

    public static final RecipeType<ReactionChamberRecipe> RECIPE_TYPE =
            RecipeType.create(AdvancedAE.MOD_ID, "reaction_chamber", ReactionChamberRecipe.class);

    private static final ResourceLocation BACKGROUND = AppEng.makeId("textures/guis/reaction_chamber.png");

    private final IDrawable icon;

    private final IDrawable background;

    private final IDrawableAnimated progress;

    private final IDrawableStatic bolt;

    public ReactionChamberCategory(IJeiHelpers helpers) {
        IGuiHelper guiHelper = helpers.getGuiHelper();
        background = guiHelper.createDrawable(BACKGROUND, 5, 15, 168, 75);
        icon = guiHelper.createDrawableItemStack(AAEBlocks.REACTION_CHAMBER.stack());

        IDrawableStatic progressDrawable = guiHelper.createDrawable(BACKGROUND, 176, 0, 6, 18);
        this.progress =
                guiHelper.createAnimatedDrawable(progressDrawable, 40, IDrawableAnimated.StartDirection.BOTTOM, false);

        bolt = guiHelper
                .drawableBuilder(JEIPlugin.TEXTURE, 0, 0, 10, 12)
                .setTextureSize(32, 32)
                .build();
    }

    @Override
    public RecipeType<ReactionChamberRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public Component getTitle() {
        return AAEText.EmiReactionChamber.text();
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ReactionChamberRecipe classRecipe, IFocusGroup focuses) {
        var index = 0;
        var inputs = classRecipe.getInputs();
        for (var in : inputs) {
            var x = 37 + index % 3 * 18;
            var y = 9 + index / 3 * 18;
            if (!in.isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                        .addIngredients(
                                Ingredient.of(Arrays.stream(in.getIngredient().getItems())
                                        .map(oldStack -> {
                                            ItemStack copy = oldStack.copy();
                                            copy.setCount(in.getAmount());
                                            return copy;
                                        })));
            }
            index++;
        }

        if (classRecipe.getFluid() != null) {
            var fluid = classRecipe.getFluid();
            builder.addSlot(RecipeIngredientRole.INPUT, 4, 6)
                    .setFluidRenderer(16000, false, 16, 58)
                    .addIngredients(
                            ForgeTypes.FLUID_STACK,
                            java.util.List.of(new net.minecraftforge.fluids.FluidStack(
                                    fluid.getIngredient(),
                                    (int) fluid.getAmount()
                            ))
                    );
        }

        if (classRecipe.isItemOutput()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 113, 28)
                    .addItemStack(classRecipe.getResultItem());
        } else {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 146, 6)
                    .setFluidRenderer(16000, false, 16, 58)
                    .addIngredients(
                            ForgeTypes.FLUID_STACK,
                            java.util.List.of(new net.minecraftforge.fluids.FluidStack(
                                    classRecipe.getResultFluid().getFluid(),
                                    (int) classRecipe.getResultFluid().getAmount()
                            ))
                    );
        }
    }

    @Override
    public void draw(
            ReactionChamberRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            PoseStack guiGraphics,
            double mouseX,
            double mouseY) {
        this.background.draw(guiGraphics);

        this.progress.draw(guiGraphics, 135, 27);

        var font = Minecraft.getInstance().font;
        var text = AAEText.ReactionChamberEnergy.text(recipe.getEnergy() / 1000);
        FormattedCharSequence formattedcharsequence = text.getVisualOrderText();
        var textX = getWidth() / 2 + 4 - font.width(formattedcharsequence) / 2;

        Integer colorObj = ChatFormatting.DARK_GRAY.getColor();
        int textColor = colorObj != null ? colorObj : 0x555555;

        font.draw(guiGraphics, formattedcharsequence, textX, 66, textColor);

        bolt.draw(guiGraphics, textX - 12, 64);
    }
}