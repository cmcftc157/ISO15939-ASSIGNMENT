import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SimulatorApp extends JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JLabel stepIndicator;
    private SessionModel model;

    //veri güncellemesinde refresh atabilmek için tutuyom

    private PlanPanel planPanel;
    private CollectPanel collectPanel;
    private AnalysePanel analysePanel;

    public SimulatorApp() {
        model = new SessionModel();
        setTitle("ISO 15939 Measurement Process App");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        stepIndicator = new JLabel("1. Profile > 2. Define > 3. Plan > 4. Collect > 5. Analyse", SwingConstants.CENTER);
        stepIndicator.setFont(new Font("Arial", Font.BOLD, 14));
        stepIndicator.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        stepIndicator.setOpaque(true);
        stepIndicator.setBackground(new Color(220, 230, 240));
        add(stepIndicator, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        planPanel = new PlanPanel(this);
        collectPanel = new CollectPanel(this);
        analysePanel = new AnalysePanel(this);

        cardPanel.add(new ProfilePanel(this), "Profile");
        cardPanel.add(new DefinePanel(this), "Define");
        cardPanel.add(planPanel, "Plan");
        cardPanel.add(collectPanel, "Collect");
        cardPanel.add(analysePanel, "Analyse");

        add(cardPanel, BorderLayout.CENTER);
    }

    public SessionModel getModel() { return model; }

    public void nextStep(String stepName) {
        cardLayout.show(cardPanel, stepName);

        //ekran girişinde veri güncelleme

        if (stepName.equals("Plan")) planPanel.loadTableData();
        if (stepName.equals("Collect")) collectPanel.loadTableData();
        if (stepName.equals("Analyse")) analysePanel.generateAnalysis();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulatorApp().setVisible(true));
    }
}

//define paneli
class DefinePanel extends JPanel {
    public DefinePanel(SimulatorApp app) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JPanel pnlType = new JPanel(); pnlType.setBorder(BorderFactory.createTitledBorder("Quality Type"));
        JRadioButton rbProduct = new JRadioButton("Product Quality", true);
        JRadioButton rbProcess = new JRadioButton("Process Quality");
        ButtonGroup bgType = new ButtonGroup(); bgType.add(rbProduct); bgType.add(rbProcess);
        pnlType.add(rbProduct); pnlType.add(rbProcess);

        JPanel pnlMode = new JPanel(); pnlMode.setBorder(BorderFactory.createTitledBorder("Mode"));
        JRadioButton rbEdu = new JRadioButton("Education", true);
        JRadioButton rbHealth = new JRadioButton("Health");
        ButtonGroup bgMode = new ButtonGroup(); bgMode.add(rbEdu); bgMode.add(rbHealth);
        pnlMode.add(rbEdu); pnlMode.add(rbHealth);

        JPanel pnlScenario = new JPanel(); pnlScenario.setBorder(BorderFactory.createTitledBorder("Scenario"));
        JComboBox<String> cbScenario = new JComboBox<>(new String[]{"Scenario C - Team Alpha", "Scenario D - Team Beta"});
        pnlScenario.add(cbScenario);

        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(e -> {
            app.getModel().qualityType = rbProduct.isSelected() ? "Product" : "Process";
            app.getModel().mode = rbEdu.isSelected() ? "Education" : "Health";
            app.getModel().scenario = (String) cbScenario.getSelectedItem();
            app.getModel().loadScenarioData();                                       // verileri hafızaya at
            app.nextStep("Plan");
        });

        add(pnlType); add(Box.createVerticalStrut(10));
        add(pnlMode); add(Box.createVerticalStrut(10));
        add(pnlScenario); add(Box.createVerticalStrut(20));
        add(btnNext);
    }
}

//profile paneli
class ProfilePanel extends JPanel {
    public ProfilePanel(SimulatorApp app) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUser = new JTextField(15);
        JTextField txtSchool = new JTextField(15);
        JTextField txtSession = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; add(txtUser, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("School:"), gbc);
        gbc.gridx = 1; add(txtSchool, gbc);
        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Session Name:"), gbc);
        gbc.gridx = 1; add(txtSession, gbc);

        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(e -> {
            if (txtUser.getText().isEmpty() || txtSchool.getText().isEmpty() || txtSession.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields before proceeding to the next step.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } else {
                app.getModel().username = txtUser.getText();
                app.getModel().school = txtSchool.getText();
                app.getModel().sessionName = txtSession.getText();
                app.nextStep("Define");
            }
        });
        gbc.gridx = 1; gbc.gridy = 3; add(btnNext, gbc);
    }
}

//plan paneli
class PlanPanel extends JPanel {
    private SimulatorApp app;
    private DefaultTableModel tableModel;

