package uz.wzf.visual.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import uz.wzf.visual.config.WzfConfig;

import java.util.ArrayDeque;
import java.util.Deque;

public class WzfHudRenderer {
    private static final Deque<Long> LMB_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RMB_CLICKS = new ArrayDeque<>();

    public static void recordMouseClick(int button) {
        long now = System.currentTimeMillis();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            synchronized (LMB_CLICKS) { LMB_CLICKS.addLast(now); }
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            synchronized (RMB_CLICKS) { RMB_CLICKS.addLast(now); }
        }
    }

    public static int getCps(boolean left) {
        long cutoff = System.currentTimeMillis() - 1000L;
        Deque<Long> q = left ? LMB_CLICKS : RMB_CLICKS;
        synchronized (q) {
            while (!q.isEmpty() && q.peekFirst() <= cutoff) {
                q.pollFirst();
            }
            return q.size();
        }
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        WzfConfig cfg = WzfConfig.get();

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        int lmbCps = getCps(true);
        int rmbCps = getCps(false);

        // 1. Yuqori markaziy panel (2-rasmdagidek shaffof qishki panel)
        if (cfg.showTopInfoBar) {
            String info = "❄ " + cfg.modTitle + "  |  " + client.getCurrentFps() + " FPS";
            int textW = client.textRenderer.getWidth(info);
            int pillW = textW + 24;
            int px = (w - pillW) / 2;
            context.fill(px, 8, px + pillW, 26, 0x990B1A2C);
            context.drawBorder(px, 8, pillW, 18, 0x887DD3FC);
            context.drawCenteredTextWithShadow(client.textRenderer, info, w / 2, 13, 0xE0F2FE);
        }

        // 2. Chap yuqori Keystrokes (W A S D / LMB / RMB / SPACE) + CPS ko'rsatgich
        if (cfg.showKeystrokesHud) {
            int kx = 12;
            int ky = 12;
            int box = 24;
            int gap = 3;

            drawKey(context, client, "W", kx + box + gap, ky, box, box, client.options.forwardKey.isPressed());
            drawKey(context, client, "A", kx, ky + box + gap, box, box, client.options.leftKey.isPressed());
            drawKey(context, client, "S", kx + box + gap, ky + box + gap, box, box, client.options.backKey.isPressed());
            drawKey(context, client, "D", kx + (box + gap) * 2, ky + box + gap, box, box, client.options.rightKey.isPressed());

            int mouseY = ky + (box + gap) * 2;
            int halfW = (box * 3 + gap * 2 - gap) / 2;
            String lmbLabel = cfg.showCpsHud ? "LMB " + lmbCps : "LMB";
            String rmbLabel = cfg.showCpsHud ? "RMB " + rmbCps : "RMB";
            drawKey(context, client, lmbLabel, kx, mouseY, halfW, 20, client.options.attackKey.isPressed());
            drawKey(context, client, rmbLabel, kx + halfW + gap, mouseY, halfW, 20, client.options.useKey.isPressed());

            drawKey(context, client, "SPACE", kx, mouseY + 23, box * 3 + gap * 2, 16, client.options.jumpKey.isPressed());
        } else if (cfg.showCpsHud) {
            String cpsText = "CPS  " + lmbCps + " | " + rmbCps;
            int cw = client.textRenderer.getWidth(cpsText) + 18;
            context.fill(12, 12, 12 + cw, 30, 0x990B1A2C);
            context.drawBorder(12, 12, cw, 18, 0x887DD3FC);
            context.drawCenteredTextWithShadow(client.textRenderer, cpsText, 12 + cw / 2, 17, 0xE0F2FE);
        }

        // 3. O'ng pastki Armor Durability % (2-rasmdagidek)
        if (cfg.showArmorHud) {
            int boxW = 148;
            int bx = w - boxW - 12;
            int by = h - 38;
            context.fill(bx, by, bx + boxW, by + 28, 0x990B1A2C);
            context.drawBorder(bx, by, boxW, 28, 0x887DD3FC);

            int slotX = bx + 8;
            for (ItemStack armor : client.player.getInventory().armor) {
                if (!armor.isEmpty() && armor.isDamageable()) {
                    int pct = Math.max(0, Math.round(100f * (armor.getMaxDamage() - armor.getDamage()) / armor.getMaxDamage()));
                    context.drawItem(armor, slotX, by + 2);
                    context.drawTextWithShadow(client.textRenderer, pct + "%", slotX + 1, by + 18, 0xF8FAFC);
                }
                slotX += 34;
            }
        }

        // 4. O'ng pastki Potions HUD
        if (cfg.showPotionsHud && !client.player.getStatusEffects().isEmpty()) {
            int pw = 134;
            int px = w - pw - 12;
            int py = h - 90;
            context.fill(px, py, px + pw, py + 44, 0x990B1A2C);
            context.drawBorder(px, py, pw, 44, 0x887DD3FC);
            context.drawTextWithShadow(client.textRenderer, "Potions", px + 8, py + 6, 0xBAE6FD);

            int rowY = py + 18;
            for (StatusEffectInstance eff : client.player.getStatusEffects()) {
                int sec = eff.getDuration() / 20;
                String dur = String.format("%d:%02d", sec / 60, sec % 60);
                String name = eff.getEffectType().value().getName().getString();
                context.drawTextWithShadow(client.textRenderer, name + " " + dur, px + 8, rowY, 0xF1F5F9);
                rowY += 12;
                if (rowY > py + 34) break;
            }
        }
    }

    private static void drawKey(DrawContext context, MinecraftClient client, String label,
                                int x, int y, int w, int h, boolean pressed) {
        int bg = pressed ? 0xCC38BDF8 : 0x990B1A2C;
        int border = pressed ? 0xFFE0F2FE : 0x887DD3FC;
        int textCol = pressed ? 0x082F49 : 0xE0F2FE;
        context.fill(x, y, x + w, y + h, bg);
        context.drawBorder(x, y, w, h, border);
        context.drawCenteredTextWithShadow(client.textRenderer, label, x + w / 2, y + (h - 8) / 2, textCol);
    }
}
