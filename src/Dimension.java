import java.util.*;

//boyutlar
class Dimension {
    String name;
    double coeff;
    ArrayList<Metric> metrics;
    double finalScore = 0;

    public Dimension(String name, double coeff) {
        this.name = name;
        this.coeff = coeff;
        this.metrics = new ArrayList<>();
    }

    public void addMetric(Metric m) {
        metrics.add(m);
    }
}