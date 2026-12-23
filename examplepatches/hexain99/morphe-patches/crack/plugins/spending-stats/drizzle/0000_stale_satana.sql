CREATE TABLE IF NOT EXISTS `charge` (
	`account` text NOT NULL,
	`at` integer NOT NULL,
	`kind` text NOT NULL,
	`title` text NOT NULL,
	`total` integer NOT NULL,
	`thinking` integer NOT NULL,
	`wiki` integer NOT NULL,
	PRIMARY KEY(`account`, `at`)
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `chat` (
	`id` text PRIMARY KEY NOT NULL,
	`account` text NOT NULL,
	`story_id` text NOT NULL,
	`story` text NOT NULL,
	`messaged_at` text NOT NULL
);
--> statement-breakpoint
CREATE INDEX IF NOT EXISTS `chat_account` ON `chat` (`account`);--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `chat_list` (
	`account` text PRIMARY KEY NOT NULL,
	`newest` integer NOT NULL,
	`oldest` integer NOT NULL,
	`cursor` text
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `chat_read` (
	`chat_id` text PRIMARY KEY NOT NULL,
	`messaged_at` text NOT NULL,
	`newest` integer NOT NULL,
	`oldest` integer NOT NULL,
	`cursor` text
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `history_read` (
	`account` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `payment` (
	`account` text NOT NULL,
	`at` integer NOT NULL,
	`total` integer NOT NULL,
	`status` text NOT NULL,
	PRIMARY KEY(`account`, `at`)
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `prices` (
	`account` text PRIMARY KEY NOT NULL,
	`read_at` integer NOT NULL,
	`modes` text NOT NULL,
	`note_price` integer NOT NULL
);
--> statement-breakpoint
CREATE TABLE IF NOT EXISTS `reply` (
	`id` text PRIMARY KEY NOT NULL,
	`account` text NOT NULL,
	`story` text NOT NULL,
	`start` integer NOT NULL,
	`mode_id` text NOT NULL
);
--> statement-breakpoint
CREATE INDEX IF NOT EXISTS `reply_account_start` ON `reply` (`account`,`start`);