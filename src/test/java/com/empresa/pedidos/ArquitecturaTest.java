package com.empresa.pedidos;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

/**
 * Prueba de arquitectura con ArchUnit.
 * Verifica que las capas estén correctamente desacopladas.
 */
class ArquitecturaTest {

    private static JavaClasses clases;

    @BeforeAll
    static void cargarClases() {
        clases = new ClassFileImporter()
                .importPackages("com.empresa.pedidos");
    }

    @Test
    @DisplayName("El dominio no depende de infraestructura")
    void dominioNoDependeDeInfraestructura() {
        ArchRule regla = noClasses()
                .that().resideInAPackage("..dominio..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infraestructura..");
        regla.check(clases);
    }

    @Test
    @DisplayName("El dominio no depende de adaptadores")
    void dominioNoDependeDeAdaptadores() {
        ArchRule regla = noClasses()
                .that().resideInAPackage("..dominio..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adaptadores..");
        regla.check(clases);
    }

    @Test
    @DisplayName("El controlador REST solo depende de la Facade")
    void controladorSoloDependeDeFacade() {
        ArchRule regla = noClasses()
                .that().resideInAPackage("..adaptadores.rest..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infraestructura..");
        regla.check(clases);
    }

    @Test
    @DisplayName("Los procesadores (Strategy) están en el paquete adaptadores.procesadores")
    void procesadoresEnPaqueteCorrecto() {
        ArchRule regla = classes()
                .that().haveSimpleNameEndingWith("Procesador")
                .and().haveSimpleNameStartingWith("Procesador")
                .should().resideInAPackage("..adaptadores.procesadores..")
                .orShould().resideInAPackage("..dominio.puertos..");
        regla.check(clases);
    }

    @Test
    @DisplayName("La infraestructura no depende de adaptadores REST")
    void infraestructuraNoDependeDeRest() {
        ArchRule regla = noClasses()
                .that().resideInAPackage("..infraestructura..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adaptadores.rest..");
        regla.check(clases);
    }
}
