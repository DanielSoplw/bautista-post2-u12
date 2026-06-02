package com.empresa.pedidos;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.empresa.pedidos.dominio.puertos.ProcesadorPedido;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

/**
 * Reglas de arquitectura ejecutables con ArchUnit.
 *
 * <p>Estas reglas convierten las intenciones de diseño en restricciones
 * verificables automáticamente en cada build y en el pipeline de CI.</p>
 *
 * <p>Se ejecutan con: {@code mvn test -Dtest=ReglasArquitectura}</p>
 */
@AnalyzeClasses(packages = "com.empresa.pedidos")
public class ReglasArquitectura {

    /**
     * Regla 1: El dominio no depende de infraestructura ni de adaptadores.
     *
     * Garantiza el aislamiento del núcleo de negocio: las entidades y puertos
     * de dominio no deben conocer detalles de JPA, email ni controladores REST.
     */
    @ArchTest
    static final ArchRule dominioAislado = noClasses()
            .that().resideInAPackage("..dominio..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                    "..infraestructura..",
                    "..adaptadores..",
                    "javax.persistence..",
                    "org.springframework.mail.."
            );

    /**
     * Regla 2: Los controladores REST solo acceden a la Facade.
     *
     * Garantiza que el controlador no tenga dependencias directas hacia
     * repositorios, estrategias de procesamiento ni servicios de notificación.
     */
    @ArchTest
    static final ArchRule controladorSoloAccedeFacade = classes()
            .that().resideInAPackage("..adaptadores.rest..")
            .should().onlyAccessClassesThat()
            .resideInAnyPackage(
                    "..adaptadores.facade..",
                    "..dominio..",
                    "org.springframework.web..",
                    "org.springframework.http..",
                    "java.."
            );

    /**
     * Regla 3: Los puertos de dominio son interfaces.
     *
     * Garantiza que los contratos del dominio (ProcesadorPedido,
     * RepositorioPedidos, ServicioNotificacion) sean interfaces puras,
     * sin lógica de implementación en la capa de dominio.
     */
    @ArchTest
    static final ArchRule puertosDebenSerInterfaces = classes()
            .that().resideInAPackage("..dominio.puertos..")
            .should().beInterfaces();

    /**
     * Regla 4: Los procesadores (Strategy) implementan el puerto ProcesadorPedido.
     *
     * Garantiza que todo lo que esté en el paquete de procesadores
     * cumpla el contrato de la interfaz Strategy definida en el dominio.
     */
    @ArchTest
    static final ArchRule procesadoresImplementanPuertoProcesador = classes()
            .that().resideInAPackage("..adaptadores.procesadores..")
            .should().implement(ProcesadorPedido.class);

    /**
     * Regla 5: La infraestructura no accede a los adaptadores REST.
     *
     * Garantiza que la capa de infraestructura (JPA, notificaciones)
     * no cree dependencias hacia el controlador REST ni hacia la capa web.
     */
    @ArchTest
    static final ArchRule infraestructuraNoAccedeARestAdapters = noClasses()
            .that().resideInAPackage("..infraestructura..")
            .should().accessClassesThat()
            .resideInAPackage("..adaptadores.rest..");
}
