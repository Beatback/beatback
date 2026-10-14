package common.beatback.lib

import com.mojang.blaze3d.platform.NativeImage
import common.beatback.levels.FileOrganizer
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.client.renderer.texture.ReloadableTexture
import net.minecraft.client.renderer.texture.TextureContents
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager

class LevelIconTexture extends ReloadableTexture {
    String levelId

    LevelIconTexture(String levelId) {
        super(Common.id(HelperFunctions.BUNDLE_ID, "textures/level_icon/${levelId}"))
        this.levelId = levelId
    }

    @Override
    TextureContents loadContents(ResourceManager resourceManager) {
        return new TextureContents(NativeImage.read(
            FileIO.readBytes(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${levelId}.png"))
        ), null)
    }
}
