CREATE TABLE IF NOT EXISTS `message` (
	`id` integer PRIMARY KEY NOT NULL,
	`message_id` text NOT NULL,
	`kind` text NOT NULL,
	`chat_id` text NOT NULL,
	`original` text NOT NULL,
	`blocks` text NOT NULL,
	`text` text NOT NULL,
	`attempts` integer NOT NULL
);
--> statement-breakpoint
CREATE UNIQUE INDEX IF NOT EXISTS `message_message_id_unique` ON `message` (`message_id`);--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `room_plugin` (
	`kind` text NOT NULL,
	`chat_id` text NOT NULL,
	`plugin_id` text NOT NULL,
	`place` integer,
	`on` integer,
	PRIMARY KEY(`kind`, `chat_id`, `plugin_id`)
);
