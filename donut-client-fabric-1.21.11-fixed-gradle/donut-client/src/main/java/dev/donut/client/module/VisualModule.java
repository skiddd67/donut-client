package dev.donut.client.module;

public abstract class VisualModule {
    private final String name;
    private boolean enabled = true;
    private int color = 0xFF5795FF;
    private float opacity = 0.72f;
    private float lineWidth = 2.0f;
    private int range = 48;
    private Mode mode = Mode.OUTLINE;

    protected VisualModule(String name) { this.name = name; }
    public String name() { return name; }
    public boolean enabled() { return enabled; }
    public void enabled(boolean value) { enabled = value; }
    public int color() { return color; }
    public void color(int value) { color = value | 0xFF000000; }
    public float opacity() { return opacity; }
    public void opacity(float value) { opacity = Math.max(0.05f, Math.min(1f, value)); }
    public float lineWidth() { return lineWidth; }
    public void lineWidth(float value) { lineWidth = Math.max(1f, Math.min(5f, value)); }
    public int range() { return range; }
    public void range(int value) { range = Math.max(4, Math.min(96, value)); }
    public Mode mode() { return mode; }
    public void mode(Mode value) { mode = value; }

    public enum Mode { OUTLINE, FILLED, BOTH }
}
