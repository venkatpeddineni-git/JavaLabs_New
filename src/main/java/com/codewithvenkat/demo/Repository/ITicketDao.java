package com.codewithvenkat.demo.Repository;
import com.codewithvenkat.demo.Model.Ticket;
import lombok.NonNull;
import java.util.List;

public interface ITicketDao {
    Ticket createTicket(Ticket ticket);
    List<Ticket> getAllTickets();
    Ticket getTicketById(Long id);
    int updateTicket(Long id, @NonNull Ticket ticket);
    int deleteTicketById(Long id);
    int deleteAllTickets();
    List<Ticket> getTicketsByAssigneeId(Long assigneeId);
    List<Ticket> getTicketsByStatus(String status);
}
