package xland.mcmod.epx.v4.support;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Plain-text fragment with optional legacy formatting.
 * <p>
 * This is the platform-agnostic counterpart of vanilla's {@code Component}; keeping
 * {@code common} on this type is what lets {@link xland.mcmod.epx.v4.EndTextAcceptor}
 * stay free of generic type parameters.
 *
 * @param literal    the text, without formatting codes
 * @param formatting the formatting to apply, or {@code null} for none
 */
@ApiStatus.Experimental
public record Text(String literal, @Nullable TextFormatting formatting) implements java.io.Serializable {
    public static Text of(String literal) {
        return new Text(literal, null);
    }

    public static Text of(String literal, TextFormatting formatting) {
        return new Text(literal, Objects.requireNonNull(formatting));
    }

    @java.io.Serial
    private static final long serialVersionUID = 1L;
}
