package xland.mcmod.epx.v4;

import java.io.Reader;
import java.util.List;

import xland.mcmod.epx.v4.support.ClientResource;
import xland.mcmod.epx.v4.support.ClientResourceManager;

/**
 * Locates the client resources that make up one logical End text file, and opens a
 * {@link CreditsElementReader} to parse them.
 * <p>
 * A locator is the strategy behind {@link Locators#tryRedirect(String, EndTextAcceptor)}.
 * Given the vanilla resource id, that method consults the locators in a fixed order, and
 * each of them decides which resources take part. A locator may return the vanilla
 * resource, a language-specific alternative path, or the resources listed by an index
 * file; see {@link IndexedLocator} and {@link VanillaTextLocator} for the two common base
 * classes. The vanilla ids currently redirected are {@code texts/end.txt} (the End Poem),
 * {@code texts/credits.json} (Mojang credits) and {@code texts/postcredits.txt}
 * (post-credits).
 * <p>
 * Implementations are usually stateless after construction. They are not required to be
 * thread-safe.
 *
 * @see Locators#tryRedirect(String, EndTextAcceptor)
 * @see IndexedLocator
 * @see VanillaTextLocator
 */
public interface Locator {
    /**
     * Locates the resources this locator wants to read.
     * <p>
     * The returned list is ordered: resources are read in the order they appear. Returning
     * an empty list is allowed, and the base classes log resolution failures and return an
     * empty list rather than throwing. Locators are also responsible for filtering out
     * resources that opt into being skipped; see {@link ClientResource#isShouldSkip()}.
     *
     * @param manager the client resource manager to resolve resources with
     * @return the located resources, possibly empty
     */
    List<ClientResource> locate(ClientResourceManager manager);

    /**
     * Creates a reader that parses resource contents into {@code acceptor}.
     *
     * @param acceptor the sink that receives the parsed text lines
     * @return a new reader bound to {@code acceptor}
     */
    CreditsElementReader openReader(EndTextAcceptor acceptor);

    /**
     * Locates and reads every resource, feeding the parsed lines to {@code acceptor}.
     * <p>
     * Resources are visited in the order returned by {@link #locate(ClientResourceManager)}.
     * Each one is opened and closed individually; a failure is logged and does not abort
     * the remaining resources or propagate to the caller.
     *
     * @param manager  the client resource manager to resolve resources with
     * @param acceptor the sink that receives the parsed text lines
     */
    default void visit(ClientResourceManager manager, EndTextAcceptor acceptor) {
        for (ClientResource resource : this.locate(manager)) {
            try (Reader reader = resource.openReader()) {
                this.openReader(acceptor).read(reader);
            } catch (Exception e) {
                Locators.LOGGER.error("Failed to visit resources located by {}", this, e);
            }
        }
    }
}
