package dev.tonyd365.stagedesk.client;

import dev.architectury.networking.NetworkManager;
import dev.tonyd365.stagedesk.StageDesk;
import dev.tonyd365.stagedesk.desk.DeskBlock;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

/**
 * The screen view (Shift + right-click on a monitor): the camera moves square in front of both monitors, the mouse pointer
 * is free, and left / right clicks and the wheel work on the screens as with a mouse on a real Eos. Esc leaves it.
 */
public final class MonitorView {

    private MonitorView() {
    }

    private static boolean active;
    private static DeskBlockEntity desk;
    private static Vec3 eye;
    private static float yaw, pitch;

    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        if (active && (desk == null || desk.isRemoved() || mc.level == null || mc.player == null || !(mc.screen instanceof MonitorScreen))) {
            active = false;
        }
        return active;
    }

    public static Vec3 eye() {
        return eye;
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }

    /** Enters the view for {@code be}: the camera stands where both monitors fill the picture. */
    public static void enter(DeskBlockEntity be) {
        Minecraft mc = Minecraft.getInstance();
        Direction f = be.getBlockState().getValue(DeskBlock.FACING);
        double s = (DeskLayout.GLASS_S0 + DeskLayout.GLASS_S1) / 2;
        double u = (DeskLayout.S1_U0 + DeskLayout.S2_U1) / 2;
        double vfov = Math.toRadians(mc.options.fov().get());
        double aspect = mc.getWindow().getWidth() / (double) Math.max(1, mc.getWindow().getHeight());
        double hfov = 2 * Math.atan(Math.tan(vfov / 2) * aspect);
        double w = (DeskLayout.S2_U1 - DeskLayout.S1_U0) / 2 * 1.04, h = (DeskLayout.GLASS_S1 - DeskLayout.GLASS_S0) / 2 * 1.06;
        double dist = Math.max(w / Math.tan(hfov / 2), h / Math.tan(vfov / 2));
        double d = DeskLayout.SCR_D0 + DeskLayout.SCR_DD * s - DeskLayout.SCR_DH * dist;
        double hh = DeskLayout.SCR_H0 + DeskLayout.SCR_DH * s + DeskLayout.SCR_DD * dist;
        var main = be.getBlockPos();
        eye = Vec3.atLowerCornerOf(main).add(DeskBlock.world(f, u, d, hh, true));
        // look straight at the glass: along the panel's depth, tilted like the monitors
        Vec3 look = DeskBlock.world(f, 0, DeskLayout.SCR_DH, -DeskLayout.SCR_DD, false).normalize();
        yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        pitch = (float) Math.toDegrees(-Math.asin(look.y));
        desk = be;
        active = true;
        if (!(mc.screen instanceof MonitorScreen)) {
            mc.setScreen(new MonitorScreen());
        }
    }

    /** Frames both monitors again, after the window changed size. */
    public static void refit() {
        if (active && desk != null) {
            enter(desk);
        }
    }

    public static void exit() {
        active = false;
        desk = null;
    }

    /** The ray from the camera through window point (nx, ny), both -1..1 (up positive). */
    public static Vec3 ray(double nx, double ny) {
        Minecraft mc = Minecraft.getInstance();
        double vfov = Math.toRadians(mc.options.fov().get());
        double aspect = mc.getWindow().getWidth() / (double) Math.max(1, mc.getWindow().getHeight());
        double ty = Math.tan(vfov / 2), tx = ty * aspect;
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        Vec3 fwd = new Vec3(-Math.sin(yr) * Math.cos(pr), -Math.sin(pr), Math.cos(yr) * Math.cos(pr));
        Vec3 right = new Vec3(-Math.cos(yr), 0, -Math.sin(yr));
        Vec3 up = right.cross(fwd).normalize();
        return fwd.add(right.scale(nx * tx)).add(up.scale(ny * ty)).normalize();
    }

    /** A click (dir 0; left, or right for the context menus) or wheel notch (dir ±1) at window point (nx, ny): sent to the
     * server with the camera position. */
    public static void send(double nx, double ny, int dir) {
        send(nx, ny, dir, false);
    }

    public static void send(double nx, double ny, int dir, boolean right) {
        if (!active()) {
            return;
        }
        Vec3 look = ray(nx, ny);
        if (dir != 0) {
            // the wheel only where something scrolls, as with the crosshair
            DeskLayout.Hit h = DeskBlock.hitFor(desk, eye, look);
            if (h == null || !DeskHud.scrollable(h)) {
                return;
            }
        }
        FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buf.writeBlockPos(desk.getBlockPos());
        buf.writeDouble(eye.x);
        buf.writeDouble(eye.y);
        buf.writeDouble(eye.z);
        buf.writeFloat((float) look.x);
        buf.writeFloat((float) look.y);
        buf.writeFloat((float) look.z);
        buf.writeByte(dir);
        buf.writeByte(right ? 1 : 0);
        NetworkManager.sendToServer(StageDesk.CLICK_AT, buf);
    }

    /** True (and typing starts) when window point (nx, ny) is on a command line box. */
    public static boolean onCommandLine(double nx, double ny) {
        if (!active()) {
            return false;
        }
        DeskLayout.Hit h = DeskBlock.hitFor(desk, eye, ray(nx, ny));
        if (h != null && h.kind().equals("cmdline")) {
            CommandTyping.start(desk);
            return true;
        }
        return false;
    }

    /** What the pointer is over (for the readout at the bottom). */
    /** The kind of control at window point (nx, ny), "" for none. */
    public static String kind(double nx, double ny) {
        if (!active()) {
            return "";
        }
        DeskLayout.Hit h = DeskBlock.hitFor(desk, eye, ray(nx, ny));
        return h == null ? "" : h.kind();
    }

    /** Whether the control at the point is marked DRAG in its box tree (a held button keeps sending it). */
    public static boolean drags(double nx, double ny) {
        if (!active()) {
            return false;
        }
        DeskLayout.Hit h = DeskBlock.hitFor(desk, eye, ray(nx, ny));
        return h != null && (h.flags() & dev.tonyd365.stagedesk.ui.Box.DRAG) != 0;
    }

    public static String hover(double nx, double ny) {
        if (!active()) {
            return "";
        }
        DeskLayout.Hit h = DeskBlock.hitFor(desk, eye, ray(nx, ny));
        return h == null || h.kind().equals("none") ? "" : DeskHud.describe(desk, h);
    }
}
