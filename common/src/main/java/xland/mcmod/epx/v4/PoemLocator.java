package xland.mcmod.epx.v4;

import xland.mcmod.epx.v4.util.NamespacedKey;

/**
 * Locates the localized End Poem, falling back to vanilla {@code texts/end.txt}.
 */
public class PoemLocator extends VanillaTextLocator {
    private static final NamespacedKey VANILLA_POEM = NamespacedKey.ofMinecraft("texts/end.txt");

    public PoemLocator() {
        super(VANILLA_POEM, true);
    }

    @Override
    protected NamespacedKey getAlternativePath(String langCode) {
        return NamespacedKey.tryParse("end_poem_extension", "texts/end_poem/" + langCode + ".txt");
    }
}
