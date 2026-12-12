package dev.tonyd365.stagedesk.mixin;

import com.mojang.blaze3d.platform.Window;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dev runs with {@code -Dstagedesk.hidden=true} (the self-test): the game window is created invisible and never takes
 * focus, so it never shows on the screen. Rendering and screenshots still work, as the game draws into its own framebuffer.
 * Fabric creates the window in Window's constructor; Forge through its ImmediateWindowHandler.
 */
@Mixin(Window.class)
public class WindowHiddenMixin {

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", remap = false), require = 0)
    private long stagedesk$create(int w, int h, CharSequence title, long monitor, long share) {
        hints();
        return GLFW.glfwCreateWindow(w, h, title, monitor, share);
    }

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/loading/ImmediateWindowHandler;setupMinecraftWindow(Ljava/util/function/IntSupplier;Ljava/util/function/IntSupplier;Ljava/util/function/Supplier;Ljava/util/function/LongSupplier;)J", remap = false), require = 0)
    private long stagedesk$createForge(IntSupplier w, IntSupplier h, Supplier<String> title, LongSupplier monitor) {
        hints();
        try {
            return (long) Class.forName("net.minecraftforge.fml.loading.ImmediateWindowHandler")
                    .getMethod("setupMinecraftWindow", IntSupplier.class, IntSupplier.class, Supplier.class, LongSupplier.class)
                    .invoke(null, w, h, title, monitor);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void hints() {
        if (Boolean.getBoolean("stagedesk.hidden")) {
            GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
            GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED, GLFW.GLFW_FALSE);
            GLFW.glfwWindowHint(GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
        }
    }
}
