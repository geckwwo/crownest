package crownest.cmdargs;

public class OptionalPositional implements IArg {
    private final String name;
    private String value;

    public OptionalPositional(String name) {
        this.name = name;
    }

    void set(String value) {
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
