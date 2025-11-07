package com.juanapi.payrollms.service.examples;

import com.juanapi.payrollms.model.Empleado;
import com.juanapi.payrollms.model.Nomina;
import com.juanapi.payrollms.model.Recibo;
import com.juanapi.payrollms.model.enums.EstadoEmpleado;
import com.juanapi.payrollms.model.enums.TipoContrato;
import com.juanapi.payrollms.repository.EmpleadoRepo;
import com.juanapi.payrollms.repository.NominaRepo;
import com.juanapi.payrollms.repository.ReciboRepo;
import com.juanapi.payrollms.service.NominaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * NIVEL 4: TEST DE LÓGICA DE NEGOCIO COMPLEJA
 * 
 * Este test prueba la generación de nóminas, que involucra:
 * - Cálculos complejos (impuestos, deducciones)
 * - Múltiples entidades (Nomina, Recibo, Empleado)
 * - Transacciones de BD
 * 
 * Conceptos clave:
 * - Probar cálculos matemáticos con precisión
 * - Validar que se crean todas las entidades relacionadas
 * - Verificar integridad de datos después de operaciones complejas
 */
@SpringBootTest
@Transactional
@DisplayName("NominaService - Tests de lógica de nóminas")
class NominaServiceTest {

    @Autowired
    private NominaService nominaService;

    @Autowired
    private EmpleadoRepo empleadoRepo;

    @Autowired
    private NominaRepo nominaRepo;

    @Autowired
    private ReciboRepo reciboRepo;

    @BeforeEach
    void setUp() {
        // Limpiar datos antes de cada test
        reciboRepo.deleteAll();
        nominaRepo.deleteAll();
        empleadoRepo.deleteAll();
    }

    // ==================== HELPER METHODS ====================

    private Empleado crearEmpleado(String nombre, double salarioBase) {
        Empleado empleado = new Empleado();
        empleado.setNombre(nombre);
        empleado.setApellido("Test");
        empleado.setEmail(nombre.toLowerCase() + "@test.com");
        empleado.setTelefono("123456789");
        empleado.setSalarioBase(salarioBase);
        empleado.setFechaContratacion(LocalDate.now());
        empleado.setEstado(EstadoEmpleado.ACTIVO);
        empleado.setTipoContrato(TipoContrato.PERMANENTE);
        empleado.setHorasExtra(0.0);
        empleado.setDeducciones(0.0); // Deducciones adicionales
        empleado.setImpuestos(0.0);
        empleado.setBonificaciones(0.0);
        return empleadoRepo.save(empleado);
    }

    // ==================== TESTS DE GENERACIÓN DE NÓMINA ====================

    @Test
    @DisplayName("Debería generar nómina con recibos para todos los empleados")
    void deberiaGenerarNominaParaTodosLosEmpleados() {
        // ARRANGE: Crear 3 empleados
        crearEmpleado("Juan", 2000.0);
        crearEmpleado("Ana", 2500.0);
        crearEmpleado("Luis", 3000.0);

        // ACT: Generar nómina
        Nomina nomina = nominaService.generarNomina();

        // ASSERT: Verificar que se creó la nómina
        assertThat(nomina).isNotNull();
        assertThat(nomina.getId()).isNotNull();
        assertThat(nomina.getFechaGeneracion()).isEqualTo(LocalDate.now());

        // Verificar que se crearon 3 recibos (uno por empleado)
        assertThat(nomina.getRecibosPago()).hasSize(3);

        // Verificar que los recibos están en BD
        List<Recibo> recibosEnBD = reciboRepo.findAll();
        assertThat(recibosEnBD).hasSize(3);
    }

    @Test
    @DisplayName("No debería crear recibos si no hay empleados")
    void noDeberiaCrearRecibosSinEmpleados() {
        // ACT: Generar nómina sin empleados
        Nomina nomina = nominaService.generarNomina();

        // ASSERT
        assertThat(nomina.getRecibosPago()).isEmpty();
        assertThat(reciboRepo.findAll()).isEmpty();
    }

