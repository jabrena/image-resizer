package info.jab.cli.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

@AnalyzeClasses(
    packages = "info.jab.cli",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domain_should_not_depend_on_application_or_adapters = noClasses()
        .that().resideInAPackage("info.jab.cli.domain..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "info.jab.cli.application..",
            "info.jab.cli.adapter.."
        );

    @ArchTest
    static final ArchRule application_core_should_not_depend_on_adapters = noClasses()
        .that().resideInAPackage("info.jab.cli.application..")
        .should().dependOnClassesThat().resideInAPackage("info.jab.cli.adapter..");

    @ArchTest
    static final ArchRule driving_adapters_should_not_depend_on_driven_adapters = noClasses()
        .that().resideInAPackage("info.jab.cli.adapter.in..")
        .should().dependOnClassesThat().resideInAPackage("info.jab.cli.adapter.out..");

    @ArchTest
    static final ArchRule driven_adapters_should_not_depend_on_driving_adapters = noClasses()
        .that().resideInAPackage("info.jab.cli.adapter.out..")
        .should().dependOnClassesThat().resideInAPackage("info.jab.cli.adapter.in..");

    @Test
    void should_contain_hexagonal_scaffold_packages() throws Exception {
        Path packagePath = Path.of("src/main/java/info/jab/cli");

        Set<String> packageDirectories;
        try (var paths = Files.list(packagePath)) {
            packageDirectories = paths
                .filter(Files::isDirectory)
                .map(path -> path.getFileName().toString())
                .collect(Collectors.toSet());
        }

        assertTrue(packageDirectories.contains("adapter"));
        assertTrue(packageDirectories.contains("application"));
        assertTrue(packageDirectories.contains("domain"));
    }
}
