package xland.mcmod.epx.v4;

import xland.mcmod.epx.v4.util.NamespacedKey;

/**
 * Locates the localized post-credits text, falling back to vanilla
 * {@code texts/postcredits.txt}.
 */
public class VanillaPostCreditsLocator extends VanillaTextLocator {
    private static final NamespacedKey POST_CREDITS = NamespacedKey.ofMinecraft("texts/postcredits.txt");

    protected VanillaPostCreditsLocator() {
        super(POST_CREDITS);
    }

    @Override
    protected NamespacedKey getAlternativePath(String langCode) {
        return NamespacedKey.tryParse("end_poem_extension", "texts/postcredits/" + langCode + ".txt");
    }
}
