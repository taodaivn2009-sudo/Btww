import type { AgeDefinition, BtwProjectConfig } from './types';

export const DEFAULT_PROJECT_CONFIG: BtwProjectConfig = {
  modId: 'wolfforge',
  modName: 'WolfForge BTW 1.12.2',
  modVersion: '1.0.0',
  basePackage: 'com.wolfforge.btw',
  author: 'WolfForgeTeam',
  description:
    'Tái hiện lối chơi sinh tồn khắc nghiệt và cơ khí kiểu Better Than Wolves cho Minecraft Forge 1.12.2, hỗ trợ tách 2 bản Client-Slim và Server-Full.',
  enabledAges: {
    age1_stone: true,
    age2_pottery: true,
    age3_mechanical: true,
    age4_steel: true,
  },
  rules: {
    noPunchTrees: true,
    hardcoreSpawn: true,
    hardcoreSpawnRadius: 1200,
    hungerPenaltyThreshold: 12,
    healthPenaltyThreshold: 10,
    gloomEnabled: true,
    gloomBuildRate: 1.0,
    hardcoreBuckets: true,
    barkDropChance: 0.75,
    kilnCookTicks: 1200,
    crucibleSmeltTicks: 1600,
    windmillTorque: 120,
    waterWheelTorque: 80,
    axleOverloadSnap: true,
    cropGrowthMultiplier: 0.35,
    wolfDungIntervalTicks: 6000,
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
    title: 'Thời kỳ 1: Đồ Đá & Sinh tồn khắc nghiệt',
    subtitle: 'Nền tảng bắt buộc — không đấm cây, sinh lý, Gloom & Hardcore Spawn',
    summary:
      'Khởi đầu trần trụi: không thể chặt gỗ bằng tay không, chặt thân cây tách vỏ cây và mùn cưa, đốt lửa trại thủ công, chịu phạt tốc độ khi đói/chấn thương và sợ bóng tối Gloom.',
    blocks: ['Campfire (Lửa trại)', 'Loose Cobblestone (Đá rời)'],
    items: ['Flint Hatchet (Rìu đá lửa)', 'Bark (Vỏ cây)', 'Sawdust (Mùn cưa)', 'Pointy Stick (Que nhọn)'],
    serverSystems: [
      'HardcoreSurvivalHandler (Chặn đấm gỗ, rơi vỏ cây, cấm nguồn nước vô hạn)',
      'SurvivalPenaltyHandler (Phạt Đói / Chấn thương đồng bộ tốc độ)',
      'GloomSystemHandler (Tích tụ bóng tối, ảo giác và sát thương Gloom)',
      'HardcoreSpawnHandler (Hồi sinh ngẫu nhiên theo bán kính xa)',
    ],
    clientFeatures: [
      'HudPenaltyOverlay (Thanh trạng thái Đói, Chấn thương và mức Gloom)',
      'GloomVignetteRenderer (Hiệu ứng tối viền màn hình khi mất sáng)',
    ],
  },
  {
    id: 'age2_pottery',
    order: 2,
    title: 'Thời kỳ 2: Gốm, Lửa & Nông nghiệp',
    subtitle: 'Lò gạch Brick Oven, Kiln nung gốm, Vạc Cauldron và thuộc da',
    summary:
      'Mở khóa chế biến thực phẩm bằng lò gạch và vạc đun trên lửa, nung đất sét trong Kiln thành bình chứa gốm, nuôi sói thu phân Dung để thuộc da và trồng cây gai Hemp.',
    blocks: ['Brick Oven (Lò nướng gạch)', 'Kiln Brick (Lò nung gốm)', 'Cauldron (Vạc đun)'],
    items: ['Unfired Urn (Bình gốm sống)', 'Fired Urn (Bình gốm chín)', 'Hemp Fiber (Sợi gai)', 'Tanned Leather (Da thuộc)', 'Dung (Phân sói)'],
    serverSystems: [
      'Kiln & Cauldron TileEntity Tick Engine (Kiểm tra lửa phía dưới, nấu theo thời gian)',
      'HardcoreFarmingHandler (Hạn chế tốc độ lớn cây trồng, thả phân từ sói được cho ăn)',
    ],
    clientFeatures: [
      'Block models & 16x16 pixel-art textures cho lò gạch, vạc đun và đồ gốm',
      'Hiển thị trạng thái lửa đốt và tiến trình nung đồng bộ từ Server',
    ],
  },
  {
    id: 'age3_mechanical',
    order: 3,
    title: 'Thời kỳ 3: Cơ khí (Mechanical Power)',
    subtitle: 'Trục Axle, Hộp số Gearbox, Cối xay Mill Stone & Năng lượng gió/nước',
    summary:
      'Xây dựng mạng lưới truyền động cơ khí từ Tay quay, Bánh xe nước và Cối xay gió truyền qua Trục Axle và Hộp số Gearbox để vận hành Cối xay bột và Máy cưa tự động.',
    blocks: ['Wooden Axle (Trục truyền động)', 'Gearbox (Hộp số đổi chiều)', 'Mill Stone (Cối xay đá)', 'Windmill Hub (Trục cối xay gió)'],
    items: ['Windmill Sail (Cánh buồm gió)', 'Hemp Rope (Dây thừng gai)', 'Gear (Bánh răng gỗ)'],
    serverSystems: [
      'MechanicalNetworkEngine (Đồ thị truyền lực, tính mô-men xoắn theo gió/bão/nước)',
      'Axle Overload Protection (Gãy trục khi kéo quá tải hoặc gặp bão mà không ngắt hộp số)',
    ],
    clientFeatures: [
      'Trạng thái khối xoay đồng bộ (POWERED/FACING) và âm thanh vận hành cơ khí',
      'Model khối nhẹ tối ưu cho bản Client-Slim',
    ],
  },
  {
    id: 'age4_steel',
    order: 4,
    title: 'Thời kỳ 4: Lửa Stoked & Thép Soulforged',
    subtitle: 'Nồi nấu Crucible, Soul Urn, Thép Soulforged và AI quái vật nâng cao',
    summary:
      'Giai đoạn cuối: dùng lửa cường hóa nấu chảy kim loại và linh hồn trong Crucible để rèn Thép Soulforged, đối mặt với AI quái vật hung hãn kiểu BTW.',
    blocks: ['Crucible (Nồi nấu luyện kim)', 'Hibachi (Bếp lửa kích hoạt redstone)'],
    items: ['Soulforged Steel Ingot (Thỏi thép Soulforged)', 'Soul Urn (Bình linh hồn)', 'Soulforged Pickaxe (Cuốc thép linh hồn)'],
    serverSystems: [
      'CrucibleSmeltingEngine (Công thức luyện thép Soulforged yêu cầu lửa cường hóa)',
      'HardcoreMobAIHandler (Tăng tầm phát hiện, hành vi nhện & zombie khắc nghiệt)',
    ],
    clientFeatures: [
      'Texture & model luyện kim Crucible, Hibachi và bộ công cụ Soulforged Steel',
      'Gói tin đồng bộ tiến trình luyện thép giữa Server-Full và Client-Slim',
    ],
  },
];
