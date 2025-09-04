package fr.neocle.flexchat.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class FlexChatConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<String> CHAT_FORMAT;
    public static final ModConfigSpec.BooleanValue ENABLE_LUCKPERMS;
    public static final ModConfigSpec.ConfigValue<String> COLOR_PERMISSION;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_SUFFIX;
    public static final ModConfigSpec.BooleanValue ENABLE_MINECRAFT_COLORS;
    public static final ModConfigSpec.BooleanValue ENABLE_MINIMESSAGE;

    static {
        CHAT_FORMAT = BUILDER
                .comment("Chat format. Placeholders: {prefix}, {player}, {suffix}, {message}")
                .comment("Supports multiple color formats:")
                .comment("- MiniMessage: <red>text</red> or <#FF5555>text</#FF5555> or <red>")
                .comment("- Hex: &#FF5555text (6-digit hex color)")
                .comment("- Minecraft: &c or §c")
                .define("chatFormat", "&7[&r{luckperms_prefix}&7] <green>{player}</green><gray>:</gray> {message}");

        ENABLE_LUCKPERMS = BUILDER
                .comment("Enable LuckPerms integration for prefixes and suffixes")
                .define("enableLuckPerms", true);

        COLOR_PERMISSION = BUILDER
                .comment("Permission node required to use color codes in messages")
                .define("colorPermission", "flexchat.color");

        DEFAULT_PREFIX = BUILDER
                .comment("Default prefix when LuckPerms is disabled or no prefix is set")
                .define("defaultPrefix", "<gray>[</gray><white>Player</white><gray>]</gray> ");

        DEFAULT_SUFFIX = BUILDER
                .comment("Default suffix when LuckPerms is disabled or no suffix is set")
                .define("defaultSuffix", "");

        ENABLE_MINIMESSAGE = BUILDER
                .comment("Allow MiniMessage format like <red>text</red> and <#FF5555>")
                .define("enableMiniMessage", true);

        ENABLE_MINECRAFT_COLORS = BUILDER
                .comment("Allow Minecraft color codes like &c, §c, and &#FF5555text")
                .define("enableMinecraftColors", true);

        SPEC = BUILDER.build();
    }
}