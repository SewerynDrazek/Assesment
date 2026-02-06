import java.time.Instant;

public class Measurement {
    private Instant measurementTime;
    private Double measurementValue;
    private MeasurementType type;

    public Measurement(Instant measurementTime, Double measurementValue, MeasurementType measurementType) {
        this.measurementTime = measurementTime;
        this.measurementValue = measurementValue;
        this.type = measurementType;
    }

    public MeasurementType getType() {
        return type;
    }

    public Instant getMeasurementTime() {
        return measurementTime;
    }
}
