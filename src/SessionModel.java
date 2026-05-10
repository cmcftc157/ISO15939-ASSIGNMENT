import java.util.*;

class SessionModel {
    String username, school, sessionName;
    String qualityType, mode, scenario;
    ArrayList<Dimension> dimensions = new ArrayList<>();

    public void loadScenarioData() {
        dimensions.clear();
        Dimension d1 = new Dimension("Usability", 25);
        d1.addMetric(new Metric("SUS score", 50, "Higher↑", 0, 100, "points"));
        d1.addMetric(new Metric("Onboarding time", 50, "Lower↓", 0, 60, "min"));

        Dimension d2 = new Dimension("Perf. Efficiency", 20);
        d2.addMetric(new Metric("Video start time", 50, "Lower↓", 0, 15, "sec"));
        d2.addMetric(new Metric("Concurrent exams", 50, "Higher↑", 0, 600, "users"));

        Dimension d3 = new Dimension("Accessibility", 20);
        d3.addMetric(new Metric("WCAG compliance", 50, "Higher↑", 0, 100, "%"));
        d3.addMetric(new Metric("Screen reader score", 50, "Higher↑", 0, 100, "%"));

        dimensions.add(d1); dimensions.add(d2); dimensions.add(d3);
    }
}