package xland.mcmod.epx.v4.support;

import xland.mcmod.epx.v4.util.NamespacedKey;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Read-only view of the client resource packs, addressed by {@link NamespacedKey}.
 * <p>
 * Several packs may provide the same key. Methods that expose the whole stack return
 * every match in vanilla's pack order; methods named {@code readFirst...} return the
 * topmost match — the one vanilla itself would use.
 * <p>
 * Implementations are provided by the platform modules.
 */
public interface ClientResourceManager {
    // actually used as a SequencedCollection, but it isn't present in Java 17
    /**
     * Returns every resource that provides {@code key}, in vanilla's pack order.
     *
     * @param key the resource path
     * @return the matching resources, possibly empty
     * @throws IOException if the resource stack cannot be read
     */
    List<? extends ClientResource> readResourceStack(NamespacedKey key) throws IOException;

    /**
     * Returns the topmost resource that provides {@code key}.
     *
     * @param key the resource path
     * @return the matching resource
     * @throws IOException            if the resource cannot be read
     * @throws NoSuchElementException if no resource provides {@code key}
     */
    default ClientResource readFirstResource(NamespacedKey key) throws IOException, NoSuchElementException {
        return readFirstResourceOptionally(key).orElseThrow(() -> new NoSuchElementException(key.toString()));
    }

    /**
     * Returns the topmost resource that provides {@code key}, if any.
     *
     * @param key the resource path
     * @return the matching resource, or an empty optional
     * @throws IOException if the resource cannot be read
     */
    Optional<ClientResource> readFirstResourceOptionally(NamespacedKey key) throws IOException;

    /**
     * Returns the namespaces provided by the loaded packs, for example {@code minecraft}
     * and every mod id.
     *
     * @return the available namespaces
     */
    Collection<? extends String> getResourceNamespaces();
}
