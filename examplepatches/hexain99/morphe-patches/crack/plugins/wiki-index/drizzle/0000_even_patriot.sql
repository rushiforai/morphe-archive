CREATE TABLE `documents` (
	`name` text PRIMARY KEY NOT NULL,
	`text` text NOT NULL
);
--> statement-breakpoint
CREATE TABLE `work` (
	`story` text PRIMARY KEY NOT NULL,
	`name` text NOT NULL,
	`main` text NOT NULL,
	`version` text NOT NULL,
	`docs` text NOT NULL,
	`foreign_pages` integer NOT NULL,
	`at` integer NOT NULL
);
