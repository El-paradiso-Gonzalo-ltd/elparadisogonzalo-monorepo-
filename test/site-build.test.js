const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const test = require("node:test");

const sourceHtml = readFileSync("index.html");
const sourceAudio = readFileSync("au_uu_SzH34yR2.mp3");
const sourceDomain = readFileSync("CNAME");

test("website output and Android WebView assets match the source", () => {
  for (const directory of ["dist", "app/src/main/assets/www", "android-native/app/src/main/assets/www"]) {
    assert.deepEqual(readFileSync(`${directory}/index.html`), sourceHtml);
    assert.deepEqual(readFileSync(`${directory}/au_uu_SzH34yR2.mp3`), sourceAudio);
  }
  assert.deepEqual(readFileSync("dist/CNAME"), sourceDomain);
});

test("public website includes share-preview metadata and a share control", () => {
  const html = readFileSync("dist/index.html", "utf8");

  assert.match(html, /<link rel="canonical" href="https:\/\/www\.elparadisogonzalo\.net\/">/);
  assert.match(html, /<meta property="og:url" content="https:\/\/www\.elparadisogonzalo\.net\/">/);
  assert.match(html, /id="shareBtn"/);
  assert.match(html, /navigator\.share/);
  assert.match(readFileSync("dist/robots.txt", "utf8"), /Sitemap: https:\/\/www\.elparadisogonzalo\.net\/sitemap\.xml/);
  assert.match(readFileSync("dist/sitemap.xml", "utf8"), /<loc>https:\/\/www\.elparadisogonzalo\.net\/<\/loc>/);
  assert.equal(readFileSync("dist/CNAME", "utf8").trim(), "www.elparadisogonzalo.net");
});
