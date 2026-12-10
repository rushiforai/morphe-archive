package app.morphe.extension.syncforreddit.http;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import app.morphe.extension.syncforreddit.help.HelpDocument;

/**
 * Reads every page in {@code docs/help/} the way Sync will, so a page written in a way the app
 * does not understand fails here rather than drawing as something half-formed on a device.
 *
 * <p>Pass the folder as the first argument.
 */
public final class HelpDocumentTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        File folder = new File(args[0]);
        File[] pages = folder.listFiles((dir, name) -> name.endsWith(".md"));
        check(pages != null && pages.length > 0, "there are help pages in " + folder);
        for (File page : pages) {
            readsWhole(page);
        }
        theS3PageChoosesProviders(new File(folder, "s3-backups.md"));
        readsLines();
        System.out.println("HelpDocumentTest: " + checks + " checks passed over "
                + pages.length + " pages");
    }

    /** Every page has a title, and no option, step, or callout comes out empty. */
    private static void readsWhole(File page) throws Exception {
        HelpDocument document = HelpDocument.parse(
                new String(Files.readAllBytes(page.toPath()), StandardCharsets.UTF_8));
        check(!document.title.isEmpty(), page.getName() + " opens with a # title");
        check(!document.blocks.isEmpty(), page.getName() + " has something under its title");
        noneEmpty(page.getName(), document.blocks);
    }

    private static void noneEmpty(String where, List<HelpDocument.Block> blocks) {
        for (HelpDocument.Block block : blocks) {
            if (block instanceof HelpDocument.Choice) {
                HelpDocument.Choice choice = (HelpDocument.Choice) block;
                check(choice.options.size() >= 2, where + ": a choice with fewer than two options");
                for (HelpDocument.Option option : choice.options) {
                    check(!option.blocks.isEmpty(), where + ": " + option.title + " is empty");
                    noneEmpty(where + " / " + option.title, option.blocks);
                }
            } else if (block instanceof HelpDocument.ListBlock) {
                for (List<HelpDocument.Block> item : ((HelpDocument.ListBlock) block).items) {
                    check(!item.isEmpty(), where + ": an empty list item");
                    noneEmpty(where, item);
                }
            } else if (block instanceof HelpDocument.Callout) {
                check(!((HelpDocument.Callout) block).blocks.isEmpty(), where + ": an empty callout");
            } else if (block instanceof HelpDocument.Paragraph) {
                String text = ((HelpDocument.Paragraph) block).text;
                check(!text.contains("<!--"), where + ": a comment drawn as words: " + text);
                check(!text.contains("```"), where + ": a fence drawn as words: " + text);
            }
        }
    }

    private static void theS3PageChoosesProviders(File page) throws Exception {
        HelpDocument document = HelpDocument.parse(
                new String(Files.readAllBytes(page.toPath()), StandardCharsets.UTF_8));
        HelpDocument.Choice choice = null;
        for (HelpDocument.Block block : document.blocks) {
            if (block instanceof HelpDocument.Choice) {
                choice = (HelpDocument.Choice) block;
            }
        }
        check(choice != null, "the S3 page offers a choice");
        HelpDocument.Option garage = choice.options.get(0);
        check(garage.title.equals("Garage") && !garage.untested, "Garage is first and tested");
        for (int at = 1; at < choice.options.size(); at++) {
            check(choice.options.get(at).untested,
                    choice.options.get(at).title + " is marked untested");
            check(!choice.options.get(at).title.contains("("), "the badge is taken off the title");
        }

        // Garage's steps: a numbered list whose items hold code and bullets of their own.
        HelpDocument.Block steps = null;
        for (HelpDocument.Block block : garage.blocks) {
            if (block instanceof HelpDocument.ListBlock
                    && ((HelpDocument.ListBlock) block).numbered) {
                steps = block;
            }
        }
        check(steps != null, "Garage has numbered steps");
        List<List<HelpDocument.Block>> items = ((HelpDocument.ListBlock) steps).items;
        check(items.size() == 5, "Garage has five steps, not " + items.size());
        check(items.get(0).get(1) instanceof HelpDocument.Code, "step one holds its command");
        check(((HelpDocument.Code) items.get(0).get(1)).text
                .equals("garage bucket create sync-backups"), "the command is dedented");
        check(items.get(3).get(1) instanceof HelpDocument.ListBlock, "step four holds bullets");
    }

    private static void readsLines() {
        List<HelpDocument.Run> runs = HelpDocument.inline(
                "Set **Region** to `auto`, then see [Garage](https://garagehq.deuxfleurs.fr).");
        check(runs.size() == 7, "seven runs, not " + runs.size());
        check(runs.get(1).bold && runs.get(1).text.equals("Region"), "bold");
        check(runs.get(3).code && runs.get(3).text.equals("auto"), "code");
        check("https://garagehq.deuxfleurs.fr".equals(runs.get(5).link), "a link");
    }

    private static void check(boolean holds, String what) {
        if (!holds) {
            throw new AssertionError(what);
        }
        checks++;
    }
}
