# crownest
Crownest - tiny Java build system with buildscripts in Java and Maven support

# Installation
First, build the crownest itself normally with Maven:

> mvn package

Then, put the "crownest-1.0.0.jar" file anywhere and add an alias in your shell's RC file (.bashrc, for example):

> alias crow='java -jar ~/utils/crownest.jar'

Congrats! You've successfully installed Crownest.

# Usage
Create 'crowbuild/Main.java' in the directory of desired project and put something like this inside:

```java
package crowbuild;

import crownest.Crowtools;
import crownest.JarConfig;
import crownest.compilers.JavaCompiler;

public class Main {
    public static void run() {
        new JavaCompiler()
            .sourceDir("src")
            .manifest(Crowtools.manifest().mainClass("com.example.MainClass").build())
            .jar(new JarConfig("out/app.jar"))
            .build();
    }
}
```

Then, run `crow` or `crow Main` in your project directory. This should invoke this buildscript and build your app.

# Maven integration
Crownest supports including Maven libraries.

Declare your desired libraries like this:

```java
LibraryManager manager = new LibraryManager();
manager.requestMaven()
    .addRepo("spigot", "https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    .addDependency("org.spigotmc:spigot-api:1.21.8-R0.1-SNAPSHOT", "provided")
    .addDependency("org.json:json:20250517", "compile")
    .commit();
```

Add the compile time libraries to JavaCompiler:

```
new JavaCompiler()
    .sourceDir("src")
    .addLibs(manager)
    .....
```

And to the JarConfig:

```java
.jar(
    new JarConfig("out/plugin.jar")
    .resource(
        new JarResource("plugin.yml", new File("plugin.yml"))
    )
    .addLibs(manager)
)
```

When you run `crow` next time, it will automatically download and use desired libraries using Eclipse's Aether.

# Licensing
Crownest is licensed under BSD 3-clause. See LICENSE file for more.
