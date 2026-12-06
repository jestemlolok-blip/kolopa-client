package pl.kolopa.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class KolopaClient implements ClientModInitializer {
    public static final int ORANGE = 0xFFFF9F43, PINK = 0xFFFF4D8D, INK = 0xB00D0919, WHITE = 0xFFFFFFFF;
    static KeyMapping menuKey, zoomKey;
    static int savedFov = -1;
    static boolean lmbDown, rmbDown;
    static final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();

    @Override
    public void onInitializeClient() {
        Cfg.load();
        // Własna czcionka w całej grze (menu, ekwipunek, czat, HUD). Pakiet można wyłączyć w menu Paczki zasobów.
        try {
            FabricLoader.getInstance().getModContainer("kolopa_client").ifPresent(c ->
                ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath("kolopa_client", "kolopa_font"), c,
                    Component.literal("KOLOPA Font"), ResourcePackActivationType.DEFAULT_ENABLED));
        } catch (Throwable t) { System.err.println("[KOLOPA] czcionka: " + t); }
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.kolopa_client.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "KOLOPA Client"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.kolopa_client.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "KOLOPA Client"));
        ClientTickEvents.END_CLIENT_TICK.register(KolopaClient::tick);
        HudRenderCallback.EVENT.register(KolopaClient::hud);
    }

    static void tick(Minecraft mc) {
        long win = mc.getWindow().getWindow();
        Cursor.update(win, mc.screen != null);
        while (menuKey.consumeClick()) mc.setScreen(new KolopaScreen());
        // CPS: zbocze naciśnięcia przycisku myszy
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (l && !lmbDown && mc.screen == null) clicks.add(System.currentTimeMillis());
        lmbDown = l;
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        if (mc.player == null) return;
        // zoom (trzymaj C)
        if (zoomKey.isDown()) {
            if (savedFov < 0) savedFov = mc.options.fov().get();
            mc.options.fov().set(Cfg.I.zoomFov);
        } else if (savedFov >= 0) { mc.options.fov().set(savedFov); savedFov = -1; }
        // auto sprint
        if (Cfg.I.sprint && mc.options.keyUp.isDown() && !mc.player.isUsingItem() && !mc.player.horizontalCollision) mc.options.keySprint.setDown(true);
        // pełna jasność (lokalny efekt widzenia w nocy)
        if (Cfg.I.fullbright) mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
    }

    static void hud(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen instanceof KolopaScreen || mc.player == null) return;
        int y = 6;
        if (Cfg.I.fps) y = line(g, mc, "FPS", mc.fpsString.split(" ")[0], y);
        if (Cfg.I.coords) y = line(g, mc, "XYZ", (int) mc.player.getX() + " " + (int) mc.player.getY() + " " + (int) mc.player.getZ(), y);
        if (Cfg.I.cps) y = line(g, mc, "CPS", String.valueOf(clicks.size()), y);
        if (Cfg.I.clock) y = line(g, mc, "CZAS", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")), y);
        if (Cfg.I.keys) keys(g, mc, y + 4);
    }

    static int line(GuiGraphics g, Minecraft mc, String k, String v, int y) {
        int w = mc.font.width(k + "  " + v) + 12;
        g.fill(6, y, 6 + w, y + 14, INK);
        g.fill(6, y, 8, y + 14, ORANGE);
        g.drawString(mc.font, k, 12, y + 3, ORANGE, true);
        g.drawString(mc.font, v, 12 + mc.font.width(k + "  "), y + 3, WHITE, true);
        return y + 16;
    }

    static void keys(GuiGraphics g, Minecraft mc, int y) {
        key(g, mc, "W", 28, y, mc.options.keyUp.isDown());
        key(g, mc, "A", 6, y + 22, mc.options.keyLeft.isDown());
        key(g, mc, "S", 28, y + 22, mc.options.keyDown.isDown());
        key(g, mc, "D", 50, y + 22, mc.options.keyRight.isDown());
    }

    static void key(GuiGraphics g, Minecraft mc, String s, int x, int y, boolean on) {
        g.fillGradient(x, y, x + 20, y + 20, on ? ORANGE : INK, on ? PINK : INK);
        g.drawString(mc.font, s, x + 10 - mc.font.width(s) / 2, y + 6, on ? 0xFF1A0B00 : WHITE, false);
    }
}
