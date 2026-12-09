package nrw.mobidrom.verkehr.metrics;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import java.time.Duration;
import java.util.Set;

/**
 * Publishes histogram buckets for the latency timers, so dashboards and alerts can compute percentiles
 * across pods with histogram_quantile().
 */
@Singleton
public class MetricsConfig {

    private static final Set<String> HISTOGRAM_TIMERS = Set.of(
            "http.server.requests",
            MatchingMetrics.OPENLR_DECODE,
            MatchingMetrics.OSRM_REQUESTS);

    private static final double[] SLO_SECONDS = {0.05, 0.1, 0.25, 0.5, 1, 2, 5, 10};

    @Produces
    @Singleton
    public MeterFilter latencyHistograms() {
        return new MeterFilter() {
            @Override
            public DistributionStatisticConfig configure(Meter.Id id, DistributionStatisticConfig config) {
                if (!HISTOGRAM_TIMERS.contains(id.getName())) {
                    return config;
                }
                double[] slos = new double[SLO_SECONDS.length];
                for (int i = 0; i < SLO_SECONDS.length; i++) {
                    slos[i] = Duration.ofMillis((long) (SLO_SECONDS[i] * 1000)).toNanos();
                }
                return DistributionStatisticConfig.builder()
                        .serviceLevelObjectives(slos)
                        .build()
                        .merge(config);
            }
        };
    }
}
