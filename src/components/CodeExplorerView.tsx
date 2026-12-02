import { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, Image as ImageIcon, Search } from 'lucide-react';
import type { ArtifactTarget, GeneratedFile } from '../forge/types';

interface CodeExplorerViewProps {
  files: GeneratedFile[];
}

type FilterKey = 'all' | 'client-slim' | 'server-full' | 'build-ci';

const TARGET_LABEL: Record<ArtifactTarget, string> = {
  both: 'Client-Slim + Server-Full',
  'client-slim': 'Chỉ Client-Slim.jar',
  'server-full': 'Chỉ Server-Full.jar',
  'build-ci': 'Gradle & GitHub Actions',
};

export function CodeExplorerView({ files }: CodeExplorerViewProps) {
  const [filter, setFilter] = useState<FilterKey>('all');
  const [query, setQuery] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>(
    files.find((f) => f.path === 'build.gradle')?.path ?? files[0]?.path ?? '',
  );
  const [copiedPath, setCopiedPath] = useState<string | null>(null);

  const filteredFiles = useMemo(() => {
    const q = query.trim().toLowerCase();
    return files.filter((f) => {
      if (filter === 'client-slim' && f.target !== 'client-slim' && f.target !== 'both') {
        return false;
      }
      if (filter === 'server-full' && f.target !== 'server-full' && f.target !== 'both') {
        return false;
      }
      if (filter === 'build-ci' && f.target !== 'build-ci') {
        return false;
      }
      if (q && !f.path.toLowerCase().includes(q) && !f.description.toLowerCase().includes(q)) {
        return false;
      }
      return true;
    });
  }, [files, filter, query]);

  const activeFile = useMemo(() => {
    return (
      filteredFiles.find((f) => f.path === selectedPath) ??
      filteredFiles[0] ??
      null
    );
  }, [filteredFiles, selectedPath]);

  const textureFiles = useMemo(
    () => files.filter((f) => f.language === 'png' && f.binaryBase64),
    [files],
  );

  const handleCopy = async (file: GeneratedFile) => {
    try {
      await navigator.clipboard.writeText(file.content);
      setCopiedPath(file.path);
      window.setTimeout(() => setCopiedPath(null), 1800);
    } catch {
      setCopiedPath(null);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-medium text-slate-500 tabular-nums">
            {files.length} tệp sẵn sàng biên dịch · Tự động cập nhật theo cấu hình
          </p>
          <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">
            Trình duyệt Mã nguồn & Texture Forge 1.12.2
          </h1>
        </div>

        {/* Interactive Artifact Filter Segmented Control */}
        <div
          role="tablist"
          aria-label="Lọc tệp theo bản đóng gói JAR"
          className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-slate-100 p-1"
        >
          {(
            [
              { id: 'all', label: 'Tất cả' },
              { id: 'client-slim', label: 'Client-Slim' },
              { id: 'server-full', label: 'Server-Full' },
              { id: 'build-ci', label: 'Gradle & CI' },
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              role="tab"
              type="button"
              aria-selected={filter === tab.id}
              onClick={() => setFilter(tab.id)}
              className={`rounded-md px-3 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                filter === tab.id
                  ? 'bg-white text-slate-900 shadow-xs'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      {/* Main Split Explorer */}
      <div className="grid grid-cols-1 overflow-hidden rounded-lg border border-slate-200 bg-white lg:grid-cols-12">
        {/* File Tree Sidebar */}
        <div className="border-b border-slate-200 lg:col-span-4 lg:border-r lg:border-b-0">
          <div className="border-b border-slate-200 p-3">
            <label htmlFor="explorer-search" className="sr-only">
              Tìm kiếm tệp mã nguồn
            </label>
            <div className="relative">
              <Search
                className="pointer-events-none absolute top-1/2 left-2.5 h-3.5 w-3.5 -translate-y-1/2 text-slate-400"
                aria-hidden="true"
              />
              <input
                id="explorer-search"
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Tìm build.gradle, Gloom, Axle..."
                className="w-full rounded-md border border-slate-200 bg-slate-50 py-1.5 pr-3 pl-8 text-xs text-slate-900 placeholder:text-slate-400 focus:border-slate-400 focus:bg-white focus:outline-none"
              />
            </div>
          </div>

          <div className="studio-scroll max-h-[540px] divide-y divide-slate-100 overflow-y-auto">
            {filteredFiles.length === 0 ? (
              <div className="p-6 text-center text-xs text-slate-500">
                Không tìm thấy tệp phù hợp với từ khóa &ldquo;{query}&rdquo;.
              </div>
            ) : (
              filteredFiles.map((file) => {
                const isSelected = activeFile?.path === file.path;
                const fileName = file.path.split('/').pop() ?? file.path;
                const dirPath = file.path.slice(0, file.path.length - fileName.length);

                return (
                  <button
                    key={file.path}
                    type="button"
                    onClick={() => setSelectedPath(file.path)}
                    className={`flex w-full items-start gap-2.5 px-3.5 py-2.5 text-left transition-colors ${
                      isSelected ? 'bg-amber-50/70' : 'hover:bg-slate-50'
                    }`}
                  >
                    {file.language === 'png' ? (
                      <ImageIcon
                        className={`mt-0.5 h-3.5 w-3.5 shrink-0 ${
                          isSelected ? 'text-amber-700' : 'text-slate-400'
                        }`}
                        aria-hidden="true"
                      />
                    ) : (
                      <FileCode2
                        className={`mt-0.5 h-3.5 w-3.5 shrink-0 ${
                          isSelected ? 'text-amber-700' : 'text-slate-400'
                        }`}
                        aria-hidden="true"
                      />
                    )}
                    <div className="min-w-0 flex-1">
                      <p
                        className={`truncate font-mono text-xs ${
                          isSelected ? 'font-semibold text-slate-950' : 'font-medium text-slate-800'
                        }`}
                      >
                        {fileName}
                      </p>
                      <p className="truncate font-mono text-[11px] text-slate-400">
                        {dirPath || '/'}
                      </p>
                      <p className="mt-0.5 text-[11px] text-slate-500">
                        {TARGET_LABEL[file.target]}
                      </p>
                    </div>
                  </button>
                );
              })
            )}
          </div>
        </div>

        {/* Code / Texture Preview Pane */}
        <div className="flex flex-col lg:col-span-8">
          {activeFile ? (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 bg-slate-50/70 px-4 py-3">
                <div className="min-w-0">
                  <p className="truncate font-mono text-xs font-semibold text-slate-900">
                    {activeFile.path}
                  </p>
                  <p className="mt-0.5 text-xs text-slate-500">
                    {TARGET_LABEL[activeFile.target]} · {activeFile.description}
                  </p>
                </div>

                {activeFile.language !== 'png' && (
                  <button
                    type="button"
                    onClick={() => handleCopy(activeFile)}
                    className="inline-flex items-center gap-1.5 rounded-md border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 whitespace-nowrap shrink-0"
                  >
                    {copiedPath === activeFile.path ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-emerald-600" aria-hidden="true" />
                        Đã sao chép
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" aria-hidden="true" />
                        Sao chép tệp
                      </>
                    )}
                  </button>
                )}
              </div>

              {activeFile.language === 'png' && activeFile.binaryBase64 ? (
                <div className="flex flex-1 flex-col items-center justify-center gap-4 bg-slate-950 p-10 text-center">
                  <div className="rounded-lg border border-slate-800 bg-slate-900 p-6">
                    <img
                      src={`data:image/png;base64,${activeFile.binaryBase64}`}
                      alt={activeFile.description}
                      width={128}
                      height={128}
                      className="pixelated h-32 w-32"
                    />
                  </div>
                  <div className="space-y-1">
                    <p className="font-mono text-xs font-medium text-slate-100">
                      {activeFile.path}
                    </p>
                    <p className="text-xs text-slate-400">
                      Định dạng PNG 16x16 chuẩn Minecraft 1.12.2 · Đóng gói riêng trong Client-Slim.jar
                    </p>
                  </div>
                </div>
              ) : (
                <pre className="studio-scroll max-h-[540px] flex-1 overflow-auto bg-slate-950 p-4 font-mono text-xs leading-relaxed text-slate-100">
                  <code>{activeFile.content}</code>
                </pre>
              )}
            </>
          ) : (
            <div className="flex h-80 items-center justify-center p-6 text-xs text-slate-500">
              Chọn một tệp ở danh sách bên trái để xem nội dung mã nguồn.
            </div>
          )}
        </div>
      </div>

      {/* Bundled 16x16 Texture Atlas Preview */}
      <section className="space-y-3">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Bộ 13 Texture 16x16 nhúng sẵn (chỉ đóng gói trong Client-Slim.jar)
          </h2>
          <p className="text-xs text-slate-500">
            Được sinh trực tiếp thành tệp PNG nhị phân chuẩn Minecraft 1.12.2 để tránh lỗi ô hồng
            đen khi vào game.
          </p>
        </div>

        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-7">
          {textureFiles.map((tex) => {
            const shortName = (tex.path.split('/').pop() ?? '').replace('.png', '');
            return (
              <button
                key={tex.path}
                type="button"
                onClick={() => {
                  setFilter('all');
                  setQuery('');
                  setSelectedPath(tex.path);
                }}
                className="flex flex-col items-center gap-2 rounded-lg border border-slate-200 bg-white p-3 text-center transition-colors hover:border-slate-300 hover:bg-slate-50"
              >
                <div className="flex h-12 w-12 items-center justify-center rounded-md bg-slate-900 p-1.5">
                  <img
                    src={`data:image/png;base64,${tex.binaryBase64}`}
                    alt={tex.description}
                    width={32}
                    height={32}
                    className="pixelated h-8 w-8"
                  />
                </div>
                <span className="w-full truncate font-mono text-[11px] font-medium text-slate-700">
                  {shortName}
                </span>
              </button>
            );
          })}
        </div>
      </section>
    </div>
  );
}
