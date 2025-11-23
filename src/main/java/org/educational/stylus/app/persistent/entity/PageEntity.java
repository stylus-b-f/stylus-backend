package org.educational.stylus.app.persistent.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pages", schema = "educational")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageEntity {

    @Id
    private UUID id;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Column(name = "page_number", nullable = false)
    private int pageNumber;

    @Column(name = "text_generate_ai", columnDefinition = "TEXT")
    private String textGenerateAI;

    @Column(name = "user_text", columnDefinition = "TEXT")
    private String userText;

    @Column
    private Integer rating;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}