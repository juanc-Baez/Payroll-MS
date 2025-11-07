package com.juanapi.payrollms.controller.examples;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.juanapi.payrollms.controller.EmpleadoController;
import com.juanapi.payrollms.exception.ResourceNotFoundException;
import com.juanapi.payrollms.model.Empleado;
import com.juanapi.payrollms.model.enums.EstadoEmpleado;
import com.juanapi.payrollms.model.enums.TipoContrato;
import com.juanapi.payrollms.service.EmpleadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * NIVEL 5: CONTROLLER TEST COMPLETO (MockMvc)
 * 
 * Este test prueba endpoints HTTP sin levantar servidor real.
 * Usa MockMvc para simular peticiones HTTP y verificar respuestas.
 * 
 * Conceptos clave:
 * - @WebMvcTest: Solo web layer (controllers), no BD ni services reales
 * - @MockBean: Mock del service (no se ejecuta lógica real)
 * - MockMvc: Simula peticiones HTTP (GET, POST, PUT, DELETE)
 * - JSON: Serialización/deserialización con ObjectMapper
 * - Matchers: Hamcrest matchers para verificar JSON
 * 
 * ¿Cuándo usar esto?
 * - Para probar que tus endpoints aceptan/devuelven el JSON correcto
 * - Para validar códigos HTTP (200, 201, 404, 400, etc.)
 * - Para probar validaciones, autenticación, CORS, etc.
 */
@WebMvcTest(controllers = EmpleadoController.class)
@AutoConfigureMockMvc(addFilters = false) // Desactivar seguridad para simplificar
@DisplayName("EmpleadoController - Tests de endpoints HTTP")
class EmpleadoControllerTestMejorado {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoService empleadoService;

    private ObjectMapper objectMapper;
    private Empleado empleadoEjemplo;

    @BeforeEach
    void setUp() {
        // Configurar ObjectMapper para fechas
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Preparar empleado de ejemplo
        empleadoEjemplo = new Empleado();
        empleadoEjemplo.setId(1L);
        empleadoEjemplo.setNombre("Juan");
        empleadoEjemplo.setApellido("Pérez");
        empleadoEjemplo.setEmail("juan.perez@test.com");
        empleadoEjemplo.setTelefono("123456789");
        empleadoEjemplo.setSalarioBase(2500.0);
        empleadoEjemplo.setFechaContratacion(LocalDate.of(2024, 1, 15));
        empleadoEjemplo.setEstado(EstadoEmpleado.ACTIVO);
        empleadoEjemplo.setTipoContrato(TipoContrato.PERMANENTE);
    }

    // ==================== TESTS DE POST (Crear) ====================

        @Test
        @DisplayName("POST /empleados/crear debería crear empleado y retornar 200")
    void deberiaCrearEmpleadoYRetornar200() throws Exception {
        // ARRANGE: Mock devuelve el empleado guardado
        when(empleadoService.crearEmpleado(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT & ASSERT: Hacer petición POST
        mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoEjemplo))
                .with(csrf()))
                .andDo(print()) // Imprime request/response (útil para debug)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.email").value("juan.perez@test.com"));

