package de.mystyles;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public class Summary {
    public static void init() {
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?> box) || screen instanceof InventoryScreen) return;
            ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                if (!Config.I.enabled || !Config.I.summary) return;
                Map<String, Integer> sum = new LinkedHashMap<>();
                Map<String, ItemStack> icons = new HashMap<>();
                for (Slot slot : box.getMenu().slots) {
                    if (slot.container instanceof Inventory) continue;
                    ItemStack st = slot.getItem();
                    if (st.isEmpty()) continue;
                    String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
                    if (!Config.I.counted.contains(id)) continue;
                    sum.merge(id, st.getCount(), Integer::sum);
                    icons.putIfAbsent(id, st);
                }
                int y = 8;
                for (var e : sum.entrySet()) {
                    g.fill(4, y - 2, 60, y + 18, 0xC0180828);
                    g.renderItem(icons.get(e.getKey()), 8, y);
                    g.drawString(mc.font, "x" + e.getValue(), 30, y + 4, Hud.color());
                    y += 22;
                }
            });
        });
    }
}
