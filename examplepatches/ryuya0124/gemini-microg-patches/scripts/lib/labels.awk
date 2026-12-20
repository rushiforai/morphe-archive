# Generate separate package-private labels for each independently merged extension.
BEGIN { FS="[|]"; count=split(keys, wanted, ",") }
function fail(s) { print FILENAME ":" FNR ": " s > "/dev/stderr"; error=1; exit 1 }
NR==1 {
    columns=NF
    for (i=2;i<=NF;i++) position[$i]=i
    print "package app.geminipatch.extension;"
    print "final class " className " {"
    for (i=1;i<=count;i++) {
        if (!position[wanted[i]]) fail("unknown column " wanted[i])
        print "    final String " wanted[i] ";"
    }
    print "    " className "(android.content.Context context) {"
    print "        this(context.getResources().getConfiguration().getLocales().get(0));"
    print "    }"
    print "    " className "(java.util.Locale l) {"
    print "        String language = l.getLanguage();"
    print "        if (language.equals(\"zh\") && (l.getScript().equals(\"Hant\") || (l.getScript().isEmpty() && l.getCountry().matches(\"TW|HK|MO\")))) language = \"zh-Hant\";"
    print "        if (language.equals(\"in\")) language = \"id\";"
    print "        if (language.equals(\"iw\")) language = \"he\";"
    print "        if (language.equals(\"tl\")) language = \"fil\";"
    print "        if (language.equals(\"no\")) language = \"nb\";"
    print "        switch (language) {"
    next
}
{
    sub(/\r$/, "")
    if (NF!=columns || $1 !~ /^[a-z][a-z][a-z]?(-Hant)?$/ || seen[$1]++) fail("invalid locale or column count")
    for(i=2;i<=NF;i++) if($i=="" || $i ~ /["\\]/) fail("empty or invalid label")
    if (position["patch"] && $(position["patch"]) !~ /%s/) fail("missing MPP placeholder")
    print ($1=="en" ? "        default:" : "        case \"" $1 "\":")
    for(i=1;i<=count;i++) print "            " wanted[i] " = \"" $(position[wanted[i]]) "\";"
    print "            break;"
}
END {
    if (error) exit 1
    if(!seen["en"] || !seen["ja"] || !seen["ko"]) fail("missing baseline language")
    print "        }\n    }\n}"
}
