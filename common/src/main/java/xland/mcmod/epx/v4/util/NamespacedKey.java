package xland.mcmod.epx.v4.util;

import com.google.common.base.Preconditions;
import org.intellij.lang.annotations.Language;
import org.jetbrains.annotations.ApiStatus;

import java.util.regex.Pattern;

/**
 * Pair of a namespace and a path that identifies a client resource.
 * <p>
 * Both components are validated on construction: a namespace must match
 * {@code [a-z0-9._-]+}, and a path may additionally contain {@code /}. When only a path
 * is given, the namespace defaults to {@code minecraft}.
 *
 * @param namespace the resource namespace, such as {@code minecraft} or a mod id
 * @param path      the resource path inside the namespace
 */
public record NamespacedKey(
        @org.intellij.lang.annotations.Pattern(REGEX_NAMESPACE) String namespace,
        @org.intellij.lang.annotations.Pattern(REGEX_PATH) String path
) implements Comparable<NamespacedKey>, java.io.Serializable {
    private static final @Language("RegExp") String REGEX_NAMESPACE = "^[a-z0-9\\u002e\\u002d_]+$";
    private static final @Language("RegExp") String REGEX_PATH = "^[a-z0-9\\u002e\\u002d_/]+$";
    private static final Pattern PATTERN_NAMESPACE = Pattern.compile(REGEX_NAMESPACE);
    private static final Pattern PATTERN_PATH = Pattern.compile(REGEX_PATH);

    public NamespacedKey {
        Preconditions.checkArgument(PATTERN_NAMESPACE.matcher(namespace).matches(), "Illegal namespace: %s", namespace);
        Preconditions.checkArgument(PATTERN_PATH.matcher(path).matches(), "Illegal path: %s", path);
    }

    @Override
    public String toString() {
        return namespace + ":" + path;
    }

    /**
     * Creates a key from an explicit namespace and path.
     *
     * @param namespace the resource namespace
     * @param path      the resource path inside the namespace
     * @return the new key
     * @throws IllegalArgumentException if either component is invalid
     */
    @SuppressWarnings("PatternValidation")
    public static NamespacedKey of(@org.intellij.lang.annotations.Pattern(REGEX_NAMESPACE) String namespace,
                                   @org.intellij.lang.annotations.Pattern(REGEX_PATH) String path) {
        return new NamespacedKey(namespace, path);
    }

    /**
     * Parses {@code namespace:path}, defaulting the namespace to {@code minecraft} when
     * the colon is absent.
     *
     * @param key the key string
     * @return the parsed key
     * @throws IllegalArgumentException if {@code key} is invalid
     */
    @SuppressWarnings("PatternValidation")
    public static NamespacedKey of(@org.intellij.lang.annotations.Pattern("^([0-9a-z_\\-]+:)?[0-9a-z_\\-/]+$") String key) {
        final int i = key.indexOf(':');
        if (i < 0) return ofMinecraft(key);
        return new NamespacedKey(key.substring(0, i), key.substring(i + 1));
    }

    /**
     * Equivalent to {@link #of(String)}.
     *
     * @param key the key string
     * @return the parsed key
     * @throws IllegalArgumentException if {@code key} is invalid
     */
    @SuppressWarnings("PatternValidation")
    public static NamespacedKey tryParse(String key) throws IllegalArgumentException {
        return of(key);
    }

    /**
     * Equivalent to {@link #of(String, String)}.
     *
     * @param namespace the resource namespace
     * @param path      the resource path inside the namespace
     * @return the new key
     * @throws IllegalArgumentException if either component is invalid
     */
    @ApiStatus.AvailableSince("4.2.4")
    @SuppressWarnings("PatternValidation")
    public static NamespacedKey tryParse(String namespace, String path) throws IllegalArgumentException {
        return of(namespace, path);
    }

    /**
     * Creates a key in the {@code minecraft} namespace.
     *
     * @param path the resource path inside {@code minecraft}
     * @return the new key
     * @throws IllegalArgumentException if {@code path} is invalid
     */
    @SuppressWarnings("PatternValidation")
    public static NamespacedKey ofMinecraft(@org.intellij.lang.annotations.Pattern(REGEX_PATH) String path) {
        return new NamespacedKey("minecraft", path);
    }

    @java.io.Serial
    private static final long serialVersionUID = 1L;

    @Override
    public int compareTo(NamespacedKey o) {
        int x = path.compareTo(o.path);
        if (x == 0) x = namespace.compareTo(o.namespace);
        return x;
    }
}
