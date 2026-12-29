package pl.rain.autorynek;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class MarketScreen extends Screen {
    private final MarketConfig config;

    private boolean sellTab = false;
    private TextFieldWidget budgetField, clickDelayField, scanDelayField, pagesField;

    public MarketScreen(MarketConfig config) {
        super(Text.literal("AutoRynek"));
        this.config = config;
    }

    @Override
    protected void init() {
        clearChildren();
        int left = width / 2 - 435;
        int top = height / 2 - 265;
        int right = left + 315;

        addDrawableChild(ButtonWidget.builder(Text.literal(MarketBot.isRunning() ? "URUCHOMIONY" : "START"), b -> {
            MarketBot.start(client);
            init(client, width, height);
        }).dimensions(left + 20, top + 72, 130, 32).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("STOP"), b -> {
            MarketBot.stop(client);
            init(client, width, height);
        }).dimensions(left + 160, top + 72, 130, 32).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Kupuje (" + config.entries.size() + ")"), b -> {
            sellTab = false; init(client, width, height);
        }).dimensions(right + 15, top + 18, 165, 34).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Sprzedaje (" + config.entries.size() + ")"), b -> {
            sellTab = true; init(client, width, height);
        }).dimensions(right + 188, top + 18, 165, 34).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Itemy"), b -> client.setScreen(new AddItemScreen(this, config)))
            .dimensions(right + 360, top + 18, 145, 34).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("AutoSell: " + (config.autoSellEnabled ? "WŁ." : "WYŁ.")), b -> {
            config.autoSellEnabled = !config.autoSellEnabled;
            config.save();
            init(client, width, height);
        }).dimensions(left + 20, top + 285, 270, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zapisz ustawienia"), b -> saveSettings())
            .dimensions(left + 20, top + 505, 270, 20).build());

        budgetField = new TextFieldWidget(textRenderer, left + 20, top + 375, 270, 22, Text.literal("Limit wydatków"));
        budgetField.setText(Double.toString(config.spendingLimit));
        clickDelayField = new TextFieldWidget(textRenderer, left + 180, top + 430, 110, 20, Text.literal("Klik"));
        clickDelayField.setText(Integer.toString(config.clickDelayMs));
        scanDelayField = new TextFieldWidget(textRenderer, left + 180, top + 455, 110, 20, Text.literal("Skan"));
        scanDelayField.setText(Integer.toString(config.scanIntervalMs));
        pagesField = new TextFieldWidget(textRenderer, left + 180, top + 480, 110, 20, Text.literal("Strony"));
        pagesField.setText(Integer.toString(config.pages));
        addDrawableChild(budgetField); addDrawableChild(clickDelayField); addDrawableChild(scanDelayField); addDrawableChild(pagesField);
    }

    private void saveSettings() {
        try {
            config.spendingLimit = Math.max(0, Double.parseDouble(budgetField.getText()));
            config.clickDelayMs = Math.max(50, Integer.parseInt(clickDelayField.getText()));
            config.scanIntervalMs = Math.max(100, Integer.parseInt(scanDelayField.getText()));
            config.pages = Math.max(1, Integer.parseInt(pagesField.getText()));
            config.save();
            if (client.player != null) client.player.sendMessage(Text.literal("Ustawienia zapisane"), true);
        } catch (NumberFormatException e) {
            if (client.player != null) client.player.sendMessage(Text.literal("Nieprawidłowa wartość ustawień"), true);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000); // crisp dim overlay; no blur shader
        int left = width / 2 - 435, top = height / 2 - 265, right = left + 315;
        ctx.fill(left, top, left + 850, top + 530, 0xEE101418);
        ctx.fill(left + 314, top, left + 316, top + 530, 0xFF343B40);
        ctx.drawTextWithShadow(textRenderer, "◈ AutoRynek", left + 24, top + 24, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, MarketBot.isRunning() ? "● Uruchomiony" : "■ Zatrzymany", left + 24, top + 118, MarketBot.isRunning() ? 0x55DD88 : 0xFF7777);
        ctx.drawTextWithShadow(textRenderer, "Kupiono", left + 24, top + 145, 0xDDDDDD);
        ctx.drawTextWithShadow(textRenderer, "0 szt.", left + 230, top + 145, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Wystawiono", left + 24, top + 170, 0xDDDDDD);
        ctx.drawTextWithShadow(textRenderer, "0", left + 255, top + 170, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Wydano", left + 24, top + 195, 0xDDDDDD);
        ctx.drawTextWithShadow(textRenderer, "0 $", left + 230, top + 195, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Zarobiono", left + 24, top + 220, 0xDDDDDD);
        ctx.drawTextWithShadow(textRenderer, "0 $", left + 230, top + 220, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Klawisz dodawania: C", left + 24, top + 260, 0xFFBBBBBB);
        ctx.drawTextWithShadow(textRenderer, "Limit wydatków:", left + 24, top + 350, 0xFFBBBBBB);
        ctx.drawTextWithShadow(textRenderer, "Klik (ms):", left + 24, top + 432, 0xFFBBBBBB);
        ctx.drawTextWithShadow(textRenderer, "Skan (ms):", left + 24, top + 457, 0xFFBBBBBB);
        ctx.drawTextWithShadow(textRenderer, "Strony:", left + 24, top + 482, 0xFFBBBBBB);
        ctx.drawTextWithShadow(textRenderer, sellTab ? "Lista przedmiotów do sprzedaży" : "Lista przedmiotów do kupowania", right + 18, top + 66, 0xFFFFFF);
        int y = top + 92;
        if (config.entries.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, "Brak pozycji. Kliknij + Itemy, aby dodać.", right + 18, y, 0xFFAAAAAA);
        }
        for (int i = 0; i < config.entries.size() && i < 12; i++) {
            MarketConfig.Entry e = config.entries.get(i);
            String line = sellTab ? e.itemId + "  min. 1 szt.  > sprzedaj za " + e.sellPrice + " $" :
                e.itemId + "  max. kupna " + e.maxBuy + " $";
            ctx.fill(right + 12, y - 5, left + 835, y + 28, 0x88303935);
            ctx.drawTextWithShadow(textRenderer, line, right + 24, y + 5, 0xFFFFFFFF);
            y += 42;
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}