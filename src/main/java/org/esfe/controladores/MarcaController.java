package org.esfe.controladores;

import org.esfe.modelos.Marca;
import org.esfe.servicios.interfaces.IMarcaService;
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
@RequestMapping("/marcas")
public class MarcaController {
    private final IMarcaService marcaService;

    public MarcaController(IMarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public String index(Model model, @RequestParam("page") Optional<Integer> page,
                        @RequestParam("size") Optional<Integer> size) {
        int currentPage = page.orElse(1) - 1;
        int pageSize = size.orElse(5);
        Pageable pageable = PageRequest.of(currentPage, pageSize);

        Page<Marca> marcas = marcaService.buscarTodosPaginados(pageable);
        model.addAttribute("marcas", marcas);
        agregarNumerosDePagina(model, marcas);

        return "marca/index";
    }

    @GetMapping("/create")
    public String create(Marca marca) {
        return "marca/create";
    }

    @PostMapping("/save")
    public String save(Marca marca, BindingResult result, Model model, RedirectAttributes attributes) {
        if (result.hasErrors()) {
            model.addAttribute("marca", marca);
            attributes.addFlashAttribute("error", "No se pudo guardar debido a un error.");
            return "marca/create";
        }

        marcaService.crearOEditar(marca);
        attributes.addFlashAttribute("msg", "Marca guardada correctamente");
        return "redirect:/marcas";
    }

    @GetMapping("/details/{id}")
    public String details(@PathVariable Integer id, Model model) {
        model.addAttribute("marca", marcaService.buscarPorId(id).orElseThrow());
        return "marca/details";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        model.addAttribute("marca", marcaService.buscarPorId(id).orElseThrow());
        return "marca/edit";
    }

    @GetMapping("/remove/{id}")
    public String remove(@PathVariable Integer id, Model model) {
        model.addAttribute("marca", marcaService.buscarPorId(id).orElseThrow());
        return "marca/delete";
    }

    @PostMapping("/delete")
    public String delete(Marca marca, RedirectAttributes attributes) {
        marcaService.eliminarPorId(marca.getIdMarca());
        attributes.addFlashAttribute("msg", "Marca eliminada correctamente");
        return "redirect:/marcas";
    }

    private void agregarNumerosDePagina(Model model, Page<Marca> marcas) {
        if (marcas.getTotalPages() > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(1, marcas.getTotalPages())
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }
    }
}