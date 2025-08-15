package crownest;

import java.util.Arrays;
import java.util.stream.Collectors;

public class Crowlog {
    public static void info(String... info) {
        System.out.println("[Info] " + Arrays.asList(info).stream().collect(Collectors.joining(" ")));
    }
}
