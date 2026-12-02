import type {
  ArtifactSummary,
  BtwProjectConfig,
  GeneratedFile,
  SimulationInput,
  SimulationOutput,
  ValidationErrors,
  ValidationResult,
} from './types';

const MOD_ID_REGEX = /^[a-z][a-z0-9_]{2,31}$/;
const PACKAGE_REGEX = /^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*){1,5}$/;
const SEMVER_REGEX = /^\d+\.\d+\.\d+(-[a-zA-Z0-9.]+)?$/;

export function validateProjectConfig(config: BtwProjectConfig): ValidationResult {
  const errors: ValidationErrors = {};

  if (!MOD_ID_REGEX.test(config.modId.trim())) {
    errors.modId =
      'Mod ID phải viết thường, bắt đầu bằng chữ cái, dài 3–32 ký tự và chỉ gồm a-z, 0-9, dấu gạch dưới.';
  }

  if (config.modName.trim().length < 3 || config.modName.trim().length > 48) {
    errors.modName = 'Tên mod phải dài từ 3 đến 48 ký tự.';
  }

  if (!SEMVER_REGEX.test(config.modVersion.trim())) {
    errors.modVersion = 'Phiên bản phải theo chuẩn SemVer (ví dụ: 1.0.0 hoặc 1.2.0-beta.1).';
  }

  if (!PACKAGE_REGEX.test(config.basePackage.trim())) {
    errors.basePackage =
      'Package Java phải viết thường và gồm ít nhất 2 cấp (ví dụ: com.wolfforge.btw).';
  }

  if (config.author.trim().length < 2 || config.author.trim().length > 32) {
    errors.author = 'Tên tác giả phải dài từ 2 đến 32 ký tự.';
  }

  return {
    valid: Object.keys(errors).length === 0,
    errors,
  };
}

/**
 * Exact parity with generated SurvivalPenaltyMath.java for Forge 1.12.2.
 * Computes movement speed, mining speed, gloom stage, and mechanical power state.
 */
