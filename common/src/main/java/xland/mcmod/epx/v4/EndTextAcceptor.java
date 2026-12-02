package xland.mcmod.epx.v4;

import xland.mcmod.epx.v4.support.Text;

/**
 * Consumer of the platform-agnostic text lines produced by the readers.
 * <p>
 * This interface is the boundary between {@code common} and the platform modules.
 * Common only knows the abstract {@link Text}; the platform implements this interface
 * and turns each line into its own formatted text type (e.g. {@code FormattedCharSequence}).
 * <p>
 * Inverting the dependency this way removes the need for common to name the platform
 * text type at all, so no generic type parameter (and no unchecked cast) is required.
 */
public interface EndTextAcceptor {
    /** Maximum width, in pixels, of a wrapped line. */
    int MAX_WIDTH = 274;

    /** Appends an empty line. */
    void addEmptyLine();

    /** Appends {@code text}, wrapping it to {@link #MAX_WIDTH} if it is too long. */
    void addText(String text, boolean narrated);

    default void addText(String text) {
        this.addText(text, true);
    }

    /**
     * Appends exactly one line.
     *
     * @param text     the line's contents
     * @param centered whether this line should be centered
     */
    void addLine(Text text, boolean centered, boolean narrated);

    @SuppressWarnings("unused")
    default void addLine(Text text, boolean centered) {
        this.addLine(text, centered, true);
    }
}
