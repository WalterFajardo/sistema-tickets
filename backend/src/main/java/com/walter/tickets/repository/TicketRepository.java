package com.walter.tickets.repository;

import com.walter.tickets.model.Ticket;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Trae creador y asignado en la misma consulta: evita el N+1
    @EntityGraph(attributePaths = {"creador", "asignado"})
    List<Ticket> findByCreadorEmailOrderByFechaCreacionDesc(String email);

    @EntityGraph(attributePaths = {"creador", "asignado"})
    List<Ticket> findAllByOrderByFechaCreacionDesc();
}