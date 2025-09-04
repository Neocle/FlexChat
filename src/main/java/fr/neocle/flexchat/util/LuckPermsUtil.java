package fr.neocle.flexchat.util;

import fr.neocle.flexchat.FlexChat;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

import java.util.UUID;

public class LuckPermsUtil {
    private static LuckPerms luckPerms;
    private static boolean isLuckPermsAvailable = false;

    static {
        if (ModList.get().isLoaded("luckperms")) {
            try {
                luckPerms = LuckPermsProvider.get();
                isLuckPermsAvailable = true;
                FlexChat.LOGGER.info("LuckPerms integration enabled");
            } catch (IllegalStateException e) {
                FlexChat.LOGGER.warn("LuckPerms is installed but not available: {}", e.getMessage());
                isLuckPermsAvailable = false;
            }
        } else {
            FlexChat.LOGGER.info("LuckPerms not found, using default prefixes/suffixes");
            isLuckPermsAvailable = false;
        }
    }

    public static boolean isAvailable() {
        return isLuckPermsAvailable;
    }

    public static String getPrefix(ServerPlayer player) {
        if (!isLuckPermsAvailable) {
            return "";
        }

        try {
            User user = luckPerms.getUserManager().getUser(player.getUUID());
            if (user != null) {
                String prefix = user.getCachedData().getMetaData().getPrefix();
                return prefix != null ? prefix : "";
            }
        } catch (Exception e) {
            FlexChat.LOGGER.error("Error getting prefix for player {}: {}", player.getName().getString(), e.getMessage());
        }

        return "";
    }

    public static String getSuffix(ServerPlayer player) {
        if (!isLuckPermsAvailable) {
            return "";
        }

        try {
            User user = luckPerms.getUserManager().getUser(player.getUUID());
            if (user != null) {
                String suffix = user.getCachedData().getMetaData().getSuffix();
                return suffix != null ? suffix : "";
            }
        } catch (Exception e) {
            FlexChat.LOGGER.error("Error getting suffix for player {}: {}", player.getName().getString(), e.getMessage());
        }

        return "";
    }

    public static boolean hasPermission(ServerPlayer player, String permission) {
        if (!isLuckPermsAvailable) {
            return player.hasPermissions(2);
        }

        try {
            User user = luckPerms.getUserManager().getUser(player.getUUID());
            if (user != null) {
                return user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
            }
        } catch (Exception e) {
            FlexChat.LOGGER.error("Error checking permission {} for player {}: {}", permission, player.getName().getString(), e.getMessage());
        }

        return false;
    }
}