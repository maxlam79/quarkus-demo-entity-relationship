CREATE TABLE t_client
(
    id         UUID         NOT NULL PRIMARY KEY,
    first_name VARCHAR(250) NOT NULL,
    last_name  VARCHAR(250) NOT NULL
);

CREATE TABLE t_client_contact
(
    id     UUID         NOT NULL PRIMARY KEY REFERENCES t_client (id),
    email  VARCHAR(250) NOT NULL UNIQUE,
    mobile VARCHAR(250) NOT NULL UNIQUE
);
