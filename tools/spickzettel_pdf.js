// Prints the given HTML files to PDF next to them (A4, backgrounds on). Usage: node spickzettel_pdf.js a.html ...
const { chromium } = require('playwright');
const path = require('path');
(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  for (const file of process.argv.slice(2)) {
    await page.goto('file://' + path.resolve(file));
    await page.pdf({ path: file.replace(/\.html$/, '.pdf'), format: 'A4', printBackground: true, preferCSSPageSize: true });
  }
  await browser.close();
})();
