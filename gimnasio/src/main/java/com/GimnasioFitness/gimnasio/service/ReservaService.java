package com.GimnasioFitness.gimnasio.service;

import com.GimnasioFitness.gimnasio.domain.Reserva;
import com.GimnasioFitness.gimnasio.repository.ReservaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;

    public ReservaService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public List<Reserva> getReservas() {
        return reservaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Reserva> getReserva(Integer idReserva) {
        return reservaRepository.findById(idReserva);
    }

    @Transactional
    public void guardar(Reserva reserva) {
        reservaRepository.save(reserva);
    }

    @Transactional
    public void eliminar(Integer idReserva) {
        if (!reservaRepository.existsById(idReserva)) {
            throw new IllegalArgumentException("La reserva con ID " + idReserva + " no existe.");
        }
        try {
            reservaRepository.deleteById(idReserva);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la reserva.", e);
        }
    }
}