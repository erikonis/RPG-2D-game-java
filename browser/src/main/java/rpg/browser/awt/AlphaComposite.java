package rpg.browser.awt;

public final class AlphaComposite implements Composite {
    public static final AlphaComposite Src = new AlphaComposite("copy", 1);
    public static final AlphaComposite SrcOver = new AlphaComposite("source-over", 1);
    public static final AlphaComposite SrcIn = new AlphaComposite("source-in", 1);
    public static final AlphaComposite DstOut = new AlphaComposite("destination-out", 1);
    final String operation;
    final float alpha;

    private AlphaComposite(String operation, float alpha) {
        this.operation = operation;
        this.alpha = alpha;
    }

    public static AlphaComposite getInstance(int rule, float alpha) {
        if (rule != java.awt.AlphaComposite.SRC_OVER) throw new IllegalArgumentException("Unknown rule " + rule);
        return new AlphaComposite(SrcOver.operation, alpha);
    }
}
