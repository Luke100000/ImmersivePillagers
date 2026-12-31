package net.conczin.immersive_pillagers.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.conczin.immersive_pillagers.network.packet.OpenWantedPosterPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

final class PlayerListWidget extends ObjectSelectionList<PlayerListWidget.Entry> {
    private final Font font;
    private final Consumer<OpenWantedPosterPacket.Entry> onPlayerSelected;
    private boolean active = true;

    PlayerListWidget(Font font, int left, int top, int width, int bottom,
                     Consumer<OpenWantedPosterPacket.Entry> onPlayerSelected) {
        super(Minecraft.getInstance(), width, bottom - top, top, 20);

        this.font = font;
        this.onPlayerSelected = onPlayerSelected;
        setX(left);
    }

    void setPlayers(List<OpenWantedPosterPacket.Entry> players) {
        replaceEntries(players.stream().map(Entry::new).toList());
        setScrollAmount(0);
    }

    void setActive(boolean active) {
        this.active = active;
    }

    void clearSelection() {
        setSelected(null);
    }

    @Override
    public int getRowWidth() {
        return width - 8;
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor guiGraphics) {
    }

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor guiGraphics) {
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return active && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return active && super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    final class Entry extends ObjectSelectionList.Entry<Entry> {
        private final OpenWantedPosterPacket.Entry player;

        private Entry(OpenWantedPosterPacket.Entry player) {
            this.player = player;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            int rowTop = getY();
            int rowLeft = getX();
            int rowWidth = getWidth();
            int rowHeight = getHeight();
            if (hovered) {
                guiGraphics.fill(rowLeft, rowTop, rowLeft + rowWidth - 3, rowTop + rowHeight - 2, 0x22000000);
            }
            PlayerInfo info = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(player.id());
            if (info != null) {
                WantedPosterScreen.drawFace(guiGraphics, info.getSkin().body().texturePath(), rowLeft + 1, rowTop + 1, 16);
            }
            guiGraphics.text(font, player.name(), rowLeft + 20, rowTop + 6, 0xFF3B2B1F, false);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (active && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                onPlayerSelected.accept(player);
                return true;
            }
            return false;
        }

        @Override
        public Component getNarration() {
            return Component.literal(player.name());
        }
    }
}
