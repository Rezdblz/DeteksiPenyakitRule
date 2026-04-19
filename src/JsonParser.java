import com.google.gson.Gson;
import java.io.FileReader;
import java.io.Reader;

public class JsonParser {
    public static KnowledgeBase load(String path) throws Exception {
        try (Reader r = new FileReader(path)) {
            Gson gson = new Gson();
            KnowledgeBase kb = gson.fromJson(r, KnowledgeBase.class);
            validate(kb);
            return kb;
        }
    }

    private static void validate(KnowledgeBase kb) {
        if (kb == null) throw new IllegalStateException("Knowledge base kosong.");
        if (kb.getSymptoms() == null || kb.getSymptoms().isEmpty()) {
            throw new IllegalStateException("Daftar gejala kosong.");
        }
        if (kb.getDiseases() == null || kb.getDiseases().isEmpty()) {
            throw new IllegalStateException("Daftar penyakit kosong.");
        }

        boolean hasInfectious = kb.getDiseases().stream()
                .anyMatch(d -> "infectious".equalsIgnoreCase(d.getType()));
        boolean hasNonInfectious = kb.getDiseases().stream()
                .anyMatch(d -> "non-infectious".equalsIgnoreCase(d.getType()));

        if (!hasInfectious || !hasNonInfectious) {
            throw new IllegalStateException("Knowledge base harus memiliki penyakit infectious dan non-infectious.");
        }
    }
}