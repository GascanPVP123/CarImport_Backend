package com.sistemaGestion.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Contrato HTTP de la API sobre H2: rutas, paginación, validación, errores y Swagger. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiContratoTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void prefijoUnicoApi() throws Exception {
        mvc.perform(get("/api/productos")).andExpect(status().isOk());
        mvc.perform(get("/api/api/productos")).andExpect(status().isNotFound());
    }

    @Test
    void productosPaginadosYCatalogoSinPrecioCompra() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"codigoSku":"sku-1","nombre":"Faro","stock":2,"stockMinimo":5,
                         "precioCompra":10,"precioVenta":20,"imagenUrl":"http://img/1.png"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoSku").value("SKU-1"))
                .andExpect(jsonPath("$.stockMinimo").value(5))
                .andExpect(jsonPath("$.imagenUrl").value("http://img/1.png"));

        mvc.perform(get("/api/productos").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].precioCompra").exists())
                .andExpect(jsonPath("$.page.size").value(5))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").isNumber())
                .andExpect(jsonPath("$.page.totalPages").isNumber());

        mvc.perform(get("/api/productos/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].precioCompra").doesNotExist())
                .andExpect(jsonPath("$.content[0].precioVenta").exists());

        // stock 2 <= stockMinimo 5
        mvc.perform(get("/api/productos/stock-bajo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].codigoSku", hasItem("SKU-1")));

        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoSku\":\"sku-1\",\"nombre\":\"Otro\",\"stock\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void stockBajoUsaElMinimoDeCadaProducto() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoSku\":\"SKU-ALTO\",\"nombre\":\"X\",\"stock\":3,\"stockMinimo\":1}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/productos/stock-bajo"))
                .andExpect(jsonPath("$[*].codigoSku", not(hasItem("SKU-ALTO"))));
    }

    @Test
    void validacionDevuelve400ConCampos() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoSku\":\" \",\"stock\":-1,\"precioVenta\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos de entrada inválidos"))
                .andExpect(jsonPath("$.campos.codigoSku").exists())
                .andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.stock").exists())
                .andExpect(jsonPath("$.campos.precioVenta").exists());
    }

    @Test
    void clientesPaginadosYErrores() throws Exception {
        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"documento\":\"12345678\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
        mvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.size").value(20));
        mvc.perform(get("/api/clientes").param("sort", "noExiste"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/clientes/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void importadoraPutParcial() throws Exception {
        String creada = mvc.perform(post("/api/importadoras").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ruc\":\"20100000001\",\"razonSocial\":\"Imp SAC\",\"telefono\":\"999\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = creada.replaceAll(".*\"id\":(\\d+).*", "$1");

        // Solo cambia el teléfono; ruc y razonSocial se conservan
        mvc.perform(put("/api/importadoras/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"telefono\":\"111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefono").value("111"))
                .andExpect(jsonPath("$.ruc").value("20100000001"))
                .andExpect(jsonPath("$.razonSocial").value("Imp SAC"));

        mvc.perform(put("/api/importadoras/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razonSocial\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.razonSocial").exists());
    }

    @Test
    void escrituraSinSesionEs401() throws Exception {
        mvc.perform(post("/api/cuentas-corrientes/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":1,\"tipo\":\"DEBITO\",\"origen\":\"MANUAL\",\"monto\":10}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void estadoCotizacionInvalidoEs400() throws Exception {
        mvc.perform(put("/api/cotizaciones/1/estado").param("estado", "INVENTADO"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void swaggerExpuesto() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/productos']").exists());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
