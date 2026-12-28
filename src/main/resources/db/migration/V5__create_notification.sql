CREATE TABLE notification(
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `message` VARCHAR(255) NOT NULL,
    `is_read` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` DATETIME NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    `transfer_id` BIGINT(20) NOT NULL UNIQUE,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_notification_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `user` (`id`),
    CONSTRAINT `fk_notification_transfer`
    FOREIGN KEY (`transfer_id`)
    REFERENCES `transfer` (`id`)
)
    ENGINE = InnoDB;