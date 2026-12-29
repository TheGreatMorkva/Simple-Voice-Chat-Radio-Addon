package com.example.voicegroupradio;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.CreateGroupEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.GroupEvent;
import de.maxhenkel.voicechat.api.events.JoinGroupEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Simple Voice Chat сам находит этот класс по аннотации.
 */
@ForgeVoicechatPlugin
public class RadioVoicechatPlugin implements VoicechatPlugin {

    @Override
    public String getPluginId() {
        return VoiceGroupRadio.MOD_ID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, event -> GroupAccess.setApi(event.getVoicechat()));
        registration.registerEvent(VoicechatServerStoppedEvent.class, event -> GroupAccess.setApi(null));
        registration.registerEvent(CreateGroupEvent.class, this::checkAccess);
        registration.registerEvent(JoinGroupEvent.class, this::checkAccess);
    }

    private void checkAccess(GroupEvent event) {
        VoicechatConnection connection = event.getConnection();
        if (connection == null) {
            // Группу создал сервер или другой аддон, а не игрок
            return;
        }
        if (!(connection.getPlayer().getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        if (GroupAccess.hasRadioInHotbar(player)) {
            return;
        }
        event.cancel();
        player.displayClientMessage(Component.translatable("message.voicegroupradio.required"), true);
    }
}
