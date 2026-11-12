package common.beatback.lib

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.util.ARGB

class PrettyButton extends Button {
    PrettyButton(Component message, OnPress onPress) {
        super(0, 0, 0, 0, message, onPress, DEFAULT_NARRATION)
    }
    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, (HelperFunctions.id("widget/button_bg${this.isHovered() ? "_active" : ""}")), this.getX(), this.getY(), this.getWidth(), this.getHeight(), ARGB.white(this.alpha))
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE))
    }
}
