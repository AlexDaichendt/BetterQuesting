package betterquesting.client.gui2.questlines;

import java.util.Map;
import java.util.UUID;

import org.lwjgl.opengl.GL11;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api.utils.RenderUtils;
import betterquesting.api2.client.gui.controls.PanelButtonStorage;
import betterquesting.api2.client.gui.misc.GuiRectangle;
import betterquesting.api2.client.gui.misc.IGuiRect;
import betterquesting.api2.client.gui.resources.textures.IGuiTexture;
import betterquesting.api2.client.gui.themes.presets.PresetTexture;

/**
 * Sidebar tab for a quest line. The completed share of the tab is drawn with the theme's next-brighter button texture
 * (disabled to idle, idle to hover), underneath the label, so the progress always matches the active theme.
 */
public class PanelButtonQuestLineTab extends PanelButtonStorage<Map.Entry<UUID, IQuestLine>> {

    private static final PresetTexture[] STATE_TEXTURES = { PresetTexture.BTN_NORMAL_0, PresetTexture.BTN_NORMAL_1,
        PresetTexture.BTN_NORMAL_2 };

    private final float progress;
    private Runnable rightClickAction;

    public PanelButtonQuestLineTab(IGuiRect rect, int id, String txt, Map.Entry<UUID, IQuestLine> value,
        float progress) {
        super(rect, id, txt, value);
        this.progress = progress;
        // The state backgrounds are drawn by drawPanel, below the progress fill; the parent only draws the label.
        setTextures(null, null, null);
    }

    public PanelButtonQuestLineTab setRightClickAction(Runnable action) {
        this.rightClickAction = action;
        return this;
    }

    @Override
    public void drawPanel(int mx, int my, float partialTick) {
        IGuiRect bounds = getTransform();
        int state = !isActive() ? 0 : (bounds.contains(mx, my) ? 2 : 1);

        GL11.glPushMatrix();
        GL11.glColor4f(1F, 1F, 1F, 1F);
        drawState(state, bounds, partialTick);

        int fillW = Math.round(bounds.getWidth() * progress);
        if (state < 2 && fillW > 0) {
            RenderUtils.startScissor(new GuiRectangle(bounds.getX(), bounds.getY(), fillW, bounds.getHeight(), 0));
            drawState(state + 1, bounds, partialTick);
            RenderUtils.endScissor();
        }
        GL11.glPopMatrix();

        super.drawPanel(mx, my, partialTick);
    }

    private static void drawState(int state, IGuiRect bounds, float partialTick) {
        IGuiTexture tex = STATE_TEXTURES[state].getTexture();
        if (tex != null) {
            tex.drawTexture(bounds.getX(), bounds.getY(), bounds.getWidth(), bounds.getHeight(), 0F, partialTick);
        }
    }

    @Override
    public boolean onMouseClick(int mx, int my, int click) {
        if (click == 1 && rightClickAction != null && getTransform().contains(mx, my)) {
            rightClickAction.run();
            return true;
        }
        return super.onMouseClick(mx, my, click);
    }
}
