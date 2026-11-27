
package dev.donut.client.gui;

import dev.donut.client.module.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
    private int selected = 0;

    private static final int PANEL_W = 430;
    private static final int PANEL_H = 286;

    public ClickGuiScreen() {
        super(Component.literal("DONUT Client"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Plain background: avoids the duplicate blur crash.
        g.fill(0, 0, width, height, 0xB0000000);

        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;

        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xF20E121A);
        g.fill(x, y, x + PANEL_W, y + 34, 0xFF111720);
        g.fill(x, y + 34, x + 1, y + PANEL_H - 16, 0xFF293342);

        g.drawString(font, "● DONUT", x + 14, y + 12, 0xFF76A7FF, false);
        g.drawCenteredString(font, "MODULES", x + PANEL_W / 2, y + 12, 0xFFE6ECF5);

        g.drawString(font, "VISUAL", x + 14, y + 49, 0xFF8793A5, false);

        String[] names = {
            "Overview",
            "Storage",
            "Spawners",
            "Block Finder"
        };

        for (int i = 0; i < names.length; i++) {
            int rowY = y + 66 + i * 31;
            int color = selected == i ? 0xFF1D3151 : 0x00000000;

            g.fill(x + 8, rowY - 5, x + 116, rowY + 19, color);
            g.drawString(
                font, names[i], x + 17, rowY + 2,
                selected == i ? 0xFFFFFFFF : 0xFFB7C1D0, false
            );
        }

        int contentX = x + 132;

        g.drawString(
            font,
            selected == 0 ? "Visual modules" : names[selected],
            contentX, y + 49, 0xFFF0F4FA, false
        );

        g.drawString(
            font, "A clearer view of your world.",
            contentX, y + 64, 0xFF9AA7B8, false
        );

        int index = 0;

        for (VisualModule module : ModuleManager.all()) {
            int rowY = y + 92 + index * 56;
            boolean active = module.enabled();

            g.fill(contentX, rowY, x + PANEL_W - 12, rowY + 46, 0xFF294B7B);
            g.fill(contentX + 9, rowY + 8, contentX + 36, rowY + 35, 0xFF3C70B9);

            g.drawString(
                font, module.name(), contentX + 47, rowY + 8,
                0xFFFFFFFF, false
            );

            g.drawString(
                font,
                "Range " + module.range() + "  •  " + module.mode().name(),
                contentX + 47, rowY + 23, 0xFFCAD6E8, false
            );

            g.fill(
                x + PANEL_W - 48, rowY + 15,
                x + PANEL_W - 26, rowY + 29,
                active ? 0xFF76A7FF : 0xFF596273
            );

            g.fill(
                x + PANEL_W - (active ? 32 : 46), rowY + 17,
                x + PANEL_W - (active ? 28 : 42), rowY + 27,
                0xFFFFFFFF
            );

            index++;
        }

        int footerY = y + PANEL_H - 34;
        g.fill(x, footerY, x + PANEL_W, footerY + 1, 0xFF293342);

        g.drawString(
            font, "● Changes save automatically",
            x + 12, footerY + 12, 0xFFB8C5D5, false
        );

        g.drawString(
            font, "ESC  Close",
            x + PANEL_W - 68, footerY + 12, 0xFF8793A5, false
        );

        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;

        if (button == GLFW.GLFW_MOUSE_BUTTON_1
                && mouseX >= x + 8 && mouseX <= x + 116) {
            int row = (int) ((mouseY - (y + 61)) / 31);

            if (row >= 0 && row <= 3) {
                selected = row;
            }
            return true;
        }

        int contentX = x + 132;

        if (button == GLFW.GLFW_MOUSE_BUTTON_1
                && mouseX >= contentX
                && mouseX <= x + PANEL_W - 12) {
            int index = (int) ((mouseY - (y + 92)) / 56);

            if (index >= 0 && index < ModuleManager.all().size()) {
                VisualModule module = ModuleManager.all().get(index);
                module.enabled(!module.enabled());
                ModuleManager.save();
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        ModuleManager.save();
        super.onClose();
    }
}
