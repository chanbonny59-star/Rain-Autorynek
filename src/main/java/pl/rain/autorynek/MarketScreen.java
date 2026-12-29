package pl.rain.autorynek;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MarketScreen extends Screen {
    private final MarketConfig config;

    public MarketScreen(MarketConfig config) {
        super(Text.literal("Rain Autorynek"));
        this.config = config;
    }

    @Override
    protected void init() {
        clearChildren();
        int x = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Dodaj przedmiot (C)"),
            b -> client.setScreen(new AddItemScreen(this, config)))
            .dimensions(x - 105, height / 2 + 55, 210, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("AutoBuy: " + (config.autoBuyEnabled ? "WŁ." : "WYŁ.")),
            b -> {
                config.autoBuyEnabled = !config.autoBuyEnabled;
                config.save();
                client.setScreen(new MarketScreen(config));
            }).dimensions(x - 215, height / 2 + 90, 135, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("AutoSell: " + (config.autoSellEnabled ? "WŁ." : "WYŁ.")),
            b -> {
                config.autoSellEnabled = !config.autoSellEnabled;
                config.save();
                client.setScreen(new MarketScreen(config));
            }).dimensions(x - 65, height / 2 + 90, 135, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
            .dimensions(x + 85, height / 2 + 90, 130, 20).build());

        int y = height / 2 - 42;
        for (int i = 0; i < config.entries.size() && i < 5; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal("Usuń"), b -> {
                config.entries.remove(index);
                config.save();
                client.setScreen(new MarketScreen(config));
            }).dimensions(x + 165, y - 3, 45, 18).build());
            y += 24;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int x = width / 2;
        int top = height / 2 - 135;
        context.fill(x - 230, top, x + 230, top + 270, 0xE820242C);
        context.drawCenteredTextWithShadow(textRenderer, "RAIN AUTORYNEK", x, top + 12, 0x55D6FF);
        context.drawTextWithShadow(textRenderer, "Obserwowane przedmioty", x - 210, top + 38, 0xFFFFFF);

        int y = top + 58;
        if (config.entries.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "Brak przedmiotów — dodaj pierwszy klawiszem C.", x - 210, y, 0xAAAAAA);
        }
        for (int i = 0; i < config.entries.size() && i < 5; i++) {
            MarketConfig.Entry entry = config.entries.get(i);
            context.drawTextWithShadow(textRenderer,
                entry.itemId + " | kup do: " + entry.maxBuy + " | wystaw: " + entry.sellPrice,
                x - 210, y, 0xE5E5E5);
            y += 24;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
