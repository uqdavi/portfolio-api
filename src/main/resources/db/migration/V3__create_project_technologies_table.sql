CREATE TABLE project_technologies (
    project_id    BIGINT NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    technology_id BIGINT NOT NULL REFERENCES technologies (id) ON DELETE RESTRICT,
    PRIMARY KEY (project_id, technology_id)
);

CREATE INDEX idx_project_technologies_technology_id
    ON project_technologies (technology_id);