import DataFormat.Disease;

public class DiagnosisResult {
    private final Disease disease;
    private final double score;

    public DiagnosisResult(Disease disease, double score) {
        this.disease = disease;
        this.score = score;
    }

    public Disease getDisease() {
        return disease;
    }

    public double getScore() {
        return score;
    }
}
