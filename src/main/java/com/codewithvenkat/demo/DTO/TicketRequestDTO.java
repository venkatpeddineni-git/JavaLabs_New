package com.codewithvenkat.demo.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TicketRequestDTO {
    private String subject;
    private String description;
    private String requesterEmail;
    private String status;
    private Map<String, Object> comment;
    private Map<String, Object> requester;
    private Long assigneeId;

    public TicketRequestDTO() {
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public String getStatus() {
        return status;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getComment() {
        return comment;
    }

    public void setComment(Map<String, Object> comment) {
        this.comment = comment;
    }

    public Map<String, Object> getRequester() {
        return requester;
    }

    public void setRequester(Map<String, Object> requester) {
        this.requester = requester;
    }
}
