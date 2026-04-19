package DataFormat;
import java.util.List;
import com.google.gson.annotations.SerializedName;

public class Disease {
    private int id;
    private String name;
    private String type;
    private List<Integer> required;
    private List<Integer> optional;

    @SerializedName("minRequiredMatch")
    private int minRequiredMatch;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Integer> getRequired() {
        return required;
    }

    public List<Integer> getOptional() {
        return optional;
    }

    public int getMinRequiredMatch() {
        return minRequiredMatch;
    }
}