package com.codewithvenkat.demo.Repository;

import com.codewithvenkat.demo.Model.Ticket;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TicketDao implements ITicketDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_TICKET_SQL =
        "INSERT INTO tickets (subject, description, requester_email, status, created_at, assignee_id) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_TICKETS_SQL =
        "SELECT id, subject, description, requester_email, status, created_at, assignee_id FROM tickets";

    private static final String SELECT_TICKET_BY_ID_SQL =
        "SELECT id, subject, description, requester_email, status, created_at, assignee_id FROM tickets WHERE id = ?";

    private static final String UPDATE_TICKET_SQL =
        "UPDATE tickets SET subject = ?, description = ?, requester_email = ?, status = ?, assignee_id = ? WHERE id = ?";

    private static final String DELETE_TICKET_BY_ID_SQL =
        "DELETE FROM tickets WHERE id = ?";

    private static final String DELETE_ALL_TICKETS_SQL =
        "DELETE FROM tickets";

    private static final String SELECT_TICKETS_BY_ASSIGNEE_ID_SQL =
        "SELECT id, subject, description, requester_email, status, created_at, assignee_id FROM tickets WHERE assignee_id = ?";

    private static final String SELECT_TICKETS_BY_STATUS_SQL =
        "SELECT id, subject, description, requester_email, status, created_at, assignee_id FROM tickets WHERE status = ?";

    private final RowMapper<Ticket> ticketRowMapper = new RowMapper<Ticket>() {
        @Override
        public Ticket mapRow(ResultSet rs, int rowNum) throws SQLException {
            Ticket ticket = new Ticket();
            ticket.setId(rs.getLong("id"));
            ticket.setSubject(rs.getString("subject"));
            ticket.setDescription(rs.getString("description"));
            ticket.setRequesterEmail(rs.getString("requester_email"));
            ticket.setStatus(rs.getString("status"));

            Timestamp timestamp = rs.getTimestamp("created_at");
            if (timestamp != null) {
                ticket.setCreatedAt(timestamp.toLocalDateTime());
            }

            Long assigneeId = rs.getObject("assignee_id", Long.class);
            if (assigneeId != null) {
                ticket.setAssigneeId(assigneeId);
            }

            return ticket;
        }
    };

    public Ticket createTicket(Ticket ticket) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT_TICKET_SQL, new String[]{"id"});
            ps.setString(1, ticket.getSubject());
            ps.setString(2, ticket.getDescription());
            ps.setString(3, ticket.getRequesterEmail());
            ps.setString(4, ticket.getStatus());
            ps.setTimestamp(5, ticket.getCreatedAt() != null ? Timestamp.valueOf(ticket.getCreatedAt()) : Timestamp.valueOf(LocalDateTime.now()));
            ps.setObject(6, ticket.getAssigneeId());
            return ps;
        }, keyHolder);

        ticket.setId(keyHolder.getKey().longValue());
        return ticket;
    }

    public List<Ticket> getAllTickets() {
        return jdbcTemplate.query(SELECT_ALL_TICKETS_SQL, ticketRowMapper);
    }

    public Ticket getTicketById(Long id) {
        List<Ticket> tickets = jdbcTemplate.query(SELECT_TICKET_BY_ID_SQL, ticketRowMapper, id);
        return tickets.isEmpty() ? null : tickets.get(0);
    }

    public int updateTicket(Long id, @NonNull Ticket ticket) {
        return jdbcTemplate.update(UPDATE_TICKET_SQL,
            ticket.getSubject(),
            ticket.getDescription(),
            ticket.getRequesterEmail(),
            ticket.getStatus(),
            ticket.getAssigneeId(),
            id);
    }

    public int deleteTicketById(Long id) {
        return jdbcTemplate.update(DELETE_TICKET_BY_ID_SQL, id);
    }

    public int deleteAllTickets() {
        return jdbcTemplate.update(DELETE_ALL_TICKETS_SQL);
    }

    @Override
    public List<Ticket> getTicketsByAssigneeId(Long assigneeId) {
        return jdbcTemplate.query(SELECT_TICKETS_BY_ASSIGNEE_ID_SQL, ticketRowMapper, assigneeId);
    }

    @Override
    public List<Ticket> getTicketsByStatus(String status) {
        return jdbcTemplate.query(SELECT_TICKETS_BY_STATUS_SQL, ticketRowMapper, status);
    }
}
