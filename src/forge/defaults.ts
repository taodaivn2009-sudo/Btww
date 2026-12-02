import type { AgeDefinition, BtwProjectConfig } from './types';

export const DEFAULT_PROJECT_CONFIG: BtwProjectConfig = {
  modId: 'wolfforge',
  modName: 'WolfForge BTW 1.12.2',
  modVersion: '2.0.0',
  basePackage: 'com.wolfforge.btw',
  author: 'WolfForgeTeam',
  description:
    'Bản đại tu Better Than Wolves toàn diện cho Minecraft Forge 1.12.2 (27 khối, 48 vật phẩm/giáp/công cụ, 13 TileEntity, 45+ công thức BTW & tách 2 bản JAR Client-Slim / Server-Full).',
  enabledAges: {
    age1_stone: true,
    age2_pottery: true,
    age3_mechanical: true,
    age4_steel: true,
  },
  rules: {
    noPunchTrees: true,
    hardcoreSpawn: true,
    hardcoreSpawnRadius: 1500,
    hungerPenaltyThreshold: 12,
    healthPenaltyThreshold: 10,
    gloomEnabled: true,
    gloomBuildRate: 1.0,
    hardcoreBuckets: true,
    barkDropChance: 0.85,
    kilnCookTicks: 800,
    crucibleSmeltTicks: 1200,
    windmillTorque: 120,
    waterWheelTorque: 80,
    axleOverloadSnap: true,
    cropGrowthMultiplier: 0.35,
    wolfDungIntervalTicks: 4800,
    hardcoreMobAI: true,
  },
  ci: {
    triggerBranch: 'main',
    autoReleaseOnTag: true,
    gradleHeapGb: 3,
    includeSourcesJar: false,
    includeMixinBooterHook: false,
  },
};

