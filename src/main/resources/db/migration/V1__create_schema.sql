CREATE TABLE user (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `first_name` VARCHAR(45) NOT NULL,
    `last_name` VARCHAR(45) NOT NULL,
    `pesel` VARCHAR(11) NULL,
    `email` VARCHAR(100) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone_number` VARCHAR(13) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `role` VARCHAR(45) NOT NULL,
    `status` VARCHAR(45) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `id_UNIQUE` (`id` ASC) VISIBLE)
    ENGINE = InnoDB;


CREATE TABLE account (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `currency` VARCHAR(45) NOT NULL,
    `cash_balance` DECIMAL(19,2) NOT NULL,
    `status` VARCHAR(45) NOT NULL,
    `account_number` VARCHAR(45) NOT NULL,
    `type` VARCHAR(45) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `user_id` BIGINT(20) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `id_UNIQUE` (`id` ASC) VISIBLE,
    INDEX `fk_account_user_idx` (`user_id` ASC) VISIBLE,
    CONSTRAINT `fk_account_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


CREATE TABLE transfer (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `type` VARCHAR(45) NOT NULL,
    `status` VARCHAR(45) NOT NULL,
    `amount` DECIMAL(19,2) NOT NULL,
    `currency` VARCHAR(45) NOT NULL,
    `title` VARCHAR(45) NULL,
    `idempotency_key` VARCHAR(45) NOT NULL,
    `failure_reason` VARCHAR(255) NULL,
    `created_at` DATETIME NOT NULL,
    `completed_at` DATETIME NULL,
    `initiated_by` BIGINT(20) NOT NULL,
    `to_account` BIGINT(20) NOT NULL,
    `from_account` BIGINT(20) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `id_UNIQUE` (`id` ASC) VISIBLE,
    INDEX `fk_transfer_user1_idx` (`initiated_by` ASC) VISIBLE,
    INDEX `fk_transfer_account1_idx` (`to_account` ASC) VISIBLE,
    INDEX `fk_transfer_account2_idx` (`from_account` ASC) VISIBLE,
    CONSTRAINT `fk_transfer_user1`
    FOREIGN KEY (`initiated_by`)
    REFERENCES `user` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_transfer_account1`
    FOREIGN KEY (`to_account`)
    REFERENCES `account` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_transfer_account2`
    FOREIGN KEY (`from_account`)
    REFERENCES `account` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
    ENGINE = InnoDB;


CREATE TABLE ledger_entry (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `amount` DECIMAL(19,2) NOT NULL,
    `cash_balance_after` DECIMAL(19,2) NOT NULL,
    `created_at` DATETIME NOT NULL,
    `transfer_id` BIGINT(20) NOT NULL,
    `account_id` BIGINT(20) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `id_UNIQUE` (`id` ASC) VISIBLE,
    INDEX `fk_ledger_entry_transfer1_idx` (`transfer_id` ASC) VISIBLE,
    INDEX `fk_ledger_entry_account1_idx` (`account_id` ASC) VISIBLE,
    CONSTRAINT `fk_ledger_entry_transfer1`
    FOREIGN KEY (`transfer_id`)
    REFERENCES `transfer` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_ledger_entry_account1`
    FOREIGN KEY (`account_id`)
    REFERENCES `account` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;