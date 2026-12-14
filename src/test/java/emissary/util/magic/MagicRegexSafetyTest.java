package emissary.util.magic;

import emissary.test.core.junit5.UnitTest;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicRegexSafetyTest extends UnitTest {

    @Test
    void testRegexDoesNotScanBeyondBound() throws ParseException {
        MagicNumber m = MagicNumberFactory.buildMagicNumber("0 regex/4 =needle FOO");
        assertFalse(m.test("xxxxneedle".getBytes(UTF_8)), "regex must only inspect the bounded slice");

        MagicNumber wide = MagicNumberFactory.buildMagicNumber("0 regex/10 =needle FOO");
        assertTrue(wide.test("xxxxneedle".getBytes(UTF_8)), "regex should match when the needle is inside the bound");
    }

    @Test
    void testPathologicalPatternsCompleteQuickly() {
        byte[] input = ("a".repeat(4000) + "b").getBytes(UTF_8);
        for (String pattern : new String[] {"(a+)+$", "(a|aa)+$"}) {
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
                MagicNumber m = MagicNumberFactory.buildMagicNumber("0 regex/4096 =" + pattern + " FOO");
                assertFalse(m.test(input), "pathological pattern should complete and not match: " + pattern);
            }, "pattern took too long: " + pattern);
        }
    }
}
