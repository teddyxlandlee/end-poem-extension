package xland.mcmod.epx.v4.support;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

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
