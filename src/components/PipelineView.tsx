import { useState } from 'react';
import { ArrowRight, Check, Copy } from 'lucide-react';
import type { BtwProjectConfig, CiPipelineConfig, GeneratedFile } from '../forge/types';

interface PipelineViewProps {
  config: BtwProjectConfig;
  workflowFile: GeneratedFile | undefined;
  onUpdateCi: (updater: (prev: CiPipelineConfig) => CiPipelineConfig) => void;
}

export function PipelineView({
  config,
  workflowFile,
  onUpdateCi,
}: PipelineViewProps) {
  const [copiedCmd, setCopiedCmd] = useState(false);

  const gitCommands = `git init
git add .
git commit -m "Forge 1.12.2 BTW Dual-JAR initial setup"
git branch -M ${config.ci.triggerBranch}
git remote add origin https://github.com/<TEN_TAI_KHOAN>/${config.modId}-1.12.2.git
git push -u origin ${config.ci.triggerBranch}${
    config.ci.autoReleaseOnTag
      ? `\n\n# Tạo GitHub Release tự động đính kèm 2 file JAR:\ngit tag v${config.modVersion}\ngit push origin v${config.modVersion}`
      : ''
  }`;

  const handleCopyCommands = async () => {
    try {
      await navigator.clipboard.writeText(gitCommands);
      setCopiedCmd(true);
      window.setTimeout(() => setCopiedCmd(false), 1800);
    } catch {
      setCopiedCmd(false);
    }
  };

  const stages = [
    {
      step: '01',
      title: 'Bấm Push to GitHub',
      detail: 'Tự kích hoạt ngay trên mọi nhánh vừa đẩy lên',
    },
    {
      step: '02',
      title: 'Cài JDK 8 + JDK 21',
      detail: 'Temurin 8 biên dịch MC 1.12.2 · Temurin 21 chạy Gradle 8',
    },
    {
      step: '03',
      title: 'Gradle 8.10.2 & reobfJar',
      detail: 'Tự tải RetroFuturaGradle 1.4.2 + MCP stable_39',
    },
    {
      step: '04',
      title: 'Tách 2 bản phân phối',
      detail: 'packageClientSlimJar + packageServerFullJar',
    },
    {
      step: '05',
      title: 'Nhận ngay 2 file JAR',
      detail: config.ci.autoReleaseOnTag
        ? 'Xuất 2 Artifacts + tự đăng GitHub Release'
        : 'Xuất 2 Artifacts tải trực tiếp trong Actions',
    },
  ];

  return (
    <div className="space-y-6">
      <div>
        <p className="text-xs font-medium text-slate-500">
          Đã ghi sẵn vào .github/workflows/build.yml ở thư mục gốc · Bấm Push to GitHub là chạy ngay
        </p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">
          Pipeline Tự động Biên dịch 2 file JAR trên GitHub
        </h1>
      </div>

      {/* Horizontal 5-stage pipeline strip */}
      <section className="rounded-lg border border-slate-200 bg-white p-5">
        <h2 className="text-sm font-semibold text-slate-900">
          Luồng thực thi tự động khi bạn đẩy mã lên GitHub
        </h2>
        <div className="mt-4 grid grid-cols-1 gap-3 md:grid-cols-5">
          {stages.map((st, idx) => (
            <div key={st.step} className="relative flex items-stretch gap-2">
              <div className="flex-1 rounded-md border border-slate-200 bg-slate-50/70 p-3.5">
                <p className="font-mono text-[11px] font-semibold text-amber-700">{st.step}</p>
                <p className="mt-1 text-xs font-semibold text-slate-900">{st.title}</p>
                <p className="mt-1 text-[11px] leading-relaxed text-slate-600">{st.detail}</p>
              </div>
              {idx < stages.length - 1 && (
                <div className="hidden items-center text-slate-300 md:flex" aria-hidden="true">
                  <ArrowRight className="h-4 w-4" />
                </div>
              )}
            </div>
          ))}
        </div>
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        {/* CI Options + Git CLI */}
        <div className="space-y-6 lg:col-span-5">
          <section className="rounded-lg border border-slate-200 bg-white p-5">
            <h2 className="text-base font-semibold text-slate-900">Tùy chọn GitHub Actions</h2>

            <div className="mt-4 space-y-4">
              <div>
                <label htmlFor="ci-branch" className="block text-xs font-medium text-slate-700">
                  Nhánh chính kích hoạt biên dịch
                </label>
                <select
                  id="ci-branch"
                  value={config.ci.triggerBranch}
                  onChange={(e) =>
                    onUpdateCi((prev) => ({
                      ...prev,
                      triggerBranch: e.target.value as 'main' | 'master',
                    }))
                  }
                  className="mt-1 w-full rounded-md border border-slate-300 bg-white px-3 py-2 font-mono text-xs text-slate-900"
                >
                  <option value="main">main</option>
                  <option value="master">master</option>
                </select>
              </div>

              <div>
                <div className="flex justify-between text-xs">
                  <label htmlFor="ci-heap" className="font-medium text-slate-700">
                    RAM tối đa cho Gradle JVM
                  </label>
                  <span className="font-mono font-medium text-slate-900 tabular-nums">
                    -Xmx{config.ci.gradleHeapGb}G
                  </span>
                </div>
                <input
                  id="ci-heap"
                  type="range"
                  min={2}
                  max={6}
                  step={1}
                  value={config.ci.gradleHeapGb}
                  onChange={(e) =>
                    onUpdateCi((prev) => ({ ...prev, gradleHeapGb: Number(e.target.value) }))
                  }
                  className="mt-2 w-full accent-amber-700"
                />
              </div>

              <label
                htmlFor="ci-release"
                className="flex cursor-pointer items-start gap-3 rounded-md border border-slate-200 p-3 hover:bg-slate-50/70"
              >
                <input
                  id="ci-release"
                  type="checkbox"
                  checked={config.ci.autoReleaseOnTag}
                  onChange={(e) =>
                    onUpdateCi((prev) => ({ ...prev, autoReleaseOnTag: e.target.checked }))
                  }
                  className="mt-0.5 h-4 w-4 rounded border-slate-300 text-amber-700 focus:ring-amber-600"
                />
                <span>
                  <span className="block text-xs font-medium text-slate-900">
                    Tự tạo GitHub Release khi đẩy tag v*
                  </span>
                  <span className="block text-[11px] text-slate-500">
                    Tự đính kèm cả 2 file client-slim.jar và server-full.jar vào trang Releases.
                  </span>
                </span>
              </label>

              <label
                htmlFor="ci-mixin"
                className="flex cursor-pointer items-start gap-3 rounded-md border border-slate-200 p-3 hover:bg-slate-50/70"
              >
                <input
                  id="ci-mixin"
                  type="checkbox"
                  checked={config.ci.includeMixinBooterHook}
                  onChange={(e) =>
                    onUpdateCi((prev) => ({ ...prev, includeMixinBooterHook: e.target.checked }))
                  }
                  className="mt-0.5 h-4 w-4 rounded border-slate-300 text-amber-700 focus:ring-amber-600"
                />
                <span>
                  <span className="block text-xs font-medium text-slate-900">
                    Thêm khai báo MixinBooter (CleanroomMC)
                  </span>
                  <span className="block text-[11px] text-slate-500">
                    Bật nếu sau này bạn muốn can thiệp sâu bytecode vanilla bằng Mixin trên 1.12.2.
                  </span>
                </span>
              </label>
            </div>
          </section>

          <section className="rounded-lg border border-slate-200 bg-white p-5">
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-sm font-semibold text-slate-900">Lệnh đẩy nhanh lên GitHub</h2>
              <button
                type="button"
                onClick={handleCopyCommands}
                className="inline-flex items-center gap-1.5 rounded-md border border-slate-300 bg-white px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50 whitespace-nowrap shrink-0"
              >
                {copiedCmd ? (
                  <>
                    <Check className="h-3.5 w-3.5 text-emerald-600" aria-hidden="true" />
                    Đã chép
                  </>
                ) : (
                  <>
                    <Copy className="h-3.5 w-3.5" aria-hidden="true" />
                    Sao chép
                  </>
                )}
              </button>
            </div>
            <pre className="studio-scroll mt-3 overflow-x-auto rounded-md bg-slate-950 p-3.5 font-mono text-[11px] leading-relaxed text-slate-100">
              <code>{gitCommands}</code>
            </pre>
          </section>
        </div>

        {/* Live build.yml viewer */}
        <div className="flex flex-col overflow-hidden rounded-lg border border-slate-200 bg-white lg:col-span-7">
          <div className="border-b border-slate-200 bg-slate-50/70 px-4 py-3">
            <p className="font-mono text-xs font-semibold text-slate-900">
              .github/workflows/build.yml
            </p>
            <p className="mt-0.5 text-xs text-slate-500">
              Không cần file nhị phân gradle-wrapper.jar — GitHub Actions tự cài Gradle 8.10.2 và
              biên dịch ngay lập tức.
            </p>
          </div>
          <pre className="studio-scroll max-h-[540px] flex-1 overflow-auto bg-slate-950 p-4 font-mono text-xs leading-relaxed text-slate-100">
            <code>{workflowFile?.content ?? ''}</code>
          </pre>
        </div>
      </div>
    </div>
  );
}
