package vis;

public enum Mod {
    WATERMARK("Watermark"), ARRAYLIST("ArrayList"), INFO("Info"), COORDS("Coordinates"),
    COMBO("Combo Counter"), HITS("Hit Counter"), TARGET("Target HUD"), ARMOR("Armor HUD"),
    EFFECTS("Effects HUD"), COOLDOWNS("Cooldowns HUD"), KEYS("Keystrokes"), SATURATION("Saturation HUD"),
    TOTEMS("Totem Bar"), INVENTORY("Inventory HUD"), LOW_HP("Low HP"), NOTIFY("Effect Notify"),
    HOTKEYS("Hotkeys"), STREAMER("Streamer Mode"), COLOR("Client Color"), CROSSHAIR("Crosshair"),
    HIT_SOUND("Hit Sound"), DIM("Screen Dim"), ZOOM("Zoom (C)"), NO_HURT_CAM("No Hurt Cam");

    public final String title;
    public boolean on;
    public int key = -1;

    Mod(String title) { this.title = title; }
}
