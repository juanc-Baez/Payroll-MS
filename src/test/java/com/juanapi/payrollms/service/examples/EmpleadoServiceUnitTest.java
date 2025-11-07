package com.juanapi.payrollms.service.examples;

import com.juanapi.payrollms.exception.ResourceNotFoundException;
import com.juanapi.payrollms.model.Empleado;
import com.juanapi.payrollms.repository.EmpleadoRepo;
import com.juanapi.payrollms.service.EmpleadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * NIVEL 2: UNIT TEST CON MOCKS
 * 
 * Este test usa Mockito para crear un "mock" (objeto falso) del repository.
 * ¿Por qué? Para aislar el Service y probar SOLO su lógica, sin depender de BD.
 * 
 * Conceptos clave:
 * - @ExtendWith(MockitoExtension.class): Habilita Mockito
 * - @Mock: Crea un mock del repository
 * - @InjectMocks: Crea el service e inyecta los mocks
 * - when(...).thenReturn(...): Define qué devuelve el mock
 * - verify(...): Verifica que se llamó un método del mock
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmpleadoService - Tests unitarios con Mocks")
class EmpleadoServiceUnitTest {

    // Mock: objeto falso que simula el comportamiento del repository
    @Mock
    private EmpleadoRepo empleadoRepo;

    // InjectMocks: el service real, pero con el mock inyectado
    @InjectMocks
    private EmpleadoService empleadoService;

    private Empleado empleadoEjemplo;

    @BeforeEach
    void setUp() {
        // Preparar datos de ejemplo que usaremos en varios tests
        empleadoEjemplo = new Empleado();
        empleadoEjemplo.setId(1L);
        empleadoEjemplo.setNombre("Juan");
        empleadoEjemplo.setApellido("Pérez");
        empleadoEjemplo.setEmail("juan.perez@test.com");
        empleadoEjemplo.setTelefono("123456789");
        empleadoEjemplo.setSalarioBase(2500.0);
        empleadoEjemplo.setFechaContratacion(LocalDate.of(2024, 1, 15));
    }

    // ==================== TESTS DE CREAR ====================

    @Test
    @DisplayName("Debería crear un empleado correctamente")
    void deberiaCrearEmpleado() {
        // ARRANGE: Configurar el mock para que devuelva el empleado cuando se guarde
        when(empleadoRepo.save(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT: Llamar al método que queremos probar
        Empleado resultado = empleadoService.crearEmpleado(empleadoEjemplo);

        // ASSERT: Verificar que el resultado es correcto
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Juan");
        assertThat(resultado.getEmail()).isEqualTo("juan.perez@test.com");

        // Verificar que se llamó al método save del repository exactamente 1 vez
        verify(empleadoRepo, times(1)).save(empleadoEjemplo);
    }

    @Test
    @DisplayName("Al crear, debería asignar ID automáticamente")
    void alCrearDeberiaAsignarId() {
        // ARRANGE
        Empleado nuevoEmpleado = new Empleado();
        nuevoEmpleado.setNombre("María");
        nuevoEmpleado.setEmail("maria@test.com");

        Empleado empleadoGuardado = new Empleado();
        empleadoGuardado.setId(100L); // Simula que la BD asigna ID
        empleadoGuardado.setNombre("María");

        when(empleadoRepo.save(nuevoEmpleado)).thenReturn(empleadoGuardado);

        // ACT
        Empleado resultado = empleadoService.crearEmpleado(nuevoEmpleado);

        // ASSERT
        assertThat(resultado.getId()).isEqualTo(100L);
    }

    // ==================== TESTS DE BUSCAR ====================

    @Test
    @DisplayName("Debería encontrar empleado por ID existente")
    void deberiaEncontrarEmpleadoPorId() {
        // ARRANGE: Mock devuelve Optional con el empleado
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleadoEjemplo));

        // ACT
        Empleado encontrado = empleadoService.obtenerEmpleadoPorId(1L);

        // ASSERT
        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1L);
        assertThat(encontrado.getNombre()).isEqualTo("Juan");

