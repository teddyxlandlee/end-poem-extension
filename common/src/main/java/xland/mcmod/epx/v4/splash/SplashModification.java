package xland.mcmod.epx.v4.splash;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import xland.mcmod.epx.v4.util.JsonHelper;
import org.jetbrains.annotations.NotNullByDefault;
import org.slf4j.Logger;
import xland.mcmod.epx.v4.support.ClientEnvironment;
import xland.mcmod.epx.v4.support.ClientResource;
import xland.mcmod.epx.v4.util.NamespacedKey;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Set of additions and removals applied to the vanilla splash text list.
 * <p>
 * Instances are read from {@code assets/minecraft/texts/splash_modify.json} across all
 * resource packs. Removals win over additions: a splash that appears in both collections
 * is removed.
 *
 * @param adds    the splashes to add
 * @param removes the splashes to remove
 */
@NotNullByDefault
public record SplashModification(
        Collection<String> adds,
        Collection<String> removes
) {
    public SplashModification() {
        this(new LinkedHashSet<>(), new LinkedHashSet<>());
    }

    private void add(String s) {
        removes.remove(s);
        adds.add(s);
    }

    private void remove(String s) {
        adds.remove(s);
        removes.add(s);
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final NamespacedKey SPLASH_MODIFICATION = NamespacedKey.ofMinecraft("texts/splash_modify.json");

    private static SplashModification readModifications() {
        SplashModification modification = new SplashModification();

        Iterable<? extends ClientResource> resources;
        try {
            resources = ClientEnvironment.getInstance().getResourceManager().readResourceStack(SPLASH_MODIFICATION);
        } catch (Exception e) {
            LOGGER.error("Failed to load splash configs from {}", SPLASH_MODIFICATION, e);
            resources = Collections.emptySet();
        }
        for (ClientResource resource : resources) {
            try (var reader = resource.openReader()) {
                final JsonObject obj = JsonHelper.parseObject(reader);
                readArray(obj, "add", modification::add);
                readArray(obj, "remove", modification::remove);
            } catch (Exception e) {
                LOGGER.error("Failed to read splash config from {}", SPLASH_MODIFICATION, e);
            }
        }
        return modification;
    }

    /**
     * Applies the configured modifications to {@code stream}.
     * <p>
     * The returned stream yields the original splashes, plus {@link #adds()}, minus
     * {@link #removes()}.
     *
     * @param stream the vanilla splash stream
     * @return the modified stream
     */
    public static Stream<String> modify(Stream<String> stream) {
        SplashModification modification = readModifications();

        stream = Stream.concat(stream, modification.adds().stream());
        stream = stream.filter(Predicate.not(modification.removes()::contains));
        return stream;
    }

    /**
     * Applies the configured modifications to {@code list} and returns a new list.
     *
     * @param list the vanilla splash list
     * @return a new, modified list
     * @deprecated Use {@link #modify(Stream)} instead.
     */
    @Deprecated(since = "Minecraft 1.21.11")
    public static List<String> modify(List<String> list) {
        list = new ArrayList<>(list);
        SplashModification modification = readModifications();

        list.addAll(modification.adds());
        list.removeAll(modification.removes());
        return list;
    }

    private static void readArray(JsonObject obj, String key, Consumer<String> c) {
        final JsonArray array = JsonHelper.getAsJsonArray(obj, key, null);
        if (array == null) return;
        for (JsonElement e : array) {
            c.accept(JsonHelper.convertToString(e, key));
        }
    }
}
