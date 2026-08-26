package org.esfe.controladores;

import org.esfe.modelos.Producto;
import org.esfe.servicios.interfaces.IMarcaService;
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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/productos")
public class ProductoController {
    private final IProductoService productoService;
    private final IMarcaService marcaService;

    public ProductoController(IProductoService productoService, IMarcaService marcaService) {
        this.productoService = productoService;
        this.marcaService = marcaService;
    }

    @GetMapping
    public String index(Model model, @RequestParam("page") Optional<Integer> page,
                @RequestParam("size") Optional<Integer> size,
                @RequestParam("nombre") Optional<String> nombre) {
        int currentPage = page.orElse(1) - 1;
        int pageSize = size.orElse(5);
        Pageable pageable = PageRequest.of(currentPage, pageSize);

        String filtroNombre = nombre.orElse("").trim();
        Page<Producto> productos = filtroNombre.isEmpty()
            ? productoService.buscarTodosPaginados(pageable)
            : productoService.buscarPorNombre(filtroNombre, pageable);
        model.addAttribute("productos", productos);
        model.addAttribute("nombre", filtroNombre);
        agregarNumerosDePagina(model, productos);

        return "producto/index";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam("nombre") String nombre,
                         @RequestParam("size") Optional<Integer> size,
                         Model model) {
        Pageable pageable = PageRequest.of(0, size.orElse(10));
        Page<Producto> productos = productoService.buscarPorNombre(nombre.trim(), pageable);
        model.addAttribute("productos", productos);
        model.addAttribute("nombre", nombre.trim());
        agregarNumerosDePagina(model, productos);
        return "producto/index :: tablaProductos";
    }

    @GetMapping("/create")
    public String create(Producto producto, Model model) {
        model.addAttribute("marcas", marcaService.obtenerTodos());
        return "producto/create";
    }

    @PostMapping("/save")
    public String save(Producto producto, BindingResult result, Model model, RedirectAttributes attributes) {
        if (result.hasErrors()) {
            model.addAttribute("producto", producto);
            model.addAttribute("marcas", marcaService.obtenerTodos());
            attributes.addFlashAttribute("error", "No se pudo guardar debido a un error.");
            return "producto/create";
        }

        productoService.crearOEditar(producto);
        attributes.addFlashAttribute("msg", "Producto guardado correctamente");
        return "redirect:/productos";
    }

    @GetMapping("/details/{id}")
    public String details(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(id).orElseThrow());
        return "producto/details";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(id).orElseThrow());
        model.addAttribute("marcas", marcaService.obtenerTodos());
        return "producto/edit";
    }

    @GetMapping("/remove/{id}")
    public String remove(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(id).orElseThrow());
        return "producto/delete";
    }

    @PostMapping("/delete")
    public String delete(Producto producto, RedirectAttributes attributes) {
        productoService.eliminarPorId(producto.getIdProducto());
        attributes.addFlashAttribute("msg", "Producto eliminado correctamente");
        return "redirect:/productos";
    }

    private void agregarNumerosDePagina(Model model, Page<Producto> productos) {
        if (productos.getTotalPages() > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(1, productos.getTotalPages())
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }
    }
}