package org.esfe.repositorios;

import org.esfe.modelos.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IFacturaRepository extends JpaRepository<Factura, Integer> {
}