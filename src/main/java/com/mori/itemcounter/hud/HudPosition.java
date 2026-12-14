package com.mori.itemcounter.hud;

/** HUDを配置する画面の四隅。座標はGUIスケール適用後の大きさから求める。 */
public enum HudPosition {
    TOP_LEFT(false, false, "top_left"),
    TOP_RIGHT(true, false, "top_right"),
    BOTTOM_LEFT(false, true, "bottom_left"),
    BOTTOM_RIGHT(true, true, "bottom_right");

    private final boolean right;
    private final boolean bottom;
    private final String translationKey;

    HudPosition(boolean right, boolean bottom, String name) {
        this.right = right;
        this.bottom = bottom;
        this.translationKey = "hud.moris_item_counter.position." + name;
    }

    public int x(int screenWidth, int panelWidth, int margin) {
        return right ? Math.max(margin, screenWidth - panelWidth - margin) : margin;
    }

    public int y(int screenHeight, int panelHeight, int margin) {
        return bottom ? Math.max(margin, screenHeight - panelHeight - margin) : margin;
    }

    public HudPosition next() {
        return switch (this) {
            case TOP_LEFT -> TOP_RIGHT;
            case TOP_RIGHT -> BOTTOM_LEFT;
            case BOTTOM_LEFT -> BOTTOM_RIGHT;
            case BOTTOM_RIGHT -> TOP_LEFT;
        };
    }

    public String translationKey() {
        return translationKey;
    }
}
