package com.aegis.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DedylkaVisualClient implements ClientModInitializer {

    public static boolean stretchHud = false;
    public static boolean autoShift = false;
    public static boolean blackHitboxes = false;
    public static boolean springSwing = false;
    public static int aspectPreset = 0;

    private static int originalWidth;
    private static int originalHeight;

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("dedylka-client.properties");

    private static KeyBinding openMenuKey;

    @Override
    @SuppressWarnings("deprecation")
    public void onInitializeClient() {
        loadConfig();

        openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.dedylka.open_menu",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        "category.dedylka.client"
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {

            // Запоминаем размер окна после его создания.
            if (originalWidth == 0 || originalHeight == 0) {
                if (mc.getWindow() != null) {
                    originalWidth = mc.getWindow().getWidth();
                    originalHeight = mc.getWindow().getHeight();
                }
            }

            while (openMenuKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new DedylkaMenuScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                AegisHud.render(drawContext)
        );
    }

    public static void loadConfig() {
        if (!Files.exists(CONFIG_PATH)) {
            return;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);

            stretchHud = Boolean.parseBoolean(
                    properties.getProperty("stretchHud", "false"));

            autoShift = Boolean.parseBoolean(
                    properties.getProperty("autoShift", "false"));

            blackHitboxes = Boolean.parseBoolean(
                    properties.getProperty("blackHitboxes", "false"));

            springSwing = Boolean.parseBoolean(
                    properties.getProperty("springSwing", "false"));

            int loadedPreset = Integer.parseInt(
                    properties.getProperty("aspectPreset", "0"));

            aspectPreset = loadedPreset >= 0 && loadedPreset <= 4
                    ? loadedPreset : 0;

        } catch (IOException | NumberFormatException e) {
            System.err.println(
                    "DEDYLKA: Could not load config: " + e.getMessage());
        }
    }

    public static void saveConfig() {
        Properties properties = new Properties();

        properties.setProperty("stretchHud", String.valueOf(stretchHud));
        properties.setProperty("autoShift", String.valueOf(autoShift));
        properties.setProperty("blackHitboxes", String.valueOf(blackHitboxes));
        properties.setProperty("springSwing", String.valueOf(springSwing));
        properties.setProperty("aspectPreset", String.valueOf(aspectPreset));

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (OutputStream output =
                         Files.newOutputStream(CONFIG_PATH)) {
                properties.store(output, "DEDYLKA CLIENT settings");
            }

        } catch (IOException e) {
            System.err.println(
                    "DEDYLKA: Could not save config: " + e.getMessage());
        }
    }

    public static String aspectName() {
        return switch (aspectPreset) {
            case 1 -> "16:9";
            case 2 -> "4:3";
            case 3 -> "16:10";
            case 4 -> "5:4";
            default -> "Исходный";
        };
    }

    public static void cycleAspectRatio() {
        aspectPreset = (aspectPreset + 1) % 5;

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getWindow() != null
                && !client.getWindow().isFullscreen()) {

            int height = aspectPreset == 0
                    ? originalHeight
                    : client.getWindow().getHeight();

            int width = switch (aspectPreset) {
                case 1 -> height * 16 / 9;
                case 2 -> height * 4 / 3;
                case 3 -> height * 16 / 10;
                case 4 -> height * 5 / 4;
                default -> originalWidth;
            };

            if (width > 0 && height > 0) {
                client.getWindow().setWindowedSize(width, height);
            }
        }

        saveConfig();

        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Dedylka: формат окна " + aspectName()),
                    true
            );
        }
    }

    public static void toggleStretch() {
        stretchHud = !stretchHud;
        saveConfig();

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Dedylka: масштаб HUD "
                            + (stretchHud ? "включён" : "выключен")),
                    true
            );
        }
    }
}

