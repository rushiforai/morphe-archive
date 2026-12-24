package app.x70ny0.extension.tvi;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The edits made to TVI Player's web app bundle (index.js) as it is loaded. The bundle is minified
 * and its short identifiers change with every build, so each rule matches the stable parts (URLs,
 * property names, messages) and leaves identifiers as wildcards. A rule that no longer matches is
 * reported by name and the others still apply.
 *
 * Plain Java with no Android classes, so the rules can be run against a saved bundle on a desktop.
 */
public final class WebAppPatches {
    /** One identifier of the minified bundle. */
    private static final String ID = "[\\w$]+";

    private static final class Rule {
        final String name;
        final Pattern pattern;
        final String replacement;
        final int expected;

        Rule(String name, String regex, String replacement, int expected) {
            this.name = name;
            this.pattern = Pattern.compile(regex, Pattern.DOTALL);
            this.replacement = replacement;
            this.expected = expected;
        }
    }

    private static final Rule[] RULES = {
        // Consent manager loader: Resolves at once, no consentmanager script is requested.
        new Rule(
            "consent loader",
            "function (" + ID + ")\\(\\)\\{const " + ID + "=" + ID + "\\(\\);return new Promise\\(\\("
                + ID + "," + ID + "\\)=>\\{if\\(window\\.cmp_proto=(?:(?!function ).)*?"
                + "Error loading CMP script: \\$\\{JSON\\.stringify\\((" + ID + ")\\)\\}`\\}\\),"
                + ID + "\\(\\2\\)\\}\\)\\}\\)\\}",
            "function $1(){return Promise.resolve()}",
            1),
        // Radiant Media Player script loader: No external script request.
        new Rule(
            "radiant loader",
            ID + "\\(\"https://cdn\\.radiantmediatechs\\.com/rmp/[\\d.]+/js/rmp\\.min\\.js\"\\)",
            "Promise.resolve()",
            1),
        // Titaniclog sender: No network.
        new Rule(
            "titaniclog",
            "const (" + ID + ")=\"https://titaniclog\\.iol\\.pt/\",(" + ID + ")=async (" + ID + ")=>"
                + "\\{\\{await fetch\\(\\1,\\{method:\"POST\",headers:\\{\"Content-Type\":\"application/json\"\\},"
                + "body:\\3\\}\\);return\\}\\};",
            "const $1=\"\",$2=async $3=>{};",
            1),
        // SmartTop request: No network.
        new Rule(
            "smarttop",
            "const (" + ID + ")=\"https://services\\.iol\\.pt/smartTopEncoded\\?token=\"\\+" + ID
                + ";return fetch\\(\\1,\\{method:\"GET\"\\}\\)\\.then\\((" + ID + ")=>\\{if\\(!\\2\\.ok\\)"
                + "throw new Error\\(\"Network response was not ok\"\\);return \\2\\.json\\(\\)\\}\\)",
            "return Promise.resolve({})",
            1),
        // Subscription state default: The local guest profile starts subscribed from boot, before
        // the account page's checkSubscription call has ever run.
        new Rule(
            "subscription state",
            "hasValidSubscriptionActive:!1",
            "hasValidSubscriptionActive:!0",
            1),
        // Rights check (subscription and geo): Always allowed, no server call.
        new Rule(
            "rights check",
            "async validateRights\\((" + ID + "),(" + ID + ")\\)\\{(?:(?!async ).)*?\\.json\\(\\)\\}",
            "async validateRights($1,$2){return{code:\"1\"}}",
            1),
        // Google Ad Manager base URL: Empty.
        new Rule(
            "ad manager url",
            "(" + ID + ")=\"https://pubads\\.g\\.doubleclick\\.net/gampad/ads\"",
            "$1=\"\"",
            1),
        // Advertising config sanitizer: Always "no ads".
        new Rule(
            "ad config",
            "(" + ID + ")=(" + ID + ")=>" + ID + "\\(\\2\\)\\?\\2:!1(?=," + ID + "=\\(\\{adUnit:)",
            "$1=$2=>!1",
            1),
        // "Analytics blocked" console messages: Silent.
        new Rule(
            "analytics log",
            "console\\.log\\(\"Analytics bloqueado[^\"]*\"\\)",
            "void 0",
            2),
    };

    /** The patched bundle and the names of the rules that did not match as expected. */
    public static final class Result {
        public final String script;
        public final List<String> missed;

        Result(String script, List<String> missed) {
            this.script = script;
            this.missed = missed;
        }
    }

    private WebAppPatches() {}

    public static Result apply(String script) {
        List<String> missed = new ArrayList<>();
        for (Rule rule : RULES) {
            Matcher matcher = rule.pattern.matcher(script);
            int found = 0;
            while (matcher.find()) found++;
            if (found != rule.expected) {
                missed.add(rule.name);
                // Zero matches leaves the script as it is. Too many means the rule is no longer
                // specific enough, and applying it everywhere could break unrelated code.
                continue;
            }
            script = matcher.reset().replaceAll(rule.replacement);
        }
        return new Result(script, missed);
    }
}
