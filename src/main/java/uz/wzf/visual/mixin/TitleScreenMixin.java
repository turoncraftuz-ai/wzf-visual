package uz.wzf.visual.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import uz.wzf.visual.config.WzfConfig;
import uz.wzf.visual.ui.WzfTitleScreen;

@Mixin(MinecraftClient.class)
public class TitleScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen wzf$replaceTitleScreen(Screen screen) {
        if (WzfConfig.get().customTitleScreen && screen instanceof TitleScreen) {
            return new WzfTitleScreen();
        }
        return screen;
    }
}
