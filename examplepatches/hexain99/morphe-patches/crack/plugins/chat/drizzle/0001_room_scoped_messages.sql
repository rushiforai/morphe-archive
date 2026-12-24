DROP INDEX `message_message_id_unique`;--> statement-breakpoint
CREATE UNIQUE INDEX `message_kind_chat_id_message_id_unique` ON `message` (`kind`,`chat_id`,`message_id`);