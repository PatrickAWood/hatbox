CREATE TABLE IF NOT EXISTS `person` (
	`id` int NOT NULL AUTO_INCREMENT,
	`firstName` varchar(100) NOT NULL,
	`surname` varchar(100) NOT NULL,
	PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `address` (
	`id` int NOT NULL AUTO_INCREMENT,
    `personId` int NOT NULL,
	`street` varchar(100) NOT NULL,
	PRIMARY KEY (`id`)
);