export const BTW_AGES: AgeDefinition[] = [
  {
    id: 'age1_stone',
    order: 1,
    title: 'Thời kỳ 1: Đồ Đá, Strata & Sinh tồn khắc nghiệt',
    subtitle: 'Cấm đấm gỗ, Gốc cây cứng, Đá 3 tầng Strata, Đuốc tự tắt, Hardcore Sleep & Gloom',
    summary:
      'Đại tu triệt để đầu game: thay thế công thức vanilla (1 gỗ -> 2 ván, bỏ cuốc gỗ, bỏ đuốc/bánh mì nhanh), cọ lửa bằng Fire Plow/Bow Drill, nấu thịt trên Campfire tắt khi mưa, chịu phạt Đói/Chấn thương/Giáp nặng, nổi-chìm vật phẩm (Buoyancy) và bóng tối Gloom.',
    blocks: ['Campfire', 'Unlit Torch', 'Nethercoal Torch'],
    items: ['Sharp Stone', 'Loose Stone', 'Pointy Stick', 'Fire Plow', 'Bow Drill', 'Flint Hatchet', 'Bark', 'Sawdust', 'Plant Fiber', 'Hemp Seeds'],
    serverSystems: [
      'HardcoreSurvivalHandler (Stumps, Strata 3 tầng Y<48/Y<24, Loose Stone, Cấm múc nước)',
      'SurvivalPenaltyHandler (Phạt Đói/Máu/Sát thương/Nhảy, Hardcore Healing, Trọng lượng giáp)',
      'HardcorePhysicsHandler (Hardcore Buoyancy nổi/chìm & Hardcore Torches tự tắt)',
      'GloomSystemHandler + HardcoreSpawnHandler (Bóng tối 3 cấp, Hardcore Spawn & Sleep)',
    ],
    clientFeatures: [
      'HudPenaltyOverlay (Peckish/Famished/Starving, Hurt/Wounded/Crippled, Gloom/Dread, Heavy Armor)',
      'Hiệu ứng tối viền 4 cạnh màn hình theo 3 cấp độ Gloom',
    ],
  },
  {
    id: 'age2_pottery',
    order: 2,
    title: 'Thời kỳ 2: Gốm, Bàn xoay, Vạc nấu & Chăn nuôi',
    subtitle: 'Turntable nặn gốm, Kiln đa khối, Brick Oven, Cauldron, Hemp & Đàn thú phản kháng',
    summary:
      'Nặn đất sét trên bàn xoay Turntable, nung gốm trong lò Kiln đa khối trên lửa xanh, thuộc da bằng vạc Cauldron với phân sói Dung, trồng cây gai Hemp dưới đèn Light Block trong chậu Planter, đối phó bò đá ngược và bầy thú bỏ chạy.',
    blocks: ['Brick Oven', 'Kiln Brick (Đa khối)', 'Cauldron', 'Turntable', 'Hemp Crop', 'Planter', 'Light Block'],
    items: ['Hemp / Fiber / Fabric', 'Flour & Bread Dough', 'Unfired/Fired Urn', 'Scoured/Tanned Leather', 'Dung', 'Tallow', 'Glue', 'Potash', 'Kibble', 'Hearty Stew', 'Cured Meat'],
    serverSystems: [
      'TileBtwProcessor + TileTurntable (Bàn xoay nặn gốm, Kiln đa khối, Vạc thuộc da/nấu súp)',
      'HardcoreFarmingAndMobHandler (Cây chậm lớn, Bò đá lại, Sói rớt Dung, Nhện bắn tơ)',
    ],
    clientFeatures: [
      'Bộ texture 16x16 & BlockState đầy đủ cho toàn bộ lò gốm, bàn xoay, cây gai và đèn',
      'Hiển thị trạng thái chọn khuôn Turntable trực tiếp trên Action Bar',
    ],
  },
  {
    id: 'age3_mechanical',
    order: 3,
    title: 'Thời kỳ 3: Cơ khí 3D & Tự động hóa',
    subtitle: 'Trục 3D (giới hạn 3 trục), Gearbox Redstone Clutch, Saw, Bellows, Hibachi, Hopper, Pulley',
    summary:
      'Mạng lưới truyền động cơ khí 3D thật sự từ Tay quay, Bánh xe nước, Cối xay gió qua Trục Axle (tự gãy nếu nối quá 3 trục hoặc gặp bão mà không ngắt Gearbox bằng Redstone) để chạy Mill Stone, Máy cưa Saw, Ống bễ Bellows thổi lửa xanh Stoked Fire, Phễu lọc Hopper, Thang máy Pulley & Block Dispenser.',
    blocks: ['Hand Crank', 'Windmill Anchor', 'Water Wheel Anchor', 'Axle 3D', 'Gearbox Clutch', 'Mill Stone', 'Saw', 'Bellows', 'Hibachi', 'Stoked Fire', 'Filtered Hopper', 'Pulley & Platform & Rope', 'Block Dispenser'],
    items: ['Wood Gear', 'Leather Strap', 'Drive Belt', 'Windmill Sail', 'Coal Dust'],
    serverSystems: [
      'MechanicalNetworkEngine (Truyền lực trục X/Y/Z, đứt trục thứ 4, bảo vệ bão qua Redstone Clutch)',
      'TileSaw + TileBellows + TileBtwHopper + TilePulley + TileBlockDispenser',
    ],
    clientFeatures: [
      'BlockState đầy đủ cho Axis X/Y/Z, Facing 6 hướng và trạng thái Lit/Powered',
      'Model khối nhẹ tối ưu cho bản Client-Slim',
    ],
  },
  {
    id: 'age4_steel',
    order: 4,
    title: 'Thời kỳ 4: Lửa Stoked, Thép Soulforged & Endgame',
    subtitle: 'Crucible luyện thép & tái chế, Hellfire, Soul Urn, Mattock, Battle Axe, Giáp Plate & Companion Cube',
    summary:
      'Lọc Đá Nether nghiền qua Phễu lấy Hellfire Dust & Soul Urn, nung trong Crucible trên Lửa xanh Stoked Fire để luyện Thép Soulforged, chế tạo Cuốc Chim Mattock đào đá tầng sâu, Chiến Phủ Battle Axe, bộ Giáp Da Thuộc (không nặng) & Giáp Thép Plate, Companion Cube và trao đổi Dân làng kiểu BTW.',
    blocks: ['Crucible', 'Companion Cube'],
    items: ['Ground Netherrack', 'Hellfire Dust', 'Concentrated Hellfire', 'Nethercoal', 'Soul Flux', 'Soul Urn', 'Soulforged Steel', 'Steel Mattock', 'Steel Battle Axe', 'Tanned Armor (4 món)', 'Plate Armor (4 món)'],
    serverSystems: [
      'Crucible Stoked Smelting & Gear Recycling (Luyện Thép Soulforged & nấu lại giáp sắt/vàng)',
      'HardcoreEndgameHandler (Hào quang Beacon/Companion Cube & Trao đổi Dân làng BTW)',
    ],
    clientFeatures: [
      'Texture giáp 64x32 cho bộ Tanned Leather Armor và Soulforged Plate Armor',
      'Đồng bộ toàn bộ công thức đại tu vanilla giữa Server-Full và Client-Slim',
    ],
  },
];
