package com.example.xpexchange.client;

import com.example.xpexchange.menu.TradeMenu;
import com.example.xpexchange.trade.TraderState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Vanilla-style list of offers with "Sell" and "All" buttons. Display only; the server trades. */
public class TradeScreen extends AbstractContainerScreen<TradeMenu> {
    private static final int WIDTH = 268;
    private static final int HEIGHT = 192;
    private static final int VISIBLE = 7;
    private static final int TOP = 30;
    private static final int ROW_HEIGHT = 22;

    private final List<Button> sellButtons = new ArrayList<>();
    private final List<Button> allButtons = new ArrayList<>();
    private int scroll;

    public TradeScreen(TradeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        sellButtons.clear();
        allButtons.clear();
        for (int i = 0; i < Math.min(VISIBLE, menu.rows().size()); i++) {
            int row = i;
            int y = topPos + TOP + i * ROW_HEIGHT;
            sellButtons.add(addRenderableWidget(Button.builder(Component.translatable("gui.xpexchange.sell"),
                    b -> send(row, false)).bounds(leftPos + 180, y, 38, 20).build()));
            allButtons.add(addRenderableWidget(Button.builder(Component.translatable("gui.xpexchange.all"),
                    b -> send(row, true)).bounds(leftPos + 220, y, 36, 20).build()));
        }
        refresh();
    }

    private void send(int visibleRow, boolean all) {
        int index = scroll + visibleRow;
        if (index < menu.rows().size()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index * 2 + (all ? 1 : 0));
        }
    }

    /** How many of this item the server would accept: unmodified stacks in the inventory and off hand. */
    private int owned(TradeMenu.Row row) {
        Inventory inventory = minecraft.player.getInventory();
        int total = 0;
        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            total += matching(stack, row);
        }
        return total + matching(inventory.getItem(Inventory.SLOT_OFFHAND), row);
    }

    private static int matching(ItemStack stack, TradeMenu.Row row) {
        return stack.getItem() == row.item() && stack.getComponentsPatch().isEmpty() ? stack.getCount() : 0;
    }

    private void refresh() {
        for (int i = 0; i < sellButtons.size(); i++) {
            TradeMenu.Row row = menu.rows().get(scroll + i);
            int sales = Math.min(owned(row) / row.count(), menu.stock(scroll + i));
            boolean unlocked = menu.traderLevel() >= row.level();
            sellButtons.get(i).active = unlocked && sales > 0;
            allButtons.get(i).active = unlocked && sales > 0;
            allButtons.get(i).setTooltip(sales > 0 ? Tooltip.create(Component.translatable(
                    "gui.xpexchange.all.preview", sales * row.count(), sales * row.xp())) : null);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, menu.rows().size() - VISIBLE);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        refresh();
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xFFC6C6C6);
        graphics.fill(x, y, x + WIDTH - 1, y + 2, 0xFFFFFFFF);
        graphics.fill(x, y, x + 2, y + HEIGHT - 1, 0xFFFFFFFF);
        graphics.fill(x + 1, y + HEIGHT - 2, x + WIDTH, y + HEIGHT, 0xFF555555);
        graphics.fill(x + WIDTH - 2, y + 1, x + WIDTH, y + HEIGHT, 0xFF555555);
        graphics.outline(x - 1, y - 1, WIDTH + 2, HEIGHT + 2, 0xFF000000);
        graphics.fill(x + 6, y + 26, x + WIDTH - 6, y + 27, 0xFF5C3C8A);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        for (int i = 0; i < sellButtons.size(); i++) {
            TradeMenu.Row row = menu.rows().get(scroll + i);
            int x = leftPos + 8;
            int y = topPos + TOP + i * ROW_HEIGHT;
            ItemStack icon = new ItemStack(row.item(), row.count());
            graphics.fill(x, y + 1, x + 18, y + 19, 0xFF8B8B8B);
            graphics.item(icon, x + 1, y + 2);
            graphics.itemDecorations(font, icon, x + 1, y + 2);
            graphics.text(font, font.plainSubstrByWidth(icon.getHoverName().getString(), 154),
                    x + 22, y + 2, 0xFF303030, false);
            boolean unlocked = menu.traderLevel() >= row.level();
            int left = menu.stock(scroll + i);
            Component detail = !unlocked
                    ? Component.translatable("gui.xpexchange.locked",
                            Component.translatable("gui.xpexchange.level." + row.level()))
                    : left == 0 ? Component.translatable("gui.xpexchange.sold_out", row.xp())
                    : Component.translatable("gui.xpexchange.detail", row.xp(), owned(row), left, row.maxUses());
            graphics.text(font, detail, x + 22, y + 11,
                    unlocked && left > 0 ? 0xFF1F6E1F : 0xFF7A2A2A, false);
            if (graphics.mouseX() >= x && graphics.mouseX() < x + 18
                    && graphics.mouseY() >= y + 1 && graphics.mouseY() < y + 19) {
                graphics.setTooltipForNextFrame(font, icon, graphics.mouseX(), graphics.mouseY());
            }
        }
        int extra = menu.rows().size() - VISIBLE;
        if (extra > 0) {
            int track = VISIBLE * ROW_HEIGHT - 2;
            int thumb = Math.max(12, track * VISIBLE / menu.rows().size());
            int thumbY = topPos + TOP + (track - thumb) * scroll / extra;
            graphics.fill(leftPos + 260, topPos + TOP, leftPos + 263, topPos + TOP + track, 0xFF8B8B8B);
            graphics.fill(leftPos + 260, thumbY, leftPos + 263, thumbY + thumb, 0xFF5C3C8A);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(font, title, 8, 6, 0xFF303030, false);
        int level = Math.clamp(menu.traderLevel(), 1, 5);
        int next = TraderState.nextLevelXp(level);
        Component name = Component.translatable("gui.xpexchange.level." + level);
        Component progress = next > 0
                ? Component.translatable("gui.xpexchange.progress", name, menu.traderXp(), next)
                : name;
        graphics.text(font, progress, 8, 16, 0xFF5C3C8A, false);
        Component xp = Component.translatable("gui.xpexchange.your_level", minecraft.player.experienceLevel,
                (int) (minecraft.player.experienceProgress * 100));
        graphics.text(font, xp, WIDTH - 8 - font.width(xp), 16, 0xFF1F6E1F, false);
    }
}
