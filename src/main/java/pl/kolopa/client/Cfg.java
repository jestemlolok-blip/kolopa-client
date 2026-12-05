package pl.kolopa.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Ustawienia modułów, zapisywane w config/kolopa-client.json */
public class Cfg {
    public boolean fps = true, coords = true, cps = true, keys = true, clock = false;
    public boolean sprint = true, fullbright = false, cursor = true;
    public int zoomFov = 25;

    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static Cfg I = new Cfg();
    static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("kolopa-client.json"); }

    static void load() {
        try { if (Files.exists(file())) I = GSON.fromJson(Files.readString(file()), Cfg.class); } catch (Exception e) { I = new Cfg(); }
        if (I == null) I = new Cfg();
    }
    static void save() { try { Files.writeString(file(), GSON.toJson(I)); } catch (Exception ignored) {} }
}
