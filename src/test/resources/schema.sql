CREATE SEQUENCE url_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE urls (
                      id BIGINT NOT NULL,
                      original_url VARCHAR(255) NOT NULL,
                      short_code VARCHAR(255) NOT NULL,
                      expires_at TIMESTAMP,
                      CONSTRAINT pk_urls PRIMARY KEY (id),
                      CONSTRAINT uk_urls_original_url UNIQUE (original_url),
                      CONSTRAINT uk_urls_short_code UNIQUE (short_code)
);