package pl.rain.autorynek;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Conservative GUI assistant for the Anarchia market.
 * It only clicks stacks whose item id and visible tooltip text match configured data.
 */
public final class MarketBot {
    private static final Pattern MONEY = Pattern.compile("(?i)(?:\\$\\s*|(?:cena|price)\\s*:?\\s*)([0-9][0-9.,]*[kKmM]?)|([0-9][0-9.,]*[kKmM]?)\\s*\\$");
    private static boolean running;
    private static long nextActionAt;
    private static long verifyAt;
    private static MarketConfig.Entry pending;
    private static int inventoryBefore;
    private static int listingSyncId = -1;
    private static double pendingPrice;
    private static double spentThisSession;
    private static boolean waitingForInventory;

    private MarketBot() {}

    public static boolean isRunning() { return running; }

    public static void start(MinecraftClient client) {
        running = true;
        nextActionAt = 0;
        if (client.player != null) client.player.sendMessage(Text.literal("Rain Autorynek: START — obserwuję rynek"), true);
    }

    public static void stop(MinecraftClient client) {
        running = false;
        pending = null;
        waitingForInventory = false;
        spentThisSession = 0;
        if (client.player != null) client.player.sendMessage(Text.literal("Rain Autorynek: STOP"), true);
    }

    public static void tick(MinecraftClient client, MarketConfig config) {
        if (!running || client.player == null || client.world == null || client.interactionManager == null) return;
        long now = System.currentTimeMillis();
        if (now < nextActionAt) return;

        if (waitingForInventory) {
            if (now < verifyAt) return;
            if (pending != null) {
                int after = countInventory(client, pending.itemId);
                int gained = after - inventoryBefore;
                if (gained > 0) spentThisSession += pendingPrice;
                if (gained > 0 && config.autoSellEnabled) {
                    int quantity = gained;
                    client.player.networkHandler.sendChatCommand("wystaw " + quantity + " " + formatPrice(pending.sellPrice));
                    client.player.sendMessage(Text.literal("Rain Autorynek: wykryto zakup, wysyłam /wystaw " + quantity + " " + formatPrice(pending.sellPrice)), true);
                } else if (gained <= 0) {
                    client.player.sendMessage(Text.literal("Rain Autorynek: nie potwierdzono przedmiotu w ekwipunku — pomijam sprzedaż"), true);
                }
            }
            pending = null;
            waitingForInventory = false;
            nextActionAt = now + Math.max(1000, config.scanIntervalMs);
            return;
        }

        if (client.currentScreen == null) return;
        String title = client.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT);
        ScreenHandler handler = client.player.currentScreenHandler;

        // Transaction dialog: confirm only the green purchase item identified by its tooltip text.
        if (pending != null && handler.syncId != listingSyncId) {
            for (Slot slot : handler.slots) {
                ItemStack stack = slot.getStack();
                if (stack.isEmpty()) continue;
                String text = tooltipText(stack);
                if (!text.toLowerCase(Locale.ROOT).contains("zakup produkt")) continue;
                double price = extractPrice(text);
                if (!Double.isFinite(price) || price > pending.maxBuy || price + spentThisSession > config.spendingLimit) continue;
                inventoryBefore = countInventory(client, pending.itemId);
                pendingPrice = price;
                client.interactionManager.clickSlot(handler.syncId, slot.id, 0, SlotActionType.PICKUP, client.player);
                waitingForInventory = true;
                verifyAt = now + 1800;
                nextActionAt = verifyAt;
                return;
            }
            return;
        }

        if (!isMarketTitle(title)) return;
        // One matching offer per scan. Never click based on item name alone: a readable price is mandatory.
        for (Slot slot : handler.slots) {
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) continue;
            String itemId = Registries.ITEM.getId(stack.getItem()).toString();
            MarketConfig.Entry entry = findEntry(config, itemId);
            if (entry == null) continue;
            String tooltip = tooltipText(stack);
            double price = extractPrice(tooltip);
            if (!Double.isFinite(price) || price <= 0 || price > entry.maxBuy || price > config.spendingLimit) continue;
            pending = entry;
            listingSyncId = handler.syncId;
            client.interactionManager.clickSlot(handler.syncId, slot.id, 0, SlotActionType.PICKUP, client.player);
            nextActionAt = now + Math.max(500, config.clickDelayMs);
            return;
        }
        nextActionAt = now + Math.max(250, config.scanIntervalMs);
    }

    private static boolean isMarketTitle(String title) {
        return title.contains("rynek") || title.contains("aukcj") || title.contains("market");
    }
    private static boolean isTransactionTitle(String title) {
        return title.contains("transakc") || title.contains("zakup") || title.contains("potwierd");
    }
    private static MarketConfig.Entry findEntry(MarketConfig c, String id) {
        for (MarketConfig.Entry e : c.entries) if (e.itemId.equals(id)) return e;
        return null;
    }
    private static String tooltipText(ItemStack stack) {
        StringBuilder out = new StringBuilder(stack.getName().getString());
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore != null) for (Text line : lore.lines()) out.append(' ').append(line.getString());
        return out.toString();
    }
    private static double extractPrice(String text) {
        Matcher m = MONEY.matcher(text);
        if (!m.find()) return Double.NaN;
        String raw = m.group(1) != null ? m.group(1) : m.group(2);
        raw = raw.replace(" ", "");
        double multiplier = 1.0;
        if (raw.endsWith("k") || raw.endsWith("K")) { multiplier = 1000.0; raw = raw.substring(0, raw.length()-1); }
        else if (raw.endsWith("m") || raw.endsWith("M")) { multiplier = 1000000.0; raw = raw.substring(0, raw.length()-1); }
        if (raw.contains(",") && raw.contains(".")) {
            if (raw.lastIndexOf(',') > raw.lastIndexOf('.')) raw = raw.replace(".", "").replace(',', '.');
            else raw = raw.replace(",", "");
        } else if (raw.contains(",")) {
            String[] parts = raw.split(",");
            raw = parts.length == 2 && parts[1].length() <= 2 ? raw.replace(',', '.') : raw.replace(",", "");
        }
        try { return Double.parseDouble(raw) * multiplier; } catch (NumberFormatException e) { return Double.NaN; }
    }
    private static int countInventory(MinecraftClient client, String id) {
        int count = 0;
        for (ItemStack stack : client.player.getInventory().getMainStacks()) {
            if (!stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).toString().equals(id)) count += stack.getCount();
        }
        return count;
    }
    private static String formatPrice(double value) {
        return value == Math.rint(value) ? Long.toString((long)value) : Double.toString(value);
    }
}
