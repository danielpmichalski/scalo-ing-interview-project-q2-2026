package com.example.notifier.domain;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.ArrayList;
import java.util.List;

@Container(containerName = "templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplate {

    @Id
    @PartitionKey
    private String id;

    private String name;
    private String subject;
    private String body;
    private boolean active;

    @Builder.Default
    private List<Recipient> recipients = new ArrayList<>();

    @Builder.Default
    private List<Rule> rules = new ArrayList<>();
}
