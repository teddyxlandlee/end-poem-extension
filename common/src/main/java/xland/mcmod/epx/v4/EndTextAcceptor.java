package xland.mcmod.epx.v4;

import xland.mcmod.epx.v4.support.Text;

/**
 * Sink for the platform-agnostic text lines produced by the readers.
 * <p>
 * This interface is the boundary between the {@code common} module and the platform
 * (loader- and Minecraft-version-specific) modules. Common only knows the abstract
 * {@link Text}; a platform implementation receives the lines through the methods below
 * and turns them into its own formatted text type (for example
 * {@code FormattedCharSequence} and {@code Component} in vanilla Minecraft).
 * <p>
 * Inverting the dependency this way removes the need for common to name the platform
 * text type at all, so no generic type parameter (and no unchecked cast) is required.
 * <p>
 * Applications rarely use this interface directly: a {@link Locator} creates a
 * {@link CreditsElementReader} bound to an instance and feeds it the contents of the
 * resources it located. Implementations are not required to be thread-safe.
 *
 * @see Locator
 * @see CreditsElementReader
 * @see Locators#tryRedirect(String, EndTextAcceptor)
 */
public interface EndTextAcceptor {
    /**
     * Maximum width, in pixels, of a wrapped line.
     * <p>
     * This mirrors the width vanilla Minecraft uses when wrapping the End Poem, so that
     * text added through {@link #addText(String, boolean)} breaks at the same columns as
     * vanilla text.
     */
    int MAX_WIDTH = 274;

    /**
     * Appends an empty line.
     * <p>
     * Empty lines are layout only and are not exposed to narration.
     */
    void addEmptyLine();

    /**
     * Appends {@code text}, wrapping it to {@link #MAX_WIDTH} if it is too long.
     * <p>
     * Wrapping is performed by the platform implementation (typically with the client
     * font renderer), so a single call may append several lines.
     *
     * @param text     the line's contents
     * @param narrated whether the text should also be exposed to narration (the
     *                 screen-reader output); platforms that predate narration support
     *                 ignore this flag
     */
    void addText(String text, boolean narrated);

    /**
     * Appends {@code text} as narrated text.
     * <p>
     * Equivalent to {@link #addText(String, boolean) addText(text, true)}.
     *
     * @param text the line's contents
     */
    default void addText(String text) {
        this.addText(text, true);
    }

    /**
     * Appends exactly one line.
     * <p>
     * Unlike {@link #addText(String, boolean)}, this method never wraps: the caller is
     * responsible for keeping the line within {@link #MAX_WIDTH}.
     *
     * @param text     the line's contents, including its formatting
     * @param centered whether this line should be centered
     * @param narrated whether this line should also be exposed to narration (the
     *                 screen-reader output); platforms that predate narration support
     *                 ignore this flag
     */
    void addLine(Text text, boolean centered, boolean narrated);

    /**
     * Appends exactly one narrated line.
     * <p>
     * Equivalent to {@link #addLine(Text, boolean, boolean) addLine(text, centered, true)}.
     *
     * @param text     the line's contents, including its formatting
     * @param centered whether this line should be centered
     */
    @SuppressWarnings("unused")
    default void addLine(Text text, boolean centered) {
        this.addLine(text, centered, true);
    }
}
