package com.juanapi.payrollms.service.examples;

import com.juanapi.payrollms.exception.ResourceNotFoundException;
import com.juanapi.payrollms.model.Empleado;
import com.juanapi.payrollms.model.enums.EstadoEmpleado;
import com.juanapi.payrollms.model.enums.TipoContrato;
import com.juanapi.payrollms.repository.EmpleadoRepo;
import com.juanapi.payrollms.service.EmpleadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * NIVEL 3: INTEGRATION TEST (con BD real)
 * 
 * Este test levanta el contexto completo de Spring y usa una BD H2 en memoria.
 * ¿Por qué? Para probar que la integración Service + Repository + BD funciona correctamente.
 * 
 * Conceptos clave:
 * - @SpringBootTest: Levanta toda la aplicación
 * - @Transactional: Hace rollback después de cada test (limpia la BD automáticamente)
 * - @Autowired: Inyecta beans reales (no mocks)
 * - Usa BD H2 en memoria (configurada en application.properties de test)
 * 
 * Nota: Estos tests son más lentos que los unit tests pero prueban el sistema real.
 */
@SpringBootTest
@Transactional // Rollback automático después de cada test
@DisplayName("EmpleadoService - Tests de integración (con BD)")
class EmpleadoServiceIntegrationTest {

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private EmpleadoRepo empleadoRepo;

