package dev.tonyd365.stagedesk.client;

import dev.architectury.networking.NetworkManager;
import dev.tonyd365.stagedesk.StageDesk;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import org.lwjgl.glfw.GLFW;

/**
 * Typing on the command line with the computer keyboard (a click on the command line box starts it): letters build a word
 * shown after the command line; Space or Enter sends it, and the desk takes it as its key (Thru, At, Cue, Group, 5 ...) or
 * reports that it is not a command. Enter also ends the command, Backspace on an empty word is [Clear], Esc stops typing.
 */
public final class CommandTyping {

    private CommandTyping() {
    }

    private static DeskBlockEntity desk;
    private static final StringBuilder word = new StringBuilder();

    public static boolean active(DeskBlockEntity be) {
        return desk != null && desk == be && !be.isRemoved();
    }

    public static boolean active() {
        return desk != null && !desk.isRemoved();
    }

    /** The word typed so far on this desk ("" when not typing there). */
    public static String word(DeskBlockEntity be) {
        return active(be) ? word.toString() : "";
    }

    public static void start(DeskBlockEntity be) {
        desk = be;
        word.setLength(0);
    }

    public static void stop() {
        desk = null;
        word.setLength(0);
    }

    /** A typed character: letters, digits and + - / @ . build the word; a space sends it. */
    public static boolean charTyped(char c) {
        if (!active()) {
            return false;
        }
        if (c == ' ') {
            send(false);
        } else if (Character.isLetterOrDigit(c) || "+-/@.*".indexOf(c) >= 0) {
            if (word.length() < 24) {
                word.append(c);
            }
        }
        return true;
    }

    /** A pressed key: Enter sends the word and ends the command; Backspace edits the word (or is [Clear]); Esc stops. */
    public static boolean keyPressed(int key) {
        if (!active()) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> send(true);
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (word.length() > 0) {
                    word.setLength(word.length() - 1);
                } else {
                    sendRaw("", false, true);
                }
            }
            case GLFW.GLFW_KEY_ESCAPE -> stop();
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void send(boolean enter) {
        String w = word.toString();
        word.setLength(0);
        if (!w.isEmpty() || enter) {
            sendRaw(w, enter, false);
        }
    }

    private static void sendRaw(String w, boolean enter, boolean clear) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buf.writeBlockPos(desk.getBlockPos());
        buf.writeUtf(w, 64);
        buf.writeByte((enter ? 1 : 0) | (clear ? 2 : 0));
        NetworkManager.sendToServer(StageDesk.TYPE, buf);
    }
}
