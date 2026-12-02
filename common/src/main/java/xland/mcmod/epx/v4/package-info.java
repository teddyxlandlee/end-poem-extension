/**
 * Platform-agnostic core of End Poem Extension.
 * <p>
 * {@link xland.mcmod.epx.v4.Locator} resolves the resources that make up the End Poem,
 * Mojang credits and post-credits, and {@link xland.mcmod.epx.v4.EndTextAcceptor} receives
 * the parsed lines. Nothing in this package may reference Minecraft types; the platform
 * modules provide the implementations.
 */
@NotNullByDefault
package xland.mcmod.epx.v4;

import org.jetbrains.annotations.NotNullByDefault;
