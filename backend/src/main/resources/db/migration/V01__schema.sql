CREATE TABLE user_
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY,
    name VARCHAR(255) UNIQUE NOT NULL,
    CONSTRAINT pk_user PRIMARY KEY (id)
);

CREATE TABLE post
(
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    author_id      BIGINT                      NOT NULL,
    text           VARCHAR(280)                NOT NULL,
    created_at_utc TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_post PRIMARY KEY (id)
);

ALTER TABLE post
    ADD CONSTRAINT FK_POST_ON_AUTHOR FOREIGN KEY (author_id) REFERENCES user_ (id);
