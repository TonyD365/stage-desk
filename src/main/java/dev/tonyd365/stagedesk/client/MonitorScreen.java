package dev.tonyd365.stagedesk.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The free mouse pointer of the screen view: no background, no pause; clicks and the wheel go to the monitors. */
public class MonitorScreen extends Screen {

    public MonitorScreen() {
        super(Component.literal("StageDesk"));
    }

    private double nx(double x) {
        return x / width * 2 - 1;
    }

    private double ny(double y) {
        return 1 - y / height * 2;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 || button == 1) {
            MonitorView.send(nx(x), ny(y), 0, button == 1);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        if (delta != 0) {
            MonitorView.send(nx(x), ny(y), delta > 0 ? 1 : -1);
        }
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        String hover = MonitorView.hover(nx(mx), ny(my));
        String hint = "Esc";
        g.drawString(font, hint, width - font.width(hint) - 6, 6, 0x80FFFFFF);
        if (!hover.isEmpty()) {
            g.drawString(font, hover, 6, height - 14, 0xFFF0A030);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        MonitorView.exit();
    }
}
