package betterquesting.client.gui2.questlines;

import java.lang.reflect.Method;

import net.minecraft.client.gui.GuiTextField;

/**
 * Turns lwjgl3ify's text input on and off for BetterQuesting text fields on screens lwjgl3ify does not patch itself.
 * Under lwjgl3ify, character events only arrive while text input is on. Begin and end calls must stay balanced, which
 * {@link #setActive} guarantees; without lwjgl3ify it does nothing.
 */
public final class TextInputCompat {

    private static final Method BEGIN;
    private static final Method END;
    private static boolean active;

    static {
        Method begin = null;
        Method end = null;
        try {
            Class<?> handler = Class.forName("me.eigenraven.lwjgl3ify.client.TextFieldHandler");
            begin = handler.getMethod("beginTextInput");
            end = handler.getMethod("endTextInput", GuiTextField.class);
        } catch (ReflectiveOperationException | LinkageError ignored) {}
        BEGIN = begin;
        END = end;
    }

    private TextInputCompat() {}

    public static void setActive(boolean state) {
        if (state == active || BEGIN == null) return;
        try {
            if (state) {
                BEGIN.invoke(null);
            } else {
                END.invoke(null, (Object) null);
            }
            active = state;
        } catch (ReflectiveOperationException ignored) {}
    }
}
