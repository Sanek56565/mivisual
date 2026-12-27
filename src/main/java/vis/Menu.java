package vis;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class Menu extends Screen {
    private Mod binding;

    public Menu() { super(Text.literal("MyVisual")); }

    private int x(int i) { return width / 2 - 183 + (i / 8) * 124; }
    private int y(int i) { return height / 2 - 80 + (i % 8) * 20; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        String hint = binding != null ? "Нажми клавишу для " + binding.title + " (ESC - убрать)"
                : "ЛКМ: вкл/выкл   ПКМ: стиль/цвет   СКМ: бинд";
        c.drawCenteredTextWithShadow(textRenderer, hint, width / 2, height / 2 - 96, 0xFFFFFFFF);
        for (Mod m : Mod.values()) {
            int x = x(m.ordinal()), y = y(m.ordinal());
            c.fill(x, y, x + 118, y + 17, m.on ? Config.accent() : 0xD0202028);
            c.drawTextWithShadow(textRenderer, m.title, x + 5, y + 5, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Mod m : Mod.values()) {
            int x = x(m.ordinal()), y = y(m.ordinal());
            if (click.x() < x || click.x() > x + 118 || click.y() < y || click.y() > y + 17) continue;
            if (click.button() == 0) m.on = !m.on;
            else if (click.button() == 2) binding = m;
            else if (m == Mod.COLOR) Config.color = (Config.color + 1) % Config.COLORS.length;
            else if (m == Mod.CROSSHAIR) Config.crosshair = (Config.crosshair + 1) % 3;
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            binding.key = input.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : input.key();
            binding = null;
            Config.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
