package crownest.cmdargs;

public class Switch implements IArg {
    private final String name;
    private boolean value = false;

    public Switch(String name) {
        this.name = name;
    }

    public void set() {
        value = true;
    }

    public boolean isSet() {
        return value;
    }

    public String getName() {
        return name;
    }
}