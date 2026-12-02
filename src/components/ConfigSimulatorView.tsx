import { useState } from 'react';
import { AlertTriangle, CheckCircle2, RotateCcw } from 'lucide-react';
import { simulateSurvivalState } from '../forge/simulation';
import type {
  BtwGameplayRules,
  BtwProjectConfig,
  SimulationInput,
  ValidationResult,
} from '../forge/types';

interface ConfigSimulatorViewProps {
  config: BtwProjectConfig;
  validation: ValidationResult;
  onUpdateConfig: (updater: (prev: BtwProjectConfig) => BtwProjectConfig) => void;
  onResetDefaults: () => void;
}

const INITIAL_SIM: SimulationInput = {
  hunger: 10,
  health: 12,
  lightLevel: 0,
  darknessSeconds: 55,
  weather: 'clear',
  powerSource: 'windmill',
  connectedMachines: 3,
  toolTier: 'bare_hand',
};

export function ConfigSimulatorView({
  config,
  validation,
  onUpdateConfig,
  onResetDefaults,
}: ConfigSimulatorViewProps) {
  const [sim, setSim] = useState<SimulationInput>(INITIAL_SIM);
  const simResult = simulateSurvivalState(config, sim);

  const updateRule = <K extends keyof BtwGameplayRules>(key: K, value: BtwGameplayRules[K]) => {
    onUpdateConfig((prev) => ({
      ...prev,
      rules: { ...prev.rules, [key]: value },
    }));
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-medium text-slate-500">
            Đồng bộ trực tiếp vào BtwConfig.java · SurvivalPenaltyMath.java · mcmod.info
          </p>
          <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">
            Cấu hình Mod & Mô phỏng Cân bằng BTW
          </h1>
        </div>
        <button
          type="button"
          onClick={onResetDefaults}
          className="inline-flex items-center gap-1.5 rounded-md border border-slate-300 bg-white px-3.5 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50 whitespace-nowrap shrink-0"
        >
          <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
          Khôi phục mặc định
        </button>
      </div>

      <div className="grid grid-cols-1 gap-6 xl:grid-cols-12">
        {/* Left: Mod Identity & BTW Rule Sliders */}
        <div className="space-y-6 xl:col-span-7">
          {/* Identity Panel */}
          <section className="rounded-lg border border-slate-200 bg-white p-5">
            <h2 className="text-base font-semibold text-slate-900">01. Định danh Mod Forge 1.12.2</h2>
            <p className="mt-0.5 text-xs text-slate-500">
              Thông tin này quyết định tên gói Java, đường dẫn thư mục và tên 2 file JAR đầu ra.
            </p>

            <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <label htmlFor="cfg-modid" className="block text-xs font-medium text-slate-700">
                  Mod ID (chữ thường, không dấu cách)
                </label>
                <input
                  id="cfg-modid"
                  type="text"
                  value={config.modId}
                  onChange={(e) =>
                    onUpdateConfig((prev) => ({ ...prev, modId: e.target.value }))
                  }
                  className={`mt-1 w-full rounded-md border px-3 py-2 font-mono text-xs text-slate-900 focus:outline-none focus:ring-2 ${
                    validation.errors.modId
                      ? 'border-red-400 bg-red-50/40 focus:ring-red-200'
                      : 'border-slate-300 bg-white focus:border-slate-500 focus:ring-slate-200'
                  }`}
                />
                {validation.errors.modId && (
                  <p role="alert" className="mt-1 text-xs text-red-600">
                    {validation.errors.modId}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="cfg-version" className="block text-xs font-medium text-slate-700">
                  Phiên bản (SemVer)
                </label>
                <input
                  id="cfg-version"
                  type="text"
                  value={config.modVersion}
                  onChange={(e) =>
                    onUpdateConfig((prev) => ({ ...prev, modVersion: e.target.value }))
                  }
                  className={`mt-1 w-full rounded-md border px-3 py-2 font-mono text-xs text-slate-900 focus:outline-none focus:ring-2 ${
                    validation.errors.modVersion
                      ? 'border-red-400 bg-red-50/40 focus:ring-red-200'
                      : 'border-slate-300 bg-white focus:border-slate-500 focus:ring-slate-200'
                  }`}
                />
                {validation.errors.modVersion && (
                  <p role="alert" className="mt-1 text-xs text-red-600">
                    {validation.errors.modVersion}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="cfg-modname" className="block text-xs font-medium text-slate-700">
                  Tên hiển thị của Mod
                </label>
                <input
                  id="cfg-modname"
                  type="text"
                  value={config.modName}
                  onChange={(e) =>
                    onUpdateConfig((prev) => ({ ...prev, modName: e.target.value }))
                  }
                  className={`mt-1 w-full rounded-md border px-3 py-2 text-xs text-slate-900 focus:outline-none focus:ring-2 ${
                    validation.errors.modName
                      ? 'border-red-400 bg-red-50/40 focus:ring-red-200'
                      : 'border-slate-300 bg-white focus:border-slate-500 focus:ring-slate-200'
                  }`}
                />
                {validation.errors.modName && (
                  <p role="alert" className="mt-1 text-xs text-red-600">
                    {validation.errors.modName}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="cfg-package" className="block text-xs font-medium text-slate-700">
                  Gói Java gốc (Base Package)
                </label>
                <input
                  id="cfg-package"
                  type="text"
                  value={config.basePackage}
                  onChange={(e) =>
                    onUpdateConfig((prev) => ({ ...prev, basePackage: e.target.value }))
                  }
                  className={`mt-1 w-full rounded-md border px-3 py-2 font-mono text-xs text-slate-900 focus:outline-none focus:ring-2 ${
                    validation.errors.basePackage
                      ? 'border-red-400 bg-red-50/40 focus:ring-red-200'
                      : 'border-slate-300 bg-white focus:border-slate-500 focus:ring-slate-200'
                  }`}
                />
                {validation.errors.basePackage && (
                  <p role="alert" className="mt-1 text-xs text-red-600">
                    {validation.errors.basePackage}
                  </p>
                )}
              </div>

              <div className="sm:col-span-2">
                <label htmlFor="cfg-author" className="block text-xs font-medium text-slate-700">
                  Tác giả / Nhóm vận hành Server
                </label>
                <input
                  id="cfg-author"
                  type="text"
                  value={config.author}
                  onChange={(e) =>
                    onUpdateConfig((prev) => ({ ...prev, author: e.target.value }))
                  }
                  className={`mt-1 w-full rounded-md border px-3 py-2 text-xs text-slate-900 focus:outline-none focus:ring-2 ${
                    validation.errors.author
                      ? 'border-red-400 bg-red-50/40 focus:ring-red-200'
                      : 'border-slate-300 bg-white focus:border-slate-500 focus:ring-slate-200'
                  }`}
                />
                {validation.errors.author && (
                  <p role="alert" className="mt-1 text-xs text-red-600">
                    {validation.errors.author}
                  </p>
                )}
              </div>
            </div>
          </section>

          {/* BTW Hardcore Rules Panel */}
          <section className="rounded-lg border border-slate-200 bg-white p-5">
            <h2 className="text-base font-semibold text-slate-900">
              02. Quy tắc Sinh tồn & Cơ khí (Server-Full)
            </h2>
            <p className="mt-0.5 text-xs text-slate-500">
              Mọi thay đổi được biên dịch sẵn làm giá trị mặc định trong{' '}
              <span className="font-mono text-slate-700">BtwConfig.java</span> (vẫn chỉnh được qua
              file <span className="font-mono text-slate-700">.cfg</span> trên server).
            </p>

            {/* Boolean Checkboxes */}
            <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
              {[
                {
                  id: 'rule-nopunch',
                  key: 'noPunchTrees' as const,
                  label: 'Chặn đấm gỗ bằng tay không',
                  hint: 'Bắt buộc dùng rìu đá lửa hoặc rìu chuẩn',
                },
                {
                  id: 'rule-hcspawn',
                  key: 'hardcoreSpawn' as const,
                  label: 'Hardcore Spawn (hồi sinh xa)',
                  hint: 'Đẩy ngẫu nhiên khi chết trong bán kính cài đặt',
                },
                {
                  id: 'rule-gloom',
                  key: 'gloomEnabled' as const,
                  label: 'Hệ thống bóng tối Gloom',
                  hint: 'Mù dần và mất máu khi ở nơi ánh sáng bằng 0',
                },
                {
                  id: 'rule-buckets',
                  key: 'hardcoreBuckets' as const,
                  label: 'Hardcore Buckets',
                  hint: 'Không cho múc tạo nguồn nước vô hạn bằng xô',
                },
                {
                  id: 'rule-axle-snap',
                  key: 'axleOverloadSnap' as const,
                  label: 'Gãy trục Axle khi quá tải / bão',
                  hint: 'Cối xay gió gặp bão sét sẽ phá hỏng trục gỗ',
                },
                {
                  id: 'rule-mob-ai',
                  key: 'hardcoreMobAI' as const,
                  label: 'Quái vật phát hiện xa (32 block)',
                  hint: 'Tăng tầm truy đuổi của quái đêm kiểu BTW',
                },
              ].map((item) => (
                <label
                  key={item.id}
                  htmlFor={item.id}
                  className="flex cursor-pointer items-start gap-3 rounded-md border border-slate-200 p-3 hover:bg-slate-50/70"
                >
                  <input
                    id={item.id}
                    type="checkbox"
                    checked={config.rules[item.key]}
                    onChange={(e) => updateRule(item.key, e.target.checked)}
                    className="mt-0.5 h-4 w-4 rounded border-slate-300 text-amber-700 focus:ring-amber-600"
                  />
                  <span className="space-y-0.5">
                    <span className="block text-xs font-medium text-slate-900">{item.label}</span>
                    <span className="block text-[11px] text-slate-500">{item.hint}</span>
                  </span>
                </label>
              ))}
            </div>

            {/* Numeric Tuning Sliders */}
            <div className="mt-5 grid grid-cols-1 gap-4 border-t border-slate-100 pt-5 sm:grid-cols-2">
              <div>
                <div className="flex items-center justify-between text-xs">
                  <label htmlFor="sl-spawn-radius" className="font-medium text-slate-700">
                    Bán kính Hardcore Spawn
                  </label>
                  <span className="font-mono font-medium text-slate-900 tabular-nums">
                    {config.rules.hardcoreSpawnRadius} blocks
                  </span>
                </div>
                <input
                  id="sl-spawn-radius"
                  type="range"
                  min={200}
                  max={3000}
                  step={100}
                  value={config.rules.hardcoreSpawnRadius}
                  onChange={(e) => updateRule('hardcoreSpawnRadius', Number(e.target.value))}
                  className="mt-2 w-full accent-amber-700"
                />
              </div>

              <div>
                <div className="flex items-center justify-between text-xs">
                  <label htmlFor="sl-gloom-rate" className="font-medium text-slate-700">
                    Tốc độ tích tụ Gloom
                  </label>
                  <span className="font-mono font-medium text-slate-900 tabular-nums">
                    {config.rules.gloomBuildRate.toFixed(2)}x
                  </span>
                </div>
                <input
                  id="sl-gloom-rate"
                  type="range"
                  min={0.5}
                  max={2.5}
                  step={0.25}
                  value={config.rules.gloomBuildRate}
                  onChange={(e) => updateRule('gloomBuildRate', Number(e.target.value))}
                  className="mt-2 w-full accent-amber-700"
                />
              </div>

              <div>
                <div className="flex items-center justify-between text-xs">
                  <label htmlFor="sl-windmill" className="font-medium text-slate-700">
                    Mô-men xoắn Cối xay gió
                  </label>
                  <span className="font-mono font-medium text-slate-900 tabular-nums">
                    {config.rules.windmillTorque} Nm
                  </span>
                </div>
                <input
                  id="sl-windmill"
                  type="range"
                  min={60}
                  max={240}
                  step={10}
                  value={config.rules.windmillTorque}
                  onChange={(e) => updateRule('windmillTorque', Number(e.target.value))}
                  className="mt-2 w-full accent-amber-700"
                />
              </div>

              <div>
                <div className="flex items-center justify-between text-xs">
                  <label htmlFor="sl-crop-growth" className="font-medium text-slate-700">
                    Tỉ lệ lớn của cây trồng
                  </label>
                  <span className="font-mono font-medium text-slate-900 tabular-nums">
                    {Math.round(config.rules.cropGrowthMultiplier * 100)}%
                  </span>
                </div>
                <input
                  id="sl-crop-growth"
                  type="range"
                  min={0.1}
                  max={1.0}
                  step={0.05}
                  value={config.rules.cropGrowthMultiplier}
                  onChange={(e) => updateRule('cropGrowthMultiplier', Number(e.target.value))}
                  className="mt-2 w-full accent-amber-700"
                />
              </div>
            </div>
          </section>
        </div>

        {/* Right: Interactive BTW Balance Simulator */}
        <aside className="xl:col-span-5">
          <div className="sticky top-20 rounded-lg border border-slate-200 bg-white p-5">
            <h2 className="text-base font-semibold text-slate-900">
              Bộ mô phỏng công thức BTW trực tiếp
            </h2>
            <p className="mt-0.5 text-xs text-slate-500">
              Chạy cùng thuật toán với{' '}
              <span className="font-mono text-slate-700">SurvivalPenaltyMath.java</span> để kiểm
              tra độ khắc nghiệt trước khi biên dịch.
            </p>

            {/* Simulator Controls */}
            <div className="mt-4 space-y-3.5 border-b border-slate-200 pb-4">
              <div>
                <div className="flex justify-between text-xs">
                  <label htmlFor="sim-hunger" className="font-medium text-slate-700">
                    Độ no (Hunger)
                  </label>
                  <span className="font-mono text-slate-900 tabular-nums">{sim.hunger} / 20</span>
                </div>
                <input
                  id="sim-hunger"
                  type="range"
                  min={0}
                  max={20}
                  value={sim.hunger}
                  onChange={(e) => setSim((s) => ({ ...s, hunger: Number(e.target.value) }))}
                  className="mt-1.5 w-full accent-slate-900"
                />
              </div>

              <div>
                <div className="flex justify-between text-xs">
                  <label htmlFor="sim-health" className="font-medium text-slate-700">
                    Sinh lực (Health)
                  </label>
                  <span className="font-mono text-slate-900 tabular-nums">{sim.health} / 20</span>
                </div>
                <input
                  id="sim-health"
                  type="range"
                  min={1}
                  max={20}
                  value={sim.health}
                  onChange={(e) => setSim((s) => ({ ...s, health: Number(e.target.value) }))}
                  className="mt-1.5 w-full accent-slate-900"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <div className="flex justify-between text-xs">
                    <label htmlFor="sim-light" className="font-medium text-slate-700">
                      Ánh sáng
                    </label>
                    <span className="font-mono text-slate-900 tabular-nums">
                      Lv {sim.lightLevel}
                    </span>
                  </div>
                  <input
                    id="sim-light"
                    type="range"
                    min={0}
                    max={15}
                    value={sim.lightLevel}
                    onChange={(e) =>
                      setSim((s) => ({ ...s, lightLevel: Number(e.target.value) }))
                    }
                    className="mt-1.5 w-full accent-slate-900"
                  />
                </div>
                <div>
                  <div className="flex justify-between text-xs">
                    <label htmlFor="sim-darksec" className="font-medium text-slate-700">
                      Thời gian tối
                    </label>
                    <span className="font-mono text-slate-900 tabular-nums">
                      {sim.darknessSeconds}s
                    </span>
                  </div>
                  <input
                    id="sim-darksec"
                    type="range"
                    min={0}
                    max={150}
                    step={5}
                    value={sim.darknessSeconds}
                    onChange={(e) =>
                      setSim((s) => ({ ...s, darknessSeconds: Number(e.target.value) }))
                    }
                    className="mt-1.5 w-full accent-slate-900"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label htmlFor="sim-weather" className="block text-xs font-medium text-slate-700">
                    Thời tiết (Cơ khí)
                  </label>
                  <select
                    id="sim-weather"
                    value={sim.weather}
                    onChange={(e) =>
                      setSim((s) => ({
                        ...s,
                        weather: e.target.value as SimulationInput['weather'],
                      }))
                    }
                    className="mt-1 w-full rounded-md border border-slate-300 bg-white px-2.5 py-1.5 text-xs text-slate-900"
                  >
                    <option value="clear">Quang đãng</option>
                    <option value="rain">Mưa vừa (+25%)</option>
                    <option value="storm">Bão sét (+85%)</option>
                  </select>
                </div>

                <div>
                  <label htmlFor="sim-tool" className="block text-xs font-medium text-slate-700">
                    Công cụ chặt cây
                  </label>
                  <select
                    id="sim-tool"
                    value={sim.toolTier}
                    onChange={(e) =>
                      setSim((s) => ({
                        ...s,
                        toolTier: e.target.value as SimulationInput['toolTier'],
                      }))
                    }
                    className="mt-1 w-full rounded-md border border-slate-300 bg-white px-2.5 py-1.5 text-xs text-slate-900"
                  >
                    <option value="bare_hand">Tay không</option>
                    <option value="flint">Rìu đá lửa</option>
                    <option value="iron">Rìu sắt</option>
                    <option value="steel">Rìu Soulforged</option>
                  </select>
                </div>
              </div>
            </div>

            {/* Live Simulated Outputs */}
            <div className="mt-4 space-y-3" data-testid="btw-simulator-output">
              <div className="grid grid-cols-2 gap-3">
                <div className="rounded-md bg-slate-50 p-3">
                  <p className="text-[11px] text-slate-500">Tốc độ di chuyển</p>
                  <p className="mt-0.5 font-mono text-lg font-semibold text-slate-900 tabular-nums">
                    {Math.round(simResult.moveSpeedMultiplier * 100)}%
                  </p>
                  <p className="text-[11px] text-slate-500">
                    {simResult.canSprint ? 'Được chạy nước rút' : 'Bị khóa chạy nhanh'}
                  </p>
                </div>
                <div className="rounded-md bg-slate-50 p-3">
                  <p className="text-[11px] text-slate-500">Tốc độ đào khối</p>
                  <p className="mt-0.5 font-mono text-lg font-semibold text-slate-900 tabular-nums">
                    {Math.round(simResult.miningSpeedMultiplier * 100)}%
                  </p>
                  <p className="text-[11px] text-slate-500">
                    {simResult.canHarvestWood ? 'Chặt gỗ hợp lệ' : 'Chặn đấm gỗ tay không'}
                  </p>
                </div>
              </div>

              <dl className="divide-y divide-slate-100 text-xs">
                <div className="flex items-center justify-between gap-4 py-2">
                  <dt className="shrink-0 text-slate-500">Trạng thái Đói</dt>
                  <dd className="text-right font-medium text-slate-900">{simResult.hungerStage}</dd>
                </div>
                <div className="flex items-center justify-between gap-4 py-2">
                  <dt className="shrink-0 text-slate-500">Trạng thái Chấn thương</dt>
                  <dd className="text-right font-medium text-slate-900">{simResult.healthStage}</dd>
                </div>
                <div className="flex items-center justify-between gap-4 py-2">
                  <dt className="shrink-0 text-slate-500">Bóng tối Gloom</dt>
                  <dd className="text-right font-mono font-medium text-slate-900 tabular-nums">
                    {simResult.gloomProgressPct}% · {simResult.gloomStage}
                  </dd>
                </div>
                <div className="flex items-center justify-between gap-4 py-2">
                  <dt className="shrink-0 text-slate-500">Trục cơ khí (3 máy)</dt>
                  <dd className="flex items-center justify-end gap-1.5 text-right font-mono font-medium tabular-nums">
                    {simResult.axleOverloaded ? (
                      <>
                        <AlertTriangle className="h-3.5 w-3.5 text-red-600" aria-hidden="true" />
                        <span className="text-red-700">
                          Gãy trục ({simResult.torqueProduced} / {simResult.torqueDemand} Nm)
                        </span>
                      </>
                    ) : (
                      <>
                        <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600" aria-hidden="true" />
                        <span className="text-emerald-700">
                          Ổn định ({simResult.torqueProduced} / {simResult.torqueDemand} Nm)
                        </span>
                      </>
                    )}
                  </dd>
                </div>
              </dl>
            </div>
          </div>
        </aside>
      </div>
    </div>
  );
}
