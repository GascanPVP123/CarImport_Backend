package com.sistemaGestion.api.service;

import com.sistemaGestion.api.dto.ClienteRequest;
import com.sistemaGestion.api.dto.ClienteResponseDTO;
import com.sistemaGestion.api.exception.ConflictoException;
import com.sistemaGestion.api.exception.RecursoNoEncontradoException;
import com.sistemaGestion.api.model.Cliente;
import com.sistemaGestion.api.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.sistemaGestion.api.service.Textos.limpiar;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public Page<ClienteResponseDTO> listar(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(ClienteResponseDTO::from);
    }

    public ClienteResponseDTO obtener(Long id) {
        return ClienteResponseDTO.from(buscar(id));
    }

    @Transactional
    public ClienteResponseDTO crear(ClienteRequest request) {
        String documento = limpiar(request.documento());
        if (documento != null && clienteRepository.existsByDocumento(documento)) {
            throw new ConflictoException("Ya existe un cliente con documento " + documento);
        }
        Cliente cliente = new Cliente();
        aplicar(cliente, request, documento);
        return ClienteResponseDTO.from(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponseDTO actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        String documento = limpiar(request.documento());
        if (documento != null && clienteRepository.existsByDocumentoAndIdNot(documento, id)) {
            throw new ConflictoException("Ya existe un cliente con documento " + documento);
        }
        aplicar(cliente, request, documento);
        return ClienteResponseDTO.from(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        clienteRepository.delete(buscar(id));
        // flush para que una violación de FK salga aquí (y la traduzca el handler) y no al commit
        clienteRepository.flush();
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con ID: " + id));
    }

    private static void aplicar(Cliente cliente, ClienteRequest request, String documento) {
        cliente.setNombre(request.nombre().trim());
        cliente.setDocumento(documento);
        cliente.setDireccion(limpiar(request.direccion()));
        cliente.setTelefono(limpiar(request.telefono()));
        cliente.setEmail(limpiar(request.email()));
    }
}
