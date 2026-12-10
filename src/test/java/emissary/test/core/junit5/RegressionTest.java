package emissary.test.core.junit5;

/**
 * <p>
 * This test acts similarly to ExtractionTest; however, it compares the entire BDO instead of just what is defined in
 * the XML. In other words, the XML must define exactly the output of the Place, no more and no less. There are methods
 * provided to generate the XML required.
 * </p>
 * 
 * <p>
 * To implement this for a test, you should:
 * </p>
 * <ol>
 * <li>Extend this class</li>
 * <li>Either Override {@link #generateAnswers()} to return true or set the generateAnswers system property to true,
 * which will generate the XML answer files</li>
 * <li>Optionally, to generate answers file without changing code run {@code mvn clean test -DgenerateAnswers=true}</li>
 * <li>Optionally, override the various provided methods if you want to customise the behaviour of providing the IBDO
 * before/after processing</li>
 * <li>Run the tests, which should pass - if they don't, you either have incorrect processing which needs fixing, or you
 * need to further customise the initial/final IBDOs.</li>
 * <li>Once the tests pass, you can remove the overridden method(s) added above.</li>
 * </ol>
 *
 * <h2>Declaring forms</h2>
 * <p>
 * Historically the initial and final forms had to be encoded in the dat filename as
 * {@code INITIAL_FORM.FINAL_FORM.dat}. That convention is deprecated because it forces the dat and answer files to be
 * renamed whenever processing changes the form. Instead, declare the forms in the answer document:
 *
 * <pre>{@code
 * <result>
 *   <setup>
 *     <currentForm>INITIAL_FORM</currentForm>
 *   </setup>
 *   <answers>
 *     <currentForm>FINAL_FORM</currentForm>
 *     ...
 *   </answers>
 * </result>
 * }</pre>
 *
 * The dat file may then use any stable name, such as {@code sample.dat}, and the {@code <setup>} block is the source of
 * truth for the initial form. Filename-encoded forms will continue to be honoured for now, but a deprecation warning is
 * logged when they are used. To verify that a test suite has fully migrated, run with
 * {@code -Demissary.test.strict.requireSetup=true}; strict tests that lack a {@code <setup>} block (or which do not
 * declare a form in it) will then fail.
 *
 * @deprecated Prefer {@link ExtractionTest} with strict mode enabled via {@link ExtractionTest#setStrict(boolean)}. The
 *             strict/regression distinction is being consolidated into {@link ExtractionTest}; this subclass is
 *             retained for backwards compatibility only and will be removed in a future major release.
 */
@Deprecated
public abstract class RegressionTest extends ExtractionTest {

    @Override
    public boolean isStrict() {
        return true;
    }

}
