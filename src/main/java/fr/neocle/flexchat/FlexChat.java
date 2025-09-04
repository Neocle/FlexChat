package fr.neocle.flexchat;

import com.mojang.logging.LogUtils;
import fr.neocle.flexchat.config.FlexChatConfig;
import fr.neocle.flexchat.event.ChatEventHandler;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

@Mod(FlexChat.MODID)
public class FlexChat {
    public static final String MODID = "flexchat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static FlexChat INSTANCE;

    private volatile MinecraftServerAudiences adventure;

    public FlexChat(IEventBus modEventBus, ModContainer modContainer) {
        INSTANCE = this;

        modEventBus.addListener(this::commonSetup);
        modContainer.registerConfig(ModConfig.Type.COMMON, FlexChatConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);

        LOGGER.info("FlexChat mod initialized");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        NeoForge.EVENT_BUS.register(new ChatEventHandler());
        LOGGER.info("FlexChat event handlers registered");
    }

    private void onServerStarting(ServerStartingEvent event) {
        this.adventure = MinecraftServerAudiences.of(event.getServer());
        LOGGER.info("Adventure audiences initialized");
    }

    private void onServerStopped(ServerStoppedEvent event) {
        this.adventure = null;
        LOGGER.info("Adventure audiences cleared");
    }

    public MinecraftServerAudiences adventure() {
        MinecraftServerAudiences ret = this.adventure;
        if (ret == null) {
            throw new IllegalStateException("Adventure not available (server not running)");
        }
        return ret;
    }
}