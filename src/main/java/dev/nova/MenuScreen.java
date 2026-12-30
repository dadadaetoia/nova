package dev.nova;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 220, ROW = 22;
    private Module binding;

    MenuScreen() {
        super(Text.literal("Nova"));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = (width - W) / 2, y = height / 2 - 60;
        ctx.fill(x, y - 24, x + W, y + Nova.MODULES.size() * ROW + 30, 0xE0101018);
        ctx.fill(x, y - 24, x + W, y - 22, Nova.accent(0));
        ctx.drawCenteredTextWithShadow(textRenderer, "NOVA CLIENT", width / 2, y - 15, Nova.accent(1));
        int i = 0;
        for (Module m : Nova.MODULES) {
            int ry = y + i++ * ROW;
            boolean hover = mx >= x && mx < x + W && my >= ry && my < ry + ROW;
            if (hover) ctx.fill(x + 4, ry, x + W - 4, ry + ROW - 2, 0x30FFFFFF);
            if (m.on) ctx.fill(x + 4, ry, x + 6, ry + ROW - 2, Nova.accent(i));
            String name = m == Nova.HITBOX ? m.name + String.format(" +%.1f", Nova.hitboxSize) : m.name;
            ctx.drawTextWithShadow(textRenderer, name, x + 12, ry + 6, m.on ? 0xFFFFFFFF : 0xFF808090);
            String key = binding == m ? "[...]" : "[" + Nova.keyName(m.key) + "]";
            ctx.drawTextWithShadow(textRenderer, key, x + W - 10 - textRenderer.getWidth(key), ry + 6, 0xFFA0A0C0);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "ЛКМ вкл/выкл | ПКМ бинд | колесо: хитбокс",
                width / 2, y + i * ROW + 12, 0xFF707080);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = (width - W) / 2, y = height / 2 - 60;
        int index = (int) Math.floor((click.y() - y) / ROW);
        if (click.x() >= x && click.x() < x + W && index >= 0 && index < Nova.MODULES.size()) {
            Module m = Nova.MODULES.get(index);
            if (click.button() == 0) Nova.toggle(m);
            else if (click.button() == 1) binding = m;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Nova.hitboxSize = Math.max(0.1f, Math.min(1.0f, Nova.hitboxSize + (float) Math.signum(vertical) * 0.1f));
        Nova.save();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            int key = input.key();
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? 0 : key;
            binding.wasDown = true;
            binding = null;
            Nova.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
