# Optional design asset regeneration

The normal Gradle build uses committed LucidePaths.java and Palettes.java.
To refresh those two generated files from the locked packages, use Node 24
from the project root. npm ci requires the npm registry or a populated cache.

    npm ci --prefix tools/design --ignore-scripts --no-audit --no-fund
    node tools/design/generate.mjs

The script uses Material Color Utilities to calculate Tonal Spot palettes
from six fixed seed colours. svgpath converts Lucide outlines into absolute
Android Path commands. See THIRD_PARTY_NOTICES.md for versions, links and licences.
