package com.searchplatform.productservice.config;

import com.google.api.gax.rpc.AlreadyExistsException;
import com.google.cloud.pubsub.v1.TopicAdminClient;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.Topic;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PubSubTopicConfig {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.pubsub.topic}")
    private String topicId;

    @PostConstruct
    public void setupTopic() {
        try {
            System.out.println("===== PRODUCT SERVICE TOPIC SETUP =====");
            System.out.println("Project ID: " + projectId);
            System.out.println("Topic ID: " + topicId);
            System.out.println("=======================================");

            try (TopicAdminClient topicAdminClient = TopicAdminClient.create()) {

                ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);

                try {
                    topicAdminClient.createTopic(topicName);
                    System.out.println("Created topic: " + topicId);
                } catch (AlreadyExistsException e) {
                    System.out.println("Topic already exists: " + topicId);
                }

                Topic topic = topicAdminClient.getTopic(topicName);
                System.out.println("Verified topic exists: " + topic.getName());
            }

        } catch (Exception e) {
            System.out.println("FAILED to setup topic in product-service");
            e.printStackTrace();
        }
    }
}