CREATE TABLE projects (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          description TEXT,
                          github_owner VARCHAR(255),
                          github_repo VARCHAR(255),
                          created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE tasks (
                       id BIGSERIAL PRIMARY KEY,
                       project_id BIGINT NOT NULL REFERENCES projects(id),
                       title VARCHAR(255) NOT NULL,
                       description TEXT,
                       status VARCHAR(20) NOT NULL DEFAULT 'TODO' CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE')),
                       priority VARCHAR(10) CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
                       due_date DATE,
                       created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);