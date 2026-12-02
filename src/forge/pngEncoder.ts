// Pure TypeScript uncompressed PNG encoder for 16x16 pixel-art Minecraft textures.
// Produces 100% spec-compliant PNG bytes usable in both Forge 1.12.2 JARs and <img> data URLs.

const CRC_TABLE = new Uint32Array(256);
for (let n = 0; n < 256; n++) {
  let c = n;
  for (let k = 0; k < 8; k++) {
    c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
  }
  CRC_TABLE[n] = c >>> 0;
}

function crc32(bytes: Uint8Array): number {
  let c = 0xffffffff;
  for (let i = 0; i < bytes.length; i++) {
    c = CRC_TABLE[(c ^ bytes[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function adler32(bytes: Uint8Array): number {
  let a = 1;
  let b = 0;
  for (let i = 0; i < bytes.length; i++) {
    a = (a + bytes[i]) % 65521;
    b = (b + a) % 65521;
  }
  return ((b << 16) | a) >>> 0;
}

function writeU32BE(buf: Uint8Array, offset: number, val: number): void {
  buf[offset] = (val >>> 24) & 0xff;
  buf[offset + 1] = (val >>> 16) & 0xff;
  buf[offset + 2] = (val >>> 8) & 0xff;
  buf[offset + 3] = val & 0xff;
}

function makeChunk(type: string, data: Uint8Array): Uint8Array {
  const chunk = new Uint8Array(12 + data.length);
  writeU32BE(chunk, 0, data.length);
  chunk[4] = type.charCodeAt(0);
  chunk[5] = type.charCodeAt(1);
  chunk[6] = type.charCodeAt(2);
  chunk[7] = type.charCodeAt(3);
  chunk.set(data, 8);
  const crcInput = chunk.subarray(4, 8 + data.length);
  writeU32BE(chunk, 8 + data.length, crc32(crcInput));
  return chunk;
}

/**
 * Encodes a 16x16 RGBA pixel buffer (length = 16 * 16 * 4 = 1024) into a valid PNG Uint8Array.
 */
export function encodePng16x16(rgba: Uint8Array): Uint8Array {
  const width = 16;
  const height = 16;
  if (rgba.length !== width * height * 4) {
    throw new Error(`Expected 1024 RGBA bytes for 16x16 PNG, got ${rgba.length}`);
  }

  // Raw scanlines: 1 filter byte (0 = None) + 16*4 bytes per row = 65 bytes * 16 = 1040 bytes
  const raw = new Uint8Array(height * (1 + width * 4));
  for (let y = 0; y < height; y++) {
    const rowStart = y * (1 + width * 4);
    raw[rowStart] = 0; // filter type None
    raw.set(rgba.subarray(y * width * 4, (y + 1) * width * 4), rowStart + 1);
  }

  // Zlib stream with single stored (uncompressed) DEFLATE block:
  // 2 bytes zlib header (0x78, 0x01) + 5 bytes DEFLATE stored header + raw (1040 bytes) + 4 bytes Adler32
  const zlib = new Uint8Array(2 + 5 + raw.length + 4);
  zlib[0] = 0x78;
  zlib[1] = 0x01;
  zlib[2] = 0x01; // BFINAL=1, BTYPE=00 (stored)
  const len = raw.length;
  const nlen = (~len) & 0xffff;
  zlib[3] = len & 0xff;
  zlib[4] = (len >>> 8) & 0xff;
  zlib[5] = nlen & 0xff;
  zlib[6] = (nlen >>> 8) & 0xff;
  zlib.set(raw, 7);
  writeU32BE(zlib, 7 + raw.length, adler32(raw));

  const sig = new Uint8Array([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdrData = new Uint8Array(13);
  writeU32BE(ihdrData, 0, width);
  writeU32BE(ihdrData, 4, height);
  ihdrData[8] = 8; // bit depth
  ihdrData[9] = 6; // color type RGBA
  ihdrData[10] = 0;
  ihdrData[11] = 0;
  ihdrData[12] = 0;

  const ihdr = makeChunk('IHDR', ihdrData);
  const idat = makeChunk('IDAT', zlib);
  const iend = makeChunk('IEND', new Uint8Array(0));

  const out = new Uint8Array(sig.length + ihdr.length + idat.length + iend.length);
  let ptr = 0;
  out.set(sig, ptr); ptr += sig.length;
  out.set(ihdr, ptr); ptr += ihdr.length;
  out.set(idat, ptr); ptr += idat.length;
  out.set(iend, ptr);
  return out;
}

export function uint8ToBase64(bytes: Uint8Array): string {
  let binary = '';
  for (let i = 0; i < bytes.length; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  if (typeof btoa === 'function') {
    return btoa(binary);
  }
  return Buffer.from(bytes).toString('base64');
}

export interface TextureSpec {
  id: string;
  folder: 'blocks' | 'items';
  label: string;
  age: 'age1_stone' | 'age2_pottery' | 'age3_mechanical' | 'age4_steel';
  palette: Record<string, [number, number, number, number]>;
  grid: string[];
}

function parseHexRgba(hex: string): [number, number, number, number] {
  if (hex === 'transparent') return [0, 0, 0, 0];
  const clean = hex.replace('#', '');
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return [r, g, b, 255];
}

function makePalette(map: Record<string, string>): Record<string, [number, number, number, number]> {
  const out: Record<string, [number, number, number, number]> = {
    '.': [0, 0, 0, 0],
  };
  for (const [k, v] of Object.entries(map)) {
    out[k] = parseHexRgba(v);
  }
  return out;
}

export const BTW_TEXTURE_SPECS: TextureSpec[] = [
  {
    id: 'flint_hatchet',
    folder: 'items',
    label: 'Rìu đá lửa (Flint Hatchet)',
    age: 'age1_stone',
    palette: makePalette({
      S: '#5c3c24',
      s: '#7c5333',
      F: '#475569',
      f: '#94a3b8',
      B: '#d97706',
    }),
    grid: [
      '................',
      '.........ff.....',
      '........fFFf....',
      '.......fFFFF....',
      '.......fFFBF....',
      '........fBs.....',
      '........BsS.....',
      '.......sS.......',
      '......sS........',
      '.....sS.........',
      '....sS..........',
      '...sS...........',
      '..sS............',
      '..S.............',
      '................',
      '................',
    ],
  },
  {
    id: 'bark',
    folder: 'items',
    label: 'Vỏ cây (Bark)',
    age: 'age1_stone',
    palette: makePalette({
      D: '#452c1b',
      M: '#6b4428',
      L: '#8c5d3c',
    }),
    grid: [
      '................',
      '................',
      '....DDDD........',
      '...DMMMLDD......',
      '...DMLMMMD......',
      '..DMMDLMMD......',
      '..DMLDMMMD......',
      '..DMMDLMMD......',
      '...DMMMLMD......',
      '...DMLDMMD......',
      '....DMMLD.......',
      '.....DDD........',
      '................',
      '................',
      '................',
      '................',
    ],
  },
  {
    id: 'sawdust',
    folder: 'items',
    label: 'Mùn cưa (Sawdust)',
    age: 'age1_stone',
    palette: makePalette({
      D: '#b48a54',
      M: '#d6b078',
      L: '#ecd1a2',
    }),
    grid: [
      '................',
      '................',
      '................',
      '................',
      '.......MM.......',
      '.....DMLLMD.....',
      '....DMMLMLMD....',
      '...DMLMMMLMMD...',
      '..DMMMLMMLMLMD..',
      '..DDMMLMMMLMDD..',
      '...DDDDDDDDDD...',
      '................',
      '................',
      '................',
      '................',
      '................',
    ],
  },
  {
    id: 'campfire',
    folder: 'blocks',
    label: 'Lửa trại (Campfire)',
    age: 'age1_stone',
    palette: makePalette({
      W: '#5c3c24',
      w: '#855834',
      R: '#dc2626',
      O: '#f97316',
      Y: '#facc15',
      A: '#334155',
    }),
    grid: [
      'AAAAAAAAAAAAAAAA',
      'AAAWWWWWWWWWAAAA',
      'AAWwwwwwwwwwWAAA',
      'AAWwwOYYOwwwWAAA',
      'AAWwOYYYYOwwWAAA',
      'AAWROYYYYORwWAAA',
      'AAWROOYYOORwWAAA',
      'AAWwwROORwwwWAAA',
      'AAWwwwRRwwwwWAAA',
      'AAAWWWWWWWWWAAAA',
      'AAWwWAAAAAwWAAAA',
      'AAWwwWAAAWwWAAAA',
      'AAAWwWWWWwWAAAAA',
      'AAAAAWWWWWAAAAAA',
      'AAAAAAAAAAAAAAAA',
      'AAAAAAAAAAAAAAAA',
    ],
  },
  {
    id: 'brick_oven',
    folder: 'blocks',
    label: 'Lò gạch (Brick Oven)',
    age: 'age2_pottery',
    palette: makePalette({
      B: '#9a3412',
      b: '#c2410c',
      M: '#d6d3d1',
      D: '#1c1917',
      F: '#f97316',
      Y: '#fde047',
    }),
    grid: [
      'BBBBMBBBBBBMBBBB',
      'bbbbMbbbbbbMbbbb',
      'MMMMMMMMMMMMMMMM',
      'BBMBBBBBBMBBBBBB',
      'bbMbbbbbbMbbbbbb',
      'MMMMMMMMMMMMMMMM',
      'BBBBDDDDDDDDBBBB',
      'bbbbDDDDDDDDbbbb',
      'MMMDDDDDDDDDDMMM',
      'BBbDDFFYYFFDDbBB',
      'bbbDDFYYYYFDDbbb',
      'MMMDDFFFFFFDDMMM',
      'BBBBBBBBBBBBBBBB',
      'bbbbbbbbbbbbbbbb',
      'MMMMMMMMMMMMMMMM',
      'BBBBMBBBBBBMBBBB',
    ],
  },
  {
    id: 'kiln_brick',
    folder: 'blocks',
    label: 'Lò nung gốm (Kiln)',
    age: 'age2_pottery',
    palette: makePalette({
      B: '#7c2d12',
      b: '#b45309',
      M: '#a8a29e',
      G: '#44403c',
    }),
    grid: [
      'BBBBMMBBBBMMBBBB',
      'bbbbMMbbbbMMbbbb',
      'MMMMMMMMMMMMMMMM',
      'GGBBBBBMMBBBBGGG',
      'GGbbbbbMMbbbbGGG',
      'MMMMMMMMMMMMMMMM',
      'BBBBMMBBBBMMBBBB',
      'bbbbMMbbbbMMbbbb',
      'MMMMMMMMMMMMMMMM',
      'BBMMBBBBMMBBBBMM',
      'bbMMbbbbMMbbbbMM',
      'MMMMMMMMMMMMMMMM',
      'BBBBMMBBBBMMBBBB',
      'bbbbMMbbbbMMbbbb',
      'MMMMMMMMMMMMMMMM',
      'GGGGGGGGGGGGGGGG',
    ],
  },
  {
    id: 'cauldron',
    folder: 'blocks',
    label: 'Vạc đun (Cauldron)',
    age: 'age2_pottery',
    palette: makePalette({
      D: '#1e293b',
      M: '#334155',
      L: '#64748b',
      W: '#0284c7',
    }),
    grid: [
      'DDDDDDDDDDDDDDDD',
      'DLLLLLLLLLLLLLLD',
      'DMWWWWWWWWWWWWMD',
      'DMWWWWWWWWWWWWMD',
      'DMMMMMMMMMMMMMMD',
      'DMMLLLLLLLLLLMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMDMMMMMMMMDMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMDDDDDDDDDDMMD',
      'DDDDDDDDDDDDDDDD',
      'DDMDMMMMMMMMDMDD',
      'DDMDDDDDDDDDDMDD',
      'DDDDDDDDDDDDDDDD',
    ],
  },
  {
    id: 'unfired_urn',
    folder: 'items',
    label: 'Bình gốm sống (Unfired Urn)',
    age: 'age2_pottery',
    palette: makePalette({
      D: '#64748b',
      M: '#94a3b8',
      L: '#cbd5e1',
    }),
    grid: [
      '................',
      '......DDDD......',
      '.....DMLMMD.....',
      '......DMMD......',
      '.....DMLMMD.....',
      '....DMLLMMMD....',
      '...DMLLMMMMMD...',
      '...DMLMMMMMMD...',
      '...DMLMMMMMMD...',
      '...DMMMMMMMMD...',
      '....DMMMMMMD....',
      '.....DMMMMD.....',
      '.....DDDDDD.....',
      '................',
      '................',
      '................',
    ],
  },
  {
    id: 'axle',
    folder: 'blocks',
    label: 'Trục truyền động (Wooden Axle)',
    age: 'age3_mechanical',
    palette: makePalette({
      D: '#452c1b',
      M: '#785032',
      L: '#a4724a',
      I: '#475569',
    }),
    grid: [
      'DDDDDDDDDDDDDDDD',
      'DMMMMMLMMMLMMMMD',
      'DMLMMMMLMMMLMMMD',
      'DIIIIIIIIIIIIIID',
      'DMMMLMMMMMLMMMMD',
      'DMMMMMLMMMMMLMMD',
      'DMLMMMMMLMMMMMMD',
      'DMMMMMLMMMLMMMMD',
      'DMLMMMMLMMMLMMMD',
      'DMMMLMMMMMLMMMMD',
      'DMMMMMLMMMMMLMMD',
      'DMLMMMMMLMMMMMMD',
      'DIIIIIIIIIIIIIID',
      'DMMMMMLMMMLMMMMD',
      'DMLMMMMLMMMLMMMD',
      'DDDDDDDDDDDDDDDD',
    ],
  },
  {
    id: 'gearbox',
    folder: 'blocks',
    label: 'Hộp số (Gearbox)',
    age: 'age3_mechanical',
    palette: makePalette({
      D: '#3f2716',
      W: '#7c5333',
      L: '#a6754d',
      G: '#d97706',
      I: '#334155',
    }),
    grid: [
      'DDDDDDDDDDDDDDDD',
      'DWWWWWWWWWWWWWWD',
      'DWLLLLLLLLLLLLWD',
      'DWLDDDGGGGDDDLWD',
      'DWLDGGIIIIGGDLWD',
      'DWLGIIWWWWIGGLWD',
      'DWLGIWDDDDWIGLWD',
      'DWLGIWDDDDWIGLWD',
      'DWLGIWDDDDWIGLWD',
      'DWLGIWDDDDWIGLWD',
      'DWLGIIWWWWIGGLWD',
      'DWLDGGIIIIGGDLWD',
      'DWLDDDGGGGDDDLWD',
      'DWLLLLLLLLLLLLWD',
      'DWWWWWWWWWWWWWWD',
      'DDDDDDDDDDDDDDDD',
    ],
  },
  {
    id: 'mill_stone',
    folder: 'blocks',
    label: 'Cối xay đá (Mill Stone)',
    age: 'age3_mechanical',
    palette: makePalette({
      D: '#475569',
      M: '#64748b',
      L: '#94a3b8',
      W: '#cbd5e1',
      B: '#78350f',
    }),
    grid: [
      'DDDDDDDDDDDDDDDD',
      'DMLMMMLMMMLMMMLD',
      'DMMLMMMLMMMLMMMD',
      'DWWWWWWWWWWWWWWD',
      'DMMMMMMMMMMMMMMD',
      'DMLDMLDMLDMLDMLD',
      'DMMMMMMMMMMMMMMD',
      'DMMMMMBBBBMMMMMD',
      'DMMMMMBBBBMMMMMD',
      'DMMMMMMMMMMMMMMD',
      'DMLDMLDMLDMLDMLD',
      'DMMMMMMMMMMMMMMD',
      'DWWWWWWWWWWWWWWD',
      'DMLMMMLMMMLMMMLD',
      'DMMLMMMLMMMLMMMD',
      'DDDDDDDDDDDDDDDD',
    ],
  },
  {
    id: 'crucible',
    folder: 'blocks',
    label: 'Nồi nấu Crucible',
    age: 'age4_steel',
    palette: makePalette({
      D: '#1e1b4b',
      M: '#334155',
      L: '#475569',
      S: '#f59e0b',
      G: '#fef08a',
    }),
    grid: [
      'DDDDDDDDDDDDDDDD',
      'DLLLLLLLLLLLLLLD',
      'DMSSSSGGGGSSSSMD',
      'DMMSSSSSSSSSSMMD',
      'DMMMMMMMMMMMMMMD',
      'DMLMMMMMMMMMMLMD',
      'DMLMMMMMMMMMMLMD',
      'DMMLLMMMMMMLLMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMDDDDDDDDDDMMD',
      'DMMDSSGGGGSSDMMD',
      'DMMDDDDDDDDDDMMD',
      'DMMMMMMMMMMMMMMD',
      'DMMLLMMMMMMLLMMD',
      'DMMMMMMMMMMMMMMD',
      'DDDDDDDDDDDDDDDD',
    ],
  },
  {
    id: 'soulforged_steel',
    folder: 'items',
    label: 'Thỏi thép Soulforged',
    age: 'age4_steel',
    palette: makePalette({
      D: '#0f172a',
      M: '#334155',
      L: '#64748b',
      H: '#e2e8f0',
      A: '#f59e0b',
    }),
    grid: [
      '................',
      '................',
      '................',
      '.....DDDDDD.....',
      '....DHHHHHHD....',
      '...DHLLLLLLMD...',
      '..DHLMMAMMMMMD..',
      '..DMLMAMMMLMMD..',
      '..DMMMMMMMMMMD..',
      '...DMMMMMMMMD...',
      '....DDDDDDDD....',
      '................',
      '................',
      '................',
      '................',
      '................',
    ],
  },
];

export function renderTextureToBase64Png(spec: TextureSpec): string {
  const rgba = new Uint8Array(16 * 16 * 4);
  for (let y = 0; y < 16; y++) {
    const row = spec.grid[y] ?? '................';
    for (let x = 0; x < 16; x++) {
      const ch = row[x] ?? '.';
      const color = spec.palette[ch] ?? [0, 0, 0, 0];
      const idx = (y * 16 + x) * 4;
      rgba[idx] = color[0];
      rgba[idx + 1] = color[1];
      rgba[idx + 2] = color[2];
      rgba[idx + 3] = color[3];
    }
  }
  const pngBytes = encodePng16x16(rgba);
  return uint8ToBase64(pngBytes);
}
