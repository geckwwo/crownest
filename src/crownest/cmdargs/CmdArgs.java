package crownest.cmdargs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CmdArgs {
    List<IArg> args = new ArrayList<>();

    public CmdArgs() {
    }

    public CmdArgs add(IArg... arg) {
        args.addAll(Arrays.asList(arg));
        return this;
    }

    private IArg getArgByName(String name) {
        for (IArg arg : args) {
            if(arg.getName().equals(name)) {
                return arg;
            }
        }
        return null;
    }

    private List<Argument> getRequireds() {
        List<Argument> l = new ArrayList<>();
        for (IArg arg : args) {
            if(arg instanceof Argument) {
                l.add((Argument) arg);
            }
        }
        return l;
    }

    private List<OptionalPositional> getOptionalPos() {
        List<OptionalPositional> l = new ArrayList<>();
        for (IArg arg : args) {
            if(arg instanceof OptionalPositional) {
                l.add((OptionalPositional) arg);
            }
        }
        return l;
    }

    public Argument addArgument(String name) {
        Argument arg = new Argument(name);
        this.add(arg);
        return arg;
    }
    public Switch addSwitch(String name) {
        Switch arg = new Switch(name);
        this.add(arg);
        return arg;
    }
    public OptionalArgument addOptional(String name) {
        OptionalArgument arg = new OptionalArgument(name);
        this.add(arg);
        return arg;
    }
    public OptionalPositional addOptionalPositional(String name) {
        OptionalPositional arg = new OptionalPositional(name);
        this.add(arg);
        return arg;
    }

    public void parse(String[] args) {
        List<Argument> requiredArgs = getRequireds();
        List<OptionalPositional> optPosArgs = getOptionalPos();
        int posIndex = 0;
        int optPosIndex = 0;
        
        for (int i = 0; i < args.length; i++) {
            String token = args[i];
            if (token.startsWith("--")) {
                String name = token.substring(2);
                IArg arg = getArgByName(name);

                if(arg == null) {
                    throw new IllegalArgumentException("Unknown option: " + name);
                }

                if(arg instanceof Switch) {
                    ((Switch)arg).set();
                } else if (arg instanceof OptionalArgument) {
                    if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                        throw new IllegalArgumentException("Missing value for optional arg: " + name);
                    }
                    ((OptionalArgument)arg).set(args[++i]);
                } else {
                    throw new IllegalArgumentException("Illegal inner argument: " + name + " - " + arg);
                }
            } else {
                if (posIndex < requiredArgs.size()) {
                    requiredArgs.get(posIndex++).set(token);
                } else if (optPosIndex < optPosArgs.size()) {
                    optPosArgs.get(optPosIndex++).set(token);
                } else {
                    throw new IllegalArgumentException("Too many positional arguments");
                }
            }
        }
        if (posIndex < requiredArgs.size()) {
            throw new IllegalArgumentException("Missing required positional argument: " + requiredArgs.get(posIndex).getName());
        }
    }
}
