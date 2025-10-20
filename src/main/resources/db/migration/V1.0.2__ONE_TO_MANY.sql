-- One to Many
CREATE TABLE t_blog_post
(
    id                     BIGSERIAL    NOT NULL PRIMARY KEY,
    title                  VARCHAR(255) NOT NULL UNIQUE,
    content                TEXT         NOT NULL,
    last_updated_timestamp TIMESTAMP    NOT NULL
);

CREATE TABLE t_blog_post_tag
(
    id           BIGSERIAL    NOT NULL PRIMARY KEY,
    blog_post_id BIGINT       NOT NULL REFERENCES t_blog_post (id),
    tag          VARCHAR(100) NOT NULL,
    UNIQUE (blog_post_id, tag)
);
