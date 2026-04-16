package com.searchplatform.productservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.core.ApiFuture;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProductEventProducer {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.pubsub.topic}")
    private String topicId;

    @Value("${gcp.pubsub.emulator-host}")
    private String emulatorHost;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Publisher publisher;
    private ManagedChannel channel;

    private Publisher getPublisher() throws Exception {
        if (publisher == null) {
            channel = ManagedChannelBuilder
                    .forTarget(emulatorHost)
                    .usePlaintext()
                    .build();

            publisher = Publisher.newBuilder(ProjectTopicName.of(projectId, topicId))
                    .setChannelProvider(
                            FixedTransportChannelProvider.create(
                                    GrpcTransportChannel.create(channel)
                            )
                    )
                    .setCredentialsProvider(NoCredentialsProvider.create())
                    .build();
        }
        return publisher;
    }

    public void publishProductCreated(ProductCreatedEvent event) {
        try {
            System.out.println("===== PUBSUB PUBLISH START =====");
            System.out.println("Project ID: " + projectId);
            System.out.println("Topic ID: " + topicId);
            System.out.println("Emulator Host: " + emulatorHost);

            String json = objectMapper.writeValueAsString(event);
            System.out.println("Payload JSON: " + json);

            PubsubMessage message = PubsubMessage.newBuilder()
                    .setData(ByteString.copyFromUtf8(json))
                    .build();

            ApiFuture<String> future = getPublisher().publish(message);

            System.out.println("Waiting for Pub/Sub publish ack...");
            String messageId = future.get();

            System.out.println("Published successfully to Pub/Sub. Message ID = " + messageId);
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
            if (channel != null) {
                channel.shutdownNow();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}