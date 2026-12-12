// يشتغل وقت البناء على GitHub فقط (ضمن سير عمل Build APK)، بعد "npm install"
// وقبل "cap sync". بياخد كود الجافاسكريبت اللي جوه www/index.html ويشوّشه،
// عشان لو حد فكّ الـ APK (zip) ميلاقيش الكود مقروء بسهولة. النسخة في مجلد
// www هنا على جهازك تفضل زي ما هي عادية وواضحة للتعديل؛ التشويش بيحصل
// فقط على النسخة المؤقتة اللي بتتبني منها الـ APK على السيرفر، ومفيش حاجة
// بترجع للمستودع (repo).
const fs = require("fs");
const path = require("path");
const JavaScriptObfuscator = require("javascript-obfuscator");

const file = path.join(__dirname, "..", "www", "index.html");
const html = fs.readFileSync(file, "utf8");

const open = "<script>";
const close = "</script>";
const start = html.indexOf(open);
const end = html.lastIndexOf(close);
if (start === -1 || end === -1 || end < start) {
  console.error("لم يتم العثور على وسم <script> المتوقع داخل index.html — تم إلغاء التشويش لتفادي كسر التطبيق.");
  process.exit(1);
}
const before = html.slice(0, start + open.length);
const code = html.slice(start + open.length, end);
const after = html.slice(end);

// إعدادات متحفظة: الهدف تشويش الأسماء وتجزيء النصوص، من غير تفعيل خيارات
// بتبطّئ التطبيق أو بتزوّد احتمال كسره (زي controlFlowFlattening أو
// deadCodeInjection على كود فيه async/await ودوال كتير متداخلة).
const result = JavaScriptObfuscator.obfuscate(code, {
  compact: true,
  controlFlowFlattening: false,
  deadCodeInjection: false,
  disableConsoleOutput: true,
  identifierNamesGenerator: "hexadecimal",
  renameGlobals: false,
  selfDefending: true,
  stringArray: true,
  stringArrayEncoding: ["base64"],
  stringArrayThreshold: 0.75,
  splitStrings: false,
  numbersToExpressions: false,
  simplify: true,
  transformObjectKeys: false,
  unicodeEscapeSequence: false,
});

fs.writeFileSync(file, before + result.getObfuscatedCode() + after, "utf8");
console.log("تم تشويش كود www/index.html بنجاح لنسخة البناء.");
