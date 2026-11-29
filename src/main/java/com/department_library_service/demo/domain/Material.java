package com.department_library_service.demo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.*;

@Entity
@Table (name = "materials")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode (onlyExplicitlyIncluded = true)
public class Material {

    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column (nullable = false)
    private String title;

    @Column (nullable = false, length = 500)
    private String authors;

    @Column (name = "publication_year", nullable = false)
    private Integer publicationYear;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "discipline_id", nullable = false)
    private Discipline discipline;

    @Column (columnDefinition = "TEXT")
    private String description;

    @Column (name = "file_name", nullable = false)
    private String fileName;

    @Column (name = "file_type", nullable = false, length = 100)
    private String fileType;

    @Column (name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Column (name = "file_storage_path", nullable = false, length = 500)
    private String fileStoragePath;

    @Builder.Default
    @Column (nullable = false)
    private boolean hidden = false;

    @Builder.Default
    @Column (name = "downloads_count", nullable = false)
    private Long downloadsCount = 0L;

    @Column (name = "created_at", nullable = false, updatable = false)
    @Setter (AccessLevel.NONE)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}