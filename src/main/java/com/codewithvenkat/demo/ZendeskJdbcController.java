package com.codewithvenkat.demo;

import com.codewithvenkat.demo.DTO.TicketRequestDTO;
import com.codewithvenkat.demo.Model.Ticket;
import com.codewithvenkat.demo.Service.ZendeskJdbcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/zendesk/jdbc")
public class ZendeskJdbcController {

    @Autowired
    private ZendeskJdbcService zendeskJdbcService;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/ticket")
    public ResponseEntity<Object> createTicket(@RequestBody TicketRequestDTO dto) {
        try {
            Ticket saved = (Ticket) zendeskJdbcService.saveTicketUsingRepository(dto);
            return ResponseEntity.status(HttpStatus.OK).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping("/ticket/{id}")
    public ResponseEntity<Object> getTicketById(@PathVariable Long id) {
        try {
            Ticket ticket = zendeskJdbcService.getTicketByIdFromRepository(id);
            if (ticket != null) {
                return ResponseEntity.ok(ticket);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("error", "Ticket not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/tickets")
    public ResponseEntity<Object> getAllTickets() {
        try {
            return ResponseEntity.ok(zendeskJdbcService.getAllTicketsFromRepository());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("/ticket/{id}")
    public ResponseEntity<Object> updateTicket(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Ticket updated = zendeskJdbcService.updateTicketInRepository(id, payload);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("error", "Ticket not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @DeleteMapping("/ticket/{id}")
    public ResponseEntity<Object> deleteTicketById(@PathVariable Long id) {
        try {
            boolean deleted = zendeskJdbcService.deleteTicketByIdFromRepository(id);
            if (deleted) {
                return ResponseEntity.ok(Collections.singletonMap("message", "Ticket deleted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("error", "Ticket not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/tickets")
    public ResponseEntity<Object> deleteAllTickets() {
        try {
            int rowsDeleted = zendeskJdbcService.deleteAllTicketsFromRepository();
            return ResponseEntity.ok(Collections.singletonMap("message", rowsDeleted + " tickets deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/tickets/assignee/{assigneeId}")
    public ResponseEntity<Object> getTicketsByAssigneeId(@PathVariable Long assigneeId) {
        try {
            return ResponseEntity.ok(zendeskJdbcService.getTicketsByAssigneeId(assigneeId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/tickets/status/{status}")
    public ResponseEntity<Object> getTicketsByStatus(@PathVariable String status) {
        try {
            return ResponseEntity.ok(zendeskJdbcService.getTicketsByStatus(status));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
