package br.com.climatrack.arquitetura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Garante as regras de dependencia da arquitetura hexagonal.
 * Roda em todo ./mvnw test.
 */
@AnalyzeClasses(packages = "br.com.climatrack", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    @ArchTest
    static final ArchRule dominioNaoDependeDeSpring = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..")
            .because("o dominio deve ser Java puro, sem Spring (hexagonal)");

    @ArchTest
    static final ArchRule dominioNaoDependeDeCamadasExternas = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..application..", "..adapter..", "..config..")
            .because("o dominio e o centro e nao conhece nenhuma camada");

    @ArchTest
    static final ArchRule dominioUsaApenasJavaEJpa = classes()
            .that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "jakarta.persistence..", "jakarta.validation..", "..domain..")
            .because("o dominio so pode usar Java puro e anotacoes de persistencia/validacao");

    @ArchTest
    static final ArchRule applicationNaoDependeDeAdapterNemConfig = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "..config..")
            .because("application orquestra o dominio e so fala com o mundo por portas")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule adapterInNaoDependeDeAdapterOut = noClasses()
            .that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat().resideInAPackage("..adapter.out..")
            .because("entrada e saida so se conectam pelo nucleo (application/domain)")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule controllersNaoUsamServicesConcretos = noClasses()
            .that().resideInAPackage("..adapter.in.web..")
            .should().dependOnClassesThat().resideInAPackage("..application.service..")
            .because("controllers dependem apenas das interfaces *UseCase")
            .allowEmptyShould(true);
}
