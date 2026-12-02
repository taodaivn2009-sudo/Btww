# WolfForge BTW 1.12.2 (Forge Dual-JAR)

Dự án Minecraft **Forge 1.12.2** tái hiện lối chơi **Better Than Wolves** và tự động biên dịch ra **2 file JAR** trên GitHub Actions:

1. `wolfforge-1.12.2-1.0.0-client-slim.jar` — Bản siêu nhẹ cho người chơi cài vào thư mục `mods/`.
2. `wolfforge-1.12.2-1.0.0-server-full.jar` — Bản đầy đủ logic cho Dedicated Server Forge 1.12.2.

## Nhận 2 file JAR trên GitHub

1. Bấm **Push to GitHub** từ AI Studio để đẩy kho này lên GitHub.
2. Mở tab **Actions** (hoặc **Releases**) trên repository GitHub để tải 2 file `.jar`.
3. Nếu tab **Actions** chưa hiện workflow (do GitHub giới hạn quyền OAuth đẩy thư mục `.github/workflows/`), vào **Actions → New workflow → set up a workflow yourself**, dán nội dung tệp `.github/workflows/build.yml` và bấm **Commit changes** — từ đó mọi lần push đều tự biên dịch 2 file JAR.
