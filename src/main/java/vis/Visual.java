package vis;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class Visual implements ClientModInitializer {
    private static KeyBinding menuKey, zoomKey;
    private final Set<Integer> held = new HashSet<>();
    private final Set<String> effects = new HashSet<>();
    private int combo, hits;
    private long lastHit, noticeUntil, targetUntil;
    private String notice = "";
    private LivingEntity target;

    public static boolean zooming() { return zoomKey != null && zoomKey.isPressed(); }

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("myvisual", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Меню MyVisual", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                combo++;
                hits++;
                lastHit = System.currentTimeMillis();
                target = living;
                targetUntil = lastHit + 4000;
                if (Mod.HIT_SOUND.on) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.8f);
            }
            return ActionResult.PASS;
        });
        HudElementRegistry.addLast(Identifier.of("myvisual", "hud"), (c, t) -> hud(c));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, old -> (c, t) -> {
            if (Mod.CROSSHAIR.on) crosshair(c);
            else old.render(c, t);
        });
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new Menu());
        if (mc.player == null) return;
        for (Mod m : Mod.values()) {
            if (m.key < 0) continue;
            boolean down = mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (!down) held.remove(m.key * 100 + m.ordinal());
            else if (held.add(m.key * 100 + m.ordinal()) && Mod.HOTKEYS.on) {
                m.on = !m.on;
                Config.save();
            }
        }
        long now = System.currentTimeMillis();
        if (mc.player.hurtTime > 0 || now - lastHit > 3000) combo = 0;
        Set<String> current = new HashSet<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            current.add(e.getEffectType().value().getName().getString());
        }
        for (String name : current) if (!effects.contains(name)) { notice = "+ " + name; noticeUntil = now + 2500; }
        for (String name : effects) if (!current.contains(name)) { notice = "- " + name; noticeUntil = now + 2500; }
        effects.clear();
        effects.addAll(current);
    }

    private static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x, y, color);
    }

    private static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0x90101018);
        c.fill(x, y, x + 2, y + h, Config.accent());
    }

    private static void label(DrawContext c, String s, int x, int y) {
        panel(c, x, y, MinecraftClient.getInstance().textRenderer.getWidth(s) + 10, 13);
        text(c, s, x + 6, y + 3, 0xFFFFFFFF);
    }

    private static void item(DrawContext c, ItemStack stack, int x, int y) {
        c.drawItem(stack, x, y);
        c.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stack, x, y);
    }

    private void crosshair(DrawContext c) {
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2, col = Config.accent();
        if (Config.crosshair == 0) {
            c.fill(x - 1, y - 1, x + 1, y + 1, col);
        } else if (Config.crosshair == 1) {
            c.fill(x - 6, y, x - 2, y + 1, col);
            c.fill(x + 3, y, x + 7, y + 1, col);
            c.fill(x, y - 6, x + 1, y - 2, col);
            c.fill(x, y + 3, x + 1, y + 7, col);
        } else {
            c.fill(x - 4, y - 4, x + 5, y - 3, col);
            c.fill(x - 4, y + 4, x + 5, y + 5, col);
            c.fill(x - 4, y - 3, x - 3, y + 4, col);
            c.fill(x + 4, y - 3, x + 5, y + 4, col);
        }
    }

    private void hud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        long now = System.currentTimeMillis();
        float hp = p.getHealth();

        if (Mod.DIM.on) c.fill(0, 0, w, h, 0x30000000);
        if (Mod.LOW_HP.on && hp <= 8) {
            c.fill(0, 0, w, 6, 0x90FF0000);
            c.fill(0, h - 6, w, h, 0x90FF0000);
            text(c, "LOW HP", w / 2 - 18, h / 2 + 16, 0xFFFF5555);
        }

        int y = 4;
        if (Mod.WATERMARK.on) { label(c, "MyVisual | 1.21.11", 4, y); y += 16; }
        if (Mod.INFO.on) {
            PlayerListEntry entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            label(c, "FPS " + mc.getCurrentFps() + " | Ping " + (entry == null ? 0 : entry.getLatency()), 4, y);
            y += 16;
        }
        if (Mod.COORDS.on) {
            label(c, Mod.STREAMER.on ? "XYZ: скрыто" : String.format("XYZ %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()), 4, y);
            y += 16;
        }
        if (Mod.COMBO.on) { label(c, "Combo " + combo, 4, y); y += 16; }
        if (Mod.HITS.on) { label(c, "Hits " + hits, 4, y); y += 16; }
        if (Mod.SATURATION.on) { label(c, String.format("Saturation %.1f", p.getHungerManager().getSaturationLevel()), 4, y); y += 16; }
        if (Mod.EFFECTS.on) {
            for (StatusEffectInstance e : p.getStatusEffects()) {
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                label(c, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, 4, y);
                y += 14;
            }
        }

        if (Mod.ARRAYLIST.on) {
            int ay = 4;
            var list = Arrays.stream(Mod.values()).filter(m -> m.on)
                    .sorted(Comparator.comparingInt((Mod m) -> -mc.textRenderer.getWidth(m.title))).toList();
            for (Mod m : list) {
                text(c, m.title, w - 4 - mc.textRenderer.getWidth(m.title), ay, Config.accent());
                ay += 10;
            }
        }

        if (Mod.TARGET.on && target != null && now < targetUntil && target.isAlive()) {
            int x = w / 2 + 20, ty = h / 2 + 20;
            panel(c, x, ty, 120, 32);
            text(c, Mod.STREAMER.on ? "Игрок" : target.getName().getString(), x + 7, ty + 5, 0xFFFFFFFF);
            text(c, String.format("%.1f HP", target.getHealth()), x + 7, ty + 16, 0xFFCCCCCC);
            float part = Math.min(1f, target.getHealth() / Math.max(1f, target.getMaxHealth()));
            c.fill(x + 7, ty + 27, x + 7 + (int) (106 * part), ty + 29, Config.accent());
        }

        if (Mod.ARMOR.on) {
            int x = w / 2 + 100;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                item(c, p.getEquippedStack(slot), x, h - 20);
                x += 18;
            }
        }

        if (Mod.TOTEMS.on) {
            int count = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? 1 : 0;
            for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count++;
            c.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), w / 2 - 118, h - 20);
            text(c, "x" + count, w / 2 - 134, h - 15, 0xFFFFFFFF);
        }

        if (Mod.COOLDOWNS.on) {
            int x = w / 2 - 80;
            Set<Object> seen = new HashSet<>();
            for (int i = 0; i < 36; i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isEmpty() || !seen.add(s.getItem())) continue;
                float left = p.getItemCooldownManager().getCooldownProgress(s, 0);
                if (left <= 0) continue;
                c.drawItem(s, x, h / 2 + 60);
                text(c, (int) (left * 100) + "%", x, h / 2 + 78, 0xFFFFFFFF);
                x += 26;
            }
        }

        if (Mod.INVENTORY.on) {
            int x = w - 168, iy = h - 82;
            panel(c, x - 4, iy - 3, 170, 58);
            for (int i = 9; i < 36; i++) item(c, p.getInventory().getStack(i), x + (i - 9) % 9 * 18, iy + (i - 9) / 9 * 18);
        }

        if (Mod.KEYS.on) {
            int ky = h - 68;
            key(c, "W", mc.options.forwardKey, 26, ky, 18);
            key(c, "A", mc.options.leftKey, 6, ky + 20, 18);
            key(c, "S", mc.options.backKey, 26, ky + 20, 18);
            key(c, "D", mc.options.rightKey, 46, ky + 20, 18);
            key(c, "LMB", mc.options.attackKey, 6, ky + 40, 28);
            key(c, "RMB", mc.options.useKey, 36, ky + 40, 28);
        }

        if (Mod.NOTIFY.on && now < noticeUntil) label(c, notice, w / 2 - 40, 30);
    }

    private static void key(DrawContext c, String name, KeyBinding k, int x, int y, int width) {
        c.fill(x, y, x + width, y + 18, k.isPressed() ? Config.accent() : 0x90101018);
        text(c, name, x + (width - MinecraftClient.getInstance().textRenderer.getWidth(name)) / 2, y + 5, 0xFFFFFFFF);
    }
}
