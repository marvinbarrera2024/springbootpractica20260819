package org.esfe.repositorios;

import org.esfe.modelos.DetalleFactura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDetalleFacturaRepository extends JpaRepository<DetalleFactura, Integer> {
}