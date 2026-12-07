// Gera extensions/.../InstagramScript.java a partir do script do spike.
// Uso (na raiz do repositório): node scripts/gerar-script-instagram.js
const fs = require("fs");
const path = require("path");

const root = path.join(__dirname, "..");
const jsFile = path.join(root, "spike/app/src/main/assets/instagram-chrome.js");
const javaFile = path.join(
  root,
  "extensions/extension/src/main/java/app/instatube/extension/InstagramScript.java"
);

const lines = fs
  .readFileSync(jsFile, "utf8")
  .split(/\r?\n/)
  .filter((l) => !/^\s*\/\//.test(l) && l.trim() !== "");
const body = lines.map((l) => "            + " + JSON.stringify(l + "\n")).join("\n");

const out = `package app.instatube.extension;

/**
 * Script injetado nas páginas do Instagram para esconder a barra inferior e o
 * cabeçalho do próprio Instagram (o conteúdo encaixa sob a barra do YouTube).
 *
 * GERADO a partir de spike/app/src/main/assets/instagram-chrome.js
 * (comentários removidos). Para mudar, edite o .js do spike e gere de novo:
 *   node scripts/gerar-script-instagram.js
 */
final class InstagramScript {

    private InstagramScript() {
    }

    static final String HIDE_CHROME = ""
${body};
}
`;
fs.writeFileSync(javaFile, out);
console.log("Gerado: " + path.relative(root, javaFile));
