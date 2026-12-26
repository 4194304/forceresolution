package sh.fluorine.forceresolution;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.Display;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

public class ResolutionHelper {

    private static final int DEFAULT_WIDTH = 854;
    private static final int DEFAULT_HEIGHT = 480;

    private static int forcedWidth = DEFAULT_WIDTH;
    private static int forcedHeight = DEFAULT_HEIGHT;
    private static boolean enabled = true;
    private static boolean loaded = false;
    private static long lastModified = -1L;

    private static File getConfigFile() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/forceresolution");
    }

    public static void loadConfig() {
        loaded = true;
        File configFile = getConfigFile();

        try {
            if (!configFile.exists()) {
                File parent = configFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                Files.write(
                    configFile.toPath(),
                    Arrays.asList(String.valueOf(DEFAULT_WIDTH), String.valueOf(DEFAULT_HEIGHT)),
                    StandardCharsets.UTF_8
                );
                forcedWidth = DEFAULT_WIDTH;
                forcedHeight = DEFAULT_HEIGHT;
                enabled = true;
                lastModified = configFile.lastModified();
                return;
            }

            lastModified = configFile.lastModified();
            List<String> lines = Files.readAllLines(configFile.toPath(), StandardCharsets.UTF_8);

            enabled = false;

            if (lines.size() >= 2 && !lines.get(0).trim().isEmpty() && !lines.get(1).trim().isEmpty()) {
                int w = Integer.parseInt(lines.get(0).trim());
                int h = Integer.parseInt(lines.get(1).trim());
                if (w > 0 && h > 0) {
                    forcedWidth = w;
                    forcedHeight = h;
                    enabled = true;
                }
            }
        } catch (IOException e) {
            System.err.println("[ForceResolution] Failed to read config, disabling");
            e.printStackTrace();
            enabled = false;
        } catch (NumberFormatException e) {
            System.err.println("[ForceResolution] Invalid values, disabling");
            e.printStackTrace();
            enabled = false;
        }
    }

    public static boolean checkAndReload() {
        File configFile = getConfigFile();
        if (!configFile.exists()) {
            return false;
        }

        long currentModified = configFile.lastModified();
        if (currentModified == lastModified) {
            return false;
        }

        boolean prevEnabled = enabled;
        int prevW = forcedWidth;
        int prevH = forcedHeight;

        loadConfig();
		
        return enabled != prevEnabled || (enabled && (forcedWidth != prevW || forcedHeight != prevH));
    }

    public static boolean isEnabled() {
        if (!loaded) {
            loadConfig();
        }
        return enabled;
    }

    public static int getForcedWidth() {
        if (!loaded) {
            loadConfig();
        }
        return enabled ? forcedWidth : Display.getWidth();
    }

    public static int getForcedHeight() {
        if (!loaded) {
            loadConfig();
        }
        return enabled ? forcedHeight : Display.getHeight();
    }

    public static int remapMouseX(int rawX) {
        if (!isEnabled()) return rawX;
        int winW = Display.getWidth();
        if (winW <= 0) return 0;
        int scaledX = Math.round((rawX / (float) winW) * forcedWidth);
        return MathHelper.clamp_int(scaledX, 0, forcedWidth - 1);
    }

    public static int remapMouseY(int rawY) {
        if (!isEnabled()) return rawY;
        int winH = Display.getHeight();
        if (winH <= 0) return 0;
        int scaledY = Math.round((rawY / (float) winH) * forcedHeight);
        return MathHelper.clamp_int(scaledY, 0, forcedHeight - 1);
    }
}
