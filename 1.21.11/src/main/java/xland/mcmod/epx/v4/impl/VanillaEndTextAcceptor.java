package xland.mcmod.epx.v4.impl;

import it.unimi.dsi.fastutil.ints.IntCollection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import xland.mcmod.epx.v4.EndTextAcceptor;
import xland.mcmod.epx.v4.support.Text;
import xland.mcmod.epx.v4.support.TextFormatting;

import java.util.List;

/**
 * Vanilla implementation of {@link EndTextAcceptor}: turns the platform-agnostic
 * {@link Text} lines into {@link FormattedCharSequence}s and {@link Component}s, and
 * appends them to the {@code WinScreen} line and narration lists, remembering which lines
 * are centered.
 */
@NotNullByDefault
public final class VanillaEndTextAcceptor implements EndTextAcceptor {
    private final List<? super FormattedCharSequence> lines;
    private final IntCollection centeredLines;
    private final List<? super Component> narrations;

    /**
     * @param lines         the screen's line list
     * @param centeredLines the indices in {@code lines} that should be centered
     * @param narrations    the screen's narration (accessibility) list
     */
    public VanillaEndTextAcceptor(List<? super FormattedCharSequence> lines, IntCollection centeredLines, List<? super Component> narrations) {
        this.lines = lines;
        this.centeredLines = centeredLines;
        this.narrations = narrations;
    }

    @Override
    public void addEmptyLine() {
        lines.add(FormattedCharSequence.EMPTY);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Narration receives a single component containing the formatting-stripped input,
     * regardless of how many visual lines the text is split into.
     */
    @Override
    public void addText(String text, boolean narrated) {
        lines.addAll(Minecraft.getInstance().font.split(Component.literal(text), MAX_WIDTH));
        if (narrated) narrations.add(stripFormatting(text));
    }

    @Override
    public void addLine(Text text, boolean centered, boolean narrated) {
        final Component line = newComponentFromText(text);
        if (centered) centeredLines.add(lines.size());
        lines.add(line.getVisualOrderText());
        if (narrated) narrations.add(line);
    }

    private static Component newComponentFromText(Text text) {
        var component = Component.literal(text.literal());
        @Nullable TextFormatting formatting = text.formatting();
        if (formatting != null) component.withStyle(vanillaChatFormatting(formatting));
        return component;
    }

    private static Component stripFormatting(String plaintext) {
        return Component.literal(ChatFormatting.stripFormatting(plaintext));
    }

    private static ChatFormatting vanillaChatFormatting(TextFormatting textFormatting) {
        return switch (textFormatting) {
            case BLACK -> ChatFormatting.BLACK;
            case DARK_BLUE -> ChatFormatting.DARK_BLUE;
            case DARK_GREEN -> ChatFormatting.DARK_GREEN;
            case DARK_AQUA -> ChatFormatting.DARK_AQUA;
            case DARK_RED -> ChatFormatting.DARK_RED;
            case DARK_PURPLE -> ChatFormatting.DARK_PURPLE;
            case GOLD -> ChatFormatting.GOLD;
            case GRAY -> ChatFormatting.GRAY;
            case DARK_GRAY -> ChatFormatting.DARK_GRAY;
            case BLUE -> ChatFormatting.BLUE;
            case GREEN -> ChatFormatting.GREEN;
            case AQUA -> ChatFormatting.AQUA;
            case RED -> ChatFormatting.RED;
            case LIGHT_PURPLE -> ChatFormatting.LIGHT_PURPLE;
            case YELLOW -> ChatFormatting.YELLOW;
            case WHITE -> ChatFormatting.WHITE;
            case OBFUSCATED -> ChatFormatting.OBFUSCATED;
            case BOLD -> ChatFormatting.BOLD;
            case STRIKETHROUGH -> ChatFormatting.STRIKETHROUGH;
            case UNDERLINE -> ChatFormatting.UNDERLINE;
            case ITALIC -> ChatFormatting.ITALIC;
            case RESET -> ChatFormatting.RESET;
        };
    }
}
