package emissary.transform;

import emissary.place.IServiceProviderPlace;
import emissary.test.core.junit5.ExtractionTest;

import org.junit.jupiter.params.provider.Arguments;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Guards the setup-driven strict (regression) processing path. Unlike the legacy filename-encoded form tests, the dat
 * file is named {@code sample.dat} and the initial form is declared in the {@code <setup>} block, so neither the dat
 * nor the answer file needs to be renamed when processing changes form.
 */
@SuppressWarnings("deprecation")
class JsonEscapePlaceStrictSetupTest extends ExtractionTest {

    public JsonEscapePlaceStrictSetupTest() {
        setStrict(true);
    }

    public static Stream<? extends Arguments> data() {
        return getMyXmlTestParameterFiles(JsonEscapePlaceStrictSetupTest.class);
    }

    @Override
    public IServiceProviderPlace createPlace() throws IOException {
        return new JsonEscapePlace();
    }
}
