import type { BtwProjectConfig, GeneratedFile } from './types';

export function generateBuildAndCiFiles(config: BtwProjectConfig): GeneratedFile[] {
  const { modId, modName, modVersion, basePackage, author, description, ci } = config;
  const packageSlash = basePackage.replace(/\./g, '/');

  const settingsGradle = `pluginManagement {
    repositories {
        maven {
            name = 'GTNH Maven'
            url = uri('https://nexus.gtnewhorizons.com/repository/public/')
            mavenContent {
                includeGroup('com.gtnewhorizons')
                includeGroupByRegex('com\\\\.gtnewhorizons\\\\..+')
            }
        }
        gradlePluginPortal()
        mavenCentral()
        mavenLocal()
    }
}

rootProject.name = '${modId}'
`;

  const gradleProperties = `# Forge 1.12.2 + RetroFuturaGradle Build Properties
org.gradle.jvmargs=-Xmx${ci.gradleHeapGb}G -XX:+UseG1GC
org.gradle.daemon=false
org.gradle.caching=true

mod_id=${modId}
mod_name=${modName}
mod_version=${modVersion}
maven_group=${basePackage}
minecraft_version=1.12.2
mcp_channel=stable
mcp_version=39
`;

  const mixinBlock = ci.includeMixinBooterHook
    ? `
repositories {
    maven {
        name = 'CleanroomMC'
        url = 'https://maven.cleanroommc.com'
    }
}

dependencies {
    // Optional MixinBooter hook for deep vanilla bytecode overrides
    compileOnly 'zone.rong:mixinbooter:9.1'
}
`
    : '';

  const buildGradle = `plugins {
    id 'java'
    id 'java-library'
    id 'com.gtnewhorizons.retrofuturagradle' version '1.4.2'
}

version = project.property('mod_version')
group = project.property('maven_group')

base {
    archivesName = project.property('mod_id')
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
${ci.includeSourcesJar ? '    withSourcesJar()\n' : ''}}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
    sourceCompatibility = '1.8'
    targetCompatibility = '1.8'
}

minecraft {
    mcVersion = '1.12.2'
    mcpMappingChannel = project.property('mcp_channel').toString()
    mcpMappingVersion = project.property('mcp_version').toString()
    username = 'WolfForgeDev'
}
${mixinBlock}
processResources {
    inputs.property 'version', project.version
    inputs.property 'mcversion', '1.12.2'
    inputs.property 'modid', project.property('mod_id')

    filesMatching('mcmod.info') {
        expand(
            'version': project.version,
            'mcversion': '1.12.2',
            'modid': project.property('mod_id')
        )
    }
}

jar {
    manifest {
        attributes(
            'Specification-Title': project.property('mod_id'),
            'Specification-Vendor': '${author}',
            'Specification-Version': '1',
            'Implementation-Title': project.name,
            'Implementation-Version': project.version,
            'Implementation-Vendor': '${author}'
        )
    }
}

/**
 * Artifact 1: Client-Slim JAR (nhẹ cho người chơi vào Multiplayer server)
 * - Giữ lại Registry dùng chung, Assets (textures/models/lang), HUD/Gloom Client và Proxy
 * - Loại bỏ hoàn toàn package server-only (AI, cơ khí nặng, worldgen, survival tick engine)
 */
tasks.register('packageClientSlimJar', Jar) {
    dependsOn tasks.named('reobfJar')
    group = 'build'
    description = 'Packages the lightweight Client-Slim Forge 1.12.2 JAR for players.'
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    archiveBaseName.set("\${project.property('mod_id')}-1.12.2")
    archiveVersion.set(project.version.toString())
    archiveClassifier.set('client-slim')

    from(tasks.named('reobfJar').map { reobfTask -> zipTree(reobfTask.outputs.files.singleFile) }) {
        exclude '${packageSlash}/server/**'
        exclude 'META-INF/MANIFEST.MF'
        exclude 'META-INF/*.SF'
        exclude 'META-INF/*.DSA'
        exclude 'META-INF/*.RSA'
    }

    manifest {
        attributes(
            'Implementation-Title': "\${project.name}-ClientSlim",
            'Implementation-Version': project.version,
            'WolfForge-Distribution': 'client-slim'
        )
    }
}

/**
 * Artifact 2: Server-Full JAR (đầy đủ logic BTW cho máy chủ Forge 1.12.2)
 * - Giữ toàn bộ Registry dùng chung, Network và toàn bộ package server-only
 * - Loại bỏ toàn bộ package client rendering và assets đồ họa/âm thanh
 */
tasks.register('packageServerFullJar', Jar) {
    dependsOn tasks.named('reobfJar')
    group = 'build'
    description = 'Packages the full Server-Side Forge 1.12.2 JAR without client rendering assets.'
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    archiveBaseName.set("\${project.property('mod_id')}-1.12.2")
    archiveVersion.set(project.version.toString())
    archiveClassifier.set('server-full')

    from(tasks.named('reobfJar').map { reobfTask -> zipTree(reobfTask.outputs.files.singleFile) }) {
        exclude '${packageSlash}/client/**'
        exclude '${packageSlash}/proxy/ClientProxy*'
        exclude 'assets/${modId}/textures/**'
        exclude 'assets/${modId}/models/**'
        exclude 'assets/${modId}/blockstates/**'
        exclude 'assets/${modId}/sounds/**'
        exclude 'META-INF/MANIFEST.MF'
        exclude 'META-INF/*.SF'
        exclude 'META-INF/*.DSA'
        exclude 'META-INF/*.RSA'
    }

    manifest {
        attributes(
            'Implementation-Title': "\${project.name}-ServerFull",
            'Implementation-Version': project.version,
            'WolfForge-Distribution': 'server-full'
        )
    }
}

tasks.register('buildDualJars') {
    group = 'build'
    description = 'Compiles, reobfuscates, and packages both Client-Slim and Server-Full JARs.'
    dependsOn tasks.named('packageClientSlimJar'), tasks.named('packageServerFullJar')
}

tasks.named('build') {
    dependsOn tasks.named('buildDualJars')
}
`;

  const releaseJob = ci.autoReleaseOnTag
    ? `
      - name: Publish GitHub Release (2 JARs)
        if: github.event_name == 'push'
        continue-on-error: true
        uses: softprops/action-gh-release@v2
        with:
          tag_name: \${{ startsWith(github.ref, 'refs/tags/v') && github.ref_name || 'latest-build' }}
          name: \${{ startsWith(github.ref, 'refs/tags/v') && github.ref_name || 'Latest Forge 1.12.2 Dual-JAR Build' }}
          files: |
            build/libs/*-client-slim.jar
            build/libs/*-server-full.jar
          make_latest: true
          generate_release_notes: true
`
    : '';

  const workflowYml = `name: Build Forge 1.12.2 Dual JARs (Client-Slim & Server-Full)

on:
  push:
    branches: [ "**" ]
    tags: [ "v*" ]
  pull_request:
    branches: [ "${ci.triggerBranch}" ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build-dual-jars:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Source
        uses: actions/checkout@v4

      - name: Set up JDK 8 (Minecraft 1.12.2 Toolchain)
        id: jdk8
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '8'

      - name: Set up JDK 21 (Gradle 8 Runtime)
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '21'

      - name: Set up Gradle 8.10.2
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.10.2'

      - name: Compile, Reobfuscate & Package Dual JARs
        run: >-
          gradle buildDualJars
          --no-daemon
          --stacktrace
          -Porg.gradle.java.installations.paths=\${{ steps.jdk8.outputs.path }}

      - name: Verify Dual JAR Outputs
        run: |
          ls -lh build/libs/*-client-slim.jar build/libs/*-server-full.jar

      - name: Upload Client-Slim JAR (For Players)
        uses: actions/upload-artifact@v4
        with:
          name: ${modId}-1.12.2-client-slim
          path: build/libs/*-client-slim.jar
          if-no-files-found: error

      - name: Upload Server-Full JAR (For Dedicated Server)
        uses: actions/upload-artifact@v4
        with:
          name: ${modId}-1.12.2-server-full
          path: build/libs/*-server-full.jar
          if-no-files-found: error
${releaseJob}`;

  const gitignore = `.gradle/
build/
run/
out/
.idea/
*.iml
.vscode/
.DS_Store
`;

  const mcmodInfo = JSON.stringify(
    [
      {
        modid: '${modid}',
        name: modName,
        description,
        version: '${version}',
        mcversion: '${mcversion}',
        url: '',
        updateUrl: '',
        authorList: [author],
        credits: 'Inspired by Better Than Wolves. Built for Minecraft Forge 1.12.2.',
        logoFile: '',
        screenshots: [],
        dependencies: [],
      },
    ],
    null,
    2,
  );

  const packMcmeta = JSON.stringify(
    {
      pack: {
        description: `${modName} resources`,
        pack_format: 3,
      },
    },
    null,
    2,
  );

  const readmeMd = `# ${modName} (Forge 1.12.2)

Dự án Minecraft **Forge 1.12.2** tái hiện lối chơi **Better Than Wolves** với kiến trúc tự động đóng gói **2 file JAR riêng biệt** qua GitHub Actions:

1. **\`${modId}-1.12.2-${modVersion}-client-slim.jar\`** — Bản siêu nhẹ cho người chơi cài vào \`mods/\` khi kết nối máy chủ (chỉ chứa Registry dùng chung, Texture/Model, HUD phạt đói/chấn thương và hiệu ứng Gloom).
2. **\`${modId}-1.12.2-${modVersion}-server-full.jar\`** — Bản đầy đủ logic cho Dedicated Server Forge 1.12.2 (chứa toàn bộ động cơ sinh tồn, Gloom, Hardcore Spawn, Cơ khí Mechanical Power, Lò nung/Vạc/Crucible và AI quái vật; đã loại bỏ code render phía Client).

## Cách tự động biên dịch 2 file JAR trên GitHub

1. Tạo một repository mới trên GitHub và đẩy toàn bộ thư mục này lên nhánh \`${ci.triggerBranch}\`:
   \`\`\`bash
   git init
   git add .
   git commit -m "Initial Forge 1.12.2 BTW Dual-JAR setup"
   git branch -M ${ci.triggerBranch}
   git remote add origin https://github.com/<TEN_TAI_KHOAN>/<TEN_REPO>.git
   git push -u origin ${ci.triggerBranch}
   \`\`\`
2. Mở tab **Actions** trên GitHub — workflow \`Build Forge 1.12.2 Dual JARs\` sẽ tự động chạy và xuất ra 2 Artifact tải trực tiếp:
   - \`${modId}-1.12.2-client-slim\`
   - \`${modId}-1.12.2-server-full\`
${
  ci.autoReleaseOnTag
    ? `3. (Tùy chọn) Tạo tag phiên bản để tự động phát hành GitHub Release kèm 2 file JAR:
   \`\`\`bash
   git tag v${modVersion}
   git push origin v${modVersion}
   \`\`\`
`
    : ''
}
## Chạy build cục bộ (nếu đã cài JDK 8 + Gradle 8.10.2)

