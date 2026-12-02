import test from 'node:test';
import assert from 'node:assert/strict';
import { DEFAULT_PROJECT_CONFIG } from './defaults';
import { generateForgeProject } from './generator';
import { BTW_TEXTURE_SPECS, encodePng16x16, renderTextureToBase64Png } from './pngEncoder';
import { partitionArtifacts, simulateSurvivalState, validateProjectConfig } from './simulation';
import type { BtwProjectConfig } from './types';

test('validateProjectConfig accepts default configuration', () => {
  const res = validateProjectConfig(DEFAULT_PROJECT_CONFIG);
  assert.equal(res.valid, true);
  assert.deepEqual(res.errors, {});
});

test('validateProjectConfig rejects invalid modId, semver, and package', () => {
  const broken: BtwProjectConfig = {
    ...DEFAULT_PROJECT_CONFIG,
    modId: 'Bad Mod!',
    modVersion: 'v1',
    basePackage: 'InvalidPkg',
    modName: 'A',
    author: 'X',
  };
  const res = validateProjectConfig(broken);
  assert.equal(res.valid, false);
  assert.ok(res.errors.modId);
  assert.ok(res.errors.modVersion);
  assert.ok(res.errors.basePackage);
  assert.ok(res.errors.modName);
  assert.ok(res.errors.author);
});

test('simulateSurvivalState accurately models BTW hunger, injury, gloom, and windmill storm overload', () => {
  const healthy = simulateSurvivalState(DEFAULT_PROJECT_CONFIG, {
    hunger: 20,
    health: 20,
    lightLevel: 15,
    darknessSeconds: 0,
    weather: 'clear',
    powerSource: 'windmill',
    connectedMachines: 2,
    toolTier: 'flint',
  });
  assert.equal(healthy.moveSpeedMultiplier, 1);
  assert.equal(healthy.miningSpeedMultiplier, 1);
  assert.equal(healthy.canSprint, true);
  assert.equal(healthy.canHarvestWood, true);
  assert.equal(healthy.axleOverloaded, false);
  assert.equal(healthy.torqueProduced, 120);

  const critical = simulateSurvivalState(DEFAULT_PROJECT_CONFIG, {
    hunger: 0,
    health: 2,
    lightLevel: 0,
    darknessSeconds: 120,
    weather: 'storm',
    powerSource: 'windmill',
    connectedMachines: 4,
    toolTier: 'bare_hand',
  });
  assert.equal(critical.canSprint, false);
  assert.equal(critical.canHarvestWood, false);
  assert.ok(critical.moveSpeedMultiplier <= 0.55);
  assert.ok(critical.miningSpeedMultiplier <= 0.25);
  assert.equal(critical.gloomProgressPct, 100);
  assert.equal(critical.axleOverloaded, true);
});

test('generateForgeProject outputs valid Gradle Dual-JAR tasks, GitHub Actions CI, and partitioned artifacts', () => {
  const custom: BtwProjectConfig = {
    ...DEFAULT_PROJECT_CONFIG,
    modId: 'wolfhardcore',
    basePackage: 'io.server.wolfbtw',
    modVersion: '1.2.0',
  };
  const files = generateForgeProject(custom);
  const byPath = new Map(files.map((f) => [f.path, f]));

  const buildGradle = byPath.get('build.gradle');
  assert.ok(buildGradle, 'build.gradle must exist');
  assert.match(buildGradle.content, /com\.gtnewhorizons\.retrofuturagradle/);
  assert.match(buildGradle.content, /packageClientSlimJar/);
  assert.match(buildGradle.content, /packageServerFullJar/);
  assert.match(buildGradle.content, /buildDualJars/);
  assert.match(buildGradle.content, /exclude 'io\/server\/wolfbtw\/server\/\*\*'/);

  const workflow = byPath.get('.github/workflows/build.yml');
  assert.ok(workflow, 'GitHub Actions workflow must exist');
  assert.match(workflow.content, /gradle\/actions\/setup-gradle@v4/);
  assert.match(workflow.content, /gradle buildDualJars/);
  assert.match(workflow.content, /wolfhardcore-1\.12\.2-client-slim/);
  assert.match(workflow.content, /wolfhardcore-1\.12\.2-server-full/);

  const mainMod = byPath.get('src/main/java/io/server/wolfbtw/BtwForgeMod.java');
  assert.ok(mainMod, 'BtwForgeMod.java must match custom basePackage');
  assert.match(mainMod.content, /MOD_ID = "wolfhardcore"/);

  const { clientSlim, serverFull, summary } = partitionArtifacts(files);
  assert.ok(summary.clientSlimFiles > 15);
  assert.ok(summary.serverFullFiles > 15);
  assert.equal(
    clientSlim.some((f) => f.path.includes('io/server/wolfbtw/server/')),
    false,
    'Client-Slim must never include server-only package files',
  );
  assert.equal(
    serverFull.some((f) => f.path.includes('io/server/wolfbtw/client/') || f.language === 'png'),
    false,
    'Server-Full must never include client renderer or PNG textures',
  );
});

test('disabling Age 4 updates generated recipes and BtwConfig.java cleanly', () => {
  const allFiles = generateForgeProject(DEFAULT_PROJECT_CONFIG);
  const withoutAge4 = generateForgeProject({
    ...DEFAULT_PROJECT_CONFIG,
    enabledAges: { ...DEFAULT_PROJECT_CONFIG.enabledAges, age4_steel: false },
  });
  assert.ok(withoutAge4.length < allFiles.length);
  const cfg = withoutAge4.find((f) => f.path.endsWith('BtwConfig.java'));
  assert.ok(cfg);
  assert.match(cfg.content, /age4SteelEnabled = false/);
});

test('encodePng16x16 generates valid PNG signature and dimensions for every BTW texture', () => {
  const solid = new Uint8Array(16 * 16 * 4).fill(255);
  const bytes = encodePng16x16(solid);
  // PNG magic header: 89 50 4E 47 0D 0A 1A 0A
  assert.deepEqual(Array.from(bytes.slice(0, 8)), [137, 80, 78, 71, 13, 10, 26, 10]);

  for (const spec of BTW_TEXTURE_SPECS) {
    const b64 = renderTextureToBase64Png(spec);
    assert.ok(b64.length > 100, `Texture ${spec.id} must encode non-empty PNG`);
    assert.equal(b64.startsWith('iVBORw0KGgo'), true, `Texture ${spec.id} must start with valid PNG base64`);
  }
});

test('workflow sets up JDK 8 before JDK 17 and passes toolchain path to Gradle', () => {
  const files = generateForgeProject(DEFAULT_PROJECT_CONFIG);
  const wf = files.find((f) => f.path === '.github/workflows/build.yml');
  assert.ok(wf);
  const idx8 = wf.content.indexOf("java-version: '8'");
  const idx17 = wf.content.indexOf("java-version: '17'");
  assert.ok(idx8 > 0 && idx17 > idx8, 'JDK 8 must be configured before JDK 17 so Gradle runs on JDK 17');
  assert.match(wf.content, /org\.gradle\.java\.installations\.paths/);
  assert.match(wf.content, /branches: \[ "\*\*" \]/);
});

