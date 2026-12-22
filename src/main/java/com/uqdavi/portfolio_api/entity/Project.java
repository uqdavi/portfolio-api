package com.uqdavi.portfolio_api.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "repo_url", nullable = false, length = 500)
    private String repoUrl;

    @Column(name = "live_url", length = 500)
    private String liveUrl;

    @Column(nullable = false)
    private boolean vibecoded;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToMany
    @JoinTable(
            name = "project_technologies",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "technology_id"))
    private Set<Technology> technologies = new HashSet<>();

    protected Project() {
        // required by JPA
    }

    public Project(String title, String description, String imageUrl, String repoUrl,
                   String liveUrl, boolean vibecoded, int displayOrder,
                   Set<Technology> technologies) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.repoUrl = repoUrl;
        this.liveUrl = liveUrl;
        this.vibecoded = vibecoded;
        this.displayOrder = displayOrder;
        this.technologies.addAll(technologies);
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void update(String title, String description, String imageUrl, String repoUrl,
                       String liveUrl, boolean vibecoded, int displayOrder,
                       Set<Technology> technologies) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.repoUrl = repoUrl;
        this.liveUrl = liveUrl;
        this.vibecoded = vibecoded;
        this.displayOrder = displayOrder;
        this.technologies.clear();
        this.technologies.addAll(technologies);
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getRepoUrl() { return repoUrl; }
    public String getLiveUrl() { return liveUrl; }
    public boolean isVibecoded() { return vibecoded; }
    public int getDisplayOrder() { return displayOrder; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public Set<Technology> getTechnologies() {
        return Collections.unmodifiableSet(technologies);
    }

}
