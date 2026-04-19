import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import DataFormat.*;

class ExpertSystemFrame extends JFrame {
    private final KnowledgeBase kb;
    private final Map<Integer, JCheckBox> symptomCheckboxes = new LinkedHashMap<>();
    private final JTextArea resultArea = new JTextArea(12, 40);
    private JSpinner thresholdSpinner;

    ExpertSystemFrame(KnowledgeBase kb) {
        this.kb = kb;

        setTitle("Sistem Pakar Diagnosa penyakit infeksi non infeksi Rule based");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Pilih Gejala Pasien", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        
        JPanel thresholdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JLabel thresholdLabel = new JLabel("Minimum Match (%):");
        thresholdSpinner = new JSpinner(new SpinnerNumberModel(50, 0, 100, 5));
        thresholdSpinner.setPreferredSize(new Dimension(80, 25));
        thresholdPanel.add(thresholdLabel);
        thresholdPanel.add(thresholdSpinner);
        thresholdPanel.setBorder(BorderFactory.createTitledBorder("Setting Minimum Match"));
        
        topPanel.add(thresholdPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        JPanel symptomPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        List<Symptom> symptoms = kb.getSymptoms();
        int columnCount = 3;
        int rows = (int) Math.ceil(symptoms.size() / (double) columnCount);
        JPanel[] columns = new JPanel[columnCount];

        for (int col = 0; col < columnCount; col++) {
            columns[col] = new JPanel();
            columns[col].setLayout(new BoxLayout(columns[col], BoxLayout.Y_AXIS));
            symptomPanel.add(columns[col]);
        }

        for (int col = 0; col < columnCount; col++) {
            for (int row = 0; row < rows; row++) {
                int index = col * rows + row;
                if (index >= symptoms.size()) {
                    break;
                }

                Symptom s = symptoms.get(index);
                JCheckBox cb = new JCheckBox(s.getId() + ". " + s.getName());
                symptomCheckboxes.put(s.getId(), cb);
                cb.setAlignmentX(Component.LEFT_ALIGNMENT);
                columns[col].add(cb);
                columns[col].add(Box.createVerticalStrut(4));
            }
        }

        JScrollPane symptomScroll = new JScrollPane(symptomPanel);
        symptomScroll.getVerticalScrollBar().setUnitIncrement(16);
        symptomScroll.setBorder(BorderFactory.createTitledBorder("Daftar Gejala"));
        add(symptomScroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton diagnoseBtn = new JButton("Diagnosa");
        JButton clearBtn = new JButton("Reset");
        buttonPanel.add(diagnoseBtn);
        buttonPanel.add(clearBtn);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setForeground(new Color(0, 102, 0));
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Hasil Diagnosa"));

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(resultScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        diagnoseBtn.addActionListener(e -> runDiagnosis());
        clearBtn.addActionListener(e -> resetForm());
    }

    private void runDiagnosis() {
        Set<Integer> selected = symptomCheckboxes.entrySet()
                .stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        if (selected.isEmpty()) {
            resultArea.setText("Silakan pilih minimal 1 gejala.");
            return;
        }

        double threshold = ((Number) thresholdSpinner.getValue()).doubleValue() / 100.0;
        List<DiagnosisResult> results = diagnose(selected);

        if (results.isEmpty()) {
            resultArea.setText("Tidak ada penyakit yang cocok dengan gejala terpilih.");
            return;
        }

        DiagnosisResult topMatch = results.stream()
                .filter(r -> r.getScore() >= threshold)
                .findFirst()
                .orElse(null);

        StringBuilder sb = new StringBuilder();
        sb.append("=== HASIL DIAGNOSA ===\n\n");
        sb.append("Gejala Terpilih:\n");
        selected.stream().sorted().forEach(id -> {
            for (Symptom s : kb.getSymptoms()) {
                if (s.getId() == id) {
                    sb.append("  [").append(id).append("] ").append(s.getName()).append("\n");
                    break;
                }
            }
        });
        
        sb.append("\nThreshold Minimum: ").append(String.format("%.0f%%\n", threshold * 100));
        sb.append("\n");

        if (topMatch == null) {
            sb.append("TIDAK ADA DIAGNOSIS\n");
            sb.append("Persentase kecocokan tertinggi tidak mencapai threshold ").append(String.format("%.0f%%", threshold * 100)).append(".\n\n");
            sb.append("Alternatif (semua hasil):\n");
            int rank = 1;
            for (DiagnosisResult r : results.stream().limit(3).collect(Collectors.toList())) {
                sb.append(rank++).append(". ").append(r.getDisease().getName())
                  .append(" | Match: ").append(String.format("%.2f%%", r.getScore() * 100)).append("\n");
            }
        } else {
            sb.append("DIAGNOSIS TERDETEKSI\n\n");
            sb.append("Penyakit: ").append(topMatch.getDisease().getName()).append("\n");
            sb.append("Tipe: ").append(toLabel(topMatch.getDisease().getType())).append("\n");
            sb.append("ID Penyakit: ").append(topMatch.getDisease().getId()).append("\n");
            sb.append("Persentase Match: ").append(String.format("%.2f%%", topMatch.getScore() * 100)).append("\n");
            sb.append("Status: MEMENUHI THRESHOLD\n\n");
            
            sb.append("Perbandingan semua hasil:\n");
            int rank = 1;
            for (DiagnosisResult r : results.stream().limit(5).collect(Collectors.toList())) {
                String status = r.getScore() >= threshold ? "✓" : "✗";
                sb.append(rank++).append(". ").append(status).append(" ").append(r.getDisease().getName())
                                    .append(" [").append(toLabel(r.getDisease().getType())).append("]")
                                    .append(" | ").append(String.format("%.2f%%", r.getScore() * 100)).append("\n");
            }
        }

        resultArea.setText(sb.toString());
    }

    private void resetForm() {
        symptomCheckboxes.values().forEach(cb -> cb.setSelected(false));
        resultArea.setText("");
    }

    private List<DiagnosisResult> diagnose(Set<Integer> selected) {
        List<DiagnosisResult> out = new ArrayList<>();

        for (Disease d : kb.getDiseases()) {
            Set<Integer> req = new HashSet<>(safeList(d.getRequired()));
            Set<Integer> opt = new HashSet<>(safeList(d.getOptional()));

            long matchedReq = req.stream().filter(selected::contains).count();
            long matchedOpt = opt.stream().filter(selected::contains).count();

            if (matchedReq < d.getMinRequiredMatch()) continue;

                double score = (matchedReq + matchedOpt) /
                    Math.max(1.0, req.size() + opt.size());

            out.add(new DiagnosisResult(d, score));
        }

        out.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return out;
    }

    private List<Integer> safeList(List<Integer> list) {
        return list == null ? Collections.emptyList() : list;
    }

    private String toLabel(String type) {
        if (type == null) return "Tidak diketahui";
        if ("infectious".equalsIgnoreCase(type)) return "Infectious";
        if ("non-infectious".equalsIgnoreCase(type)) return "Non-Infectious";
        return type;
    }
}
