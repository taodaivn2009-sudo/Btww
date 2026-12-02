import { useEffect, useMemo, useState } from 'react';
import {
  AlertCircle,
  CheckCircle2,
  Code2,
  Download,
  GitBranch,
  LayoutGrid,
  Menu,
  SlidersHorizontal,
  X,
} from 'lucide-react';
import { CodeExplorerView } from './components/CodeExplorerView';
import { ConfigSimulatorView } from './components/ConfigSimulatorView';
import { OverviewView } from './components/OverviewView';
import { PipelineView } from './components/PipelineView';
import { DEFAULT_PROJECT_CONFIG } from './forge/defaults';
import { createProjectZipBlob, generateForgeProject } from './forge/generator';
import { partitionArtifacts, validateProjectConfig } from './forge/simulation';
import type { AgeId, BtwProjectConfig } from './forge/types';

type TabId = 'overview' | 'config' | 'explorer' | 'pipeline';

const STORAGE_KEY = 'wolfforge_btw_1122_config_v1';

const NAV_ITEMS: Array<{ id: TabId; label: string; breadcrumb: string; icon: typeof LayoutGrid }> = [
  { id: 'overview', label: 'Tổng quan & 4 Thời kỳ', breadcrumb: 'Tổng quan', icon: LayoutGrid },
  { id: 'config', label: 'Cấu hình & Mô phỏng', breadcrumb: 'Cấu hình BTW', icon: SlidersHorizontal },
  { id: 'explorer', label: 'Mã nguồn & Texture', breadcrumb: 'Mã nguồn dự án', icon: Code2 },
  { id: 'pipeline', label: 'GitHub Actions CI', breadcrumb: 'Tự động biên dịch', icon: GitBranch },
];

function loadInitialConfig(): BtwProjectConfig {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_PROJECT_CONFIG;
    const parsed = JSON.parse(raw) as Partial<BtwProjectConfig>;
    return {
      ...DEFAULT_PROJECT_CONFIG,
      ...parsed,
      enabledAges: { ...DEFAULT_PROJECT_CONFIG.enabledAges, ...(parsed.enabledAges ?? {}) },
      rules: { ...DEFAULT_PROJECT_CONFIG.rules, ...(parsed.rules ?? {}) },
      ci: { ...DEFAULT_PROJECT_CONFIG.ci, ...(parsed.ci ?? {}) },
    };
  } catch {
    return DEFAULT_PROJECT_CONFIG;
  }
}

