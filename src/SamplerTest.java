import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SamplerTest {

    private final Sampler sampler = new Sampler();

    @Test
    public void shouldTakeLastMeasurementInInterval() {
        //given:
        List<Measurement> input = List.of(
                new Measurement(
                        Instant.parse("2026-02-01T10:01:00Z"),
                        36.5,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:50Z"),
                        36.7,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:59Z"),
                        36.9,
                        MeasurementType.TEMPERATURE)
        );

        //when:
        List<Measurement> result = sampler.sample(input);

        //then:
        Measurement measurement = result.get(0);
        assertEquals(1, result.size());
        assertEquals(
                Instant.parse("2026-02-01T10:04:59Z"),
                measurement.getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement.getType());
    }

    @Test
    public void shouldHandleMultipleIntervals() {
        //given:
        List<Measurement> input = List.of(

                new Measurement(
                        Instant.parse("2026-02-01T10:01:00Z"),
                        36.5,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:00Z"),
                        36.6,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:06:00Z"),
                        36.7,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:09:59Z"),
                        36.8,
                        MeasurementType.TEMPERATURE)
        );

        //when:
        List<Measurement> result = sampler.sample(input);

        //then:
        Measurement measurement = result.get(0);
        Measurement measurement2 = result.get(1);

        assertEquals(2, result.size());
        assertEquals(
                Instant.parse("2026-02-01T10:04:00Z"),
                measurement.getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement.getType());

        assertEquals(
                Instant.parse("2026-02-01T10:09:59Z"),
                result.get(1).getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement2.getType());
    }


    @Test
    public void shouldSampleEachTypeSeparately() {
        //given:
        List<Measurement> input = List.of(

                new Measurement(
                        Instant.parse("2026-02-01T10:01:00Z"),
                        36.5,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:00Z"),
                        36.6,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:02:00Z"),
                        98.0,
                        MeasurementType.SPO2),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:59Z"),
                        97.0,
                        MeasurementType.SPO2)
        );

        //when:
        List<Measurement> result = sampler.sample(input);

        //then:
        assertEquals(2, result.size());
        assertTrue(
                result.stream()
                        .anyMatch(m ->
                                m.getType() == MeasurementType.TEMPERATURE &&
                                        m.getMeasurementTime()
                                                .equals(Instant.parse("2026-02-01T10:04:00Z")))
        );
        assertTrue(
                result.stream()
                        .anyMatch(m ->
                                m.getType() == MeasurementType.SPO2 &&
                                        m.getMeasurementTime()
                                                .equals(Instant.parse("2026-02-01T10:04:59Z")))
        );
    }


    @Test
    public void shouldSortResultByTime() {
        //given:
        List<Measurement> input = List.of(

                new Measurement(
                        Instant.parse("2026-02-01T10:06:00Z"),
                        36.7,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:01:00Z"),
                        36.5,
                        MeasurementType.TEMPERATURE),

                new Measurement(
                        Instant.parse("2026-02-01T10:04:59Z"),
                        36.6,
                        MeasurementType.TEMPERATURE)
        );

        //when:
        List<Measurement> result = sampler.sample(input);

        //then:
        Measurement measurement = result.get(0);
        Measurement measurement2 = result.get(1);

        assertEquals(2, result.size());
        assertEquals(
                Instant.parse("2026-02-01T10:04:59Z"),
                result.get(0).getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement.getType());

        assertEquals(
                Instant.parse("2026-02-01T10:06:00Z"),
                result.get(1).getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement2.getType());
    }


    @Test
    public void shouldHandleExactFiveMinuteBoundary() {
        //given:
        List<Measurement> input = List.of(

                new Measurement(
                        Instant.parse("2026-02-01T10:04:59Z"),
                        36.5,
                        MeasurementType.TEMPERATURE),

                // dokładnie na granicy
                new Measurement(
                        Instant.parse("2026-02-01T10:05:00Z"),
                        36.6,
                        MeasurementType.TEMPERATURE)
        );

        //when:
        List<Measurement> result = sampler.sample(input);

        //then:
        Measurement measurement = result.get(0);
        Measurement measurement2 = result.get(1);

        assertEquals(2, result.size());
        assertEquals(
                Instant.parse("2026-02-01T10:04:59Z"),
                result.get(0).getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement.getType());

        assertEquals(
                Instant.parse("2026-02-01T10:05:00Z"),
                result.get(1).getMeasurementTime()
        );
        assertEquals(MeasurementType.TEMPERATURE, measurement2.getType());
    }
}