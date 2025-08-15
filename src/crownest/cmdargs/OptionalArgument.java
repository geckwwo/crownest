package crownest.cmdargs;

public class OptionalArgument implements IArg {
    private final String name;
    private String value;

    public OptionalArgument(String name) {
        this.name = name;
    }

    public void set(String value) {
        this.value = value;
    }

    public String get() {
        return value;
    }
    
    public String getOr(String other) {
        if (value == null) return other;
        return value;
    }

    public String getName() {
        return name;
    }
}
