package nrw.mobidrom.verkehr.metrics;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MatchingMetricsTest {

    @Test
    void routerNameIsFirstDnsLabel() {
        Assertions.assertEquals("osrm-router-openlr",
                MatchingMetrics.routerName("http://osrm-router-openlr.ns.svc.cluster.local"));
        Assertions.assertEquals("localhost", MatchingMetrics.routerName("http://localhost:5001"));
        Assertions.assertEquals("unknown", MatchingMetrics.routerName(null));
        Assertions.assertEquals("unknown", MatchingMetrics.routerName("not a uri"));
    }

    @Test
    void outcomeGroupsStatusCodes() {
        Assertions.assertEquals("2xx", MatchingMetrics.outcome(200));
        Assertions.assertEquals("4xx", MatchingMetrics.outcome(400));
        Assertions.assertEquals("5xx", MatchingMetrics.outcome(503));
        Assertions.assertEquals("error", MatchingMetrics.outcome(-1));
    }
}
