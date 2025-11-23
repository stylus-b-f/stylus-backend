package org.educational.stylus.app.persistent.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document", schema = "educational")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String filename;

    @Column(name = "folder_path", nullable = false)
    private String folderPath;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}