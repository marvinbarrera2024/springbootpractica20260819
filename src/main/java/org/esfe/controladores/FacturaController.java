package org.esfe.controladores;

import org.esfe.modelos.DetalleFactura;
import org.esfe.modelos.Factura;
import org.esfe.modelos.Producto;
import org.esfe.servicios.interfaces.IFacturaService;
import org.esfe.servicios.interfaces.IProductoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/facturas")
public class FacturaController {
    private final IFacturaService facturaService;
    private final IProductoService productoService;

    public FacturaController(IFacturaService facturaService, IProductoService productoService) {
        this.facturaService = facturaService;
        this.productoService = productoService;
    }

    @GetMapping
    public String index(Model model, @RequestParam("page") Optional<Integer> page,
                        @RequestParam("size") Optional<Integer> size) {
        int currentPage = page.orElse(1) - 1;
        int pageSize = size.orElse(5);
        Pageable pageable = PageRequest.of(currentPage, pageSize);

        Page<Factura> facturas = facturaService.buscarTodosPaginados(pageable);
        model.addAttribute("facturas", facturas);
        agregarNumerosDePagina(model, facturas);

        return "factura/index";
    }

    @GetMapping("/create")
    public String create(Factura factura, Model model) {
        if (factura.getDetalles().isEmpty()) {
            factura.getDetalles().add(new DetalleFactura());
        }
        return "factura/create";
    }

    @PostMapping("/save")
    public String save(Factura factura, BindingResult result, Model model,
                       RedirectAttributes attributes) {
        if (result.hasErrors()) {
            model.addAttribute("factura", factura);
            attributes.addFlashAttribute("error", "No se pudo guardar debido a un error.");
            return "factura/create";
        }

        facturaService.crearOEditar(factura);
        attributes.addFlashAttribute("msg", "Factura guardada correctamente");
        return "redirect:/facturas";
    }

    @GetMapping("/details/{id}")
    public String details(@PathVariable Integer id, Model model) {
        model.addAttribute("factura", facturaService.buscarPorId(id).orElseThrow());
        return "factura/details";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Integer id) {
        byte[] contenido = facturaService.generarPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("factura-" + id + ".pdf")
                .build());
        return ResponseEntity.ok().headers(headers).body(contenido);
    }

    @GetMapping("/detalles/nuevo")
    public String nuevoDetalle(Model model, @RequestParam(defaultValue = "0") int indice) {
        model.addAttribute("detalle", new DetalleFactura());
        model.addAttribute("indice", indice);
        return "factura/fragments :: detalle";
    }

    @GetMapping("/productos/buscar")
    public String buscarProductos(@RequestParam String nombre,
                                  @RequestParam int indice, Model model) {
        Pageable pageable = PageRequest.of(0, 8);
        Page<Producto> productos = productoService.buscarPorNombre(nombre.trim(), pageable);
        model.addAttribute("productos", productos.getContent());
        model.addAttribute("indice", indice);
        return "factura/fragments :: sugerencias";
    }

    private void agregarNumerosDePagina(Model model, Page<Factura> facturas) {
        if (facturas.getTotalPages() > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(1, facturas.getTotalPages())
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }
    }
}