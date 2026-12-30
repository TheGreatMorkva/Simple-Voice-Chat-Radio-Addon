package com.example.voicegroupradio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Set;

/**
 * Закрывает меню групп Simple Voice Chat на клиенте, пока в хотбаре нет рации.
 * Экраны определяются по именам классов: в API Simple Voice Chat их нет.
 */
final class ClientGroupLock {

    private static final String GUI = "de.maxhenkel.voicechat.gui.";

    private static final Set<String> GROUP_SCREENS = Set.of(
            GUI + "group.JoinGroupScreen",
            GUI + "group.GroupScreen",
            GUI + "CreateGroupScreen",
            GUI + "EnterPasswordScreen"
    );

    private ClientGroupLock() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(ClientGroupLock::onScreenOpening);
        NeoForge.EVENT_BUS.addListener(ClientGroupLock::onScreenInit);
        NeoForge.EVENT_BUS.addListener(ClientGroupLock::onClientTick);
    }

    // Клавиша G, кнопка в меню и переходы между экранами групп
    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (!isLocked(event.getNewScreen())) {
            return;
        }
        event.setCanceled(true);
        Minecraft.getInstance().player.displayClientMessage(Component.translatable("message.voicegroupradio.required"), true);
    }

    // Кнопка "Группа" в меню голосового чата становится неактивной
    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!event.getScreen().getClass().getName().equals(GUI + "VoiceChatScreen") || !lacksRadio()) {
            return;
        }
        for (GuiEventListener listener : event.getListenersList()) {
            if (listener instanceof Button button
                    && button.getMessage().getContents() instanceof TranslatableContents contents
                    && contents.getKey().equals("message.voicechat.group")) {
                button.active = false;
                button.setTooltip(Tooltip.create(Component.translatable("message.voicegroupradio.required")));
            }
        }
    }

    // Рация пропала, пока меню групп открыто
    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null && isLocked(minecraft.screen)) {
            minecraft.setScreen(null);
        }
    }

    private static boolean isLocked(Screen screen) {
        return screen != null && GROUP_SCREENS.contains(screen.getClass().getName()) && lacksRadio();
    }

    private static boolean lacksRadio() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !GroupAccess.hasRadioInHotbar(player);
    }
}
