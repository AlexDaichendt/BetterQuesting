package betterquesting.api2.client.gui.resources.colors;

import org.lwjgl.opengl.GL11;

/** Wraps another colour and scales its alpha, so theme colours can be drawn translucently. */
public class GuiColorAlpha implements IGuiColor {

    private final IGuiColor base;
    private final float alpha;

    public GuiColorAlpha(IGuiColor base, float alpha) {
        this.base = base;
        this.alpha = alpha;
    }

    @Override
    public int getRGB() {
        int a = Math.round(getAlpha() * 255F) & 255;
        return (a << 24) | (base.getRGB() & 0xFFFFFF);
    }

    @Override
    public float getRed() {
        return base.getRed();
    }

    @Override
    public float getGreen() {
        return base.getGreen();
    }

    @Override
    public float getBlue() {
        return base.getBlue();
    }

    @Override
    public float getAlpha() {
        return base.getAlpha() * alpha;
    }

    @Override
    public void applyGlColor() {
        GL11.glColor4f(getRed(), getGreen(), getBlue(), getAlpha());
    }
}
