package com.GimnasioFitness.gimnasio.controllers;

import com.GimnasioFitness.gimnasio.domain.Servicio;
import com.GimnasioFitness.gimnasio.service.CategoriaService;
import com.GimnasioFitness.gimnasio.service.ServicioService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/servicio")
public class ServicioController {

    private final ServicioService servicioService;
    private final CategoriaService categoriaService;

    public ServicioController(ServicioService servicioService, CategoriaService categoriaService) {
        this.servicioService = servicioService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(Model modelo) {
        var listaServicios = servicioService.getServicios();
        var categoriasCargadas = categoriaService.getCategorias();
        
        // Mapeo duplicado para asegurar compatibilidad con las vistas Thymeleaf
        modelo.addAttribute("listaServicios", listaServicios);
        modelo.addAttribute("servicios", listaServicios);
        
        modelo.addAttribute("listaCategorias", categoriasCargadas);
        modelo.addAttribute("categorias", categoriasCargadas);
        
        modelo.addAttribute("totalServicios", listaServicios.size());
        modelo.addAttribute("nuevoServicio", new Servicio());
        return "servicio/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Servicio servicio, RedirectAttributes atributosRedireccion) {
        servicioService.guardar(servicio);
        atributosRedireccion.addFlashAttribute("mensajeExito", "Servicio guardado correctamente.");
        return "redirect:/servicio/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idServicio, RedirectAttributes atributosRedireccion) {
        try {
            servicioService.eliminar(idServicio);
            atributosRedireccion.addFlashAttribute("mensajeExito", "Servicio eliminado correctamente.");
        } catch (IllegalArgumentException e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "El servicio no existe.");
        } catch (IllegalStateException e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "No se puede eliminar: tiene reservas asociadas.");
        } catch (Exception e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "Error inesperado al eliminar el servicio.");
        }
        return "redirect:/servicio/listado";
    }

    @GetMapping("/modificar/{idServicio}")
    public String modificar(@PathVariable Integer idServicio, Model modelo, RedirectAttributes atributosRedireccion) {
        Optional<Servicio> servicioOpt = servicioService.getServicio(idServicio);
        if (servicioOpt.isEmpty()) {
            atributosRedireccion.addFlashAttribute("mensajeError", "El servicio no fue encontrado.");
            return "redirect:/servicio/listado";
        }
        
        var categoriasCargadas = categoriaService.getCategorias();
        modelo.addAttribute("servicio", servicioOpt.get());
        modelo.addAttribute("listaCategorias", categoriasCargadas);
        modelo.addAttribute("categorias", categoriasCargadas);
        return "servicio/modifica";
    }
}