// Local WebView regression checks. Requires Playwright with Chromium.
const {chromium} = require("playwright");
const assert = require("node:assert/strict");
const script = require("node:fs").readFileSync(__dirname + "/../patches/src/main/resources/tuya/nql-tuya-panel.js","utf8");
(async () => {
  const browser = await chromium.launch({executablePath: process.env.CHROMIUM});
  try {
    for (const [vi, dark] of [[true,true],[false,true],[true,false]]) {
      const page = await browser.newPage();
      const errors = [];
      page.on("pageerror", e => errors.push(e.message));
      const labels = ["Device Settings","General Settings","Device Network","Device Review","Display remote control",
        "On","Split Quick Controls","Accessory Management","Kiểm tra nâng cấp firmware","Đây là phiên bản mới nhất",
        "All On","Timer","Setting","All Off","Polex1ty","Đèn phòng bếp"];
      const expected = ["Cài đặt thiết bị","Cài đặt chung","Mạng thiết bị","Đánh giá thiết bị","Hiển thị điều khiển từ xa",
        "Bật","Tách điều khiển nhanh","Quản lý phụ kiện","Cập nhật phần mềm","Đã cập nhật",
        "Bật tất cả","Hẹn giờ","Cài đặt","Tắt tất cả","Polex1ty","Đèn phòng bếp"];
      await page.setContent('<style>body{background:linear-gradient(#def,#fff)}p{background:white;color:black}</style><input value="Timer"><button style="color:red">Gỡ bỏ thiết bị</button>');
      await page.evaluate('(' + script + ')(' + vi + ',' + dark + ',true)');
      await page.waitForTimeout(120);
      await page.evaluate(list => list.forEach(label => {
        const el = document.createElement("p"); el.textContent=label; document.body.append(el);
      }), labels);
      await page.waitForTimeout(250);
      assert.deepEqual(await page.locator("p").allTextContents(),vi ? expected : labels);
      assert.equal(await page.locator("input").inputValue(),"Timer");
      assert.equal(await page.locator("button").evaluate(el=>getComputedStyle(el).color),"rgb(255, 0, 0)");
      assert.equal(await page.locator("p").first().evaluate(el=>getComputedStyle(el).backgroundColor),dark ? "rgb(33, 34, 38)" : "rgb(255, 255, 255)");
      assert.equal(await page.locator("body").evaluate(el=>getComputedStyle(el).backgroundImage.includes("22, 35, 52")),dark);
      await page.locator("p").first().evaluate(el=>el.firstChild.data="Kiểm tra ngâng cấp firmware");
      await page.waitForTimeout(180);
      assert.equal(await page.locator("p").first().textContent(),vi ? "Cập nhật phần mềm" : "Kiểm tra ngâng cấp firmware");
      assert.deepEqual(errors, []);
      await page.close();
    }
    console.log("Panel translations, late updates, theme and independent switches OK");
  } finally { await browser.close(); }
})().catch(e=>{ console.error(e); process.exitCode=1; });
