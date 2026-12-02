package xland.mcmod.epx.v4.impl;

import com.google.common.base.Function;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import xland.mcmod.epx.v4.support.*;
import xland.mcmod.epx.v4.util.NamespacedKey;

import java.io.IOException;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@NotNullByDefault
public class ClientEnvironmentImpl implements ClientEnvironment {
    @Override
    @Contract("->new")
    public ClientResourceManager getResourceManager() {
        return new ClientResourceLoaderImpl();
    }

    @Override
    public String getUsername() {
        return Minecraft.getInstance().getUser().getName();
    }

    @Override
    public String getCurrentLanguage() {
        @Nullable String languageCode = Minecraft.getInstance().options.languageCode;
        // It's a mutable field, so we shouldn't assume it's non-null
        //noinspection ConstantConditions
        return languageCode != null ? languageCode : "en_us";
    }

    private static final class ClientResourceLoaderImpl implements ClientResourceManager {
        private final ResourceManager vanillaManager = Minecraft.getInstance().getResourceManager();

        private static final Function<Resource, ClientResource> RESOURCE_TRANSFORMER = r -> new ClientResource() {
            @Override
            public Reader openReader() throws IOException {
                return r.openAsReader();
            }

            @Override
            public boolean isShouldSkip() {
                try {
                    return r.metadata().getSection(
                            new MetadataSectionType<>(SKIP_KEY, (Codec<?>) Codec.PASSTHROUGH)
                    ).isPresent();
                } catch (IOException e) {
                    return ClientResource.super.isShouldSkip();
                }
            }
        };

        @Override
        public List<? extends ClientResource> readResourceStack(NamespacedKey key) {
            List<Resource> resourceStack = vanillaManager.getResourceStack(toVanillaId(key));
            return Lists.transform(resourceStack, RESOURCE_TRANSFORMER);
        }

        @Override
        public Optional<ClientResource> readFirstResourceOptionally(NamespacedKey key) {
            return vanillaManager.getResource(toVanillaId(key)).map(RESOURCE_TRANSFORMER);
        }

        @Override
        public Collection<? extends String> getResourceNamespaces() {
            return vanillaManager.getNamespaces();
        }
    }

    public static Identifier toVanillaId(NamespacedKey key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.path());
    }

    public static NamespacedKey fromVanillaId(Identifier id) {
        return NamespacedKey.tryParse(id.getNamespace(), id.getPath());
    }
}
