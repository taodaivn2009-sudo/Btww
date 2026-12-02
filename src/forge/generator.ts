import JSZip from 'jszip';
import { BTW_TEXTURE_SPECS, renderTextureToBase64Png } from './pngEncoder';
import { generateBuildAndCiFiles } from './templatesGradle';
import { generateCoreAndClientJava } from './templatesJavaCore';
import { generateGameplayJava } from './templatesJavaGameplay';
import type { BtwProjectConfig, GeneratedFile } from './types';

function generateAssetsAndRecipes(config: BtwProjectConfig): GeneratedFile[] {
  const { modId } = config;
  const assetsRoot = `src/main/resources/assets/${modId}`;
  const files: GeneratedFile[] = [];

  // 1. Language files (English + Vietnamese for Forge 1.12.2 .lang format)
  const enLang = `itemGroup.${modId}=${config.modName}
tile.${modId}.campfire.name=Campfire
tile.${modId}.brick_oven.name=Brick Oven
tile.${modId}.kiln_brick.name=Kiln Brick
tile.${modId}.cauldron.name=Cauldron
tile.${modId}.axle.name=Wooden Axle
tile.${modId}.gearbox.name=Gearbox
tile.${modId}.mill_stone.name=Mill Stone
tile.${modId}.crucible.name=Crucible
item.${modId}.flint_hatchet.name=Flint Hatchet
item.${modId}.bark.name=Tree Bark
item.${modId}.sawdust.name=Sawdust
item.${modId}.unfired_urn.name=Unfired Urn
item.${modId}.fired_urn.name=Fired Urn
item.${modId}.hemp_fiber.name=Hemp Fiber
item.${modId}.tanned_leather.name=Tanned Leather
item.${modId}.dung.name=Wolf Dung
item.${modId}.windmill_sail.name=Windmill Sail
item.${modId}.soulforged_steel.name=Soulforged Steel Ingot
item.${modId}.soul_urn.name=Soul Urn
death.attack.btw_gloom=%1$s was consumed by the Gloom
`;

  const viLang = `itemGroup.${modId}=${config.modName}
tile.${modId}.campfire.name=Lửa Trại
tile.${modId}.brick_oven.name=Lò Nướng Gạch
tile.${modId}.kiln_brick.name=Lò Nung Gốm
tile.${modId}.cauldron.name=Vạc Đun
tile.${modId}.axle.name=Trục Truyền Động
tile.${modId}.gearbox.name=Hộp Số Cơ Khí
tile.${modId}.mill_stone.name=Cối Xay Đá
tile.${modId}.crucible.name=Nồi Luyện Kim Crucible
item.${modId}.flint_hatchet.name=Rìu Đá Lửa
item.${modId}.bark.name=Vỏ Cây
item.${modId}.sawdust.name=Mùn Cưa
item.${modId}.unfired_urn.name=Bình Gốm Sống
item.${modId}.fired_urn.name=Bình Gốm Chín
item.${modId}.hemp_fiber.name=Sợi Cây Gai
item.${modId}.tanned_leather.name=Da Thuộc
item.${modId}.dung.name=Phân Sói
item.${modId}.windmill_sail.name=Cánh Buồm Cối Xay Gió
item.${modId}.soulforged_steel.name=Thỏi Thép Soulforged
item.${modId}.soul_urn.name=Bình Linh Hồn
death.attack.btw_gloom=%1$s đã bị bóng tối Gloom nuốt chửng
`;

  files.push(
    {
      path: `${assetsRoot}/lang/en_us.lang`,
      content: enLang,
      language: 'lang',
      target: 'client-slim',
      age: 'core',
      description: 'Tệp ngôn ngữ tiếng Anh chuẩn Forge 1.12.2',
    },
    {
      path: `${assetsRoot}/lang/vi_vn.lang`,
      content: viLang,
      language: 'lang',
      target: 'client-slim',
      age: 'core',
      description: 'Tệp ngôn ngữ tiếng Việt đầy đủ cho toàn bộ vật phẩm và khối BTW',
    },
  );

  // 2. Forge 1.12.2 JSON Crafting Recipes (server + client synced)
  const recipes: Array<{ name: string; age: GeneratedFile['age']; json: object; desc: string }> = [
    {
      name: 'flint_hatchet',
      age: 'age1_stone',
      desc: 'Công thức chế tạo Rìu đá lửa đầu game (Đá lửa + Que + Dây)',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: ['FS', ' /'],
        key: {
          F: { item: 'minecraft:flint' },
          S: { item: 'minecraft:string' },
          '/': { item: 'minecraft:stick' },
        },
        result: { item: `${modId}:flint_hatchet`, count: 1 },
      },
    },
    {
      name: 'campfire',
      age: 'age1_stone',
      desc: 'Công thức dựng Lửa trại từ que gỗ và vỏ cây',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: [' S ', 'SKS', 'BBB'],
        key: {
          S: { item: 'minecraft:stick' },
          K: { item: `${modId}:sawdust` },
          B: { item: `${modId}:bark` },
        },
        result: { item: `${modId}:campfire`, count: 1 },
      },
    },
    {
      name: 'brick_oven',
      age: 'age2_pottery',
      desc: 'Công thức xây Lò nướng gạch (Brick Oven)',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: ['BBB', 'B B', 'CCC'],
        key: {
          B: { item: 'minecraft:brick' },
          C: { item: 'minecraft:cobblestone' },
        },
        result: { item: `${modId}:brick_oven`, count: 1 },
      },
    },
    {
      name: 'axle',
      age: 'age3_mechanical',
      desc: 'Công thức chế tạo Trục truyền động cơ khí (Wooden Axle)',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: [' P ', ' R ', ' P '],
        key: {
          P: { item: 'minecraft:planks', data: 32767 },
          R: { item: `${modId}:hemp_fiber` },
        },
        result: { item: `${modId}:axle`, count: 2 },
      },
    },
    {
      name: 'mill_stone',
      age: 'age3_mechanical',
      desc: 'Công thức chế tạo Cối xay đá (Mill Stone)',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: ['SSS', 'SAS', 'SSS'],
        key: {
          S: { item: 'minecraft:stone', data: 0 },
          A: { item: `${modId}:axle` },
        },
        result: { item: `${modId}:mill_stone`, count: 1 },
      },
    },
    {
      name: 'crucible',
      age: 'age4_steel',
      desc: 'Công thức tạo Nồi luyện kim Crucible từ Bình gốm chín',
      json: {
        type: 'minecraft:crafting_shaped',
        pattern: ['U U', 'U U', 'UUU'],
        key: {
          U: { item: `${modId}:fired_urn` },
        },
        result: { item: `${modId}:crucible`, count: 1 },
      },
    },
  ];

  for (const r of recipes) {
    if (r.age !== 'core' && !config.enabledAges[r.age]) {
      continue;
    }
    files.push({
      path: `${assetsRoot}/recipes/${r.name}.json`,
      content: JSON.stringify(r.json, null, 2),
      language: 'json',
      target: 'both',
      age: r.age,
      description: r.desc,
    });
  }

  // 3. Procedural 16x16 PNG textures + matching Forge 1.12.2 blockstates & item/block models
  for (const spec of BTW_TEXTURE_SPECS) {
    const base64 = renderTextureToBase64Png(spec);
    files.push({
      path: `${assetsRoot}/textures/${spec.folder}/${spec.id}.png`,
      content: `Binary PNG 16x16 (${spec.label})`,
      binaryBase64: base64,
      language: 'png',
      target: 'client-slim',
      age: spec.age,
      description: `Texture 16x16 pixel-art cho ${spec.label}`,
    });

    if (spec.folder === 'blocks') {
      const hasLit = spec.id === 'campfire';
      const hasPowered = spec.id === 'axle';
      const blockstateObj = hasLit
        ? {
            variants: {
              'lit=false': { model: `${modId}:${spec.id}` },
              'lit=true': { model: `${modId}:${spec.id}` },
            },
          }
        : hasPowered
          ? {
              variants: {
                'powered=false': { model: `${modId}:${spec.id}` },
                'powered=true': { model: `${modId}:${spec.id}` },
              },
            }
          : {
              variants: {
                normal: { model: `${modId}:${spec.id}` },
              },
            };

      files.push(
        {
          path: `${assetsRoot}/blockstates/${spec.id}.json`,
          content: JSON.stringify(blockstateObj, null, 2),
          language: 'json',
          target: 'client-slim',
          age: spec.age,
          description: `Blockstate Forge 1.12.2 cho ${spec.label}`,
        },
        {
          path: `${assetsRoot}/models/block/${spec.id}.json`,
          content: JSON.stringify(
            {
              parent: 'block/cube_all',
              textures: { all: `${modId}:blocks/${spec.id}` },
            },
            null,
            2,
          ),
          language: 'json',
          target: 'client-slim',
          age: spec.age,
          description: `Model khối 3D cho ${spec.label}`,
        },
        {
          path: `${assetsRoot}/models/item/${spec.id}.json`,
          content: JSON.stringify(
            { parent: `${modId}:block/${spec.id}` },
            null,
            2,
          ),
          language: 'json',
          target: 'client-slim',
          age: spec.age,
          description: `Model vật phẩm trên tay cho khối ${spec.label}`,
        },
      );
    } else {
      files.push({
        path: `${assetsRoot}/models/item/${spec.id}.json`,
        content: JSON.stringify(
          {
            parent: spec.id === 'flint_hatchet' ? 'item/handheld' : 'item/generated',
            textures: { layer0: `${modId}:items/${spec.id}` },
          },
          null,
          2,
        ),
        language: 'json',
        target: 'client-slim',
        age: spec.age,
        description: `Model vật phẩm 2D cho ${spec.label}`,
      });
    }
  }

  return files;
}

export function generateForgeProject(config: BtwProjectConfig): GeneratedFile[] {
  const buildCi = generateBuildAndCiFiles(config);
  const coreJava = generateCoreAndClientJava(config);
  const gameplayJava = generateGameplayJava(config);
  const assets = generateAssetsAndRecipes(config);

  const all = [...buildCi, ...coreJava, ...gameplayJava, ...assets];
  // Keep core files always; keep Age files cleanly linked to enabledAges (Registry keeps IDs stable)
  return all;
}

export async function createProjectZipBlob(config: BtwProjectConfig): Promise<Blob> {
  const files = generateForgeProject(config);
  const zip = new JSZip();

  for (const file of files) {
    if (file.binaryBase64) {
      zip.file(file.path, file.binaryBase64, { base64: true });
    } else {
      zip.file(file.path, file.content);
    }
  }

  return zip.generateAsync({ type: 'blob', compression: 'DEFLATE' });
}