export default function App() {
  const [config, setConfig] = useState<BtwProjectConfig>(loadInitialConfig);
  const [activeTab, setActiveTab] = useState<TabId>('overview');
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [isExporting, setIsExporting] = useState(false);
  const [exportNotice, setExportNotice] = useState<{
    type: 'success' | 'error';
    message: string;
  } | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(config));
    } catch {
      // Ignore storage quota issues
    }
  }, [config]);

  const validation = useMemo(() => validateProjectConfig(config), [config]);
  const files = useMemo(() => generateForgeProject(config), [config]);
  const { summary } = useMemo(() => partitionArtifacts(files), [files]);

  const workflowFile = useMemo(
    () => files.find((f) => f.path === '.github/workflows/build.yml'),
    [files],
  );

  const handleToggleAge = (ageId: AgeId) => {
    if (ageId === 'age1_stone') return;
    setConfig((prev) => ({
      ...prev,
      enabledAges: {
        ...prev.enabledAges,
        [ageId]: !prev.enabledAges[ageId],
      },
    }));
  };

  const handleResetDefaults = () => {
    setConfig(DEFAULT_PROJECT_CONFIG);
    setExportNotice(null);
  };

  const handleExportZip = async () => {
    if (!validation.valid) {
      setActiveTab('config');
      setExportNotice({
        type: 'error',
        message: 'Vui lòng sửa các lỗi định danh Mod trước khi tải gói mã nguồn.',
      });
      return;
    }

    setIsExporting(true);
    setExportNotice(null);
    try {
      const blob = await createProjectZipBlob(config);
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${config.modId}-forge-1.12.2-dualjar.zip`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.setTimeout(() => URL.revokeObjectURL(url), 4000);

      setExportNotice({
        type: 'success',
        message: `Đã xuất ${config.modId}-forge-1.12.2-dualjar.zip (${summary.totalFiles} tệp). Giải nén và đẩy lên GitHub để tự động biên dịch 2 file JAR.`,
      });
    } catch {
      setExportNotice({
        type: 'error',
        message: 'Không thể tạo tệp nén ZIP. Hãy thử lại.',
      });
    } finally {
      setIsExporting(false);
    }
  };

  const currentNav = NAV_ITEMS.find((n) => n.id === activeTab) ?? NAV_ITEMS[0];

  return (
    <div className="flex min-h-screen bg-slate-50 text-slate-900">
      {/* Desktop Sidebar (256px) */}
      <aside className="hidden w-64 shrink-0 border-r border-slate-200 bg-white lg:flex lg:flex-col">
        <div className="flex h-14 items-center border-b border-slate-200 px-5">
          <span className="font-display text-base font-bold tracking-tight text-slate-950 whitespace-nowrap shrink-0">
            WolfForge Studio
          </span>
        </div>

        <nav aria-label="Điều hướng chính" className="flex-1 space-y-1 p-3">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                aria-current={active ? 'page' : undefined}
                className={`flex w-full items-center gap-2.5 rounded-md px-3 py-2 text-xs font-medium transition-colors whitespace-nowrap ${
                  active
                    ? 'bg-slate-900 text-white'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`}
              >
                <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="border-t border-slate-200 p-4 text-xs text-slate-500">
          <p className="font-mono font-medium text-slate-800">{config.modId}</p>
          <p className="mt-1 tabular-nums">
            v{config.modVersion} · Forge 1.12.2
          </p>
          <p className="mt-1 tabular-nums">
            {summary.clientSlimFiles} tệp Client · {summary.serverFullFiles} tệp Server
          </p>
        </div>
      </aside>

      {/* Mobile Navigation Drawer */}
      {mobileNavOpen && (
        <div className="fixed inset-0 z-40 flex lg:hidden">
          <div
            className="fixed inset-0 bg-slate-950/40"
            onClick={() => setMobileNavOpen(false)}
            aria-hidden="true"
          />
          <aside className="relative z-50 flex w-64 max-w-[80vw] flex-col bg-white shadow-xl">
            <div className="flex h-14 items-center justify-between border-b border-slate-200 px-4">
              <span className="font-display text-base font-bold tracking-tight text-slate-950 whitespace-nowrap">
                WolfForge Studio
              </span>
              <button
                type="button"
                aria-label="Đóng menu điều hướng"
                onClick={() => setMobileNavOpen(false)}
                className="rounded-md p-1.5 text-slate-500 hover:bg-slate-100 hover:text-slate-900"
              >
                <X className="h-4 w-4" aria-hidden="true" />
              </button>
            </div>
            <nav aria-label="Điều hướng di động" className="flex-1 space-y-1 p-3">
              {NAV_ITEMS.map((item) => {
                const Icon = item.icon;
                const active = activeTab === item.id;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      setActiveTab(item.id);
                      setMobileNavOpen(false);
                    }}
                    aria-current={active ? 'page' : undefined}
                    className={`flex w-full items-center gap-2.5 rounded-md px-3 py-2.5 text-xs font-medium whitespace-nowrap ${
                      active
                        ? 'bg-slate-900 text-white'
                        : 'text-slate-700 hover:bg-slate-100'
                    }`}
                  >
                    <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
                    <span>{item.label}</span>
                  </button>
                );
              })}
            </nav>
          </aside>
        </div>
      )}

      {/* Main Column */}
      <div className="flex min-w-0 flex-1 flex-col">
        {/* Top Bar Contract: Breadcrumb on left, 1 primary action on right */}
        <header className="sticky top-0 z-30 flex h-14 items-center justify-between gap-4 border-b border-slate-200 bg-white/95 px-4 backdrop-blur-xs sm:px-6">
          <div className="flex min-w-0 items-center gap-3">
            <button
              type="button"
              aria-label="Mở menu điều hướng"
              onClick={() => setMobileNavOpen(true)}
              className="rounded-md p-1.5 text-slate-600 hover:bg-slate-100 hover:text-slate-900 lg:hidden"
            >
              <Menu className="h-5 w-5" aria-hidden="true" />
            </button>
            <nav aria-label="Đường dẫn" className="flex min-w-0 items-center gap-2 text-xs">
              <span className="hidden truncate font-medium text-slate-500 sm:inline">
                Forge 1.12.2
              </span>
              <span aria-hidden="true" className="hidden text-slate-300 sm:inline">
                /
              </span>
              <span className="truncate font-semibold text-slate-900">{currentNav.breadcrumb}</span>
            </nav>
          </div>

          <button
            type="button"
            disabled={isExporting}
            onClick={handleExportZip}
            className="inline-flex items-center gap-2 rounded-md bg-slate-900 px-3.5 py-2 text-xs font-medium text-white transition-colors hover:bg-slate-800 disabled:opacity-50 whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" aria-hidden="true" />
            <span>{isExporting ? 'Đang tạo ZIP...' : 'Tải gói GitHub (.zip)'}</span>
          </button>
        </header>

        {/* Export Status Banner */}
        {exportNotice && (
          <div
            role="status"
            className={`border-b px-4 py-2.5 text-xs sm:px-6 ${
              exportNotice.type === 'success'
                ? 'border-emerald-200 bg-emerald-50 text-emerald-900'
                : 'border-red-200 bg-red-50 text-red-900'
            }`}
          >
            <div className="mx-auto flex max-w-6xl items-center justify-between gap-3">
              <div className="flex items-center gap-2">
                {exportNotice.type === 'success' ? (
                  <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-600" aria-hidden="true" />
                ) : (
                  <AlertCircle className="h-4 w-4 shrink-0 text-red-600" aria-hidden="true" />
                )}
                <span>{exportNotice.message}</span>
              </div>
              <button
                type="button"
                aria-label="Đóng thông báo"
                onClick={() => setExportNotice(null)}
                className="rounded p-1 hover:bg-black/5"
              >
                <X className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            </div>
          </div>
        )}

        {/* Main Content Viewport */}
        <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-6 sm:px-6 sm:py-8">
          {activeTab === 'overview' && (
            <OverviewView
              config={config}
              summary={summary}
              onToggleAge={handleToggleAge}
              onNavigate={setActiveTab}
              onExportZip={handleExportZip}
              isExporting={isExporting}
              isValid={validation.valid}
            />
          )}

          {activeTab === 'config' && (
            <ConfigSimulatorView
              config={config}
              validation={validation}
              onUpdateConfig={setConfig}
              onResetDefaults={handleResetDefaults}
            />
          )}

          {activeTab === 'explorer' && <CodeExplorerView files={files} />}

          {activeTab === 'pipeline' && (
            <PipelineView
              config={config}
              workflowFile={workflowFile}
              onUpdateCi={(updater) =>
                setConfig((prev) => ({ ...prev, ci: updater(prev.ci) }))
              }
            />
          )}
        </main>
      </div>
    </div>
  );
}
