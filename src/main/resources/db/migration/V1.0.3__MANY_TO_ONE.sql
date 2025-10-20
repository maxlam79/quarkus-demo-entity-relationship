-- Many-To-One
CREATE TABLE t_project_status
(
    id          BIGINT       NOT NULL PRIMARY KEY,
    status_name varchar(250) NOT NULL UNIQUE
);

INSERT INTO t_project_status
VALUES (1, 'Planning');
INSERT INTO t_project_status
VALUES (2, 'Work In Progress');
INSERT INTO t_project_status
VALUES (3, 'Completed');
INSERT INTO t_project_status
VALUES (4, 'Canceled');

CREATE TABLE t_project
(
    id                UUID         NOT NULL PRIMARY KEY,
    project_name      VARCHAR(250) NOT NULL UNIQUE,
    project_status_id BIGINT       NOT NULL REFERENCES t_project_status (id)
);
