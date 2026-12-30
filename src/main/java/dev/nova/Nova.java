package dev.nova;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class Nova implements ClientModInitializer {
    public static final Module TRIGGER = new Module("TriggerBot", GLFW.GLFW_KEY_R);
    public static final Module SPRINT = new Module("AutoSprint", GLFW.GLFW_KEY_V);
    public static final Module HITBOX = new Module("HitBox", GLFW.GLFW_KEY_H);
    public static final Module HUD = new Module("HUD", GLFW.GLFW_KEY_J);
    public static final List<Module> MODULES = List.of(TRIGGER, SPRINT, HITBOX, HUD);
    public static float hitboxSize = 0.3f;
    private static boolean menuWasDown;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");

    @Override
    public void onInitializeClient() {
        HUD.on = true;
        load();
        ClientTickEvents.END_CLIENT_TICK.register(Nova::tick);
        HudElementRegistry.addLast(Identifier.of("nova", "hud"), (ctx, counter) -> drawHud(ctx));
    }

    static boolean down(MinecraftClient mc, int key) {
        return key > 0 && InputUtil.isKeyPressed(mc.getWindow(), key);
    }

    private static void tick(MinecraftClient mc) {
        boolean free = mc.currentScreen == null && mc.player != null;
        for (Module m : MODULES) {
            boolean d = down(mc, m.key);
            if (free && d && !m.wasDown) toggle(m);
            m.wasDown = d;
        }
        boolean menu = down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (free && menu && !menuWasDown) mc.setScreen(new MenuScreen());
        menuWasDown = menu;
        if (!free) return;

        if (SPRINT.on) mc.options.sprintKey.setPressed(true);

        if (TRIGGER.on && !mc.player.isUsingItem()
                && mc.player.getAttackCooldownProgress(0.5f) >= 0.95f
                && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    static void toggle(Module m) {
        m.on = !m.on;
        if (m == SPRINT && !m.on) MinecraftClient.getInstance().options.sprintKey.setPressed(false);
        save();
    }

    static String keyName(int key) {
        return key <= 0 ? "-" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }

    static int accent(int i) {
        float t = (System.currentTimeMillis() % 3000) / 3000f;
        float w = (float) (Math.sin((t + i * 0.12f) * Math.PI * 2) + 1) / 2;
        int r = (int) (120 + w * -80), g = (int) (90 + w * 130), b = 255;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void drawHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!HUD.on || mc.player == null) return;
        var font = mc.textRenderer;
        String title = "NOVA  |  " + mc.getCurrentFps() + " fps  |  "
                + String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        ctx.fill(4, 4, 14 + font.getWidth(title), 20, 0xB0101018);
        ctx.fill(4, 4, 14 + font.getWidth(title), 5, accent(0));
        ctx.drawTextWithShadow(font, title, 9, 9, 0xFFFFFFFF);

        int y = 4, i = 0, right = ctx.getScaledWindowWidth() - 4;
        for (Module m : MODULES) {
            if (!m.on || m == HUD) continue;
            int x = right - font.getWidth(m.name) - 9;
            ctx.fill(x, y, right, y + 13, 0xB0101018);
            ctx.fill(right - 2, y, right, y + 13, accent(i));
            ctx.drawTextWithShadow(font, m.name, x + 4, y + 3, accent(i++));
            y += 13;
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.key + "," + m.on);
        p.setProperty("size", String.valueOf(hitboxSize));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Nova");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            for (Module m : MODULES) {
                String[] v = p.getProperty(m.name, m.key + "," + m.on).split(",");
                m.key = Integer.parseInt(v[0]);
                m.on = Boolean.parseBoolean(v[1]);
            }
            hitboxSize = Float.parseFloat(p.getProperty("size", "0.3"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
