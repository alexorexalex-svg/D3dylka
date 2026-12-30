System.err.println("DEDYLKA: Could not load config: " + e.getMessage());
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
            System.err.println("DEDYLKA: Could not save config: " + e.getMessage());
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

            int height = client.getWindow().getHeight();

            int width = switch (aspectPreset) {
                case 1 -> height * 16 / 9;
                case 2 -> height * 4 / 3;
                case 3 -> height * 16 / 10;
                case 4 -> height * 5 / 4;
                default -> originalWidth;
            };

            if (aspectPreset == 0) {
                height = originalHeight;
            }

            client.getWindow().setWindowedSize(width, height);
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