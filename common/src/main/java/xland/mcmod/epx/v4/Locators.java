package xland.mcmod.epx.v4;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.FileNotFoundException;
import java.util.List;

import xland.mcmod.epx.v4.support.ClientEnvironment;
import xland.mcmod.epx.v4.support.ClientResource;
import xland.mcmod.epx.v4.util.NamespacedKey;

/**
 * Entry point that redirects vanilla credits loading to the resources provided by End Poem
 * Extension.
 * <p>
 * Platform modules call {@link #tryRedirect(String, EndTextAcceptor)} from their
 * {@code WinScreen} mixin. This class only decides <em>which</em> locators apply to a
 * vanilla resource id; the locators themselves resolve and read the resources.
 *
 * @see Locator
 */
public final class Locators {
    private Locators() {}

    static final Logger LOGGER = LogUtils.getLogger();

    private static final NamespacedKey PRE_POEM = NamespacedKey.of("end_poem_extension", "poem_pre.json");
    private static final NamespacedKey POST_POEM = NamespacedKey.of("end_poem_extension", "poem_post.json");
    private static final NamespacedKey PRE_MOJANG_CREDITS = NamespacedKey.of("end_poem_extension", "pre_mojang_credits.json");
    private static final NamespacedKey PRE_POSTCREDITS = NamespacedKey.of("end_poem_extension", "pre_postcredits.json");
    private static final NamespacedKey POST_POSTCREDITS = NamespacedKey.of("end_poem_extension", "post_postcredits.json");

    private static final String ID_END = "texts/end.txt";
    private static final String ID_CREDITS = "texts/credits.json";
    private static final String ID_POST_CREDITS = "texts/postcredits.txt";

    /**
     * Redirects the vanilla resource {@code id} to the resources located by the locators
     * registered for it.
     * <p>
     * The recognised ids are {@code texts/end.txt}, {@code texts/credits.json} and
     * {@code texts/postcredits.txt}; every other id is left to vanilla. For a recognised
     * id, the matching locators are visited in order and append their text to
     * {@code acceptor}.
     *
     * @param id       the path of the resource vanilla is about to read
     * @param acceptor the sink that receives the text
     * @return {@code true} if {@code id} is handled and vanilla must not read its own
     *         resource, {@code false} otherwise
     */
    public static boolean tryRedirect(String id, EndTextAcceptor acceptor) {
        ClientEnvironment env = ClientEnvironment.getInstance();
        final var resourceManager = env.getResourceManager();
        Locator locator;

        switch (id) {
            case ID_END -> {
                locator = new IndexedPoemLikeLocator(PRE_POEM);
                locator.visit(resourceManager, acceptor);

                locator = new PoemLocator();
                locator.visit(resourceManager, acceptor);

                locator = new IndexedPoemLikeLocator(POST_POEM);
                locator.visit(resourceManager, acceptor);

                return true;
            }
            case ID_CREDITS -> {
                locator = new AlternativeCreditsLocator(PRE_MOJANG_CREDITS);
                locator.visit(resourceManager, acceptor);

                locator = new MojangCreditsLocator();
                locator.visit(resourceManager, acceptor);

                locator = new ModCreditsLocator();
                locator.visit(resourceManager, acceptor);

                return true;
            }
            case ID_POST_CREDITS -> {
                locator = new IndexedPoemLikeLocator(PRE_POSTCREDITS);
                locator.visit(resourceManager, acceptor);

                locator = new VanillaPostCreditsLocator();
                locator.visit(resourceManager, acceptor);

                locator = new IndexedPoemLikeLocator(POST_POSTCREDITS);
                locator.visit(resourceManager, acceptor);

                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /**
     * Returns the first resource that is not marked as skipped, scanning {@code resources}
     * backwards.
     * <p>
     * A resource pack marks its resource as skipped to make End Poem Extension ignore that
     * overwrite and read a lower-priority one instead; see
     * {@link ClientResource#isShouldSkip()}. If every resource is skipped, the last one
     * scanned is returned with a warning, because an empty result would break the
     * "vanilla fallback" contract.
     *
     * @param resources the resource stack to scan
     * @param key       the resource key, used for logging
     * @return the selected resource
     * @throws FileNotFoundException if {@code resources} is empty
     */
    static ClientResource firstUnskippedOrLast(List<? extends ClientResource> resources, Object key) throws FileNotFoundException {
        ClientResource lastResource = null;

        for (var itr = resources.listIterator(resources.size()); itr.hasPrevious(); ) {
            if (Locators.LOGGER.isDebugEnabled()) {
                int resourceIndex = itr.previousIndex();
                Locators.LOGGER.debug("Locating {} at stack index {}", key, resourceIndex);
            }
            lastResource = itr.previous();

            if (lastResource.isShouldSkip()) continue;
            return lastResource;
        }

        if (lastResource == null) {
            throw new FileNotFoundException(String.valueOf(key));
        } else {
            Locators.LOGGER.warn(
                    "{} in the root layer is present but abnormally marked as skipped." +
                            "This should not happen in vanilla environment. Forced it as valid.",
                    key
            );
            return lastResource;
        }
    }
}
