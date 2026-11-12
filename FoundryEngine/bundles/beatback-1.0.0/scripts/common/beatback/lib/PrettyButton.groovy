package common.beatback.lib

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.util.ARGB

class PrettyButton extends Button {
    Component activeMessage
    Component disabledMessage

    PrettyButton(Component activeMessage, Component disabledMessage, OnPress onPress) {
        super(0, 0, 0, 0, activeMessage, onPress, DEFAULT_NARRATION)
        this.activeMessage = activeMessage
        this.disabledMessage = disabledMessage
    }
    PrettyButton(Component activeMessage, OnPress onPress) {
        this(activeMessage, activeMessage, onPress)
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, (HelperFunctions.id("widget/button_bg${this.isHovered() ? "_active" : ""}")), this.getX(), this.getY(), this.getWidth(), this.getHeight(), ARGB.white(this.alpha))

        this.setMessage(this.active ? this.activeMessage : this.disabledMessage)
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE))
    }
}
