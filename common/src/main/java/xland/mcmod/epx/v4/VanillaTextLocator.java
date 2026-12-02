package xland.mcmod.epx.v4;

import java.io.FileNotFoundException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.ApiStatus;
import xland.mcmod.epx.v4.support.ClientEnvironment;
import xland.mcmod.epx.v4.support.ClientResource;
import xland.mcmod.epx.v4.support.ClientResourceManager;
import xland.mcmod.epx.v4.util.NamespacedKey;

/**
 * Base class for locators that prefer a language-specific alternative path over a vanilla
 * one.
 * <p>
 * {@link #locate(ClientResourceManager)} probes the alternative path for the current
 * language first, and only consults the vanilla path when the alternative is absent.
 *
 * @see PoemLocator
 * @see VanillaPostCreditsLocator
 */
public abstract class VanillaTextLocator implements Locator {
    private final NamespacedKey vanillaPath;
    private final boolean isVanillaResourceSkippable;

    /**
     * @param vanillaPath Path in vanilla resource pack
     * @param isVanillaResourceSkippable if set to true, resources under the vanilla path can be
     *                                   skipped under {@link ClientResource#isShouldSkip()}
     *                                   convention. Note that resources under {@linkplain #getAlternativePath
     *                                   alternative path} will <b>not</b> be skippable.
     */
    @ApiStatus.AvailableSince("4.1.0")
    protected VanillaTextLocator(NamespacedKey vanillaPath, boolean isVanillaResourceSkippable) {
        this.vanillaPath = vanillaPath;
        this.isVanillaResourceSkippable = isVanillaResourceSkippable;
    }

    /**
     * Creates a locator whose vanilla resource is never skipped.
     *
     * @param vanillaPath path in the vanilla resource pack
     */
    protected VanillaTextLocator(NamespacedKey vanillaPath) {
        this(vanillaPath, false);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The alternative path for the current language takes precedence; the vanilla path is
     * only read when the alternative is absent. When the vanilla resource is skippable,
     * {@link ClientResource#isShouldSkip()} is honoured; see
     * {@link Locators#firstUnskippedOrLast(java.util.List, Object)}.
     */
    @Override
    public List<ClientResource> locate(ClientResourceManager manager) {
        final String langCode = ClientEnvironment.getInstance().getCurrentLanguage();
        NamespacedKey path = getAlternativePath(langCode);
        try {
            Optional<ClientResource> ret = manager.readFirstResourceOptionally(path);

            if (ret.isEmpty()) {
                if (isVanillaResourceSkippable) {
                    ret = Optional.of(Locators.firstUnskippedOrLast(manager.readResourceStack(vanillaPath), vanillaPath));
                } else {
                    ret = manager.readFirstResourceOptionally(vanillaPath);
                    if (ret.isEmpty()) throw new FileNotFoundException("Vanilla resource " + vanillaPath + " is absent");
                }
            }

            return Collections.singletonList(ret.get());
        } catch (Exception e) {
            Locators.LOGGER.error("Failed to locate {}, probed by {}", path, this, e);
            return Collections.emptyList();
        }
    }

    /**
     * Returns the alternative path for the given language.
     *
     * @param langCode the current language code, such as {@code en_us}
     * @return the language-specific alternative resource path
     */
    protected abstract NamespacedKey getAlternativePath(String langCode);

    @Override
    public CreditsElementReader openReader(EndTextAcceptor acceptor) {
        return new PoemLikeTextReader(acceptor);
    }
}
