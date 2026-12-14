package uz.wzf.visual.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import uz.wzf.visual.config.WzfConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WzfTitleScreen extends Screen {
    private static final Identifier BG_TEXTURE = Identifier.of("wzf_visual", "textures/gui/title_bg.jpg");
    private final List<Snowflake> flakes = new ArrayList<>();
    private final Random random = new Random();

    public WzfTitleScreen() {
        super(Text.literal(WzfConfig.get().modTitle));
    }

    @Override
    protected void init() {
        flakes.clear();
        int count = WzfConfig.get().winterSnowParticles ? WzfConfig.get().snowDensity : 0;
        for (int i = 0; i < count; i++) {
            flakes.add(new Snowflake(random.nextFloat() * Math.max(1, width), random.nextFloat() * Math.max(1, height),
                    0.4f + random.nextFloat() * 1.1f, 1 + random.nextInt(2)));
        }

        int btnW = 210;
        int btnH = 22;
        int cx = width / 2;
        int startY = (int) (height * 0.56f);

        addDrawableChild(ButtonWidget.builder(Text.translatable("wzf.menu.singleplayer"),
                b -> client.setScreen(new SelectWorldScreen(this)))
                .dimensions(cx - btnW / 2, startY, btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("wzf.menu.multiplayer"),
                b -> client.setScreen(new MultiplayerScreen(this)))
                .dimensions(cx - btnW / 2, startY + 26, btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Qishki GUI • Kosmetika"),
                b -> client.setScreen(new WzfWinterGuiScreen(this)))
                .dimensions(cx - btnW / 2, startY + 52, btnW, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("wzf.menu.settings"),
                b -> client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(cx - btnW / 2, startY + 78, 102, btnH).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("wzf.menu.quit"),
                b -> client.scheduleStop())
                .dimensions(cx + 3, startY + 78, 105, btnH).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Bosh menyuda standart xira fonni chizmaslik uchun bo'sh qoldiriladi
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Asl WZF VISUAL qishki fon rasmi (MINECRAFT yozuvi o'rniga rasmning o'zidagi WZF VISUAL ishlatiladi)
        context.drawTexture(RenderLayer::getGuiTextured, BG_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height);
        context.fill(0, (int) (height * 0.48f), width, height, 0x5506101E);

        // Qor yog'ishi
        for (Snowflake f : flakes) {
            f.y += f.speed;
            f.x += (float) Math.sin(f.y * 0.03f) * 0.35f;
            if (f.y > height) {
                f.y = -4;
                f.x = random.nextFloat() * width;
            }
            context.fill((int) f.x, (int) f.y, (int) f.x + f.size, (int) f.y + f.size, 0xCCECFEFF);
        }

        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§b" + WzfConfig.get().modTitle + " §7• Fabric 1.21.4 • Qishki Nashr"),
                width / 2, height - 16, 0xE2E8F0);
    }

    private static class Snowflake {
        float x, y, speed;
        int size;
        Snowflake(float x, float y, float speed, int size) {
            this.x = x; this.y = y; this.speed = speed; this.size = size;
        }
    }
}
