package pl.kolopa.client;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;

/** Własny kursor myszy (z paczki geo-blue) widoczny w menu gry. */
final class Cursor {
    private static long handle = 0;
    private static boolean tried = false;
    private static boolean active = false;

    private static void create() {
        tried = true;
        try (InputStream in = Cursor.class.getResourceAsStream("/assets/kolopa_client/cursor.png")) {
            if (in == null) return;
            BufferedImage img = ImageIO.read(in);
            int w = img.getWidth(), h = img.getHeight();
            ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int p = img.getRGB(x, y);
                buf.put((byte) (p >> 16)).put((byte) (p >> 8)).put((byte) p).put((byte) (p >>> 24));
            }
            buf.flip();
            GLFWImage g = GLFWImage.create();
            g.set(w, h, buf);
            handle = GLFW.glfwCreateCursor(g, 0, 0);
        } catch (Throwable ignored) { handle = 0; }
    }

    /** Wołane co tick: własny kursor tylko gdy otwarty jest ekran (menu). */
    static void update(long window, boolean screenOpen) {
        if (!tried) create();
        if (handle == 0) return;
        boolean want = screenOpen && Cfg.I.cursor;
        if (want != active) { GLFW.glfwSetCursor(window, want ? handle : 0L); active = want; }
    }
}