    // ==================== TESTS DE CÁLCULOS ====================

    @Test
    @DisplayName("Debería calcular impuestos correctamente (15%)")
    void deberiaCalcularImpuestosCorrectamente() {
        // ARRANGE: Empleado con salario 1000
        Empleado empleado = crearEmpleado("Pedro", 1000.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Impuestos = 15% de 1000 = 150
        assertThat(recibo.getImpuestos()).isEqualTo(150.0);
    }

    @Test
    @DisplayName("Debería calcular deducciones correctamente")
    void deberiaCalcularDeduccionesCorrectamente() {
        // ARRANGE: Empleado con salario 2000 y sin deducciones adicionales
        Empleado empleado = crearEmpleado("María", 2000.0);
        empleado.setDeducciones(0.0);
        empleadoRepo.save(empleado);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Deducciones según la fórmula del service
        // Seguridad Social: 10% = 200
        // Pensiones: 5% = 100
        // Seguros: 100 fijo
        // Préstamos: 0
        // Sindicales: 2% = 40
        // Total = 200 + 100 + 100 + 0 + 40 = 440
        double deduccionesEsperadas = 440.0;
        assertThat(recibo.getDeducciones()).isEqualTo(deduccionesEsperadas);
    }

    @Test
    @DisplayName("Debería incluir deducciones adicionales del empleado")
    void deberiaIncluirDeduccionesAdicionales() {
        // ARRANGE: Empleado con deducciones adicionales (préstamo)
        Empleado empleado = crearEmpleado("Carlos", 2000.0);
        empleado.setDeducciones(200.0); // Préstamo de 200
        empleadoRepo.save(empleado);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Deducciones = 440 (base) + 200 (préstamo) = 640
        double deduccionesEsperadas = 640.0;
        assertThat(recibo.getDeducciones()).isEqualTo(deduccionesEsperadas);
    }

    @Test
    @DisplayName("Debería calcular salario total correctamente")
    void deberiaCalcularSalarioTotalCorrectamente() {
        // ARRANGE: Empleado con salario 3000
        Empleado empleado = crearEmpleado("Laura", 3000.0);
        empleado.setDeducciones(0.0);
        empleadoRepo.save(empleado);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Salario total = base - impuestos - deducciones
        // Impuestos: 15% de 3000 = 450
        // Deducciones: 10% + 5% + 100 + 2% = 300 + 150 + 100 + 60 = 610
        // Total: 3000 - 450 - 610 = 1940
        double salarioEsperado = 3000.0 - 450.0 - 610.0;
        assertThat(recibo.getSalarioTotal()).isEqualTo(salarioEsperado);
    }

    @Test
    @DisplayName("Cálculos deben ser consistentes para múltiples empleados")
    void calculosDebenSerConsistentes() {
        // ARRANGE: Empleados con mismo salario
        crearEmpleado("Emp1", 2000.0);
        crearEmpleado("Emp2", 2000.0);
        crearEmpleado("Emp3", 2000.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        List<Recibo> recibos = nomina.getRecibosPago();

        // ASSERT: Todos deben tener mismos valores
        double impuestosPrimero = recibos.get(0).getImpuestos();
        double deduccionesPrimero = recibos.get(0).getDeducciones();
        double salarioPrimero = recibos.get(0).getSalarioTotal();

        for (Recibo recibo : recibos) {
            assertThat(recibo.getImpuestos()).isEqualTo(impuestosPrimero);
            assertThat(recibo.getDeducciones()).isEqualTo(deduccionesPrimero);
            assertThat(recibo.getSalarioTotal()).isEqualTo(salarioPrimero);
        }
    }

    // ==================== TESTS DE RELACIONES ====================

    @Test
    @DisplayName("Cada recibo debe estar asociado a un empleado")
    void cadaReciboDebeEstarAsociadoAEmpleado() {
        // ARRANGE
        Empleado emp1 = crearEmpleado("Juan", 2000.0);
        Empleado emp2 = crearEmpleado("Ana", 2500.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();

        // ASSERT: Verificar asociaciones
        for (Recibo recibo : nomina.getRecibosPago()) {
            assertThat(recibo.getEmpleado()).isNotNull();
            assertThat(recibo.getNomina()).isEqualTo(nomina);
        }
    }

    @Test
    @DisplayName("Recibos deben tener fecha igual a fecha de generación")
    void recibosDebenTenerFechaCorrecta() {
        // ARRANGE
        crearEmpleado("Test", 2000.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT
        assertThat(recibo.getFecha()).isEqualTo(LocalDate.now());
        assertThat(recibo.getFecha()).isEqualTo(nomina.getFechaGeneracion());
    }

    // ==================== TESTS DE EDGE CASES ====================

    @Test
    @DisplayName("Debería manejar salario en cero")
    void deberiaManejarSalarioCero() {
        // ARRANGE
        Empleado empleado = crearEmpleado("Becario", 0.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Con salario 0, impuestos y deducciones porcentuales son 0
        // Solo deducción fija de seguros (100)
        assertThat(recibo.getImpuestos()).isEqualTo(0.0);
        assertThat(recibo.getDeducciones()).isEqualTo(100.0); // Solo seguros
        assertThat(recibo.getSalarioTotal()).isEqualTo(-100.0); // Negativo!
    }

    @Test
    @DisplayName("Debería manejar salarios muy altos")
    void deberiaManejarSalariosAltos() {
        // ARRANGE: Salario alto
        Empleado empleado = crearEmpleado("CEO", 100000.0);

        // ACT
        Nomina nomina = nominaService.generarNomina();
        Recibo recibo = nomina.getRecibosPago().get(0);

        // ASSERT: Verificar que los cálculos funcionan con números grandes
        assertThat(recibo.getImpuestos()).isEqualTo(15000.0); // 15%
        assertThat(recibo.getDeducciones()).isGreaterThan(0);
        assertThat(recibo.getSalarioTotal()).isPositive();
    }

    @Test
    @DisplayName("Debería persistir nómina completa en BD")
    void deberiaPersistirNominaCompletaEnBD() {
        // ARRANGE
        crearEmpleado("Emp1", 2000.0);
        crearEmpleado("Emp2", 2500.0);

        // ACT
        Nomina nominaGenerada = nominaService.generarNomina();

        // ASSERT: Verificar que todo está en BD
        Nomina nominaEnBD = nominaRepo.findById(nominaGenerada.getId()).orElseThrow();
        assertThat(nominaEnBD).isNotNull();

        List<Recibo> recibosEnBD = reciboRepo.findAll();
        assertThat(recibosEnBD).hasSize(2);

        // Verificar relaciones bidireccionales
        for (Recibo recibo : recibosEnBD) {
            assertThat(recibo.getNomina().getId()).isEqualTo(nominaEnBD.getId());
        }
    }

    // ==================== TESTS DE MÚLTIPLES NÓMINAS ====================

    @Test
    @DisplayName("Debería poder generar múltiples nóminas")
    void deberiaGenerarMultiplesNominas() {
        // ARRANGE
        crearEmpleado("Juan", 2000.0);

        // ACT: Generar 3 nóminas
        Nomina nomina1 = nominaService.generarNomina();
        Nomina nomina2 = nominaService.generarNomina();
        Nomina nomina3 = nominaService.generarNomina();

        // ASSERT
        assertThat(nominaRepo.count()).isEqualTo(3);
        assertThat(reciboRepo.count()).isEqualTo(3); // 3 recibos (1 por nómina)

        // IDs diferentes
        assertThat(nomina1.getId()).isNotEqualTo(nomina2.getId());
        assertThat(nomina2.getId()).isNotEqualTo(nomina3.getId());
    }
}
