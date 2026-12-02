import { ArrowRight, Check, Layers, Package, Server, ShieldCheck } from 'lucide-react';
import { BTW_AGES } from '../forge/defaults';
import type { AgeId, ArtifactSummary, BtwProjectConfig } from '../forge/types';

interface OverviewViewProps {
  config: BtwProjectConfig;
  summary: ArtifactSummary;
  onToggleAge: (ageId: AgeId) => void;
  onNavigate: (tab: 'overview' | 'config' | 'explorer' | 'pipeline') => void;
  onExportZip: () => void;
  isExporting: boolean;
  isValid: boolean;
}

export function OverviewView({
  config,
  summary,
  onToggleAge,
  onNavigate,
  onExportZip,
  isExporting,
  isValid,
}: OverviewViewProps) {
  const activeAgesCount = Object.values(config.enabledAges).filter(Boolean).length;

  return (
    <div className="space-y-8">
      {/* Page Intro + Key Dual-JAR Output Overview */}
      <section className="space-y-4">
        <div className="flex flex-col gap-2 lg:flex-row lg:items-end lg:justify-between">
          <div className="max-w-3xl space-y-1.5">
            <p className="text-xs font-medium text-slate-500">
              Minecraft Forge 1.12.2 · MCP stable_39 · RetroFuturaGradle 1.4.2 · Java 8
            </p>
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900 sm:text-3xl">
              Kiến trúc Mod Better Than Wolves tách 2 bản JAR
            </h1>
            <p className="text-sm leading-relaxed text-slate-600">
              Toàn bộ bản đại tu Better Than Wolves v2.0.0 (27 khối, 48 vật phẩm/công cụ/giáp, 13
              TileEntity, 45+ công thức BTW và bộ máy tự sinh texture trong{' '}
              <span className="font-mono text-xs font-medium text-slate-800">build.gradle</span> +{' '}
              <span className="font-mono text-xs font-medium text-slate-800">
                .github/workflows/build.yml
              </span>
              ) đã ghi sẵn ở thư mục gốc. Chỉ cần bấm{' '}
              <strong className="font-semibold text-slate-900">Push to GitHub</strong> là GitHub
              Actions tự biên dịch ngay ra 2 file{' '}
              <span className="font-mono text-xs font-medium text-slate-800">client-slim.jar</span>{' '}
              và{' '}
              <span className="font-mono text-xs font-medium text-slate-800">server-full.jar</span>.
            </p>
          </div>
        </div>

        {/* 4-Column Metric Strip (Single-Elevation, No Nested Cards, Tabular Figures) */}
        <div className="grid grid-cols-1 divide-y divide-slate-200 rounded-lg border border-slate-200 bg-white sm:grid-cols-2 sm:divide-y-0 lg:grid-cols-4 lg:divide-x">
          <div className="p-5">
            <div className="flex items-center justify-between text-xs font-medium text-slate-500">
              <span>Bản Client-Slim (.jar)</span>
              <Package className="h-4 w-4 text-slate-400" aria-hidden="true" />
            </div>
            <p className="mt-2 font-mono text-2xl font-semibold text-slate-900 tabular-nums">
              ~{summary.estimatedClientKb} KB
            </p>
            <p className="mt-1 text-xs text-slate-500 tabular-nums">
              {summary.clientSlimFiles} tệp · Đã loại bỏ toàn bộ logic server
            </p>
          </div>

          <div className="border-t border-slate-200 p-5 sm:border-t-0 sm:border-l lg:border-l-0">
            <div className="flex items-center justify-between text-xs font-medium text-slate-500">
              <span>Bản Server-Full (.jar)</span>
              <Server className="h-4 w-4 text-slate-400" aria-hidden="true" />
            </div>
            <p className="mt-2 font-mono text-2xl font-semibold text-slate-900 tabular-nums">
              ~{summary.estimatedServerKb} KB
            </p>
            <p className="mt-1 text-xs text-slate-500 tabular-nums">
              {summary.serverFullFiles} tệp · Đã loại bỏ render và texture
            </p>
          </div>

          <div className="border-t border-slate-200 p-5 lg:border-t-0">
            <div className="flex items-center justify-between text-xs font-medium text-slate-500">
              <span>Thời kỳ BTW kích hoạt</span>
              <Layers className="h-4 w-4 text-slate-400" aria-hidden="true" />
            </div>
            <p className="mt-2 font-mono text-2xl font-semibold text-slate-900 tabular-nums">
              {activeAgesCount} / 4
            </p>
            <p className="mt-1 text-xs text-slate-500 tabular-nums">
              {summary.totalFiles} tệp dự án · {summary.textureCount} texture 16x16
            </p>
          </div>

          <div className="border-t border-slate-200 p-5 sm:border-l lg:border-t-0 lg:border-l-0">
            <div className="flex items-center justify-between text-xs font-medium text-slate-500">
              <span>Tự động hóa GitHub CI</span>
              <ShieldCheck className="h-4 w-4 text-emerald-600" aria-hidden="true" />
            </div>
            <p className="mt-2 font-mono text-2xl font-semibold text-slate-900 tabular-nums">
              2 Artifacts
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Nhánh {config.ci.triggerBranch} · Gradle 8.10.2 tự cài đặt
            </p>
          </div>
        </div>
      </section>

      {/* Dual-JAR Partition Table */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-baseline justify-between gap-2">
          <h2 className="text-lg font-semibold text-slate-900">
            01. Phân tách nội dung giữa 2 file biên dịch
          </h2>
          <button
            type="button"
            onClick={() => onNavigate('explorer')}
            className="inline-flex items-center gap-1.5 text-xs font-medium text-amber-700 hover:text-amber-800 whitespace-nowrap shrink-0"
          >
            Xem toàn bộ mã nguồn
            <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
          </button>
        </div>

        <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50/70 text-xs font-medium text-slate-600">
                <th className="px-4 py-3">Tệp xuất ra (GitHub Actions)</th>
                <th className="px-4 py-3">Đối tượng cài đặt</th>
                <th className="px-4 py-3">Thành phần giữ lại</th>
                <th className="px-4 py-3">Thành phần loại bỏ</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 text-xs leading-relaxed text-slate-700">
              <tr className="hover:bg-slate-50/60">
                <td className="px-4 py-3.5 font-mono font-medium text-slate-900 whitespace-nowrap">
                  {config.modId}-1.12.2-{config.modVersion}-client-slim.jar
                </td>
                <td className="px-4 py-3.5 whitespace-nowrap text-slate-600">
                  Máy người chơi (mods/)
                </td>
                <td className="px-4 py-3.5">
                  Registry Block/Item dùng chung, gói tin mạng, HUD phạt Đói/Máu, hiệu ứng tối viền
                  Gloom, 13 texture 16x16 và tệp ngôn ngữ vi_vn/en_us.
                </td>
                <td className="px-4 py-3.5 text-slate-500">
                  Toàn bộ gói <span className="font-mono text-slate-700">server/**</span> (AI quái,
                  đồ thị cơ khí, Hardcore Spawn, vòng lặp sinh tồn).
                </td>
              </tr>
              <tr className="hover:bg-slate-50/60">
                <td className="px-4 py-3.5 font-mono font-medium text-slate-900 whitespace-nowrap">
                  {config.modId}-1.12.2-{config.modVersion}-server-full.jar
                </td>
                <td className="px-4 py-3.5 whitespace-nowrap text-slate-600">
                  Dedicated Server Forge 1.12.2
                </td>
                <td className="px-4 py-3.5">
                  Registry Block/Item dùng chung, công thức JSON, TileEntity lò nung/vạc/Crucible,
                  động cơ cơ khí, Gloom, Hardcore Spawn và AI quái vật.
                </td>
                <td className="px-4 py-3.5 text-slate-500">
                  Gói <span className="font-mono text-slate-700">client/**</span>,{' '}
                  <span className="font-mono text-slate-700">ClientProxy</span> và toàn bộ thư mục
                  textures, models, blockstates.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      {/* 4 Ages Progression Controls */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-baseline justify-between gap-2">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">
              02. Tiến trình 4 Thời kỳ Better Than Wolves
            </h2>
            <p className="mt-0.5 text-xs text-slate-500">
              Bật hoặc tắt các Thời kỳ mở rộng để tự động đồng bộ{' '}
              <span className="font-mono text-slate-700">BtwConfig.java</span> và công thức chế tạo
              trong bản xuất.
            </p>
          </div>
          <button
            type="button"
            onClick={() => onNavigate('config')}
            className="inline-flex items-center gap-1.5 text-xs font-medium text-amber-700 hover:text-amber-800 whitespace-nowrap shrink-0"
          >
            Tinh chỉnh thông số cân bằng
            <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
          </button>
        </div>

        <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
          {BTW_AGES.map((age) => {
            const enabled = config.enabledAges[age.id];
            const isCoreAge = age.id === 'age1_stone';

            return (
              <div
                key={age.id}
                className={`rounded-lg border p-5 transition-colors ${
                  enabled
                    ? 'border-slate-200 bg-white'
                    : 'border-slate-200/80 bg-slate-50/70 opacity-80'
                }`}
              >
                <div className="flex items-start justify-between gap-4">
                  <div className="space-y-1">
                    <p className="text-xs font-medium text-slate-500">
                      Giai đoạn 0{age.order} · {enabled ? 'Đang kích hoạt' : 'Đang tạm tắt'}
                    </p>
                    <h3 className="text-base font-semibold text-slate-900">{age.title}</h3>
                    <p className="text-xs text-slate-600">{age.subtitle}</p>
                  </div>

                  <button
                    type="button"
                    disabled={isCoreAge}
                    onClick={() => onToggleAge(age.id)}
                    aria-pressed={enabled}
                    aria-label={`${enabled ? 'Tắt' : 'Bật'} ${age.title}`}
                    className={`rounded-md border px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                      isCoreAge
                        ? 'cursor-not-allowed border-slate-200 bg-slate-100 text-slate-500'
                        : enabled
                          ? 'border-slate-900 bg-slate-900 text-white hover:bg-slate-800'
                          : 'border-slate-300 bg-white text-slate-700 hover:bg-slate-50'
                    }`}
                  >
                    {isCoreAge ? 'Lõi bắt buộc' : enabled ? 'Đang bật' : 'Đã tắt'}
                  </button>
                </div>

                <p className="mt-3 text-xs leading-relaxed text-slate-600">{age.summary}</p>

                <div className="mt-4 grid grid-cols-1 gap-3 border-t border-slate-100 pt-3 text-xs sm:grid-cols-2">
                  <div>
                    <p className="font-medium text-slate-800">Khối & Vật phẩm</p>
                    <p className="mt-1 text-slate-600">
                      {[...age.blocks, ...age.items].join(' · ')}
                    </p>
                  </div>
                  <div>
                    <p className="font-medium text-slate-800">Động cơ Server-Full</p>
                    <ul className="mt-1 space-y-1 text-slate-600">
                      {age.serverSystems.slice(0, 2).map((sys) => (
                        <li key={sys} className="flex items-start gap-1.5">
                          <Check
                            className="mt-0.5 h-3.5 w-3.5 shrink-0 text-emerald-600"
                            aria-hidden="true"
                          />
                          <span>{sys}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </section>

      {/* Quick 3-step deployment strip */}
      <section className="rounded-lg border border-slate-200 bg-white p-6">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="space-y-1">
            <h2 className="text-base font-semibold text-slate-900">
              03. Bấm Push to GitHub là có ngay 2 file JAR
            </h2>
            <p className="text-xs leading-relaxed text-slate-600">
              Mã nguồn Forge 1.12.2 đã nằm sẵn ở thư mục gốc. Sau khi bấm{' '}
              <strong className="font-medium text-slate-800">Push to GitHub</strong>, vào tab{' '}
              <strong className="font-medium text-slate-800">Actions</strong> hoặc{' '}
              <strong className="font-medium text-slate-800">Releases</strong> trên GitHub để tải
              trực tiếp 2 file <span className="font-mono text-slate-800">.jar</span> (không cần tải
              ZIP hay gõ lệnh Git trừ khi bạn muốn đổi cấu hình khác).
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3 shrink-0">
            <button
              type="button"
              onClick={() => onNavigate('pipeline')}
              className="rounded-md border border-slate-300 bg-white px-4 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50 whitespace-nowrap shrink-0"
            >
              Xem quy trình GitHub Actions
            </button>
            <button
              type="button"
              disabled={!isValid || isExporting}
              onClick={onExportZip}
              className="rounded-md bg-amber-700 px-4 py-2 text-xs font-medium text-white hover:bg-amber-800 disabled:cursor-not-allowed disabled:opacity-50 whitespace-nowrap shrink-0"
            >
              {isExporting ? 'Đang đóng gói ZIP...' : 'Tải gói GitHub (.zip)'}
            </button>
          </div>
        </div>
      </section>
    </div>
  );
}
