package org.modgd;

import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

public final class ModgdClient implements ClientModInitializer {
    private static boolean botEnabled;
    private static int previousSlot = -1;
    private static int restoreTicks;
    private static int respawnTicks;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ModgdClient::onEndClientTick);
    }

    public static boolean handleChat(String message, boolean slashCommand) {
        String normalized = message == null ? "" : message.trim();
        if (slashCommand && normalized.startsWith("/")) {
            normalized = normalized.substring(1).trim();
        }

        if (slashCommand && normalized.equalsIgnoreCase("startbot")) {
            startBot();
            return true;
        }
        if (slashCommand && normalized.equalsIgnoreCase("endbot")) {
            stopBot();
            return true;
        }
        if (!slashCommand && (normalized.equalsIgnoreCase("@startbot") || normalized.equalsIgnoreCase("startbot"))) {
            startBot();
            return true;
        }
        if (!slashCommand && (normalized.equalsIgnoreCase("@endbot") || normalized.equalsIgnoreCase("endbot"))) {
            stopBot();
            return true;
        }
        String lowerCase = normalized.toLowerCase(Locale.ROOT);
        if (!slashCommand && (lowerCase.equals("#stop") || lowerCase.equals("#mine") || lowerCase.startsWith("#mine "))) {
            return executeBaritoneCommand(normalized.substring(1));
        }
        return false;
    }

    private static void startBot() {
        botEnabled = true;
        respawnTicks = 0;
        sendMessage("Bot started. Basic survival enabled.");
    }

    private static void stopBot() {
        botEnabled = false;
        restoreSelectedSlot();
        BaritoneBridge.executeQuietly("stop");
        sendMessage("Bot stopped.");
    }

    private static boolean executeBaritoneCommand(String command) {
        if (!BaritoneBridge.isAvailable()) {
            sendMessage("Baritone was not found. Install a Baritone build for Minecraft 1.21.11.");
            return true;
        }
        try {
            if (!BaritoneBridge.execute(command)) {
                sendMessage("Baritone could not execute: #" + command);
            }
        } catch (IllegalStateException exception) {
            sendMessage("Baritone integration error: " + exception.getMessage());
        }
        return true;
    }

    private static void onEndClientTick(MinecraftClient client) {
        if (!botEnabled || client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (player.getHealth() <= 0.0F) {
            if (++respawnTicks >= 40) {
                player.requestRespawn();
                respawnTicks = 0;
            }
            return;
        }
        respawnTicks = 0;

        if (previousSlot >= 0) {
            restoreTicks--;
            if (restoreTicks <= 0 || (restoreTicks < 30 && !player.isUsingItem())) {
                restoreSelectedSlot();
            }
            return;
        }
        if (player.isUsingItem()) {
            return;
        }

        int foodLevel = player.getHungerManager().getFoodLevel();
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        if (foodLevel > 18 && health >= maxHealth - 1.0F) {
            return;
        }

        if (isFood(player.getOffHandStack())) {
            client.interactionManager.interactItem(player, Hand.OFF_HAND);
            return;
        }

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getMainStacks().get(slot);
            if (isFood(stack)) {
                previousSlot = player.getInventory().getSelectedSlot();
                restoreTicks = 60;
                player.getInventory().setSelectedSlot(slot);
                client.interactionManager.interactItem(player, Hand.MAIN_HAND);
                return;
            }
        }
    }

    private static boolean isFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ConsumableComponent consumable = stack.get(DataComponentTypes.CONSUMABLE);
        if (consumable != null && consumable.useAction() == UseAction.EAT) {
            return true;
        }
        return stack.get(DataComponentTypes.FOOD) != null;
    }

    private static void restoreSelectedSlot() {
        if (previousSlot < 0) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        restoreTicks = 0;
    }

    private static void sendMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[Modgd] " + message), false);
        }
    }
}
