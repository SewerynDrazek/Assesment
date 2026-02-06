import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sampler {

    public List<Measurement> sample(List<Measurement> measurements) {
        Map<MeasurementType, Map<Instant, Measurement>> measurementMap = new HashMap<>();

        for (Measurement measurement : measurements) {
            measurementMap.putIfAbsent(measurement.getType(), new HashMap<>());
            Map<Instant, Measurement> instantMeasurementMap = measurementMap.get(measurement.getType());
            Instant sampleInstant = intervalStartTime(measurement.getMeasurementTime());

            if (isInstantMissingOrOlderThan(instantMeasurementMap, sampleInstant, measurement.getMeasurementTime())) {
                instantMeasurementMap.put(sampleInstant, measurement);
            }
        }

        return measurementMap
                .values()
                .stream()
                .flatMap(instantMeasurementMap ->  instantMeasurementMap.values().stream())
                .sorted(Comparator.comparing(Measurement::getMeasurementTime))
                .toList();
    }

    // verify if interval exist in the map or is older than current one
    private boolean isInstantMissingOrOlderThan(Map<Instant, Measurement> instantMeasurementMap, Instant sampleInstant, Instant measurementTime) {
        return !instantMeasurementMap.containsKey(sampleInstant) ||
                measurementTime.isAfter(instantMeasurementMap.get(sampleInstant).getMeasurementTime());
    }

    // truncate the measurementTime to 5 min interval
    private static Instant intervalStartTime(Instant measurementTime) {
        return measurementTime.minusSeconds(measurementTime.getEpochSecond() % (5 * 60))
                .truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
    }
}
