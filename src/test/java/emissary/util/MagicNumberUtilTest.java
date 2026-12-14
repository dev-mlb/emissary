package emissary.util;

import emissary.test.core.junit5.UnitTest;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MagicNumberUtilTest extends UnitTest {
    @Test
    void testDefaultMagicLoadsSearchAndRegexRules() throws IOException {
        Path defaultMagic = Path.of("src/main/config/magic");
        assumeTrue(Files.exists(defaultMagic), "default magic file is available in the source tree");

        MagicNumberUtil m = new MagicNumberUtil();
        m.setErrorLogging(true);
        m.load(defaultMagic.toFile(), true);

        assertTrue(m.size() > 2000, "the default magic should still load its fixed-offset rules");
        String errorLog = m.getErrorLog();
        assertFalse(errorLog.contains("search/N' not supported"), "search rules must no longer be rejected");
        assertFalse(errorLog.contains("regex' not supported"), "regex rules must no longer be rejected");
    }

    @Test
    void testMultipleFileLoads() throws IOException {
        MagicNumberUtil m = new MagicNumberUtil();
        Path f1 = Files.createTempFile(temporaryDirectory.toPath(), "magic", ".dat");
        Path f2 = Files.createTempFile(temporaryDirectory.toPath(), "magic", ".dat");
        try {
            try (OutputStream o1 = Files.newOutputStream(f1)) {
                o1.write("0  string  pattern1  P1".getBytes(UTF_8));
            }
            try (OutputStream o2 = Files.newOutputStream(f2)) {
                o2.write("0  string  pattern2  P2".getBytes(UTF_8));
            }
            m.load(f1.toFile());
            m.load(f2.toFile());
            assertEquals(2, m.size(), "Rules from both files must load");
        } finally {
            Files.deleteIfExists(f1);
            Files.deleteIfExists(f2);
        }
    }

    @Test
    void testMultipleByteLoads() {
        MagicNumberUtil m = new MagicNumberUtil();
        m.load("0 string pattern1 S1".getBytes(UTF_8));
        m.load("0 string pattern2 S2".getBytes(UTF_8));
        assertEquals(2, m.size(), "Rules from both files must load");
    }
}
