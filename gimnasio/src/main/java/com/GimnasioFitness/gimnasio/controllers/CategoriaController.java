package com.GimnasioFitness.gimnasio.controllers;

import com.GimnasioFitness.gimnasio.domain.Categoria;
import com.GimnasioFitness.gimnasio.service.CategoriaService;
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
@RequestMapping("/categoria")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(Model modelo) {
        var listaCategorias = categoriaService.getCategorias();
        // Mapeamos ambos nombres para evitar que Thymeleaf lance un Error 500 si busca 'categorias'
        modelo.addAttribute("listaCategorias", listaCategorias);
        modelo.addAttribute("categorias", listaCategorias); 
        
        modelo.addAttribute("totalCategorias", listaCategorias.size());
        modelo.addAttribute("nuevaCategoria", new Categoria());
        return "categoria/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Categoria categoria, RedirectAttributes atributosRedireccion) {
        categoriaService.guardar(categoria);
        atributosRedireccion.addFlashAttribute("mensajeExito", "Categoría guardada correctamente.");
        return "redirect:/categoria/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idCategoria, RedirectAttributes atributosRedireccion) {
        try {
            categoriaService.eliminar(idCategoria);
            atributosRedireccion.addFlashAttribute("mensajeExito", "Categoría eliminada correctamente.");
        } catch (IllegalArgumentException e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "La categoría no existe.");
        } catch (IllegalStateException e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "No se puede eliminar: tiene servicios asociados.");
        } catch (Exception e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "Error inesperado al eliminar la categoría.");
        }
        return "redirect:/categoria/listado";
    }

    @GetMapping("/modificar/{idCategoria}")
    public String modificar(@PathVariable Integer idCategoria, Model modelo, RedirectAttributes atributosRedireccion) {
        Optional<Categoria> categoriaOpt = categoriaService.getCategoria(idCategoria);
        if (categoriaOpt.isEmpty()) {
            atributosRedireccion.addFlashAttribute("mensajeError", "La categoría no fue encontrada.");
            return "redirect:/categoria/listado";
        }
        modelo.addAttribute("categoria", categoriaOpt.get());
        return "categoria/modifica";
    }
}