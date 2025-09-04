package fr.neocle.flexchat.event;

import fr.neocle.flexchat.FlexChat;
import fr.neocle.flexchat.config.FlexChatConfig;
import fr.neocle.flexchat.util.LegacyMiniConverter;
import fr.neocle.flexchat.util.LuckPermsUtil;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.util.Map;
import java.util.regex.Pattern;

public class ChatEventHandler {

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final Pattern LEGACY_HEX = Pattern.compile("(?i)&#[0-9a-f]{6}");
    private static final Pattern LEGACY_SIMPLE = Pattern.compile("(?i)[&§][0-9a-fk-or]");

    private static final Map<String, String> PLACEHOLDER_MAP = Map.of(
            "{luckperms_prefix}", "<lp_prefix>",
            "{prefix}", "<lp_prefix>",
            "{player}", "<player_name>",
            "{luckperms_suffix}", "<lp_suffix>",
            "{suffix}", "<lp_suffix>",
            "{message}", "<chat_message>"
    );

    @SubscribeEvent
    public void onPlayerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String rawMessage = event.getRawText();
        boolean hasFormatting = LuckPermsUtil.hasPermission(player, FlexChatConfig.COLOR_PERMISSION.get());

        String prefixStr = getPrefix(player);
        String suffixStr = getSuffix(player);

        Component prefixComponent = deserializeFlexible(prefixStr, hasFormatting);
        Component suffixComponent = deserializeFlexible(suffixStr, hasFormatting);
        Component messageComponent = buildMessageComponent(rawMessage, hasFormatting);
        Component playerNameComponent = Component.text(player.getName().getString());

        String rawFormat = FlexChatConfig.CHAT_FORMAT.get();
        String convertedFormat = LegacyMiniConverter.convertAll(rawFormat, true);
        String taggedFormat = replaceCurlyPlaceholders(convertedFormat);

        boolean enableMini = FlexChatConfig.ENABLE_MINIMESSAGE.get();
        Component finalComponent;

        if (enableMini) {
            TagResolver resolver = TagResolver.resolver(
                    Placeholder.component("lp_prefix", prefixComponent),
                    Placeholder.component("player_name", playerNameComponent),
                    Placeholder.component("lp_suffix", suffixComponent),
                    Placeholder.component("chat_message", messageComponent)
            );

            try {
                finalComponent = MINI.deserialize(taggedFormat, resolver);
            } catch (Exception ex) {
                finalComponent = fallbackPlain(rawFormat, prefixComponent, playerNameComponent, suffixComponent, messageComponent);
            }
        } else {
            String plain = plainReplace(rawFormat, prefixComponent, playerNameComponent, suffixComponent, messageComponent);
            plain = stripAllFormatting(plain);
            finalComponent = Component.text(plain);
        }

        event.setCanceled(true);
        try {
            MinecraftServerAudiences audiences = FlexChat.INSTANCE.adventure();
            audiences.all().sendMessage(finalComponent);
        } catch (Exception ignored) {}
    }

    private Component buildMessageComponent(String raw, boolean allowFormatting) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        if (allowFormatting) {
            String converted = LegacyMiniConverter.convertAll(raw, true);
            if (converted.contains("<") && converted.contains(">")) {
                try {
                    return MINI.deserialize(converted);
                } catch (Exception ignored) {}
            }
            if (containsLegacy(raw)) {
                return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
            }
            return Component.text(raw);
        } else {
            String stripped = MINI.stripTags(raw);
            stripped = stripLegacyCodes(stripped);
            return Component.text(stripped);
        }
    }

    private Component deserializeFlexible(String text, boolean allowFormatting) {
        if (text == null || text.isEmpty()) return Component.empty();
        if (!allowFormatting) {
            String plain = MINI.stripTags(text);
            plain = stripLegacyCodes(plain);
            return Component.text(plain);
        }
        String converted = LegacyMiniConverter.convertAll(text, true);
        try {
            return MINI.deserialize(converted);
        } catch (Exception e) {
            if (containsLegacy(text)) {
                return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
            }
            return Component.text(MINI.stripTags(text));
        }
    }

    private boolean containsLegacy(String s) {
        return LEGACY_HEX.matcher(s).find() || LEGACY_SIMPLE.matcher(s).find();
    }

    private String replaceCurlyPlaceholders(String format) {
        String result = format;
        for (Map.Entry<String, String> e : PLACEHOLDER_MAP.entrySet()) {
            result = result.replace(e.getKey(), e.getValue());
        }
        return result;
    }

    private Component fallbackPlain(String rawFormat,
                                    Component prefix,
                                    Component playerName,
                                    Component suffix,
                                    Component message) {
        String plain = plainReplace(rawFormat, prefix, playerName, suffix, message);
        plain = stripAllFormatting(plain);
        return Component.text(plain);
    }

    private String plainReplace(String format,
                                Component prefix,
                                Component playerName,
                                Component suffix,
                                Component message) {
        String pfx = plain(prefix);
        String ply = plain(playerName);
        String sfx = plain(suffix);
        String msg = plain(message);

        return format.replace("{luckperms_prefix}", pfx)
                .replace("{prefix}", pfx)
                .replace("{player}", ply)
                .replace("{luckperms_suffix}", sfx)
                .replace("{suffix}", sfx)
                .replace("{message}", msg);
    }

    private String stripLegacyCodes(String input) {
        return input
                .replaceAll("(?i)&#[0-9a-f]{6}", "")
                .replaceAll("(?i)[&§][0-9a-fk-or]", "");
    }

    private String stripAllFormatting(String input) {
        String noTags = MINI.stripTags(input);
        return stripLegacyCodes(noTags);
    }

    private String plain(Component c) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c);
    }

    private String getPrefix(ServerPlayer player) {
        if (FlexChatConfig.ENABLE_LUCKPERMS.get() && LuckPermsUtil.isAvailable()) {
            String lp = LuckPermsUtil.getPrefix(player);
            return !lp.isEmpty() ? lp : FlexChatConfig.DEFAULT_PREFIX.get();
        }
        return FlexChatConfig.DEFAULT_PREFIX.get();
    }

    private String getSuffix(ServerPlayer player) {
        if (FlexChatConfig.ENABLE_LUCKPERMS.get() && LuckPermsUtil.isAvailable()) {
            String lp = LuckPermsUtil.getSuffix(player);
            return !lp.isEmpty() ? lp : FlexChatConfig.DEFAULT_SUFFIX.get();
        }
        return FlexChatConfig.DEFAULT_SUFFIX.get();
    }
}
