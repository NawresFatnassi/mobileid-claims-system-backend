package com.mobileid.repository;

import com.mobileid.document.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByOperatorEmail(String operatorEmail);
    List<Notification> findByRecipientEmail(String recipientEmail);
}
