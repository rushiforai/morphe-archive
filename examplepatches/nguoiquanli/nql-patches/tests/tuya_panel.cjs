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
      assert.equal(await page.locator("p").first().evaluate(el=>getComputedStyle(el).backgroundColor),dark ? "rgb(27, 27, 27)" : "rgb(255, 255, 255)");
      assert.equal(await page.locator("body").evaluate(el=>getComputedStyle(el).backgroundImage.includes("rgb(0, 0, 0)")),dark);
      await page.locator("p").first().evaluate(el=>el.firstChild.data="Kiểm tra ngâng cấp firmware");
      await page.waitForTimeout(180);
      assert.equal(await page.locator("p").first().textContent(),vi ? "Cập nhật phần mềm" : "Kiểm tra ngâng cấp firmware");
      await page.evaluate(() => document.body.insertAdjacentHTML("beforeend",
        '<svg class="nav-back" width="20" height="20"></svg><div role="switch" aria-checked="false" style="width:44px;height:24px"></div>'));
      const toggle = page.locator('[role=switch]');
      assert.equal(await toggle.evaluate(el => getComputedStyle(el).backgroundColor === 'rgb(91, 91, 96)'), dark);
      assert.equal(await page.locator('svg').evaluate(el => getComputedStyle(el).filter !== 'none'), dark);
      await toggle.evaluate(el => el.setAttribute("aria-checked","true"));
      assert.notEqual(await toggle.evaluate(el => getComputedStyle(el).backgroundColor), 'rgb(91, 91, 96)');
      await page.evaluate(() => {
        document.body.innerHTML = `<p>Abnormal Temperature Alert</p>
          <img class="switch-icon" width="32" height="32">
          <div class="switch" style="width:48px;height:28px;background:#333">
            <div style="width:24px;height:24px;background:white"></div></div>
          <style>.toggle::after{content:"";display:block;width:20px;height:20px;background:#222}</style>
          <div class="toggle" data-state="off" style="width:44px;height:24px"></div>`;
      });
      const read = (selector,prop,pseudo=null) => page.locator(selector).evaluate(
        (el,[p,s])=>getComputedStyle(el,s)[p],[prop,pseudo]);
      assert.equal(await read("img","boxShadow"),"none");
      assert.equal(await read(".switch","boxShadow"),"none");
      assert.equal(await read(".switch","backgroundColor"),dark ? "rgb(91, 91, 96)" : "rgb(51, 51, 51)");
      assert.equal(await read(".switch div","backgroundColor"),"rgb(255, 255, 255)");
      assert.equal(await read(".toggle","backgroundColor","::after"),dark ? "rgb(255, 255, 255)" : "rgb(34, 34, 34)");
      await page.locator(".toggle").evaluate(el=>el.dataset.state="on");
      if (dark) assert.equal(await read(".toggle","backgroundColor"),"rgb(35, 134, 92)");
      await page.locator(".switch").evaluate(el=>el.style.backgroundColor="rgb(0, 155, 75)");
      assert.equal(await read(".switch","backgroundColor"),"rgb(0, 155, 75)");
      assert.deepEqual(errors, []);
      await page.close();
    }
    console.log("Panel translations, late updates, theme and independent switches OK");
  } finally { await browser.close(); }
})().catch(e=>{ console.error(e); process.exitCode=1; });
