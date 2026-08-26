package org.esfe.servicios.implementaciones;

import org.esfe.modelos.DetalleFactura;
import org.esfe.modelos.Factura;
import org.esfe.repositorios.IFacturaRepository;
import org.esfe.servicios.interfaces.IFacturaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class FacturaService implements IFacturaService {
    @Autowired
    private IFacturaRepository facturaRepository;

    @Override
    public Page<Factura> buscarTodosPaginados(Pageable pageable) {
        return facturaRepository.findAll(pageable);
    }

    @Override
    public Optional<Factura> buscarPorId(Integer id) {
        return facturaRepository.findById(id);
    }

    @Override
    @Transactional
    public Factura crearOEditar(Factura factura) {
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleFactura detalle : factura.getDetalles()) {
            detalle.setFactura(factura);

            BigDecimal subtotal = detalle.getCantidad()
                    .multiply(detalle.getPrecioUnitario())
                    .setScale(2, RoundingMode.HALF_UP);
            detalle.setSubtotal(subtotal);
            total = total.add(subtotal);
        }

        factura.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        return facturaRepository.save(factura);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generarPdf(Integer id) {
        Factura factura = facturaRepository.findById(id).orElseThrow();
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Document documento = new Document();
            PdfWriter.getInstance(documento, salida);
            documento.open();

            documento.add(new Paragraph("FACTURA"));
            documento.add(new Paragraph("Número: " + factura.getNumeroFactura()));
            documento.add(new Paragraph("Fecha: " + factura.getFecha()));
            documento.add(new Paragraph("Cliente: " + factura.getCliente()));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.addCell(new PdfPCell(new Phrase("Producto")));
            tabla.addCell(new PdfPCell(new Phrase("Cantidad")));
            tabla.addCell(new PdfPCell(new Phrase("Precio unitario")));
            tabla.addCell(new PdfPCell(new Phrase("Subtotal")));

            factura.getDetalles().forEach(detalle -> {
                tabla.addCell(detalle.getProducto().getNombre());
                tabla.addCell(detalle.getCantidad().toString());
                tabla.addCell(detalle.getPrecioUnitario().toString());
                tabla.addCell(detalle.getSubtotal().toString());
            });
            documento.add(tabla);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Total: $" + factura.getTotal()));
            documento.close();
            return salida.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("No se pudo generar el PDF de la factura", exception);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("No se pudo cerrar el PDF de la factura", exception);
        }
    }

    @Override
    public void eliminarPorId(Integer id) {
        facturaRepository.deleteById(id);
    }
}