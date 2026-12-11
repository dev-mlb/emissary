package emissary.test.core.junit5;

import emissary.core.DataObjectFactory;
import emissary.core.IBaseDataObject;
import emissary.place.IServiceProviderPlace;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.input.sax.XMLReaders;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

class TestExtractionTest extends UnitTest {

    private static final String RESOURCE_NAME = "/emissary/test/core/junit5/TestExtractionTest.xml";
    private static final String MISSING_TAGS_RESOURCE = "/emissary/test/core/junit5/MissingTags.xml";
    private static final String PROC_ERROR_RESOURCE = "/emissary/test/core/junit5/ProcessingErrorTest.xml";

    @Test
    void testCheckStringValueForFontEncoding() throws JDOMException, IOException {
        SAXBuilder builder = new SAXBuilder(XMLReaders.NONVALIDATING);
        InputStream inputStream = TestExtractionTest.class.getResourceAsStream(RESOURCE_NAME);
        assertNotNull(inputStream, "Could not locate: " + RESOURCE_NAME);
        Document answerDoc = builder.build(inputStream);
        inputStream.close();

        String fontEncodingValue = answerDoc.getRootElement().getChild("answers").getChild("fontEncoding").getValue();
        assertEquals("UTF16", fontEncodingValue);
    }

    @Test
    void testExtractionNoNameTags() throws JDOMException, IOException {
        IBaseDataObject d = DataObjectFactory.getInstance();
        ExtractionTest test = spy(ExtractionTest.class);

        SAXBuilder builder = new SAXBuilder(XMLReaders.NONVALIDATING);
        InputStream inputStream = TestExtractionTest.class.getResourceAsStream(MISSING_TAGS_RESOURCE);
        Document doc = builder.build(inputStream);

        // ensure that the test fails if the meta or nometa tags are not created correctly and a name tag is missing
        assertThrows(AssertionError.class, () -> {
            test.checkAnswers(doc, d, null, MISSING_TAGS_RESOURCE);
        }, "The test should fail if we did not create the nometa tag correctly");
    }

    @Test
    void testProcessingErrorTag() throws IOException, JDOMException {
        IBaseDataObject d = DataObjectFactory.getInstance();
        SAXBuilder builder = new SAXBuilder(XMLReaders.NONVALIDATING);
        InputStream inputStream = TestExtractionTest.class.getResourceAsStream(PROC_ERROR_RESOURCE);
        assertNotNull(inputStream, "Could not locate: " + PROC_ERROR_RESOURCE);
        Document answerDoc = builder.build(inputStream);
        inputStream.close();

        ExtractionTest test = spy(ExtractionTest.class);
        test.place = mock(IServiceProviderPlace.class);

        // answer file is expecting 2 processing errors
        AssertionError error;

        // test with no processing error present in payload
        error = assertThrows(AssertionError.class, () -> test.checkAnswers(answerDoc, d, null, PROC_ERROR_RESOURCE),
                "Test should fail, no processing errors added to payload.");
        assertTrue(error.getMessage().contains("but got null"),
                "Verify correct error message (assertNotNull)");

        // add first processing error to payload, verify fails at assertEquals
        d.addProcessingError("test processing error 1");
        error = assertThrows(AssertionError.class, () -> test.checkAnswers(answerDoc, d, null, PROC_ERROR_RESOURCE),
                "Test should fail, only one processing error added to payload.");
        assertTrue(error.getMessage().contains(
                "Processing Error mismatch are not equal -> Expected: test processing error 1;test processing error 2;, Actual: test processing error 1;"),
                "Verify correct error message (assertEquals)");

        // add second procError, should pass through checkAnswers now
        d.addProcessingError("test processing error 2");
        test.checkAnswers(answerDoc, d, null, PROC_ERROR_RESOURCE);
    }

    @Test
    // Deliberately exercise the framework hook directly to guard the lenient filename-form derivation.
    @SuppressWarnings("ForOverride")
    void testLenientInitialFormKeepsDotsAndStripsSuffix() {
        ExtractionTest test = spy(ExtractionTest.class);

        assertEquals("20_newsgroups.sci.electronics.52434",
                test.getInitialForm("emissary/analyze/MinhashPlaceTest/20_newsgroups.sci.electronics.52434.dat"));
        assertEquals("withExifAndIptc.jpg",
                test.getInitialForm("emissary/analyze/XMPPlaceTest/withExifAndIptc.jpg.dat"));
        assertEquals("1254",
                test.getInitialForm("emissary/extract/ICalExtractionPlaceTest/1254@2.dat"));
    }

    @Test
    // Deliberately exercise the framework hook directly; strict mode and the deprecated setter are under test here.
    @SuppressWarnings({"deprecation", "ForOverride"})
    void testStrictInitialFormUsesFilenameFormat() {
        ExtractionTest test = spy(ExtractionTest.class);
        test.setStrict(true);
        doReturn(Path.of("/tmp/INITIAL.FINAL.dat")).when(test).getResourcePath(anyString());

        assertEquals("INITIAL", test.getInitialForm("emissary/transform/SomePlaceTest/INITIAL.FINAL.dat"));
    }

    @Test
    // Deliberately exercise the framework hook directly; strict mode and the deprecated setter are under test here.
    @SuppressWarnings({"deprecation", "ForOverride"})
    void testStrictSetupEnforcement() {
        ExtractionTest test = spy(ExtractionTest.class);
        test.setStrict(true);

        Document missingSetup = new Document(new Element("result"));
        Document missingForm = new Document(new Element("result")
                .addContent(new Element("setup")));
        Document withForm = new Document(new Element("result")
                .addContent(new Element("setup")
                        .addContent(new Element("currentForm").setText("INITIAL"))));

        String property = "emissary.test.strict.requireSetup";
        String previous = System.getProperty(property);
        try {
            System.clearProperty(property);
            assertDoesNotThrow(() -> test.checkStrictSetup(missingSetup, "sample.dat"),
                    "Setup enforcement must be opt-in for backwards compatibility");

            System.setProperty(property, "true");
            assertThrows(AssertionError.class, () -> test.checkStrictSetup(missingSetup, "sample.dat"));
            assertThrows(AssertionError.class, () -> test.checkStrictSetup(missingForm, "sample.dat"));
            assertDoesNotThrow(() -> test.checkStrictSetup(withForm, "sample.dat"));
        } finally {
            if (previous == null) {
                System.clearProperty(property);
            } else {
                System.setProperty(property, previous);
            }
        }
    }
}
