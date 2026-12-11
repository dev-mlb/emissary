package emissary.transform;

import emissary.core.DataObjectFactory;
import emissary.core.IBaseDataObject;
import emissary.place.ServiceProviderPlace;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Test-only place that exercises the parts of the payload model which are otherwise difficult to cover with real
 * places: attachments, extracted records, and alternate views. Data is deterministic so strict answer generation is
 * repeatable.
 */
public class StrictCoveragePlace extends ServiceProviderPlace {

    private static final String CONFIG = """
            PLACE_NAME = "StrictCoveragePlace"
            SERVICE_NAME = "STRICTCOVERAGE"
            SERVICE_TYPE = "TRANSFORM"
            SERVICE_DESCRIPTION = "strict coverage test place"
            SERVICE_COST = 50
            SERVICE_QUALITY = 50
            SERVICE_PROXY = "*"
            """;

    public StrictCoveragePlace() throws IOException {
        super(new ByteArrayInputStream(CONFIG.getBytes(StandardCharsets.UTF_8)));
    }

    @Override
    public List<IBaseDataObject> processHeavyDuty(IBaseDataObject payload) {
        logger.info("strict coverage event");
        payload.addAlternateView("COVERED_VIEW", "alternate-view-data".getBytes(StandardCharsets.UTF_8));

        IBaseDataObject extracted = DataObjectFactory.getInstance(
                "extracted-record-data".getBytes(StandardCharsets.UTF_8), "extracted.dat", "EXTRACTED");
        payload.addExtractedRecord(extracted);

        IBaseDataObject attachment = DataObjectFactory.getInstance(
                "attachment-data".getBytes(StandardCharsets.UTF_8), "attachment.dat", "ATTACHMENT");

        payload.setCurrentForm("COVERED");
        return List.of(attachment);
    }
}
