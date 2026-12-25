package de.mystyles;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.function.*;

public class MenuScreen extends Screen {
    private static final String[] CORNERS = {"Oben links", "Oben rechts", "Unten links", "Unten rechts"};
    private static final String[] PAGES = {"Drachen Essentials", "Item-Schutz", "Liegende Items", "Effekte", "Items in der Hand", "Totem", "Overlay & Design", "Inventar-Zähler"};
    private int page, row;
    private final java.util.List<int[]> icons = new java.util.ArrayList<>();
    private final java.util.List<ItemStack> items = new java.util.ArrayList<>();

    public MenuScreen() { super(Component.literal("Drachen Essentials")); }

    @Override
    protected void init() {
        row = 0;
        icons.clear();
        items.clear();
        Config c = Config.I;
        switch (page) {
            case 0 -> {
                card(1, Items.SHIELD, "Item-Schutz", "Nicht wegwerfen");
                card(2, Items.DIAMOND, "Liegende Items", "Größe am Boden");
                card(3, Items.BLAZE_POWDER, "Effekte", "Partikel & Feuer");
                card(4, Items.DIAMOND_SWORD, "Hand", "Größe & Position");
                card(5, Items.TOTEM_OF_UNDYING, "Totem", "Hand & Pop");
                card(6, Items.PAINTING, "Design", "Overlay & Farben");
                card(7, Items.CHEST, "Zähler", "Truhen & InvSee");
                row = 13;
                toggle("Mod", () -> c.enabled, () -> c.enabled = !c.enabled);
                return;
            }
            case 1 -> {
                toggle("Schutz", () -> c.dropGuard, () -> c.dropGuard = !c.dropGuard);
                button(this::lockLabel, () -> {
                    String id = heldId();
                    if (id != null && !c.locked.remove(id)) c.locked.add(id);
                });
                button(() -> "Liste leeren (" + c.locked.size() + ")", () -> c.locked.clear());
            }
            case 2 -> slider("Größe am Boden", 0.3f, 3f, () -> c.loot, v -> c.loot = v);
            case 3 -> {
                toggle("Totem-Partikel", () -> c.totemParticles, () -> c.totemParticles = !c.totemParticles);
                toggle("Feuer ausblenden", () -> c.noFire, () -> c.noFire = !c.noFire);
            }
            case 4 -> {
                slider("Items", 0.3f, 1.5f, () -> c.items, v -> c.items = v);
                slider("Schild", 0.3f, 1.5f, () -> c.shield, v -> c.shield = v);
                slider("Seitlich", -0.5f, 0.5f, () -> c.handX, v -> c.handX = v);
                slider("Höhe", -0.5f, 0.5f, () -> c.handY, v -> c.handY = v);
            }
            case 5 -> {
                slider("Totem in der Hand", 0.1f, 1.5f, () -> c.totemHand, v -> c.totemHand = v);
                slider("Totem-Pop", 0.1f, 1.5f, () -> c.totemPop, v -> c.totemPop = v);
            }
            case 6 -> {
                button(() -> "Farbe: " + Hud.COLORS[c.color], () -> c.color = (c.color + 1) % Hud.COLORS.length);
                button(() -> "Position: " + CORNERS[c.corner], () -> c.corner = (c.corner + 1) % 4);
                slider("Overlay-Größe", 0.5f, 2f, () -> c.hudScale, v -> c.hudScale = v);
                toggle("Overlay", () -> c.hud, () -> c.hud = !c.hud);
                toggle("FPS", () -> c.fps, () -> c.fps = !c.fps);
                toggle("Koordinaten", () -> c.coords, () -> c.coords = !c.coords);
                toggle("Rüstung", () -> c.armor, () -> c.armor = !c.armor);
                toggle("Totem-Zähler", () -> c.totemCount, () -> c.totemCount = !c.totemCount);
                toggle("Zoom (C)", () -> c.zoom, () -> c.zoom = !c.zoom);
                toggle("Ping", () -> c.ping, () -> c.ping = !c.ping);
                toggle("Uhrzeit", () -> c.clock, () -> c.clock = !c.clock);
                toggle("Drachenfunken", () -> c.embers, () -> c.embers = !c.embers);
            }
            case 7 -> {
                toggle("Zähler", () -> c.summary, () -> c.summary = !c.summary);
                button(() -> {
                    String id = heldId();
                    return id == null ? "Nimm ein Item in die Hand" : c.counted.contains(id) ? "Hand-Item nicht zählen" : "Hand-Item zählen";
                }, () -> {
                    String id = heldId();
                    if (id != null && !c.counted.remove(id)) c.counted.add(id);
                });
                button(() -> "Liste leeren (" + c.counted.size() + ")", () -> c.counted.clear());
            }
        }
        row += row % 2;
        button(() -> "« Zurück", () -> { page = 0; rebuildWidgets(); });
    }

