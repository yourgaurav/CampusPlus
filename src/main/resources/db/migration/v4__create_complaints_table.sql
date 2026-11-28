CREATE TABLE complaints (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                            title VARCHAR(150) NOT NULL,

                            description VARCHAR(2000) NOT NULL,

                            location VARCHAR(255) NOT NULL,

                            category VARCHAR(50) NOT NULL,

                            status VARCHAR(50) NOT NULL DEFAULT 'OPEN',

                            priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM'
);