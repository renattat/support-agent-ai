package com.renat.supportagent.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.renat.supportagent.client.dto.MailpitMessage;
import com.renat.supportagent.client.dto.MailpitMessageSummary;
import com.renat.supportagent.client.dto.MailpitMessagesResponse;
import com.renat.supportagent.config.InboxProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class MailpitClient {

    private final RestClient rest;
    private final String inboxAddress;

    public MailpitClient(RestClient.Builder restClientBuilder, InboxProperties props) {
        this.rest = restClientBuilder
                .baseUrl(props.baseUrl())
                .build();
        this.inboxAddress = props.address();
    }

    /**
     * Gets unread emails sent to the support mailbox (newest first).
     * It ignores emails sent FROM the support address.
     * This prevents the agent from reading and replying to its own messages,
     * avoiding an infinite loop.
     */
    public List<MailpitMessageSummary> listUnread(int limit) {
        String query = "is:unread to:%s !from:%s".formatted(inboxAddress, inboxAddress);
        MailpitMessagesResponse response = rest.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/search")
                        .queryParam("query", query)
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .body(MailpitMessagesResponse.class);
        return response != null ? response.messages() : List.of();
    }

    /**
     * Fetch a full message by id. Side effect: Mailpit marks the message as read.
     */
    public MailpitMessage getMessage(String id) {
        return rest.get()
                .uri("/api/v1/message/{id}", id)
                .retrieve()
                .body(MailpitMessage.class);
    }

    /**
     * Set the read flag for a single message. Used to put a message back to
     * unread when processing fails.
     */
    public void setRead(String id, boolean read){
        rest.put()
                .uri("/api/v1/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ReadUpdate(List.of(id), read))
                .retrieve()
                .toBodilessEntity();
    }

    private record ReadUpdate(
            @JsonProperty("IDs") List<String> ids,
            @JsonProperty("Read") boolean read
    ) {
    }






}