    private String heldId() {
        if (minecraft.player == null || minecraft.player.getMainHandItem().isEmpty()) return null;
        return BuiltInRegistries.ITEM.getKey(minecraft.player.getMainHandItem().getItem()).toString();
    }

    private String lockLabel() {
        String id = heldId();
        if (id == null) return "Nimm ein Item in die Hand";
        return Config.I.locked.contains(id) ? "Hand-Item freigeben" : "Hand-Item schützen";
    }

    private void card(int target, Item icon, String title, String sub) {
        int i = target - 1, cw = Math.min(130, (width - 30) / 3);
        int x = width / 2 - (cw * 3 + 10) / 2 + (i % 3) * (cw + 5), y = 40 + (i / 3) * 53;
        addRenderableWidget(Button.builder(Component.literal(""), btn -> { page = target; rebuildWidgets(); })
                .bounds(x, y + 28, cw, 20).build()).setMessage(Component.literal(title));
        icons.add(new int[]{x + cw / 2 - 8, y + 8});
        items.add(new ItemStack(icon));
    }

    private int nextX() { return width / 2 + (row % 2 == 0 ? -155 : 5); }
    private int nextY() { return 40 + (row++ / 2) * 23; }

    private void toggle(String name, BooleanSupplier get, Runnable flip) {
        button(() -> name + ": " + (get.getAsBoolean() ? "§aAN" : "§cAUS"), flip);
    }

    private void button(Supplier<String> label, Runnable action) {
        int x = nextX(), y = nextY();
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    private void slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        int x = nextX(), y = nextY();
        addRenderableWidget(new AbstractSliderButton(x, y, 150, 20, Component.empty(), (get.get() - min) / (max - min)) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Component.literal(name + ": " + Math.round(get.get() * 100) + "%"));
            }
            @Override protected void applyValue() { set.accept((float) (min + value * (max - min))); }
        });
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        super.renderBackground(g, mx, my, d);
        int w = Math.min(420, width - 8), x = width / 2 - w / 2, col = Hud.color();
        g.fill(x, 8, x + w, 232, 0xD0180828);
        g.fill(x, 8, x + w, 10, col);
        g.fill(x, 230, x + w, 232, col);
        g.fill(x, 8, x + 2, 232, col);
        g.fill(x + w - 2, 8, x + w, 232, col);
        for (int sx = x + 4; sx < x + w - 10; sx += 14)
            for (int k = 0; k < 4; k++) g.fill(sx + k, 10 + k * 2, sx + 8 - k, 12 + k * 2, col);
        if (!Config.I.embers) return;
        long now = System.currentTimeMillis();
        for (int k = 0; k < 40; k++) {
            int px = x + 4 + (int) ((k * 97 + now / 90) % (w - 8));
            int py = 228 - (int) ((k * 53 + now / (25 + k % 5 * 6)) % 210);
            g.fill(px, py, px + 2, py + 2, k % 3 == 0 ? 0xFFFFAA33 : col);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        g.drawCenteredString(font, "\u00a7l" + PAGES[page], width / 2, 24, Hud.color());
        for (int i = 0; i < icons.size(); i++) g.renderItem(items.get(i), icons.get(i)[0], icons.get(i)[1]);
    }

    @Override public void onClose() { Config.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
