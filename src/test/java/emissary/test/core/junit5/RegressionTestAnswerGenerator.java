package emissary.test.core.junit5;

import emissary.core.IBaseDataObject;
import emissary.util.io.ResourceReader;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * @deprecated Answer generation is being consolidated into {@link AnswerGenerator}; use it directly via
 *             {@link ExtractionTest#createAnswerGenerator()}. This type is retained for backwards compatibility and
 *             will be removed in a future major release.
 */
@Deprecated
public class RegressionTestAnswerGenerator extends AnswerGenerator {

    @Override
    protected void tweakFinalIbdoBeforeSerialization(final String resource, final IBaseDataObject finalIbdo) {
        try {
            final Path datFileUrl = Path.of(new ResourceReader().getResource(resource).toURI());
            final InitialFinalFormFormat datFile = new InitialFinalFormFormat(datFileUrl);
            final String filenameFinalForm = datFile.getFinalForm();
            // A missing final form in the filename means this is a setup-driven regression test;
            // the expected final form comes from the <answers> block and is verified by the diff.
            if (filenameFinalForm != null && !finalIbdo.currentForm().equals(filenameFinalForm)) {
                fail(String.format(Locale.ROOT,
                        "Final form from place [%s] didn't match final form in filename [%s]", finalIbdo.currentForm(),
                        filenameFinalForm));
            }
        } catch (final URISyntaxException e) {
            fail("Couldn't get path for resource: " + resource, e);
        }

        fixDisposeRunnables(finalIbdo);
    }
}
