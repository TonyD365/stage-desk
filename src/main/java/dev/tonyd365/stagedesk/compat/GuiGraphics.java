package dev.tonyd365.stagedesk.compat;

// 1.19.2 has no GuiGraphics: this stands in for the few calls the HUD and screens make (only built for 1.19.2)
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;

public final class GuiGraphics {
    private final PoseStack pose;

    public GuiGraphics(PoseStack pose) {
        this.pose = pose;
    }

    public PoseStack pose() {
        return pose;
    }

    public int guiWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public void fill(int x0, int y0, int x1, int y1, int argb) {
        GuiComponent.fill(pose, x0, y0, x1, y1, argb);
    }

    public int drawString(Font font, String s, int x, int y, int argb) {
        return drawString(font, s, x, y, argb, true);
    }

    public int drawString(Font font, String s, int x, int y, int argb, boolean shadow) {
        return shadow ? font.drawShadow(pose, s, x, y, argb) : font.draw(pose, s, x, y, argb);
    }
}
*///?}
