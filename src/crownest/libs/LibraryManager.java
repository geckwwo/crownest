package crownest.libs;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.collection.CollectResult;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.resolution.DependencyResult;
import org.eclipse.aether.util.graph.visitor.PreorderNodeListGenerator;

public class LibraryManager {
    public List<JarLibrary> jarLibraries = new ArrayList<>();
    public List<MavenLibrary> mavenLibraries = new ArrayList<>();
    private Set<String> seenMavenLibraries = new HashSet<>();
    private final RepositorySystem system = MvnBooter.newRepositorySystem();
    private final RepositorySystemSession session = MvnBooter.newRepositorySystemSession(system);

    public LibraryManager() {
    }

    public static class MavenLibrary {
        public Dependency dependency;
        public Artifact artifact;

        public MavenLibrary(Dependency dep, Artifact artifact) {
            this.dependency = dep;
            this.artifact = artifact;
        }
    }

    public static class MavenResolved {
        public List<MavenLibrary> libraries;

        public MavenResolved(List<MavenLibrary> libs) {
            this.libraries = libs;
        }
    }

    public static class MavenRequest {
        private final List<RemoteRepository> repos = new ArrayList<>(List.of(
            new RemoteRepository.Builder("central", "default", "https://repo1.maven.org/maven2/").build(),
            new RemoteRepository.Builder("jitpack", "default", "https://jitpack.io/").build()
        ));
        private final LibraryManager libraryManager;
        private final CollectRequest collectRequest;

        public MavenRequest(LibraryManager libraryManager) {
            this.libraryManager = libraryManager;

            collectRequest = new CollectRequest();
        }

        public MavenRequest addRepo(String id, String url) {
            repos.add(new RemoteRepository.Builder(id, "default", url).build());
            return this;
        }

        public MavenRequest addDependencies(Dependency... dependencies) {
            for (Dependency dependency : dependencies) {
                this.collectRequest.addDependency(dependency);   
            }
            return this;
        }

        public MavenRequest addDependency(String coords, String scope) {
            this.addDependencies(new Dependency(new DefaultArtifact(coords), scope));
            return this;
        }

        public void commit() {
            try {
                collectRequest.setRepositories(repos);
            
                CollectResult collectResult = libraryManager.system.collectDependencies(libraryManager.session, collectRequest);
                DependencyNode rootNode = collectResult.getRoot();

                DependencyRequest dependencyRequest = new DependencyRequest();
                dependencyRequest.setRoot(rootNode);

                DependencyResult result = libraryManager.system.resolveDependencies(libraryManager.session, dependencyRequest);

                PreorderNodeListGenerator nlg = new PreorderNodeListGenerator();
                result.getRoot().accept(nlg);

                List<Dependency> deps = nlg.getDependencies(false);
                List<Artifact> artifacts = nlg.getArtifacts(false);
                for(int i = 0; i < deps.size(); i++) {
                    Dependency dep = deps.get(i);
                    Artifact art = artifacts.get(i);

                    if(libraryManager.seenMavenLibraries.add(art.getGroupId() + ":" + art.getArtifactId() + ":" + art.getVersion())) {
                        libraryManager.mavenLibraries.add(new MavenLibrary(dep, art));
                    }
                }
            } catch(Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public MavenRequest requestMaven() {
        return new MavenRequest(this);
    }

    public LibraryManager addJarLibrary(File f, boolean includeInBundle) {
        JarLibrary jarLibrary = new JarLibrary(f, includeInBundle);
        this.jarLibraries.add(jarLibrary);
        return this;
    }

    public List<File> getBuildJars() {
        List<File> list = new ArrayList<>();
        for(JarLibrary library : this.jarLibraries) {
            list.add(library.file());
        }
        for(MavenLibrary library : this.mavenLibraries) {
            if(library.dependency.getScope().equals("compile") || library.dependency.getScope().equals("provided"))
                list.add(library.artifact.getFile());
        }
        return list;
    }

    public List<File> getPackJars() {
        List<File> list = new ArrayList<>();
        for(JarLibrary library : this.jarLibraries) {
            if(library.includeInBundle())
                list.add(library.file());
        }
        for(MavenLibrary library : this.mavenLibraries) {
            if(library.dependency.getScope().equals("compile") || library.dependency.getScope().equals("runtime"))
                list.add(library.artifact.getFile());
        }
        return list;
    }
}
