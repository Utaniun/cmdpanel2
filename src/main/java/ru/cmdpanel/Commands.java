package ru.cmdpanel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayDeque;

/** Очередь команд: не более одной команды за тик, чтобы не вызвать антиспам сервера. */
public final class Commands {
    private static final ArrayDeque<String> QUEUE = new ArrayDeque<>();

    private Commands() {}

    public static boolean hasPermission() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && p.hasPermissionLevel(2);
    }

    public static void queue(String command) {
        QUEUE.add(command);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            QUEUE.clear();
            return;
        }
        String c = QUEUE.poll();
        if (c != null) {
            try {
                mc.player.networkHandler.sendChatCommand(c);
            } catch (Exception e) {
                CmdPanelClient.LOG.error("Не удалось отправить команду " + c, e);
            }
        }
    }
}
