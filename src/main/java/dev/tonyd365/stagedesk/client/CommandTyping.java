package dev.tonyd365.stagedesk.client;

import dev.architectury.networking.NetworkManager;
import dev.tonyd365.stagedesk.StageDesk;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import dev.tonyd365.stagedesk.desk.DeskEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Typing on the command line with the computer keyboard (a click on the command line box starts it): letters build a word
 * shown after the command line; Space or Enter sends it, and the desk takes it as its key (Thru, At, Cue, Group, 5 ...) or
 * reports that it is not a command. A key whose name has more words ("Go To Cue", "Q Only") is held back while its words
 * come in, so "go" is not taken as [Go] before "to cue" is typed. Left, Right, Home, End and Delete move and edit in the
 * word being typed. Enter also ends the command, Backspace on an empty word is [Clear], Esc stops typing.
 */
public final class CommandTyping {

    private CommandTyping() {
    }

    private static DeskBlockEntity desk;
    private static final StringBuilder word = new StringBuilder();
    /** Where the next character goes in {@link #word}. */
    private static int cursor;
    /** Words typed so far that start a key name of more words ("go", "go to"), not sent yet. */
    private static final List<String> held = new ArrayList<>();

    public static boolean active(DeskBlockEntity be) {
        return desk != null && desk == be && !be.isRemoved();
    }

    public static boolean active() {
        return desk != null && !desk.isRemoved();
    }

    /** The words held back and the word typed so far on this desk, a "|" at the cursor when it is not at the end ("" when
     * not typing there). */
    public static String word(DeskBlockEntity be) {
        if (!active(be)) {
            return "";
        }
        String w = cursor < word.length() ? word.substring(0, cursor) + "|" + word.substring(cursor) : word.toString();
        return held.isEmpty() ? w : String.join(" ", held) + (w.isEmpty() ? "" : " " + w);
    }

    public static void start(DeskBlockEntity be) {
        desk = be;
        clear();
    }

    public static void stop() {
        desk = null;
        clear();
    }

    private static void clear() {
        word.setLength(0);
        cursor = 0;
        held.clear();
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
                word.insert(cursor, c);
                cursor++;
            }
        }
        return true;
    }

    /** A pressed key: Enter sends the word and ends the command; Backspace and Delete edit the word (Backspace on nothing
     * is [Clear]); Left, Right, Home and End move in the word; Esc stops. */
    public static boolean keyPressed(int key) {
        if (!active()) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> send(true);
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (cursor > 0) {
                    word.deleteCharAt(cursor - 1);
                    cursor--;
                } else if (word.length() == 0 && !held.isEmpty()) {
                    // back into the last held word
                    word.append(held.remove(held.size() - 1));
                    cursor = word.length();
                } else if (word.length() == 0) {
                    sendRaw("", false, true);
                }
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (cursor < word.length()) {
                    word.deleteCharAt(cursor);
                }
            }
            case GLFW.GLFW_KEY_LEFT -> cursor = Math.max(0, cursor - 1);
            case GLFW.GLFW_KEY_RIGHT -> cursor = Math.min(word.length(), cursor + 1);
            case GLFW.GLFW_KEY_HOME -> cursor = 0;
            case GLFW.GLFW_KEY_END -> cursor = word.length();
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
        cursor = 0;
        if (!w.isEmpty()) {
            List<String> cand = new ArrayList<>(held);
            cand.add(w);
            if (DeskEngine.typedPhraseStart(cand) && !enter) {
                held.add(w); // wait for the rest of the name
                return;
            }
            if (!held.isEmpty()) {
                String all = String.join(" ", cand);
                if (DeskEngine.typedKey(all)) {
                    held.clear();
                    sendRaw(all, enter, false);
                    return;
                }
                // the held words are not the start of that name after all: they go as they are, then this word
                sendHeld();
                if (DeskEngine.typedPhraseStart(List.of(w)) && !enter) {
                    held.add(w);
                    return;
                }
            }
            sendRaw(w, enter, false);
        } else if (enter) {
            if (!held.isEmpty()) {
                String all = String.join(" ", held);
                if (DeskEngine.typedKey(all)) {
                    held.clear();
                    sendRaw(all, true, false);
                    return;
                }
                sendHeld();
            }
            sendRaw("", true, false);
        }
    }

    /** Sends the held words: as one key when they name one, else word by word. */
    private static void sendHeld() {
        if (held.isEmpty()) {
            return;
        }
        String all = String.join(" ", held);
        if (DeskEngine.typedKey(all)) {
            sendRaw(all, false, false);
        } else {
            for (String h : held) {
                sendRaw(h, false, false);
            }
        }
        held.clear();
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
