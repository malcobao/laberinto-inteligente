// Lee los destinos con nombre (/Dests) del PDF que genera Edge y escribe
// el número de página de cada sección en el índice del HTML.
// Uso: node indice.js informe.pdf informe.html
const fs = require('fs');
const [pdfRuta, htmlRuta] = process.argv.slice(2);
const pdf = fs.readFileSync(pdfRuta).toString('latin1');

function objeto(num) {
  const m = new RegExp('(?:^|[\\r\\n])' + num + ' 0 obj\\s*([\\s\\S]*?)endobj').exec(pdf);
  if (!m) throw new Error('No se encontró el objeto ' + num);
  return m[1];
}

// 1) Orden de las páginas: Catalog -> Pages -> Kids (recursivo)
const catalogo = /\/Type\s*\/Catalog[\s\S]*?\/Pages\s+(\d+) 0 R/.exec(pdf) || /\/Pages\s+(\d+) 0 R[\s\S]*?\/Type\s*\/Catalog/.exec(pdf);
const paginas = [];
function expandir(num) {
  const cuerpo = objeto(num);
  if (/\/Type\s*\/Pages\b/.test(cuerpo)) {
    const kids = /\/Kids\s*\[([^\]]*)\]/.exec(cuerpo)[1];
    for (const k of kids.match(/(\d+) 0 R/g)) expandir(parseInt(k));
  } else {
    paginas.push(num);
  }
}
expandir(parseInt(catalogo[1]));

// 2) Destinos: /Dests N 0 R -> << /nombre [pagina 0 R /XYZ ...] ... >>
const destsNum = /\/Dests\s+(\d+) 0 R/.exec(pdf)[1];
const dests = objeto(destsNum);
const mapa = {};
const re = /\/([A-Za-z0-9#_.-]+)\s*\[\s*(\d+) 0 R/g;
let m;
while ((m = re.exec(dests)) !== null) {
  const nombre = m[1].replace(/#([0-9A-Fa-f]{2})/g, (_, h) => String.fromCharCode(parseInt(h, 16)));
  mapa[nombre] = paginas.indexOf(parseInt(m[2])) + 1;
}

// 3) Escribir los números en el HTML
let html = fs.readFileSync(htmlRuta, 'utf8');
let faltan = [];
html = html.replace(/<span class="pag" data-ref="([^"]+)">[^<]*<\/span>/g, (todo, ref) => {
  if (!mapa[ref]) { faltan.push(ref); return todo; }
  return `<span class="pag" data-ref="${ref}">${mapa[ref]}</span>`;
});
fs.writeFileSync(htmlRuta, html);
console.log('páginas:', paginas.length);
console.log(Object.entries(mapa).map(([k, v]) => k + '=' + v).join('  '));
if (faltan.length) console.log('SIN DESTINO:', faltan.join(', '));
