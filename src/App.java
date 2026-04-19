import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                KnowledgeBase kb = JsonParser.load("knowledge.json");
                new ExpertSystemFrame(kb).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal memuat knowledge base: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}




