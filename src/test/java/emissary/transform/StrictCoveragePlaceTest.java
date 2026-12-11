package emissary.transform;

import emissary.place.IServiceProviderPlace;
import emissary.test.core.junit5.ExtractionTest;

import org.junit.jupiter.params.provider.Arguments;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Guards strict-mode comparisons for attachments, extracted records, and alternate views using a deterministic test
 * place.
 */
@SuppressWarnings("deprecation")
class StrictCoveragePlaceTest extends ExtractionTest {

    public StrictCoveragePlaceTest() {
        setStrict(true);
        setLogbackLoggerName(StrictCoveragePlace.class.getName());
    }

    public static Stream<? extends Arguments> data() {
        return getMyXmlTestParameterFiles(StrictCoveragePlaceTest.class);
    }

    @Override
    public IServiceProviderPlace createPlace() throws IOException {
        return new StrictCoveragePlace();
    }
}