        // Verificar que se llamó al service
        verify(empleadoService, times(1)).crearEmpleado(any(Empleado.class));
    }

        @Test
        @DisplayName("POST debería retornar el JSON completo del empleado")
    void deberiaRetornarJsonCompleto() throws Exception {
        // ARRANGE
        when(empleadoService.crearEmpleado(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT
        MvcResult result = mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoEjemplo))
                .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        // ASSERT: Parsear respuesta y verificar
        String jsonResponse = result.getResponse().getContentAsString();
        Empleado respuesta = objectMapper.readValue(jsonResponse, Empleado.class);

        assertThat(respuesta.getId()).isEqualTo(1L);
        assertThat(respuesta.getNombre()).isEqualTo("Juan");
        assertThat(respuesta.getApellido()).isEqualTo("Pérez");
    }

    // ==================== TESTS DE GET (Buscar) ====================

        @Test
        @DisplayName("GET /empleados/{id} debería retornar empleado existente")
    void deberiaBuscarEmpleadoPorId() throws Exception {
        // ARRANGE
        when(empleadoService.obtenerEmpleadoPorId(1L)).thenReturn(empleadoEjemplo);

        // ACT & ASSERT
        mockMvc.perform(get("/empleados/{id}", 1L))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"));

        verify(empleadoService, times(1)).obtenerEmpleadoPorId(1L);
    }

        @Test
        @DisplayName("GET /empleados/{id} debería retornar 404 si no existe")
    void deberiaRetornar404SiEmpleadoNoExiste() throws Exception {
        // ARRANGE: Service lanza excepción
        when(empleadoService.obtenerEmpleadoPorId(999L))
                .thenThrow(new ResourceNotFoundException("Empleado no encontrado"));

        // ACT & ASSERT: Esperar 404
        mockMvc.perform(get("/empleados/{id}", 999L))
                .andExpect(status().isNotFound());
    }

        @Test
        @DisplayName("GET /empleados debería retornar lista de empleados")
    void deberiaRetornarListaDeEmpleados() throws Exception {
        // ARRANGE: Lista con varios empleados
        Empleado emp2 = new Empleado();
        emp2.setId(2L);
        emp2.setNombre("Ana");
        emp2.setApellido("García");

        List<Empleado> listaEmpleados = Arrays.asList(empleadoEjemplo, emp2);
        when(empleadoService.obtenerEmpleados()).thenReturn(listaEmpleados);

        // ACT & ASSERT
        mockMvc.perform(get("/empleados"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre").value("Juan"))
                .andExpect(jsonPath("$[1].nombre").value("Ana"));
    }

        @Test
        @DisplayName("GET /empleados debería retornar array vacío si no hay empleados")
    void deberiaRetornarArrayVacio() throws Exception {
        // ARRANGE
        when(empleadoService.obtenerEmpleados()).thenReturn(Arrays.asList());

        // ACT & ASSERT
        mockMvc.perform(get("/empleados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)))
                .andExpect(jsonPath("$", empty()));
    }

    // ==================== TESTS DE PUT (Actualizar) ====================

        @Test
        @DisplayName("PUT /empleados/{id} debería actualizar empleado")
    void deberiaActualizarEmpleado() throws Exception {
        // ARRANGE: Preparar cambios
        Empleado actualizacion = new Empleado();
        actualizacion.setNombre("Juan Carlos");
        actualizacion.setEmail("juancarlos@test.com");

        Empleado actualizado = new Empleado();
        actualizado.setId(1L);
        actualizado.setNombre("Juan Carlos");
        actualizado.setEmail("juancarlos@test.com");

        when(empleadoService.actualizarEmpleado(eq(1L), any(Empleado.class)))
                .thenReturn(actualizado);

        // ACT & ASSERT
        mockMvc.perform(put("/empleados/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(actualizacion))
                .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Juan Carlos"))
                .andExpect(jsonPath("$.email").value("juancarlos@test.com"));

        verify(empleadoService, times(1)).actualizarEmpleado(eq(1L), any(Empleado.class));
    }

        @Test
        @DisplayName("PUT /empleados/{id} debería retornar 404 si no existe")
    void actualizarDeberiaRetornar404SiNoExiste() throws Exception {
        // ARRANGE
        when(empleadoService.actualizarEmpleado(eq(999L), any(Empleado.class)))
                .thenThrow(new ResourceNotFoundException("Empleado no encontrado"));

        // ACT & ASSERT
        mockMvc.perform(put("/empleados/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoEjemplo))
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    // ==================== TESTS DE DELETE (Eliminar) ====================

        @Test
        @DisplayName("DELETE /empleados/{id} debería eliminar empleado")
    void deberiaEliminarEmpleado() throws Exception {
        // ARRANGE: No lanza excepción = eliminación exitosa
        doNothing().when(empleadoService).eliminarEmpleado(1L);

        // ACT & ASSERT
        mockMvc.perform(delete("/empleados/{id}", 1L)
                .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk());

        verify(empleadoService, times(1)).eliminarEmpleado(1L);
    }

        @Test
        @DisplayName("DELETE /empleados/{id} debería retornar 404 si no existe")
    void eliminarDeberiaRetornar404SiNoExiste() throws Exception {
        // ARRANGE
        doThrow(new ResourceNotFoundException("Empleado no encontrado"))
                .when(empleadoService).eliminarEmpleado(999L);

        // ACT & ASSERT
        mockMvc.perform(delete("/empleados/{id}", 999L)
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    // ==================== TESTS DE VALIDACIÓN ====================

        @Test
        @DisplayName("POST debería rechazar empleado sin nombre (validación)")
    void deberiaRechazarEmpleadoSinNombre() throws Exception {
        // ARRANGE: Empleado sin nombre (campo requerido)
        Empleado empleadoInvalido = new Empleado();
        empleadoInvalido.setApellido("Test");
        empleadoInvalido.setEmail("test@test.com");
        // nombre es null

        // ACT & ASSERT: Esperar 400 Bad Request por validación
        mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoInvalido))
                .with(csrf()))
                .andExpect(status().isBadRequest());

        // No debería llamar al service si la validación falla
        verify(empleadoService, never()).crearEmpleado(any());
    }

    // ==================== TESTS DE CONTENT TYPE ====================

        @Test
        @DisplayName("POST debería rechazar si no es JSON")
    void deberiaRechazarSiNoEsJson() throws Exception {
        mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.TEXT_PLAIN)
                .content("esto no es json")
                .with(csrf()))
                .andExpect(status().isUnsupportedMediaType());
    }

    // ==================== TESTS DE CAMPOS ESPECIALES ====================

        @Test
        @DisplayName("Debería manejar fechas en formato ISO-8601")
    void deberiaManejarFechasISO() throws Exception {
        // ARRANGE
        when(empleadoService.crearEmpleado(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT: Enviar JSON con fecha
        String jsonConFecha = """
                {
                    "nombre": "Test",
                    "apellido": "Usuario",
                    "email": "test@test.com",
                    "telefono": "123456789",
                    "salarioBase": 2000.0,
                    "fechaContratacion": "2024-01-15",
                    "estado": "ACTIVO",
                    "tipoContrato": "PERMANENTE"
                }
                """;

        // ASSERT
        mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonConFecha)
                .with(csrf()))
                .andExpect(status().isOk());
    }

        @Test
        @DisplayName("Debería manejar enums correctamente")
    void deberiaManejarEnums() throws Exception {
        // ARRANGE
        when(empleadoService.crearEmpleado(any(Empleado.class))).thenReturn(empleadoEjemplo);

        // ACT & ASSERT: Verificar que el JSON devuelto tiene enums como strings
        mockMvc.perform(post("/empleados/crear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoEjemplo))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.tipoContrato").value("PERMANENTE"));
    }
}
