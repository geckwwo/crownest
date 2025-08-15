package crownest.cmdargs;

public class Argument implements IArg {
    private final String name;
    private String value;

    public Argument(String name) {
        this.name = name;
    }

    public void set(String value) {
        this.value = value;
    }

    public String get() {
        return value;
    }

    public String getName() {
        return name;
    }
}