\`\`\`bash
gradle buildDualJars
\`\`\`
`;

  return [
    {
      path: '.github/workflows/build.yml',
      content: workflowYml,
      language: 'yaml',
      target: 'build-ci',
      age: 'core',
      description: 'GitHub Actions tự động biên dịch và xuất 2 file JAR Client-Slim & Server-Full',
    },
    {
      path: 'build.gradle',
      content: buildGradle,
      language: 'groovy',
      target: 'build-ci',
      age: 'core',
      description: 'Cấu hình RetroFuturaGradle 1.4.2 + tác vụ reobfJar và tách 2 bản JAR',
    },
    {
      path: 'settings.gradle',
      content: settingsGradle,
      language: 'groovy',
      target: 'build-ci',
      age: 'core',
      description: 'Khai báo kho GTNH Maven và tên dự án Gradle',
    },
    {
      path: 'gradle.properties',
      content: gradleProperties,
      language: 'properties',
      target: 'build-ci',
      age: 'core',
      description: 'Thông số RAM JVM và phiên bản Forge 1.12.2 / MCP stable_39',
    },
    {
      path: '.gitignore',
      content: gitignore,
      language: 'text',
      target: 'build-ci',
      age: 'core',
      description: 'Loại trừ thư mục build và cache Gradle khỏi Git',
    },
    {
      path: 'README.md',
      content: readmeMd,
      language: 'markdown',
      target: 'build-ci',
      age: 'core',
      description: 'Hướng dẫn đẩy GitHub và lấy 2 file JAR sau khi biên dịch',
    },
    {
      path: 'src/main/resources/mcmod.info',
      content: mcmodInfo,
      language: 'json',
      target: 'both',
      age: 'core',
      description: 'Thông tin khai báo mod chuẩn Forge 1.12.2',
    },
    {
      path: 'src/main/resources/pack.mcmeta',
      content: packMcmeta,
      language: 'json',
      target: 'client-slim',
      age: 'core',
      description: 'Khai báo gói tài nguyên định dạng 1.12.2 (pack_format 3)',
    },
  ];
}
