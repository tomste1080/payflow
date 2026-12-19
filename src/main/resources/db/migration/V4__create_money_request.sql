CREATE TABLE money_request(
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `requester_id` BIGINT(20) NOT NULL,
    `payer_id` BIGINT(20) NOT NULL,
    `amount` DECIMAL(19,2) NOT NULL,
    `currency` VARCHAR(3) NOT NULL,
    `title` VARCHAR(50) NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `resolved_at` DATETIME,
    `transfer_id` BIGINT(20),
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_money_request_requester`
    FOREIGN KEY (`requester_id`)
    REFERENCES `user` (`id`),
    CONSTRAINT `fk_money_request_payer`
    FOREIGN KEY (`payer_id`)
    REFERENCES `user` (`id`),
    CONSTRAINT `fk_money_request_transfer`
    FOREIGN KEY (`transfer_id`)
    REFERENCES `transfer` (`id`)
)
    ENGINE = InnoDB;