export type AgeId = 'age1_stone' | 'age2_pottery' | 'age3_mechanical' | 'age4_steel';

export type ArtifactTarget = 'both' | 'client-slim' | 'server-full' | 'build-ci';

export interface BtwGameplayRules {
  noPunchTrees: boolean;
  hardcoreSpawn: boolean;
  hardcoreSpawnRadius: number;
  hungerPenaltyThreshold: number;
  healthPenaltyThreshold: number;
  gloomEnabled: boolean;
  gloomBuildRate: number;
  hardcoreBuckets: boolean;
  barkDropChance: number;
  kilnCookTicks: number;
  crucibleSmeltTicks: number;
  windmillTorque: number;
  waterWheelTorque: number;
  axleOverloadSnap: boolean;
  cropGrowthMultiplier: number;
  wolfDungIntervalTicks: number;
  hardcoreMobAI: boolean;
}

export interface CiPipelineConfig {
  triggerBranch: 'main' | 'master';
  autoReleaseOnTag: boolean;
  gradleHeapGb: number;
  includeSourcesJar: boolean;
  includeMixinBooterHook: boolean;
}

export interface BtwProjectConfig {
  modId: string;
  modName: string;
  modVersion: string;
  basePackage: string;
  author: string;
  description: string;
  enabledAges: Record<AgeId, boolean>;
  rules: BtwGameplayRules;
  ci: CiPipelineConfig;
}

export interface AgeDefinition {
  id: AgeId;
  order: number;
  title: string;
  subtitle: string;
  summary: string;
  blocks: string[];
  items: string[];
  serverSystems: string[];
  clientFeatures: string[];
}

export interface GeneratedFile {
  path: string;
  content: string;
  binaryBase64?: string;
  language: 'java' | 'groovy' | 'yaml' | 'json' | 'properties' | 'lang' | 'markdown' | 'text' | 'png';
  target: ArtifactTarget;
  age: AgeId | 'core';
  description: string;
}

export interface ValidationErrors {
  modId?: string;
  modName?: string;
  modVersion?: string;
  basePackage?: string;
  author?: string;
}

export interface ValidationResult {
  valid: boolean;
  errors: ValidationErrors;
}

export interface ArtifactSummary {
  totalFiles: number;
  clientSlimFiles: number;
  serverFullFiles: number;
  ciBuildFiles: number;
  textureCount: number;
  estimatedClientKb: number;
  estimatedServerKb: number;
}

export interface SimulationInput {
  hunger: number; // 0..20
  health: number; // 1..20
  lightLevel: number; // 0..15
  darknessSeconds: number; // 0..180
  weather: 'clear' | 'rain' | 'storm';
  powerSource: 'hand_crank' | 'water_wheel' | 'windmill';
  connectedMachines: number; // 1..6
  toolTier: 'bare_hand' | 'flint' | 'iron' | 'steel';
}

export interface SimulationOutput {
  hungerStage: string;
  healthStage: string;
  gloomStage: string;
  gloomProgressPct: number;
  moveSpeedMultiplier: number;
  miningSpeedMultiplier: number;
  canSprint: boolean;
  canHarvestWood: boolean;
  torqueProduced: number;
  torqueDemand: number;
  axleOverloaded: boolean;
}
