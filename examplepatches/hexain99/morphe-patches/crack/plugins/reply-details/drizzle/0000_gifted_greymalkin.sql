CREATE TABLE IF NOT EXISTS `documents` (
	`name` text PRIMARY KEY NOT NULL,
	`text` text NOT NULL
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `reply_cost` (
	`chat_id` text NOT NULL,
	`message_id` text NOT NULL,
	`cost` integer,
	PRIMARY KEY(`chat_id`, `message_id`)
);
