const fs = require("fs/promises");
const path = require("path");
const sharp = require("sharp");

const outDir = __dirname;

function escapeXml(value) {
  return String(value).replace(/[&<>"']/g, (ch) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    "\"": "&quot;",
    "'": "&apos;",
  })[ch]);
}

function wrapText(text, maxChars = 28) {
  const words = text.split(/\s+/);
  const lines = [];
  let line = "";
  for (const word of words) {
    if ((line + " " + word).trim().length > maxChars && line) {
      lines.push(line);
      line = word;
    } else {
      line = (line + " " + word).trim();
    }
  }
  if (line) {
    lines.push(line);
  }
  return lines;
}

function textLines(text, x, y, maxChars, size = 24, color = "#13213b", weight = "600") {
  const lines = wrapText(text, maxChars);
  const lineHeight = Math.round(size * 1.22);
  const start = y - ((lines.length - 1) * lineHeight) / 2;
  return lines.map((line, index) => (
    `<text x="${x}" y="${start + index * lineHeight}" text-anchor="middle" dominant-baseline="middle" font-family="Arial, Helvetica, sans-serif" font-size="${size}" font-weight="${weight}" fill="${color}">${escapeXml(line)}</text>`
  )).join("\n");
}

function rect(x, y, w, h, text, fill = "#eef6ff", stroke = "#2563eb") {
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="18" fill="${fill}" stroke="${stroke}" stroke-width="2.2" filter="url(#shadow)"/>
${textLines(text, x + w / 2, y + h / 2, Math.floor(w / 17), 24)}`;
}

function diamond(x, y, w, h, text) {
  const points = `${x + w / 2},${y} ${x + w},${y + h / 2} ${x + w / 2},${y + h} ${x},${y + h / 2}`;
  return `<polygon points="${points}" fill="#fff7ed" stroke="#ea580c" stroke-width="2.2" filter="url(#shadow)"/>
${textLines(text, x + w / 2, y + h / 2, Math.floor(w / 17), 22, "#7c2d12")}`;
}

function arrow(x1, y1, x2, y2, label = "") {
  const midX = (x1 + x2) / 2;
  const midY = (y1 + y2) / 2;
  const labelSvg = label
    ? `<rect x="${midX - 48}" y="${midY - 24}" width="96" height="30" rx="10" fill="#ffffff" stroke="#cbd5e1"/>
${textLines(label, midX, midY - 2, 10, 18, "#334155", "700")}`
    : "";
  return `<path d="M ${x1} ${y1} L ${x2} ${y2}" stroke="#334155" stroke-width="2.4" fill="none" marker-end="url(#arrow)"/>
${labelSvg}`;
}

const defs = `<defs>
  <filter id="shadow" x="-20%" y="-20%" width="140%" height="140%"><feDropShadow dx="0" dy="8" stdDeviation="7" flood-color="#0f172a" flood-opacity="0.13"/></filter>
  <marker id="arrow" markerWidth="14" markerHeight="14" refX="10" refY="5" orient="auto" markerUnits="strokeWidth"><path d="M0,0 L10,5 L0,10 z" fill="#334155"/></marker>
  <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#f8fbff"/><stop offset="1" stop-color="#eef7f5"/></linearGradient>
</defs>`;

const activity = `<svg xmlns="http://www.w3.org/2000/svg" width="1900" height="1900" viewBox="0 0 1900 1900">
${defs}
<rect width="1900" height="1900" fill="url(#bg)"/>
<text x="850" y="70" text-anchor="middle" font-family="Arial" font-size="42" font-weight="800" fill="#0f172a">Tizim ishlash jarayoni (Activity UML)</text>
${rect(630, 120, 440, 72, "Boshlash", "#e0f2fe", "#0284c7")}
${arrow(850, 192, 850, 235)}
${rect(570, 235, 560, 84, "Foydalanuvchi tizimga kiradi")}
${arrow(850, 319, 850, 365)}
${rect(570, 365, 560, 84, "O'qituvchi individual ish reja yaratadi")}
${arrow(850, 449, 850, 495)}
${rect(570, 495, 560, 84, "Rejani kafedra mudiriga yuboradi")}
${arrow(850, 579, 850, 625)}
${rect(570, 625, 560, 84, "Kafedra mudiri rejani ko'rib chiqadi")}
${arrow(850, 709, 850, 760)}
${diamond(610, 760, 480, 130, "Reja tasdiqlanadimi?")}
${arrow(610, 825, 380, 825, "Yo'q")}
${rect(100, 783, 260, 84, "Reja rad etiladi", "#fee2e2", "#dc2626")}
${arrow(230, 867, 230, 940)}
${rect(60, 940, 340, 92, "O'qituvchi rad etilgan rejani o'chiradi yoki qayta tuzadi", "#fff1f2", "#e11d48")}
${arrow(1090, 825, 1320, 825, "Ha")}
${rect(1340, 783, 260, 84, "Reja tasdiqlanadi", "#dcfce7", "#16a34a")}
${arrow(1470, 867, 1470, 940)}
${rect(1270, 940, 400, 84, "O'qituvchi hisobot yuboradi")}
${arrow(1270, 982, 1135, 982)}
${rect(705, 940, 410, 84, "Hisobot Hisobotlarim bo'limida ko'rinadi")}
${arrow(910, 1024, 910, 1090)}
${rect(650, 1090, 520, 84, "Kafedra mudiri hisobotni ko'rib chiqadi")}
${arrow(910, 1174, 910, 1230)}
${diamond(670, 1230, 480, 130, "Hisobot tasdiqlanadimi?")}
${arrow(670, 1295, 450, 1295, "Yo'q")}
${rect(160, 1253, 270, 84, "Hisobot rad etiladi", "#fee2e2", "#dc2626")}
${arrow(295, 1337, 295, 1415)}
${rect(70, 1415, 450, 92, "O'qituvchi rad etilgan hisobotni o'chirib, qayta yuboradi", "#fff1f2", "#e11d48")}
${arrow(1150, 1295, 1365, 1295, "Ha")}
${rect(1385, 1253, 260, 84, "Hisobot tasdiqlanadi", "#dcfce7", "#16a34a")}
${arrow(1515, 1337, 1515, 1415)}
${rect(1295, 1415, 440, 84, "Yakuniy natija tizimda saqlanadi")}
${arrow(1515, 1499, 1515, 1585)}
${rect(1365, 1585, 300, 72, "Tugatish", "#e0f2fe", "#0284c7")}
</svg>`;

const useCaseItemsTeacher = [
  "Tizimga kirish",
  "Individual ish reja yaratish",
  "Rejani mudirga yuborish",
  "Monitoringni ko'rish",
  "Hisobot yuborish",
  "Hisobotlarimni ko'rish",
  "Rad etilgan rejani o'chirish",
  "Rad etilgan hisobotni o'chirish",
];

const useCaseItemsHead = [
  "O'qituvchilarni boshqarish",
  "Rejalarni ko'rib chiqish",
  "Rejani tasdiqlash yoki rad etish",
  "Hisobotlarni ko'rib chiqish",
  "Hisobotni tasdiqlash yoki rad etish",
  "Jadval shablonlarini boshqarish",
];

const usecase = `<svg xmlns="http://www.w3.org/2000/svg" width="1800" height="1200" viewBox="0 0 1800 1200">
${defs}
<rect width="1800" height="1200" fill="url(#bg)"/>
<text x="900" y="70" text-anchor="middle" font-family="Arial" font-size="42" font-weight="800" fill="#0f172a">Foydalanish holatlari diagrammasi (Use Case UML)</text>
<rect x="410" y="125" width="980" height="980" rx="28" fill="#ffffff" stroke="#93c5fd" stroke-width="3" filter="url(#shadow)"/>
<text x="900" y="170" text-anchor="middle" font-family="Arial" font-size="28" font-weight="800" fill="#1d4ed8">Individual ish reja va hisobot tizimi</text>
<circle cx="180" cy="260" r="42" fill="#dbeafe" stroke="#2563eb" stroke-width="3"/>
<path d="M180 302 L180 430 M105 350 L255 350 M180 430 L120 540 M180 430 L240 540" stroke="#2563eb" stroke-width="8" fill="none" stroke-linecap="round"/>
<text x="180" y="590" text-anchor="middle" font-family="Arial" font-size="28" font-weight="800" fill="#0f172a">O'qituvchi</text>
<circle cx="1620" cy="260" r="42" fill="#dcfce7" stroke="#16a34a" stroke-width="3"/>
<path d="M1620 302 L1620 430 M1545 350 L1695 350 M1620 430 L1560 540 M1620 430 L1680 540" stroke="#16a34a" stroke-width="8" fill="none" stroke-linecap="round"/>
<text x="1620" y="590" text-anchor="middle" font-family="Arial" font-size="28" font-weight="800" fill="#0f172a">Kafedra mudiri</text>
${useCaseItemsTeacher.map((text, index) => `<ellipse cx="680" cy="${250 + index * 95}" rx="210" ry="38" fill="#eff6ff" stroke="#2563eb" stroke-width="2"/>${textLines(text, 680, 250 + index * 95, 24, 22)}`).join("\n")}
${useCaseItemsHead.map((text, index) => `<ellipse cx="1120" cy="${295 + index * 110}" rx="235" ry="40" fill="#f0fdf4" stroke="#16a34a" stroke-width="2"/>${textLines(text, 1120, 295 + index * 110, 27, 22)}`).join("\n")}
${[250, 345, 440, 535, 630, 725, 820, 915].map((y) => arrow(260, 350, 470, y)).join("\n")}
${[295, 405, 515, 625, 735, 845].map((y) => arrow(1540, 350, 1355, y)).join("\n")}
</svg>`;

async function writePng(name, svg) {
  await fs.writeFile(path.join(outDir, name.replace(".png", ".svg")), svg, "utf8");
  await sharp(Buffer.from(svg)).png().toFile(path.join(outDir, name));
}

Promise.all([
  writePng("activity_diagram.png", activity),
  writePng("use_case_diagram.png", usecase),
]).then(() => {
  console.log("PNG files created");
}).catch((error) => {
  console.error(error);
  process.exit(1);
});
