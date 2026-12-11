package emissary.transform;

import emissary.place.IServiceProviderPlace;
import emissary.test.core.junit5.RegressionTest;

import org.junit.jupiter.params.provider.Arguments;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Exercises the setup-driven strict (regression) processing path through the {@link RegressionTest} entry point. The
 * dat file is named {@code sample.dat} and the initial form is declared in the {@code <setup>} block, so neither the
 * dat nor the answer file needs to be renamed when processing changes form.
 */
@SuppressWarnings("deprecation")
class JsonEscapePlaceStrictSetupTest extends RegressionTest {

    public static Stream<? extends Arguments> data() {
        return getMyXmlTestParameterFiles(JsonEscapePlaceStrictSetupTest.class);
    }

    @Override
    public IServiceProviderPlace createPlace() throws IOException {
        return new JsonEscapePlace();
    }
}
