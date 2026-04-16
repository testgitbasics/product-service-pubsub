package com.searchplatform.productservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.core.ApiFuture;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProductEventProducer {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.pubsub.topic}")
    private String topicId;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Publisher publisher;

    private synchronized Publisher getPublisher() throws Exception {
        if (publisher == null) {
            publisher = Publisher
                    .newBuilder(ProjectTopicName.of(projectId, topicId))
                    .build();
        }
        return publisher;
    }

    public void publishProductCreated(ProductCreatedEvent event) {
        try {
            System.out.println("===== PUBSUB PUBLISH START =====");
            System.out.println("Project ID: " + projectId);
            System.out.println("Topic ID: " + topicId);

            String json = objectMapper.writeValueAsString(event);
            System.out.println("Payload JSON: " + json);

            PubsubMessage message = PubsubMessage.newBuilder()
                    .setData(ByteString.copyFromUtf8(json))
                    .putAttributes("eventType", "PRODUCT_CREATED") // optional but recommended
                    .build();

            ApiFuture<String> future = getPublisher().publish(message);

            String messageId = future.get();

            System.out.println("Published successfully. Message ID = " + messageId);
            System.out.println("===== PUBSUB PUBLISH END =====");

        } catch (Exception e) {
            System.out.println("===== PUBSUB PUBLISH FAILED =====");
            e.printStackTrace();
            throw new RuntimeException("Failed to publish ProductCreatedEvent", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (publisher != null) {
                publisher.shutdown();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}