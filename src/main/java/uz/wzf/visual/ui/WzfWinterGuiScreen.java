package uz.wzf.visual.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import uz.wzf.visual.config.WzfConfig;

public class WzfWinterGuiScreen extends Screen {
    private final Screen parent;

    public WzfWinterGuiScreen(Screen parent) {
        super(Text.literal("WZF Visual Qishki GUI"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        WzfConfig cfg = WzfConfig.get();
        int panelW = 340;
        int left = (width - panelW) / 2;
        int y = Math.max(40, height / 2 - 110);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Shlyapa: " + labelHat(cfg.hat)),
                b -> {
                    cfg.hat = switch (cfg.hat) {
                        case "crown" -> "santa";
                        case "santa" -> "none";
                        default -> "crown";
                    };
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 32, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Qanot (Elytrasiz): " + labelWing(cfg.wings)),
                b -> {
                    cfg.wings = switch (cfg.wings) {
                        case "fire_dragon" -> "frost_wings";
                        case "frost_wings" -> "none";
                        default -> "fire_dragon";
                    };
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 60, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Hamroh (Pet): " + labelPet(cfg.pet)),
                b -> {
                    cfg.pet = switch (cfg.pet) {
                        case "ghost" -> "snow_wolf";
                        case "snow_wolf" -> "none";
                        default -> "ghost";
                    };
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 88, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Qishki HUD & Armor/Potion: " + (cfg.showArmorHud ? "YOQILGAN" : "O'CHIK")),
                b -> {
                    boolean next = !cfg.showArmorHud;
                    cfg.showTopInfoBar = next;
                    cfg.showArmorHud = next;
                    cfg.showPotionsHud = next;
                    cfg.showGlassHotbar = next;
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 116, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("CPS & Tugmalar (WASD): " + (cfg.showKeystrokesHud ? "YOQILGAN" : "O'CHIK")),
                b -> {
                    boolean next = !cfg.showKeystrokesHud;
                    cfg.showKeystrokesHud = next;
                    cfg.showCpsHud = next;
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 144, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("FPS Boost (Zarracha + Soya + Tuman): " + (cfg.fpsBoostEnabled ? "YOQILGAN" : "O'CHIK")),
                b -> {
                    cfg.fpsBoostEnabled = !cfg.fpsBoostEnabled;
                    cfg.limitParticles = cfg.fpsBoostEnabled;
                    cfg.disableEntityShadows = cfg.fpsBoostEnabled;
                    cfg.fastWeatherAndFog = cfg.fpsBoostEnabled;
                    WzfConfig.save();
                    clearAndInit();
                }).dimensions(left + 16, y + 172, panelW - 32, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Saqlash va Yopish"),
                b -> close()).dimensions(left + 90, y + 206, panelW - 180, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelW = 340;
        int panelH = 244;
        int left = (width - panelW) / 2;
        int top = Math.max(40, height / 2 - 110);

        // Muzli shisha (Winter frosted GUI)
        context.fill(left, top, left + panelW, top + panelH, 0xC8091A2E);
        context.drawBorder(left, top, panelW, panelH, 0xAA7DD3FC);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§b❄ WZF VISUAL — Qishki Sozlamalar ❄"),
                width / 2, top + 12, 0xE0F2FE);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    private static String labelHat(String hat) {
        return switch (hat) {
            case "crown" -> "Oltin Toj (2-rasm)";
            case "santa" -> "Qishki Qalpoq";
            default -> "O'chirilgan";
        };
    }

    private static String labelWing(String wings) {
        return switch (wings) {
            case "fire_dragon" -> "Olovli Qanot (2-rasm)";
            case "frost_wings" -> "Muzli Qanot";
            default -> "O'chirilgan";
        };
    }

    private static String labelPet(String pet) {
        return switch (pet) {
            case "ghost" -> "Arvoh Pet (2-rasm)";
            case "snow_wolf" -> "Qor Bo'risi";
            default -> "O'chirilgan";
        };
    }
}
