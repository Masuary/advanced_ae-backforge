package net.pedroksl.advanced_ae.client.widgets;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.pedroksl.advanced_ae.api.IFluidTankHandler;
import net.pedroksl.advanced_ae.api.IFluidTankScreen;
import org.apache.commons.lang3.text.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.pedroksl.advanced_ae.network.LibNetworkHandler;
import net.pedroksl.advanced_ae.network.serverPacket.FluidTankItemUsePacket;
import appeng.client.gui.AEBaseScreen;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;

/**
 * A fluid tank slot. This slot must be constructed in the screen class, which must implement the {@link IFluidTankScreen} interface.
 * That screen needs to be linked to a menu that implements the {@link IFluidTankHandler} interface.
 * The two interfaces provide functionality to handle item use and playing sounds.
 */
public class FluidTankSlot extends AbstractWidget {

    private final AbstractContainerScreen<?> screen;
    private TextureAtlasSprite fluidTexture;

    @Override
    public void updateNarration(NarrationElementOutput output) {}
    private FluidStack content = FluidStack.EMPTY;
    private final int maxLevel;
    private boolean disableRender = false;
    /**
     * The tank's index.
     */
    public final int index;

    /**
     * Constructs a fluid tank slot with initial values.
     * @param screen The screen the tank is attached to.
     * @param index The tank's index.
     * @param x The left-most coordinate of the tank.
     * @param y The top-most coordinate of the tank.
     * @param width The width of the tank.
     * @param height The height of the tank.
     * @param maxLevel The max level of the tank (in buckets).
     */
    public FluidTankSlot(
            AbstractContainerScreen<?> screen, int index, int x, int y, int width, int height, int maxLevel) {
        super(x, y, width, height, new TextComponent(""));
        this.maxLevel = maxLevel;
        this.screen = screen;
        this.index = index;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible) {
            if (this.isValidClickButton(button)) {
                boolean flag = this.clicked(mouseX, mouseY);
                if (flag) {
                    this.playDownSound(Minecraft.getInstance().getSoundManager());
                    handleClick(mouseX, mouseY, button);
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private void handleClick(double mouseX, double mouseY, int button) {
        var stack = screen.getMenu().getCarried();
        if (!stack.isEmpty()) {
            var forgeCap = stack.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY);
            forgeCap.ifPresent(cap -> {
                FluidStack fluidStack = cap.getFluidInTank(0);
                if (fluidStack.getFluid() == this.content.getFluid()
                        || fluidStack.isEmpty()
                        || this.content.isEmpty()) {
                    var actualButton = screen instanceof AEBaseScreen<?> baseScreen
                            ? (baseScreen.isHandlingRightClick() ? 1 : 0)
                            : button;
                    LibNetworkHandler.INSTANCE.sendToServer(new FluidTankItemUsePacket(this.index, actualButton));
                }
            });
        }
    }

    @Override
    public void playDownSound(@NotNull SoundManager handler) {}

    /**
     * Plays sounds depending on if the fluid was inserted or extracted.
     * @param isInsert If the fluid was inserted or extracted.
     */
    public static void playDownSound(boolean isInsert) {
        var handler = Minecraft.getInstance().getSoundManager();
        if (isInsert) {
            handler.play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_EMPTY, 1.0F, 1.0F));
        } else {
            handler.play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_FILL, 1.0F, 1.0F));
        }
    }

    @Override
    public boolean isValidClickButton(int button) {
        return button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
    }

    @Override
    public void render(@NotNull PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible || this.disableRender || this.content.isEmpty()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (this.fluidTexture == null) {
            var properties = this.content.getFluid().getAttributes();
            ResourceLocation textureLocation = properties.getStillTexture(this.content);

            if (textureLocation != null) {
                this.fluidTexture = minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                        .apply(textureLocation);
            }
        }

        if (this.fluidTexture == null) {
            return;
        }

        float levels = (float) this.content.getAmount() / (this.maxLevel * 1000f);
        int usedY = Math.min(this.height, (int) Math.ceil(levels * this.height));

        if (usedY <= 0) {
            return;
        }

        int tintColor = this.content.getFluid().getAttributes().getColor(this.content);

        float red = (tintColor >> 16 & 255) / 255.0F;
        float green = (tintColor >> 8 & 255) / 255.0F;
        float blue = (tintColor & 255) / 255.0F;
        float alpha = (tintColor >> 24 & 255) / 255.0F;

        poseStack.pushPose();
        poseStack.translate(0, 0, 100);

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.setShaderColor(red, green, blue, alpha);

        int currentY = this.y + this.height;

        float tiles = (float) usedY / this.width;

        for (int i = 0; i < Math.ceil(tiles); i++) {
            int size;

            if (tiles - i > 1) {
                size = this.width;
            } else {
                size = (int) Math.ceil((tiles - i) * this.width);
            }

            AbstractContainerScreen.blit(
                    poseStack,
                    this.x,
                    currentY - size,
                    this.getBlitOffset(),
                    this.width,
                    size,
                    this.fluidTexture
            );

            currentY -= size;
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }

    public void renderTankTooltip(PoseStack poseStack, int mouseX, int mouseY) {
        if (!this.visible || !this.active || this.tooltip.isEmpty()) {
            return;
        }

        if (mouseX >= this.x && mouseX < this.x + this.width
                && mouseY >= this.y && mouseY < this.y + this.height) {
            this.screen.renderComponentTooltip(poseStack, this.tooltip, mouseX, mouseY);
        }
    }

    protected void updateWidgetNarration(@NotNull NarrationElementOutput narration) {}

    /**
     * Updates the displayed {@link FluidStack}.
     * @param fluidStack The new fluid stack.
     */
    public void setFluidStack(FluidStack fluidStack) {
        if (fluidStack.isEmpty()) {
            this.content = FluidStack.EMPTY;
            this.disableRender = true;
            updateTooltip(fluidStack);
            return;
        }

        this.disableRender = false;
        boolean updateTexture = this.content.isEmpty() || fluidStack.getFluid() != this.content.getFluid();
        this.content = fluidStack;

        updateTooltip(fluidStack);

        if (updateTexture && !this.content.isEmpty()) {
            this.fluidTexture = null;
        }
    }

    private void updateTooltip(FluidStack stack) {
        if (stack.isEmpty()) {
            this.tooltip = List.of(
                    new TextComponent("Tank Empty"),
                    new TextComponent("0 / " + (this.maxLevel * 1000) + " mB")
                            .withStyle(ChatFormatting.GRAY)
            );
            return;
        }

        this.tooltip = List.of(
                stack.getDisplayName(),

                new TextComponent(
                        stack.getAmount() + " / " + (this.maxLevel * 1000) + " mB"
                ).withStyle(ChatFormatting.GRAY),

                new TextComponent(
                        getModDisplayNameFromId(
                                net.minecraftforge.registries.ForgeRegistries.FLUIDS
                                        .getKey(stack.getFluid()).getNamespace()
                        )
                ).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC)
        );
    }

    private List<Component> tooltip = List.of();

    @SuppressWarnings("deprecation")
    private static String getModDisplayNameFromId(String modId) {
        var container = ModList.get().getModContainerById(modId);

        if (modId.equals("c")) {
            return "Common";
        } else if ((container = ModList.get().getModContainerById(modId)).isPresent()) {
            return container.get().getModInfo().getDisplayName();
        } else {
            container = ModList.get().getModContainerById(modId.replace('_', '-'));
            return container.isPresent()
                    ? container.get().getModInfo().getDisplayName()
                    : WordUtils.capitalizeFully(modId.replace('_', ' '));
        }
    }
}
