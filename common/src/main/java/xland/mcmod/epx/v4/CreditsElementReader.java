package xland.mcmod.epx.v4;

import java.io.IOException;
import java.io.Reader;

/**
 * Base class for readers that parse a resource and push its text lines to an
 * {@link EndTextAcceptor}.
 * <p>
 * Instances are bound to a sink at construction time. Implementations must not close
 * {@code reader} in {@link #read(Reader)}; the caller owns it and closes it.
 *
 * @see CreditsReader
 * @see PoemLikeTextReader
 */
public abstract class CreditsElementReader {
    /** The sink that receives the parsed lines. */
    protected final EndTextAcceptor acceptor;

    /**
     * @param acceptor the sink that receives the parsed lines
     */
    protected CreditsElementReader(EndTextAcceptor acceptor) {
        this.acceptor = acceptor;
    }

    /**
     * Reads the whole resource and appends its lines to {@link #acceptor}.
     *
     * @param reader the input to parse
     * @throws IOException if reading fails
     */
    protected abstract void read(Reader reader) throws IOException;
}