export function simulateSurvivalState(
  config: BtwProjectConfig,
  input: SimulationInput,
): SimulationOutput {
  const { rules } = config;
  const hunger = Math.max(0, Math.min(20, input.hunger));
  const health = Math.max(1, Math.min(20, input.health));
  const light = Math.max(0, Math.min(15, input.lightLevel));
  const darkSec = Math.max(0, input.darknessSeconds);

  // 1. Hunger penalty tiers (mirrors Better Than Wolves: Peckish / Hungry / Famished / Starving)
  let hungerStage = 'No đủ';
  let hungerSpeedMult = 1.0;
  let hungerMineMult = 1.0;
  let canSprint = true;

  if (hunger <= 0) {
    hungerStage = 'Kiệt quệ (Starving)';
    hungerSpeedMult = 0.55;
    hungerMineMult = 0.45;
    canSprint = false;
  } else if (hunger <= Math.max(2, Math.floor(rules.hungerPenaltyThreshold * 0.35))) {
    hungerStage = 'Đói lả (Famished)';
    hungerSpeedMult = 0.72;
    hungerMineMult = 0.65;
    canSprint = false;
  } else if (hunger <= Math.max(4, Math.floor(rules.hungerPenaltyThreshold * 0.65))) {
    hungerStage = 'Đói bụng (Hungry)';
    hungerSpeedMult = 0.85;
    hungerMineMult = 0.8;
    canSprint = false;
  } else if (hunger <= rules.hungerPenaltyThreshold) {
    hungerStage = 'Hơi đói (Peckish)';
    hungerSpeedMult = 0.94;
    hungerMineMult = 0.92;
  }

  // 2. Health penalty tiers (mirrors BTW: Hurt / Injured / Wounded / Crippled / Dying)
  let healthStage = 'Khỏe mạnh';
  let healthSpeedMult = 1.0;
  let healthMineMult = 1.0;

  if (health <= 2) {
    healthStage = 'Hấp hối (Dying)';
    healthSpeedMult = 0.5;
    healthMineMult = 0.4;
    canSprint = false;
  } else if (health <= Math.max(4, Math.floor(rules.healthPenaltyThreshold * 0.5))) {
    healthStage = 'Trọng thương (Wounded)';
    healthSpeedMult = 0.7;
    healthMineMult = 0.65;
    canSprint = false;
  } else if (health <= rules.healthPenaltyThreshold) {
    healthStage = 'Bị thương (Injured)';
    healthSpeedMult = 0.86;
    healthMineMult = 0.82;
  }

  // 3. Gloom accumulation in darkness (light level <= 0)
  let gloomProgressPct = 0;
  let gloomStage = 'An toàn';
  if (rules.gloomEnabled && light <= 1) {
    const darknessFactor = light === 0 ? 1.0 : 0.45;
    const rawPct = (darkSec / 90) * 100 * rules.gloomBuildRate * darknessFactor;
    gloomProgressPct = Math.min(100, Math.round(rawPct));

    if (gloomProgressPct >= 90) {
      gloomStage = 'Kinh hoàng (Dread)';
    } else if (gloomProgressPct >= 55) {
      gloomStage = 'Hoảng loạn (Terror)';
    } else if (gloomProgressPct >= 20) {
      gloomStage = 'Bất an (Gloom)';
    }
  } else if (!rules.gloomEnabled) {
    gloomStage = 'Đã tắt Gloom';
  }

  // 4. Wood harvesting check
  const canHarvestWood = !rules.noPunchTrees || input.toolTier !== 'bare_hand';

  // 5. Mechanical Power calculation (Age 3)
  let torqueProduced = 0;
  if (input.powerSource === 'hand_crank') {
    torqueProduced = 30;
  } else if (input.powerSource === 'water_wheel') {
    torqueProduced = rules.waterWheelTorque;
  } else {
    const weatherBonus =
      input.weather === 'storm' ? 1.85 : input.weather === 'rain' ? 1.25 : 1.0;
    torqueProduced = Math.round(rules.windmillTorque * weatherBonus);
  }

  const torqueDemand = Math.max(1, input.connectedMachines) * 35;
  const stormOverload =
    rules.axleOverloadSnap &&
    input.powerSource === 'windmill' &&
    input.weather === 'storm';
  const loadOverload = rules.axleOverloadSnap && torqueDemand > torqueProduced;
  const axleOverloaded = stormOverload || loadOverload;

  const moveSpeedMultiplier = Number(
    Math.min(hungerSpeedMult, healthSpeedMult).toFixed(2),
  );
  const miningSpeedMultiplier = Number(
    (hungerMineMult * healthMineMult).toFixed(2),
  );

  return {
    hungerStage,
    healthStage,
    gloomStage,
    gloomProgressPct,
    moveSpeedMultiplier,
    miningSpeedMultiplier,
    canSprint,
    canHarvestWood,
    torqueProduced,
    torqueDemand,
    axleOverloaded,
  };
}

export function partitionArtifacts(files: GeneratedFile[]): {
  clientSlim: GeneratedFile[];
  serverFull: GeneratedFile[];
  buildCi: GeneratedFile[];
  summary: ArtifactSummary;
} {
  const clientSlim = files.filter(
    (f) => f.target === 'both' || f.target === 'client-slim',
  );
  const serverFull = files.filter(
    (f) => f.target === 'both' || f.target === 'server-full',
  );
  const buildCi = files.filter((f) => f.target === 'build-ci');
  const textureCount = files.filter((f) => f.language === 'png').length;

  const byteSize = (list: GeneratedFile[]) =>
    list.reduce((sum, f) => {
      if (f.binaryBase64) {
        return sum + Math.ceil((f.binaryBase64.length * 3) / 4);
      }
      return sum + f.content.length;
    }, 0);

  // Compiled .class overhead + zip compression estimate in KB
  const estimatedClientKb = Math.max(24, Math.round((byteSize(clientSlim) * 1.45) / 1024) + 18);
  const estimatedServerKb = Math.max(22, Math.round((byteSize(serverFull) * 1.35) / 1024) + 14);

  return {
    clientSlim,
    serverFull,
    buildCi,
    summary: {
      totalFiles: files.length,
      clientSlimFiles: clientSlim.length,
      serverFullFiles: serverFull.length,
      ciBuildFiles: buildCi.length,
      textureCount,
      estimatedClientKb,
      estimatedServerKb,
    },
  };
}