    public PlanPanel(SimulatorApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        String[] columns = {"Dimension", "Metric", "Coeff", "Direction", "Range", "Unit"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setEnabled(false);                                              //read only
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(e -> app.nextStep("Collect"));
        add(btnNext, BorderLayout.SOUTH);
    }

    public void loadTableData() {
        tableModel.setRowCount(0);
        for (Dimension d : app.getModel().dimensions) {
            String dimName = d.name + " (" + (int)d.coeff + ")";
            for (Metric m : d.metrics) {
                tableModel.addRow(new Object[]{dimName, m.name, (int)m.coeff, m.direction, m.min + "-" + m.max, m.unit});
            }
        }
    }
}

//collect paneli
class CollectPanel extends JPanel {
    private SimulatorApp app;
    private DefaultTableModel tableModel;
    private JTable table;

    public CollectPanel(SimulatorApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        String[] columns = {"Metric", "Direction", "Range", "Raw Value (EDIT HERE)", "Score (1-5)", "Coeff / Unit"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCalc = new JButton("Calculate Scores");
        btnCalc.addActionListener(e -> calculateAllScores());
        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(e -> {
            calculateAllScores();
            app.nextStep("Analyse");
        });

        bottomPanel.add(btnCalc);
        bottomPanel.add(btnNext);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadTableData() {
        tableModel.setRowCount(0);
        for (Dimension d : app.getModel().dimensions) {
            for (Metric m : d.metrics) {

                                                             //test kolay olsun diye sallama veri

                double dummyVal = m.min + (m.max - m.min) * 0.7;
                m.rawValue = Math.round(dummyVal);
                tableModel.addRow(new Object[]{m.name, m.direction, m.min + "-" + m.max, m.rawValue, m.score, (int)m.coeff + "/" + m.unit});
            }
        }
    }

    private void calculateAllScores() {
        int rowIndex = 0;
        for (Dimension d : app.getModel().dimensions) {
            for (Metric m : d.metrics) {
                try {
                    m.rawValue = Double.parseDouble(tableModel.getValueAt(rowIndex, 3).toString());
                    m.calculateScore();
                    tableModel.setValueAt(m.score, rowIndex, 4);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Geçersiz değer girildi: " + m.name);
                }
                rowIndex++;
            }
        }
    }
}

//analyse paneli
class AnalysePanel extends JPanel {
    private SimulatorApp app;
    private JPanel progressContainer;
    private JTextArea txtGap;

    public AnalysePanel(SimulatorApp app) {
        this.app = app;
        setLayout(new BorderLayout());

        progressContainer = new JPanel();
        progressContainer.setLayout(new BoxLayout(progressContainer, BoxLayout.Y_AXIS));
        progressContainer.setBorder(BorderFactory.createTitledBorder("Dimension Scores"));
        add(new JScrollPane(progressContainer), BorderLayout.CENTER);

        txtGap = new JTextArea(6, 40);
        txtGap.setEditable(false);
        txtGap.setFont(new Font("Monospaced", Font.BOLD, 14));
        txtGap.setBorder(BorderFactory.createTitledBorder("Gap Analysis"));
        add(txtGap, BorderLayout.SOUTH);
    }

    public void generateAnalysis() {
        progressContainer.removeAll();
        Dimension lowestDim = null;
        double lowestScore = Double.MAX_VALUE;

        for (Dimension d : app.getModel().dimensions) {
            double sumScoreCoeff = 0;
            double sumCoeff = 0;
            for (Metric m : d.metrics) {
                sumScoreCoeff += (m.score * m.coeff);
                sumCoeff += m.coeff;
            }
            d.finalScore = (sumCoeff == 0) ? 0 : (sumScoreCoeff / sumCoeff);

            if (d.finalScore < lowestScore) {
                lowestScore = d.finalScore;
                lowestDim = d;
            }

            JPanel pnl = new JPanel(new BorderLayout());
            pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            pnl.add(new JLabel(d.name + "   "), BorderLayout.WEST);
            JProgressBar pb = new JProgressBar(0, 50);
            pb.setValue((int)(d.finalScore * 10));
            pb.setString(String.format("%.2f / 5.0", d.finalScore));
            pb.setStringPainted(true);
            pnl.add(pb, BorderLayout.CENTER);
            progressContainer.add(pnl);
        }

        if (lowestDim != null) {
            double gap = 5.0 - lowestDim.finalScore;
            String level = "";
            if (lowestDim.finalScore >= 4.0) level = "Excellent";
            else if (lowestDim.finalScore >= 3.0) level = "Good";
            else if (lowestDim.finalScore >= 2.0) level = "Needs Improvement";
            else level = "Poor";

            String gapText = "Lowest Dimension: " + lowestDim.name + "\n" +
                    "Score: " + String.format("%.2f", lowestDim.finalScore) + " / 5.0\n" +
                    "Gap: " + String.format("%.2f", gap) + "\n" +
                    "Quality Level: " + level + "\n\n" +
                    "This dimension has the lowest score and requires the most improvement.";
            txtGap.setText(gapText);
        }

        progressContainer.revalidate();
        progressContainer.repaint();
    }
}