package com.codewithvenkat.demo.Service;

import com.codewithvenkat.demo.DTO.TicketRequestDTO;
import com.codewithvenkat.demo.Model.Ticket;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Map;

public interface ITicketService {
    HttpHeaders authHeaders();

    String getAllTickets();

    String getTicketById(long ticketId);

    String getTicketStatus(long ticketId);

    String createTicket(Map<String, Object> payload);

    Object saveTicketUsingRepository(TicketRequestDTO dto);

    Object getAllTicketsFromRepository();

    default List<Ticket> getTicketsByAssigneeId(Long assigneeId) {
        throw new UnsupportedOperationException("Not implemented");
    }

    default List<Ticket> getTicketsByStatus(String status) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
