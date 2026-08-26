package org.esfe.servicios.interfaces;

import org.esfe.modelos.Factura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface IFacturaService {
    Page<Factura> buscarTodosPaginados(Pageable pageable);

    Optional<Factura> buscarPorId(Integer id);

    Factura crearOEditar(Factura factura);

    byte[] generarPdf(Integer id);

    void eliminarPorId(Integer id);
}