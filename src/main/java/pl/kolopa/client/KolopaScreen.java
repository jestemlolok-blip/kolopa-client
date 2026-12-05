package pl.kolopa.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu KOLOPA Client (prawy Shift): przełączniki modułów. */
public class KolopaScreen extends Screen {
    interface Get { boolean get(); }
    interface Set { void set(boolean v); }
    record Mod(String name, Get get, Set set) {}
    private final Mod[] mods = {
        new Mod("FPS", () -> Cfg.I.fps, v -> Cfg.I.fps = v),
        new Mod("Współrzędne", () -> Cfg.I.coords, v -> Cfg.I.coords = v),
        new Mod("CPS", () -> Cfg.I.cps, v -> Cfg.I.cps = v),
        new Mod("Klawisze WASD", () -> Cfg.I.keys, v -> Cfg.I.keys = v),
        new Mod("Zegar", () -> Cfg.I.clock, v -> Cfg.I.clock = v),
        new Mod("Auto sprint", () -> Cfg.I.sprint, v -> Cfg.I.sprint = v),
        new Mod("Pełna jasność", () -> Cfg.I.fullbright, v -> Cfg.I.fullbright = v),
        new Mod("Własny kursor", () -> Cfg.I.cursor, v -> Cfg.I.cursor = v),
    };

    public KolopaScreen() { super(Component.literal("KOLOPA Client")); }

    private static Component label(Mod m) { return Component.literal(m.name() + ": " + (m.get().get() ? "§aWŁ" : "§cWYŁ")); }

    @Override
    protected void init() {
        int cols = 2, bw = 140, bh = 22, gap = 6, x0 = width / 2 - (cols * bw + gap) / 2, y0 = height / 2 - 70;
        for (int i = 0; i < mods.length; i++) {
            Mod m = mods[i];
            int x = x0 + (i % cols) * (bw + gap), y = y0 + (i / cols) * (bh + gap);
            addRenderableWidget(Button.builder(label(m), b -> { m.set().set(!m.get().get()); b.setMessage(label(m)); Cfg.save(); })
                .bounds(x, y, bw, bh).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
            .bounds(width / 2 - 60, y0 + 4 * (bh + gap) + 8, 120, bh).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float dt) {
        g.fillGradient(0, 0, width, height, 0xC00D0919, 0xC02A1146);
        int pw = 312, ph = 200, px = width / 2 - pw / 2, py = height / 2 - 100;
        g.fill(px, py, px + pw, py + ph, 0xE00D0919);
        g.fillGradient(px, py, px + pw, py + 3, KolopaClient.ORANGE, KolopaClient.PINK);
        g.drawCenteredString(font, "KOLOPA CLIENT", width / 2, py + 10, KolopaClient.ORANGE);
        g.drawCenteredString(font, "§7Prawy Shift – menu · C – zoom", width / 2, py + 22, KolopaClient.WHITE);
        super.render(g, mx, my, dt);
    }

    @Override public void onClose() { Cfg.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
