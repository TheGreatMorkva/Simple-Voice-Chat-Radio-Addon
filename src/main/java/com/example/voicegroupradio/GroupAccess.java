package com.example.voicegroupradio;

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

/**
 * Правила доступа к группам. Класс использует только API Simple Voice Chat.
 */
public final class GroupAccess {

    private static final int CHECK_INTERVAL_TICKS = 10;

    @Nullable
    private static volatile VoicechatServerApi api;

    private GroupAccess() {
    }

    static void setApi(@Nullable VoicechatServerApi serverApi) {
        api = serverApi;
    }

    static boolean hasRadioInHotbar(Player player) {
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (player.getInventory().getItem(slot).is(VoiceGroupRadio.GROUP_RADIO.get())) {
                return true;
            }
        }
        return false;
    }

    static void onPlayerTick(Player player) {
        VoicechatServerApi voicechat = api;
        if (voicechat == null || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (serverPlayer.tickCount % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        if (hasRadioInHotbar(serverPlayer)) {
            return;
        }
        // Рация на курсоре: игрок перекладывает её в инвентаре, из группы пока не выкидываем
        if (serverPlayer.containerMenu.getCarried().is(VoiceGroupRadio.GROUP_RADIO.get())) {
            return;
        }
        VoicechatConnection connection = voicechat.getConnectionOf(serverPlayer.getUUID());
        if (connection == null || !connection.isInGroup()) {
            return;
        }
        connection.setGroup(null);
        serverPlayer.displayClientMessage(Component.translatable("message.voicegroupradio.removed"), true);
    }
}
