package emissary.transform;

import emissary.place.IServiceProviderPlace;
import emissary.test.core.junit5.ExtractionTest;

import org.junit.jupiter.params.provider.Arguments;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Guards the strict (regression) processing path while it remains supported. Strict mode is deprecated, so this test is
 * intentionally lightweight and uses a deterministic place so the full-IBDO answer file can be regenerated on demand.
 */
@SuppressWarnings("deprecation")
class JsonEscapePlaceStrictTest extends ExtractionTest {

    public JsonEscapePlaceStrictTest() {
        setStrict(true);
    }

    public static Stream<? extends Arguments> data() {
        return getMyXmlTestParameterFiles(JsonEscapePlaceStrictTest.class);
    }

    @Override
    public IServiceProviderPlace createPlace() throws IOException {
        return new JsonEscapePlace();
    }
}
