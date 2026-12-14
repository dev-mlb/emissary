package emissary.util.magic;

import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parsing and representation of the text modifier flags that may follow {@code string} types (for example
 * {@code string/cwt}).
 *
 * <p>
 * Supported flags:
 * </p>
 * <ul>
 * <li>{@code c} - ASCII case-insensitive comparison</li>
 * <li>{@code s} - regex dot-all (the {@code .} metacharacter matches newlines)</li>
 * <li>{@code m} - regex multiline ({@code ^} and {@code $} match at line boundaries)</li>
 * <li>{@code w} - each blank in the pattern is optional</li>
 * <li>{@code W} - whitespace in the pattern matches a run of one or more whitespace bytes</li>
 * <li>{@code t} - text file test (accepted, no-op)</li>
 * <li>{@code b} - binary file test (accepted, no-op)</li>
 * </ul>
 *
 * <p>
 * Unknown flags are logged once per distinct value and ignored, so a single unusual flag cannot prevent a magic file
 * from loading.
 * </p>
 */
final class TextFlags {

    private static final Logger log = LoggerFactory.getLogger(TextFlags.class);

    static final int NONE = 0;
    static final int CASE_INSENSITIVE = 1;
    static final int DOTALL = 1 << 1;
    static final int MULTILINE = 1 << 2;
    static final int OPTIONAL_WHITESPACE = 1 << 3;
    static final int COMPACT_WHITESPACE = 1 << 4;
    static final int TEXT = 1 << 5;
    static final int BINARY = 1 << 6;

    private static final Set<Character> UNKNOWN_LOGGED = ConcurrentHashMap.newKeySet();

    private TextFlags() {}

    /** Parses a flag string, ignoring any {@code /} separators used for readability. */
    static int parse(@Nullable String flagString) {
        int flags = NONE;
        if (flagString == null) {
            return flags;
        }
        for (int i = 0; i < flagString.length(); i++) {
            char c = flagString.charAt(i);
            switch (c) {
                case '/' -> {
                    // readability separator
                }
                case 'c' -> flags |= CASE_INSENSITIVE;
                case 's' -> flags |= DOTALL;
                case 'm' -> flags |= MULTILINE;
                case 'w' -> flags |= OPTIONAL_WHITESPACE;
                case 'W' -> flags |= COMPACT_WHITESPACE;
                case 't' -> flags |= TEXT;
                case 'b' -> flags |= BINARY;
                default -> {
                    if (UNKNOWN_LOGGED.add(c)) {
                        log.debug("Ignoring unknown magic text flag '{}'", c);
                    }
                }
            }
        }
        return flags;
    }

    static boolean has(int mask, int flag) {
        return (mask & flag) != 0;
    }

    /** Produces a canonical flag string (without a leading slash) for round-tripping through {@code toString}. */
    static String toString(int flags) {
        StringBuilder sb = new StringBuilder();
        if (has(flags, CASE_INSENSITIVE)) {
            sb.append('c');
        }
        if (has(flags, DOTALL)) {
            sb.append('s');
        }
        if (has(flags, MULTILINE)) {
            sb.append('m');
        }
        if (has(flags, OPTIONAL_WHITESPACE)) {
            sb.append('w');
        }
        if (has(flags, COMPACT_WHITESPACE)) {
            sb.append('W');
        }
        if (has(flags, TEXT)) {
            sb.append('t');
        }
        if (has(flags, BINARY)) {
            sb.append('b');
        }
        return sb.toString();
    }
}
