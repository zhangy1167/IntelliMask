CREATE TABLE IF NOT EXISTS desensitize_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_name VARCHAR(100),
    regex_pattern VARCHAR(500),
    mask_strategy VARCHAR(50),
    is_enable TINYINT DEFAULT 1,
    sort_num INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS desensitize_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255),
    data_type VARCHAR(20),
    handle_strategy VARCHAR(50),
    handle_time TIMESTAMP,
    cost_time INT,
    operator_ip VARCHAR(50)
);
