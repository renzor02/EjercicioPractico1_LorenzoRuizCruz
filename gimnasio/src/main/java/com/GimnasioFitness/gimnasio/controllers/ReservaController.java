package com.GimnasioFitness.gimnasio.controllers;

import com.GimnasioFitness.gimnasio.domain.Reserva;
import com.GimnasioFitness.gimnasio.service.ReservaService;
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
@RequestMapping("/reserva")
public class ReservaController {

    private final ReservaService reservaService;
    private final ServicioService servicioService;

    public ReservaController(ReservaService reservaService, ServicioService servicioService) {
        this.reservaService = reservaService;
        this.servicioService = servicioService;
    }

    @GetMapping("/listado")
    public String listado(Model modelo) {
        var listaReservas = reservaService.getReservas();
        var serviciosCargados = servicioService.getServicios();
        
        // Mapeo doble para evitar colapsos en Thymeleaf
        modelo.addAttribute("listaReservas", listaReservas);
        modelo.addAttribute("reservas", listaReservas);
        
        modelo.addAttribute("listaServicios", serviciosCargados);
        modelo.addAttribute("servicios", serviciosCargados);
        
        modelo.addAttribute("totalReservas", listaReservas.size());
        modelo.addAttribute("nuevaReserva", new Reserva());
        return "reserva/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Reserva reserva, RedirectAttributes atributosRedireccion) {
        reservaService.guardar(reserva);
        atributosRedireccion.addFlashAttribute("mensajeExito", "Reserva registrada correctamente.");
        return "redirect:/reserva/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idReserva, RedirectAttributes atributosRedireccion) {
        try {
            reservaService.eliminar(idReserva);
            atributosRedireccion.addFlashAttribute("mensajeExito", "Reserva integrada correctamente.");
        } catch (IllegalArgumentException e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "La reserva no existe.");
        } catch (Exception e) {
            atributosRedireccion.addFlashAttribute("mensajeError", "Error inesperado al eliminar la reserva.");
        }
        return "redirect:/reserva/listado";
    }

    @GetMapping("/modificar/{idReserva}")
    public String modificar(@PathVariable Integer idReserva, Model modelo, RedirectAttributes atributosRedireccion) {
        Optional<Reserva> reservaOpt = reservaService.getReserva(idReserva);
        if (reservaOpt.isEmpty()) {
            atributosRedireccion.addFlashAttribute("mensajeError", "La reserva no fue encontrada.");
            return "redirect:/reserva/listado";
        }
        
        var serviciosCargados = servicioService.getServicios();
        modelo.addAttribute("reserva", reservaOpt.get());
        modelo.addAttribute("listaServicios", serviciosCargados);
        modelo.addAttribute("servicios", serviciosCargados);
        return "reserva/modifica";
    }
}