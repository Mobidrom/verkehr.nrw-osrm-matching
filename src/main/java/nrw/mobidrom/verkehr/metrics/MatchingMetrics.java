package nrw.mobidrom.verkehr.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Timer;
import nrw.mobidrom.verkehr.service.api.openlr.OpenLRDecodingStatus;

import java.net.URI;
import java.util.concurrent.TimeUnit;

/**
 * Service-specific metrics, exposed by the Prometheus registry under /q/metrics.
 * <p>
 * Uses the global registry because the OSRM clients are plain objects (created with {@code new}), not CDI beans.
 * All tags have a small, fixed set of values.
 */
public final class MatchingMetrics {

    public static final String OPENLR_REQUESTS = "osrm.matching.openlr.requests";
    public static final String OPENLR_DECODING = "osrm.matching.openlr.decoding";
    public static final String OPENLR_DECODE = "osrm.matching.openlr.decode";
    public static final String OSRM_REQUESTS = "osrm.matching.osrm.requests";

    public static final String ENDPOINT_OPENLR = "openlr";
    public static final String ENDPOINT_EXTENDED_LINEAR = "extended_linear";

    public static final String CACHE_HIT = "hit";
    public static final String CACHE_MISS = "miss";
    public static final String CACHE_FORCED = "forced";

    public static final String STATUS_EXCEPTION = "EXCEPTION";
    public static final String OUTCOME_ERROR = "error";

    private MatchingMetrics() {
    }

    /**
     * Counts an OpenLR request and how the cache served it.
     */
    public static void openlrRequest(String endpoint, boolean cached, boolean forceRecalculate) {
        String cache = cached ? (forceRecalculate ? CACHE_FORCED : CACHE_HIT) : CACHE_MISS;
        Counter.builder(OPENLR_REQUESTS)
                .description("OpenLR requests by endpoint and cache result")
                .tag("endpoint", endpoint)
                .tag("cache", cache)
                .register(Metrics.globalRegistry)
                .increment();
    }

    /**
     * Records a fresh (not cached) OpenLR decode: its result status and duration.
     *
     * @param status the decoding status, or {@code null} if decoding threw an exception
     */
    public static void openlrDecoded(String endpoint, OpenLRDecodingStatus status, long durationNanos) {
        String statusTag = status == null ? STATUS_EXCEPTION : status.name();
        Counter.builder(OPENLR_DECODING)
                .description("Fresh OpenLR decodes by endpoint and decoding status")
                .tag("endpoint", endpoint)
                .tag("status", statusTag)
                .register(Metrics.globalRegistry)
                .increment();
        Timer.builder(OPENLR_DECODE)
                .description("Duration of fresh OpenLR decodes (decode and cache write)")
                .tag("endpoint", endpoint)
                .register(Metrics.globalRegistry)
                .record(durationNanos, TimeUnit.NANOSECONDS);
    }

    /**
     * Records a call to an OSRM router.
     *
     * @param httpStatus HTTP status of the response, or a negative value if the call failed without a response
     */
    public static void osrmRequest(String routerHost, String service, int httpStatus, long durationNanos) {
        Timer.builder(OSRM_REQUESTS)
                .description("Calls to the OSRM routers by router, service and outcome")
                .tag("router", routerName(routerHost))
                .tag("service", service == null ? "unknown" : service)
                .tag("outcome", outcome(httpStatus))
                .register(Metrics.globalRegistry)
                .record(durationNanos, TimeUnit.NANOSECONDS);
    }

    static String outcome(int httpStatus) {
        if (httpStatus < 100 || httpStatus > 599) {
            return OUTCOME_ERROR;
        }
        return (httpStatus / 100) + "xx";
    }

    /**
     * @return the first DNS label of the router host, e.g. "osrm-router-openlr" for
     * "http://osrm-router-openlr.my-namespace.svc.cluster.local"
     */
    static String routerName(String routerHost) {
        if (routerHost == null || routerHost.isBlank()) {
            return "unknown";
        }
        try {
            String host = URI.create(routerHost.trim()).getHost();
            if (host == null || host.isBlank()) {
                return "unknown";
            }
            int dot = host.indexOf('.');
            return dot > 0 ? host.substring(0, dot) : host;
        } catch (IllegalArgumentException e) {
            return "unknown";
        }
    }
}
