package com.codewithvenkat.demo.Service;
import com.codewithvenkat.demo.DTO.TicketRequestDTO;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import com.codewithvenkat.demo.Model.Ticket;
import com.codewithvenkat.demo.Repository.TicketRepository;
import java.time.LocalDateTime;

@Service
public class ZendeskService implements ITicketService {

    @Autowired(required = false)
    private TicketRepository ticketRepository;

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
        return body; // consumer can parse JSON; kept simple to avoid adding models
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
         if (ticketRepository == null) {
             throw new IllegalStateException("TicketRepository is not available");
         }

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
         return ticketRepository.save(ticket);
     }

     @Override
     public Object getAllTicketsFromRepository() {
         if (ticketRepository == null) {
             throw new IllegalStateException("TicketRepository is not available");
         }
         return ticketRepository.findAll();
     }

     @Override
     public List<Ticket> getTicketsByAssigneeId(Long assigneeId) {
         throw new UnsupportedOperationException("Not implemented");
     }

     @Override
     public List<Ticket> getTicketsByStatus(String status) {
         throw new UnsupportedOperationException("Not implemented");
     }
}
