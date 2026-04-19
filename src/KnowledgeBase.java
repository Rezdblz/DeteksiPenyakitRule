import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import DataFormat.*;

public class KnowledgeBase {
    private List<Symptom> symptoms;
    private List<Disease> diseases;
    private List<Disease> infectiousDiseases;
    private List<Disease> nonInfectiousDiseases;

    public List<Symptom> getSymptoms() {
        return symptoms;
    }

    public List<Disease> getDiseases() {
        List<Disease> merged = new ArrayList<>();

        if (infectiousDiseases != null) {
            infectiousDiseases.forEach(d -> d.setType("infectious"));
            merged.addAll(infectiousDiseases);
        }

        if (nonInfectiousDiseases != null) {
            nonInfectiousDiseases.forEach(d -> d.setType("non-infectious"));
            merged.addAll(nonInfectiousDiseases);
        }

        if (diseases != null) {
            for (Disease d : diseases) {
                if (d.getType() == null || d.getType().trim().isEmpty()) {
                    d.setType("unspecified");
                }
            }
            merged.addAll(diseases);
        }

        return Collections.unmodifiableList(merged);
    }
}



