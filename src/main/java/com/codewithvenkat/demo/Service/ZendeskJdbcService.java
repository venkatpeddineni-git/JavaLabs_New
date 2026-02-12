package com.codewithvenkat.demo.Service;

import com.codewithvenkat.demo.DTO.TicketRequestDTO;
import com.codewithvenkat.demo.Model.Ticket;
import com.codewithvenkat.demo.Repository.ITicketDao;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ZendeskJdbcService implements ITicketService {

    @Autowired
    private ITicketDao ticketDao;

    @Value("${zendesk.url}")
    private String zendeskUrl;

    @Value("${zendesk.email}")
    private String zendeskEmail;

    @Value("${zendesk.token}")
    private String zendeskToken;

    @Override
    public HttpHeaders authHeaders() {
        String username = zendeskEmail + "/token";
        String auth = Base64.getEncoder().encodeToString((username + ":" + zendeskToken).getBytes(StandardCharsets.UTF_8));
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + auth);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }

    @Override
    public String getAllTickets() {
        String url = zendeskUrl + "/api/v2/tickets.json";
        RestTemplate rest = new RestTemplate();
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, entity, String.class);
        return resp.getBody();
    }

    @Override
    public String getTicketById(long ticketId) {
        String url = zendeskUrl + "/api/v2/tickets/" + ticketId + ".json";
        RestTemplate rest = new RestTemplate();
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, entity, String.class);
        return resp.getBody();
    }

    @Override
    public String getTicketStatus(long ticketId) {
        String body = getTicketById(ticketId);
        return body;
    }

    @Override
    public String createTicket(Map<String, Object> payload) {
        try {
            String url = zendeskUrl + "/api/v2/tickets.json";
            RestTemplate rest = new RestTemplate();
            HttpHeaders headers = authHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ObjectMapper mapper = new ObjectMapper();
            String body;
            if (payload != null && payload.containsKey("tickets")) {
                body = mapper.writeValueAsString(payload);
            } else {
                body = mapper.writeValueAsString(Collections.singletonMap("ticket", payload));
            }

            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = rest.exchange(url, HttpMethod.POST, entity, String.class);
            return resp.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create ticket: " + e.getMessage(), e);
        }
    }

    @Override
    public Object saveTicketUsingRepository(TicketRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("TicketRequestDTO cannot be null");
        }

        // Validate and extract subject using StringUtils
        String subject = StringUtils.trimToNull(dto.getSubject());
        if (StringUtils.isBlank(subject)) {
            throw new IllegalArgumentException("Subject is mandatory");
        }

        // Validate and extract description using StringUtils
        String description = null;
        if (MapUtils.isNotEmpty(dto.getComment())) {
            Object body = dto.getComment().get("body");
            if (body != null) {
                description = StringUtils.trimToNull(String.valueOf(body));
            }
        }
        if (description == null) {
            description = StringUtils.trimToNull(dto.getDescription());
        }

        // Validate and extract requester email using StringUtils
        String requesterEmail = null;
        if (MapUtils.isNotEmpty(dto.getRequester())) {
            Object email = dto.getRequester().get("email");
            if (email != null) {
                requesterEmail = StringUtils.trimToNull(String.valueOf(email));
            }
        }
        if (requesterEmail == null) {
            requesterEmail = StringUtils.trimToNull(dto.getRequesterEmail());
        }

        if (StringUtils.isBlank(requesterEmail)) {
            throw new IllegalArgumentException("Requester email is mandatory");
        }

        if (!requesterEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Requester email must be a valid email address");
        }

        // Extract status with default value using StringUtils
        String status = StringUtils.defaultIfBlank(StringUtils.trimToNull(dto.getStatus()), "new");

        // Extract and validate assigneeId
        Long assigneeId = dto.getAssigneeId();
        if (assigneeId == null) {
            throw new IllegalArgumentException("Assignee ID is mandatory");
        }
        if (assigneeId <= 0) {
            throw new IllegalArgumentException("Assignee ID must be a positive number");
        }

        Ticket ticket = new Ticket(subject, description, requesterEmail, status, LocalDateTime.now(), assigneeId);
        return ticketDao.createTicket(ticket);
    }

    @Override
    public Object getAllTicketsFromRepository() {
        return ticketDao.getAllTickets();
    }

    public Ticket getTicketByIdFromRepository(Long id) {
        return ticketDao.getTicketById(id);
    }

    public Ticket updateTicketInRepository(Long id, Map<String, Object> payload) {
        if (MapUtils.isEmpty(payload)) {
            throw new IllegalArgumentException("Payload cannot be null or empty");
        }

        // Extract ticket data from payload
        Map<String, Object> ticketMap = payload;
        if (payload.containsKey("ticket") && payload.get("ticket") instanceof Map) {
            ticketMap = (Map<String, Object>) payload.get("ticket");
        }

        // Convert Map to DTO
        ObjectMapper mapper = new ObjectMapper();
        TicketRequestDTO dto = mapper.convertValue(ticketMap, TicketRequestDTO.class);

        // Validate and extract subject
        String subject = dto.getSubject();
        if (StringUtils.isBlank(subject)) {
            throw new IllegalArgumentException("Subject is mandatory");
        }
        subject = StringUtils.trim(subject);

        // Validate and extract description
        String description = dto.getDescription();
        if (MapUtils.isNotEmpty(dto.getComment())) {
            Object body = dto.getComment().get("body");
            if (body != null && StringUtils.isNotBlank(String.valueOf(body))) {
                description = StringUtils.trim(String.valueOf(body));
            }
        }
        if (StringUtils.isNotBlank(description)) {
            description = StringUtils.trim(description);
        }

        // Validate and extract requester email
        String requesterEmail = dto.getRequesterEmail();
        if (MapUtils.isNotEmpty(dto.getRequester())) {
            Object email = dto.getRequester().get("email");
            if (email != null && StringUtils.isNotBlank(String.valueOf(email))) {
                requesterEmail = StringUtils.trim(String.valueOf(email));
            }
        }

        if (StringUtils.isBlank(requesterEmail)) {
            throw new IllegalArgumentException("Requester email is mandatory");
        }
        requesterEmail = StringUtils.trim(requesterEmail);

        if (!requesterEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Requester email must be a valid email address");
        }

        // Extract status with default value
        String status = StringUtils.defaultIfBlank(dto.getStatus(), "new");
        status = StringUtils.trim(status);

        // Extract and validate assigneeId
        Long assigneeId = dto.getAssigneeId();
        if (assigneeId == null) {
            throw new IllegalArgumentException("Assignee ID is mandatory");
        }
        if (assigneeId <= 0) {
            throw new IllegalArgumentException("Assignee ID must be a positive number");
        }

        Ticket ticket = new Ticket(subject, description, requesterEmail, status, null, assigneeId);
        int rowsAffected = ticketDao.updateTicket(id, ticket);

        if (rowsAffected > 0) {
            return ticketDao.getTicketById(id);
        }
        return null;
    }

    public boolean deleteTicketByIdFromRepository(Long id) {
        int rowsAffected = ticketDao.deleteTicketById(id);
        return rowsAffected > 0;
    }

    public int deleteAllTicketsFromRepository() {
        return ticketDao.deleteAllTickets();
    }

    public List<Ticket> getTicketsByAssigneeId(Long assigneeId) {
        if (assigneeId == null) {
            throw new IllegalArgumentException("Assignee ID cannot be null");
        }
        if (assigneeId <= 0) {
            throw new IllegalArgumentException("Assignee ID must be a positive number");
        }
        return ticketDao.getTicketsByAssigneeId(assigneeId);
    }

    public List<Ticket> getTicketsByStatus(String status) {
        if (StringUtils.isBlank(status)) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        return ticketDao.getTicketsByStatus(StringUtils.trim(status));
    }
}