        verify(empleadoRepo, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debería lanzar excepción si el ID no existe")
    void deberiaLanzarExcepcionSiIdNoExiste() {
        // ARRANGE: Mock devuelve Optional vacío (no encontrado)
        when(empleadoRepo.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT: Verificar que se lanza ResourceNotFoundException
        assertThatThrownBy(() -> empleadoService.obtenerEmpleadoPorId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Empleado no encontrado");

        verify(empleadoRepo, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Debería encontrar empleado por apellido")
    void deberiaEncontrarEmpleadoPorApellido() {
        // ARRANGE
        when(empleadoRepo.findByApellido("Pérez")).thenReturn(Optional.of(empleadoEjemplo));

        // ACT
        Empleado encontrado = empleadoService.obtenerEmpleadoPorApellido("Pérez");

        // ASSERT
        assertThat(encontrado.getApellido()).isEqualTo("Pérez");
        verify(empleadoRepo).findByApellido("Pérez");
    }

    @Test
    @DisplayName("Debería lanzar excepción si apellido no existe")
    void deberiaLanzarExcepcionSiApellidoNoExiste() {
        // ARRANGE
        when(empleadoRepo.findByApellido("NoExiste")).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> empleadoService.obtenerEmpleadoPorApellido("NoExiste"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== TESTS DE LISTAR ====================

    @Test
    @DisplayName("Debería obtener lista de todos los empleados")
    void deberiaObtenerTodosLosEmpleados() {
        // ARRANGE: Crear lista de empleados
        Empleado emp2 = new Empleado();
        emp2.setId(2L);
        emp2.setNombre("Ana");

        List<Empleado> listaEmpleados = Arrays.asList(empleadoEjemplo, emp2);
        when(empleadoRepo.findAll()).thenReturn(listaEmpleados);

        // ACT
        List<Empleado> resultado = empleadoService.obtenerEmpleados();

        // ASSERT
        assertThat(resultado).hasSize(2);
        assertThat(resultado).contains(empleadoEjemplo, emp2);
        verify(empleadoRepo, times(1)).findAll();
    }

    @Test
    @DisplayName("Debería retornar lista vacía si no hay empleados")
    void deberiaRetornarListaVaciaSiNoHayEmpleados() {
        // ARRANGE
        when(empleadoRepo.findAll()).thenReturn(Arrays.asList());

        // ACT
        List<Empleado> resultado = empleadoService.obtenerEmpleados();

        // ASSERT
        assertThat(resultado).isEmpty();
    }

    // ==================== TESTS DE ELIMINAR ====================

    @Test
    @DisplayName("Debería eliminar empleado existente")
    void deberiaEliminarEmpleado() {
        // ARRANGE
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleadoEjemplo));
        doNothing().when(empleadoRepo).delete(empleadoEjemplo);

        // ACT
        empleadoService.eliminarEmpleado(1L);

        // ASSERT: Verificar que se llamó delete
        verify(empleadoRepo, times(1)).findById(1L);
        verify(empleadoRepo, times(1)).delete(empleadoEjemplo);
    }

    @Test
    @DisplayName("No debería eliminar empleado que no existe")
    void noDeberiaEliminarEmpleadoNoExistente() {
        // ARRANGE
        when(empleadoRepo.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> empleadoService.eliminarEmpleado(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        // Verificar que NO se llamó a delete
        verify(empleadoRepo, never()).delete(any());
    }

    // ==================== TESTS DE ACTUALIZAR ====================

    @Test
    @DisplayName("Debería actualizar empleado existente")
    void deberiaActualizarEmpleado() {
        // ARRANGE
        Empleado actualizacion = new Empleado();
        actualizacion.setNombre("Juan Carlos"); // Nuevo nombre
        actualizacion.setEmail("juancarlos@test.com"); // Nuevo email

        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleadoEjemplo));
        when(empleadoRepo.save(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT
        Empleado resultado = empleadoService.actualizarEmpleado(1L, actualizacion);

        // ASSERT
        assertThat(resultado).isNotNull();
        verify(empleadoRepo, times(1)).findById(1L);
        verify(empleadoRepo, times(1)).save(any(Empleado.class));
    }

    @Test
    @DisplayName("No debería actualizar empleado que no existe")
    void noDeberiaActualizarEmpleadoNoExistente() {
        // ARRANGE
        when(empleadoRepo.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> empleadoService.actualizarEmpleado(999L, empleadoEjemplo))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(empleadoRepo, never()).save(any());
    }

    // ==================== TESTS DE BUSCAR POR USERNAME ====================

    @Test
    @DisplayName("Debería encontrar empleado por username")
    void deberiaEncontrarEmpleadoPorUsername() {
        // ARRANGE
        when(empleadoRepo.findByUserUsername("juan123")).thenReturn(Optional.of(empleadoEjemplo));

        // ACT
        Empleado encontrado = empleadoService.obtenerEmpleadoPorUsername("juan123");

        // ASSERT
        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1L);
    }
}
