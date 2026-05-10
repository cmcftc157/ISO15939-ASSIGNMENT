//hesaplar
class Metric {
    String name;
    double coeff;
    String direction;
    double min, max;
    String unit;
    double rawValue = 0;
    double score = 0;

    public Metric(String name, double coeff, String direction, double min, double max, String unit) {
        this.name = name; this.coeff = coeff; this.direction = direction;
        this.min = min; this.max = max; this.unit = unit;
    }

    public void calculateScore() {
        if (direction.contains("Higher")) {
            score = 1.0 + ((rawValue - min) / (max - min)) * 4.0;
        } else {
            score = 5.0 - ((rawValue - min) / (max - min)) * 4.0;
        }
        score = Math.round(score * 2.0) / 2.0;
        if (score < 1.0) score = 1.0;
        if (score > 5.0) score = 5.0;
    }
}