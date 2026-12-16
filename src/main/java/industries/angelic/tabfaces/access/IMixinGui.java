package industries.angelic.tabfaces.access;

public interface IMixinGui {

    void tabfaces$setZLevel(float level);

    void tabfaces$drawGradientRect(int left, int top, int right, int bottom, int startColor, int endColor);
}