    @BeforeEach
    void setUp() {
        // Limpiar la BD antes de cada test (aunque @Transactional hace rollback)
        empleadoRepo.deleteAll();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Método auxiliar para crear un empleado con todos los campos requeridos.
     * Evita duplicar código en cada test.
     */
    private Empleado crearEmpleadoCompleto(String nombre, String apellido, String email) {
        Empleado empleado = new Empleado();
        empleado.setNombre(nombre);
        empleado.setApellido(apellido);
        empleado.setEmail(email);
        empleado.setTelefono("123456789");
        empleado.setSalarioBase(2500.0);
        empleado.setFechaContratacion(LocalDate.of(2024, 1, 15));
        empleado.setEstado(EstadoEmpleado.ACTIVO);
        empleado.setTipoContrato(TipoContrato.PERMANENTE);
        empleado.setHorasExtra(0.0);
        empleado.setDeducciones(0.0);
        empleado.setImpuestos(0.0);
        empleado.setBonificaciones(0.0);
        return empleado;
    }

    // ==================== TESTS DE CREAR Y PERSISTIR ====================

    @Test
    @DisplayName("Debería crear y persistir empleado en BD")
    void deberiaCrearYPersistirEmpleado() {
        // ARRANGE
        Empleado nuevoEmpleado = crearEmpleadoCompleto("Juan", "Pérez", "juan.perez@test.com");

        // ACT: Guardar en BD
        Empleado guardado = empleadoService.crearEmpleado(nuevoEmpleado);

        // ASSERT: Verificar que se guardó correctamente
        assertThat(guardado.getId()).isNotNull(); // Se generó ID
        assertThat(guardado.getNombre()).isEqualTo("Juan");
        assertThat(guardado.getEmail()).isEqualTo("juan.perez@test.com");

        // Verificar que realmente está en la BD
        Empleado enBD = empleadoRepo.findById(guardado.getId()).orElse(null);
        assertThat(enBD).isNotNull();
        assertThat(enBD.getNombre()).isEqualTo("Juan");
    }

    @Test
    @DisplayName("Debería generar ID automáticamente al crear empleado")
    void deberiaGenerarIdAutomaticamente() {
        // ARRANGE
        Empleado emp1 = crearEmpleadoCompleto("Ana", "García", "ana@test.com");
        Empleado emp2 = crearEmpleadoCompleto("Luis", "López", "luis@test.com");

        // ACT
        Empleado guardado1 = empleadoService.crearEmpleado(emp1);
        Empleado guardado2 = empleadoService.crearEmpleado(emp2);

        // ASSERT: IDs diferentes y no nulos
        assertThat(guardado1.getId()).isNotNull();
        assertThat(guardado2.getId()).isNotNull();
        assertThat(guardado1.getId()).isNotEqualTo(guardado2.getId());
    }

    // ==================== TESTS DE BUSCAR ====================

    @Test
    @DisplayName("Debería buscar empleado por ID después de guardarlo")
    void deberiaBuscarEmpleadoPorId() {
        // ARRANGE: Crear y guardar
        Empleado empleado = crearEmpleadoCompleto("María", "Rodríguez", "maria@test.com");
        Empleado guardado = empleadoService.crearEmpleado(empleado);

        // ACT: Buscar por ID
        Empleado encontrado = empleadoService.obtenerEmpleadoPorId(guardado.getId());

        // ASSERT
        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(guardado.getId());
        assertThat(encontrado.getNombre()).isEqualTo("María");
        assertThat(encontrado.getEmail()).isEqualTo("maria@test.com");
    }

    @Test
    @DisplayName("Debería lanzar excepción al buscar ID inexistente")
    void deberiaLanzarExcepcionAlBuscarIdInexistente() {
        // ACT & ASSERT
        assertThatThrownBy(() -> empleadoService.obtenerEmpleadoPorId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Empleado no encontrado");
    }

    @Test
    @DisplayName("Debería buscar empleado por apellido")
    void deberiaBuscarPorApellido() {
        // ARRANGE
        Empleado empleado = crearEmpleadoCompleto("Carlos", "Martínez", "carlos@test.com");
        empleadoService.crearEmpleado(empleado);

        // ACT
        Empleado encontrado = empleadoService.obtenerEmpleadoPorApellido("Martínez");

        // ASSERT
        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getApellido()).isEqualTo("Martínez");
        assertThat(encontrado.getNombre()).isEqualTo("Carlos");
    }

    // ==================== TESTS DE LISTAR ====================

    @Test
    @DisplayName("Debería obtener lista de todos los empleados")
    void deberiaObtenerTodosLosEmpleados() {
        // ARRANGE: Crear varios empleados
        empleadoService.crearEmpleado(crearEmpleadoCompleto("Ana", "García", "ana@test.com"));
        empleadoService.crearEmpleado(crearEmpleadoCompleto("Luis", "López", "luis@test.com"));
        empleadoService.crearEmpleado(crearEmpleadoCompleto("Elena", "Ruiz", "elena@test.com"));

        // ACT
        List<Empleado> empleados = empleadoService.obtenerEmpleados();

        // ASSERT
        assertThat(empleados).hasSize(3);
        assertThat(empleados).extracting(Empleado::getNombre)
                .containsExactlyInAnyOrder("Ana", "Luis", "Elena");
    }

    @Test
    @DisplayName("Debería retornar lista vacía si no hay empleados")
    void deberiaRetornarListaVacia() {
        // ACT
        List<Empleado> empleados = empleadoService.obtenerEmpleados();

        // ASSERT
        assertThat(empleados).isEmpty();
    }

    // ==================== TESTS DE ACTUALIZAR ====================

    @Test
    @DisplayName("Debería actualizar campos de empleado existente")
    void deberiaActualizarEmpleado() {
        // ARRANGE: Crear empleado inicial
        Empleado original = crearEmpleadoCompleto("Pedro", "Sánchez", "pedro@test.com");
        Empleado guardado = empleadoService.crearEmpleado(original);

        // Preparar cambios
        Empleado cambios = new Empleado();
        cambios.setNombre("Pedro José"); // Cambiar nombre
        cambios.setEmail("pedrojose@test.com"); // Cambiar email
        cambios.setSalarioBase(3000.0); // Cambiar salario

        // ACT: Actualizar
        Empleado actualizado = empleadoService.actualizarEmpleado(guardado.getId(), cambios);

        // ASSERT: Verificar cambios
        assertThat(actualizado.getNombre()).isEqualTo("Pedro José");
        assertThat(actualizado.getEmail()).isEqualTo("pedrojose@test.com");
        assertThat(actualizado.getSalarioBase()).isEqualTo(3000.0);
        // El apellido no debería cambiar (no se especificó en cambios)
        assertThat(actualizado.getApellido()).isEqualTo("Sánchez");

        // Verificar que está actualizado en BD
        Empleado enBD = empleadoRepo.findById(guardado.getId()).orElseThrow();
        assertThat(enBD.getNombre()).isEqualTo("Pedro José");
    }

    @Test
    @DisplayName("No debería sobrescribir campos null al actualizar")
    void noDeberiaSobrescribirCamposNull() {
        // ARRANGE
        Empleado original = crearEmpleadoCompleto("Laura", "Fernández", "laura@test.com");
        Empleado guardado = empleadoService.crearEmpleado(original);

        // Cambios con algunos campos null
        Empleado cambios = new Empleado();
        cambios.setSalarioBase(3500.0); // Solo cambiar salario
        // nombre, email, etc. son null

        // ACT
        Empleado actualizado = empleadoService.actualizarEmpleado(guardado.getId(), cambios);

        // ASSERT: Campos originales se mantienen
        assertThat(actualizado.getNombre()).isEqualTo("Laura"); // No cambió
        assertThat(actualizado.getEmail()).isEqualTo("laura@test.com"); // No cambió
        assertThat(actualizado.getSalarioBase()).isEqualTo(3500.0); // Cambió
    }

    // ==================== TESTS DE ELIMINAR ====================

    @Test
    @DisplayName("Debería eliminar empleado de la BD")
    void deberiaEliminarEmpleado() {
        // ARRANGE: Crear empleado
        Empleado empleado = crearEmpleadoCompleto("Javier", "Moreno", "javier@test.com");
        Empleado guardado = empleadoService.crearEmpleado(empleado);
        Long id = guardado.getId();

        // Verificar que existe
        assertThat(empleadoRepo.findById(id)).isPresent();

        // ACT: Eliminar
        empleadoService.eliminarEmpleado(id);

        // ASSERT: Ya no existe en BD
        assertThat(empleadoRepo.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("No debería eliminar empleado inexistente")
    void noDeberiaEliminarEmpleadoInexistente() {
        // ACT & ASSERT
        assertThatThrownBy(() -> empleadoService.eliminarEmpleado(9999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== TESTS DE EDGE CASES ====================

    @Test
    @DisplayName("Debería manejar salario en cero")
    void deberiaManejarSalarioEnCero() {
        // ARRANGE
        Empleado empleado = crearEmpleadoCompleto("Becario", "Test", "becario@test.com");
        empleado.setSalarioBase(0.0);

        // ACT
        Empleado guardado = empleadoService.crearEmpleado(empleado);

        // ASSERT
        assertThat(guardado.getSalarioBase()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Debería manejar fecha de contratación futura")
    void deberiaManejarFechaFutura() {
        // ARRANGE
        Empleado empleado = crearEmpleadoCompleto("Futuro", "Empleado", "futuro@test.com");
        empleado.setFechaContratacion(LocalDate.now().plusDays(30));

        // ACT
        Empleado guardado = empleadoService.crearEmpleado(empleado);

        // ASSERT
        assertThat(guardado.getFechaContratacion()).isAfter(LocalDate.now());
    }

    @Test
    @DisplayName("Debería crear múltiples empleados con mismo apellido")
    void deberiaCrearMultiplesConMismoApellido() {
        // ARRANGE & ACT
        empleadoService.crearEmpleado(crearEmpleadoCompleto("Juan", "García", "juan.garcia@test.com"));
        empleadoService.crearEmpleado(crearEmpleadoCompleto("Pedro", "García", "pedro.garcia@test.com"));

        // ASSERT
        List<Empleado> todos = empleadoService.obtenerEmpleados();
        long garciaCount = todos.stream()
                .filter(e -> e.getApellido().equals("García"))
                .count();
        assertThat(garciaCount).isEqualTo(2);
    }
}
