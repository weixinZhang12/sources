package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.Heat_Centrum;
import CoreUnloader_X42.Blocks.LiquidTransferStation;
import CoreUnloader_X42.OverrideClass.PowerNodeMKM;
import arc.Core;
import arc.Events;
import arc.func.Cons;
import arc.struct.Seq;
import java.util.Iterator;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.content.TechTree;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;
import mindustry.world.draw.DrawHeatOutput;
import mindustry.world.draw.DrawMulti;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * CoreUnloader_Blocks - 核心卸载器模组整流程业务处理中学网会
 * 
 * 这是整个模组的整合业务准备中学，它会在游戏启动斶丢出流线。
 * 
 * 性醚：
 * - load() - 加载所有自定义方块（可令一个游戏危及）
 * - loadEvents() - 注册游戏事件监听器（世界加载、方块构建）
 * - lambda$loadEvents$0() - 世界加载时，会扫描整个世界找到液体传输站和热量中心的位置
 * - lambda$loadEvents$1() - 方块构建合敢罒罎时，綁定方块位置信息到全局数整数
 */
public class CoreUnloader_Blocks {
    // ============ 静态方块实例定义 ============

    /** 液体导入方块 */
    public static Block Liquid_Import;

    /** 液体导出方块 */
    public static Block Liquid_Output;

    /** 核心物品导入方块 */
    public static Block coreItems_Import;

    /** 核心物品导出方块（拼写错误的变量名） */
    public static Block coreItems_Outpu;

    /** 核心物品导出导入方块（输出量可调节） */
    public static Block coreItems_Output_Import;

    /** 热量中心方块 */
    public static Block heat_Centrum;

    /** 热量导入方块 */
    public static Block heat_Import;

    /** 热量导出方块 */
    public static Block heat_Output;

    /** 液体罐方块（存储液体） */
    public static Block liquidTank_X;

    /** 电力节点方块（改进版） */
    public static Block powerNodeMKM;

    // ============ 临时缓存 ============

    /** 物品临时序列缓存 */
    static Seq<Item> item_Seq = new Seq<>();

    /** 液体临时序列缓存 */
    static Seq<Liquid> liquid_Seq = new Seq<>();

    /** 方块临时序列缓存 */
    static Seq<Block> block_Seq = new Seq<>();

    /**
     * 加载游戏事件监听器
     * 监听两个关键的游戏事件：
     * 1. WorldLoadEvent - 世界加载完成时
     * 2. BlockBuildEndEvent - 方块建造完成或破坏时
     */
    public void loadEvents() {
        // 注册世界加载事件监听器
        Events.on(EventType.WorldLoadEvent.class, new Cons() { // from class:
                                                               // CoreUnloader_X42.Blocks.CoreUnloader_Blocks$$ExternalSyntheticLambda0
            public final void get(Object obj) {
                // 世界加载时，扫描所有方块找到液体传输站和热量中心
                CoreUnloader_Blocks.lambda$loadEvents$0((EventType.WorldLoadEvent) obj);
            }
        });
        // 注册方块构建/破坏事件监听器
        Events.on(EventType.BlockBuildEndEvent.class, new Cons() { // from class:
                                                                   // CoreUnloader_X42.Blocks.CoreUnloader_Blocks$$ExternalSyntheticLambda1
            public final void get(Object obj) {
                // 方块构建或破坏时，更新全局位置数据
                CoreUnloader_Blocks.lambda$loadEvents$1((EventType.BlockBuildEndEvent) obj);
            }
        });
    }

    /**
     * 世界加载事件处理方法
     * 当游戏世界加载完成时被调用
     * 
     * 主要功能：
     * 1. 设置石英团队的建造速度倍数为100倍（加快建造速度）
     * 2. 清空所有团队的位置缓存
     * 3. 扫描整个世界地图找到液体传输站和热量中心的位置
     * 4. 计算方块建造成本
     */
    static /* synthetic */ void lambda$loadEvents$0(EventType.WorldLoadEvent e) {
        int i;
        // 设置石英团队（Team.sharded）的建造速度为100倍
        Vars.state.rules.teams.get(Team.sharded).buildSpeedMultiplier = 100.0f;

        // 获取游戏世界的高度和宽度
        int height = Vars.world.height();
        int width = Vars.world.width();

        // 初始化全局数据缓存，清空所有团队的位置和引用记录
        int i2 = 0;
        int length = BL.liquidTransferStation_Pos.length; // 支持20个团队
        while (true) {
            if (i2 >= length) {
                break;
            }
            // 清空液体传输站位置
            BL.liquidTransferStation_Pos[i2] = 0;
            BL.liquidTransferStation_Building[i2] = null;
            // 清空热量中心位置
            BL.heatCentrum_Pos[i2] = 0;
            BL.heatCentrum_Building[i2] = null;
            i2++;
        }
        // 扫描整个游戏世界，找到所有液体传输站和热量中心
        for (int i3 = 0; i3 < width; i3++) {
            for (int ii = 0; ii < height; ii++) {
                // 获取该位置的建筑
                Building building = Vars.world.build(i3, ii);

                // 检查是否是液体传输站
                if (building instanceof LiquidTransferStation.LiquidTransferStation_Build) {
                    // 记录该团队的液体传输站位置
                    BL.liquidTransferStation_Pos[building.team.id] = building.pos();
                    // 记录该团队的液体传输站建筑实例
                    BL.liquidTransferStation_Building[building.team.id] = building;
                }

                // 检查是否是热量中心
                if (building instanceof Heat_Centrum.Heat_Centrum_Build) {
                    // 记录该团队的热量中心位置
                    BL.heatCentrum_Pos[building.team.id] = building.pos();
                    // 记录该团队的热量中心建筑实例
                    BL.heatCentrum_Building[building.team.id] = building;
                }
            }
        }
        // ============ 根据地形物品自动计算方块建造成本 ============

        // 创建物品序列，用于收集地图上的所有物品
        Seq<Item> itemSeq = new Seq<>();

        // 所有需要设置建造成本的自定义方块
        Block[] b = { coreItems_Outpu, coreItems_Import, coreItems_Output_Import, Liquid_Import, Liquid_Output,
                liquidTank_X, heat_Output, heat_Import, heat_Centrum, powerNodeMKM };

        // 获取游戏世界的所有瓷砖
        Tiles<Tile> tiles = Vars.world.tiles;

        // 遍历所有瓷砖，收集其上的物品
        for (Tile tile : tiles) {
            Block block = tile.block();
            // 如果是固体方块（如墙），使用其掉落物品
            if (block != null && block.solid) {
                Item wallDropItem = tile.wallDrop();
                if (wallDropItem != null && !itemSeq.contains(wallDropItem)) {
                    itemSeq.add(wallDropItem);
                }
            } else {
                // 否则使用地形掉落物品
                Item dropItem = tile.drop();
                if (dropItem != null && !itemSeq.contains(dropItem)) {
                    itemSeq.add(dropItem);
                }
            }
        }
        // 如果地图上有足够的物品
        if (itemSeq.size > 0) {
            // 移除沙子和废料（这些物品太常见了）
            itemSeq.remove(Items.sand);
            itemSeq.remove(Items.scrap);

            // 转换序列为数组
            Item[] itemSeq_array = new Item[itemSeq.size];
            int ix = 0;
            for (Item item : itemSeq) {
                itemSeq_array[ix] = item;
                ix++;
            }
            itemSeq.clear();

            // 按物品硬度进行冒泡排序（升序）
            // 硬度越高说明物品越稀有贵重
            for (int i4 = 0; i4 < itemSeq_array.length; i4++) {
                for (int j = i4 + 1; j < itemSeq_array.length; j++) {
                    if (itemSeq_array[i4] != null && itemSeq_array[j] != null
                            && itemSeq_array[i4].hardness > itemSeq_array[j].hardness) {
                        // 交换两个物品
                        Item temp = itemSeq_array[i4];
                        itemSeq_array[i4] = itemSeq_array[j];
                        itemSeq_array[j] = temp;
                    }
                }
            }

            // 为每个自定义方块设置建造成本
            // 使用地图上最常见的1-2种物品作为建造材料
            for (Block block2 : b) {
                switch (itemSeq_array.length) {
                    case 1:
                        // 只有一种物品：需要100个
                        block2.requirements = ItemStack.with(new Object[] { itemSeq_array[0], 100 });
                        break;
                    case 2:
                    default:
                        // 有两种或以上物品：各需要100个最容易的物品
                        block2.requirements = ItemStack
                                .with(new Object[] { itemSeq_array[0], 100, itemSeq_array[1], 100 });
                        break;
                }
            }
            return;
        }

        // 如果地图上没有可用的物品，则设置为免费建造
        for (Block block3 : b) {
            block3.requirements = ItemStack.empty;
        }
    }

    /**
     * 方块构建/破坏事件处理方法
     * 当方块完成构建或被破坏时被调用
     * 
     * 主要功能：
     * 当液体传输站或热量中心被破坏时，清除对应的全局缓存
     * 
     * @param e 方块构建事件
     */
    static /* synthetic */ void lambda$loadEvents$1(EventType.BlockBuildEndEvent e) {
        // 只处理破坏事件（e.breaking = true）
        if (e.breaking) {
            int pos = e.tile.pos();

            // 检查是否是液体传输站被破坏了
            if (pos == BL.liquidTransferStation_Pos[e.team.id]) {
                // 清除该团队的液体传输站位置和引用
                BL.liquidTransferStation_Pos[e.team.id] = 0;
                BL.liquidTransferStation_Building[e.team.id] = null;
            }
            // 检查是否是热量中心被破坏了
            else if (pos == BL.heatCentrum_Pos[e.team.id]) {
                // 清除该团队的热量中心位置和引用
                BL.heatCentrum_Pos[e.team.id] = 0;
                BL.heatCentrum_Building[e.team.id] = null;
            }
        }
    }

    /**
     * 加载并初始化所有自定义方块
     * 这个方法在游戏启动时被调用，用于创建和配置所有自定义方块
     */
    public void load() {
        // ============ 初始化电力节点方块 ============
        powerNodeMKM = new PowerNodeMKM("power-node-mkm") { // from class: CoreUnloader_X42.Blocks.CoreUnloader_Blocks.1
            {
                // 设置建造成本：10铜矿 + 30铁矿
                requirements(Category.power, ItemStack.with(new Object[] { Items.copper, 10, Items.lead, 30 }));
                // 最多连接20个节点（不受限制）
                this.maxNodes = 20;
                // 连接激光范围：15格*8=120分（与原生PowerNode相同但名义上不同）
                this.laserRange = 15.0f;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };
        // 解锁隐藏的液体，使它们可见
        Liquids.neoplasm.hidden = false;
        Liquids.gallium.hidden = false;

        // ============ 初始化核心物品输出方块 ============
        coreItems_Outpu = new CoreUnloader_Output("CoreItems-Output") { // from class:
                                                                        // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.2
            {
                // 设置建造成本：100铜矿
                requirements(Category.distribution, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 方块大小：1x1
                this.size = 1;
                // 不能被加速器加速
                this.canOverdrive = false;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化核心物品导入方块 ============
        coreItems_Import = new CoreUnloader_Import("CoreItems-Import") { // from class:
                                                                         // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.3
            {
                // 设置建造成本：100铜矿
                requirements(Category.distribution, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 不能被加速器加速
                this.canOverdrive = false;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化核心物品输出导入方块 ============
        coreItems_Output_Import = new CoreUnloader_Output_Import("CoreItems-OutputImport") { // from class:
                                                                                             // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.4
            {
                // 设置建造成本：100铜矿
                requirements(Category.distribution, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 不能被加速器加速
                this.canOverdrive = false;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化液体输出方块 ============
        Liquid_Output = new Liquid_Output("Liquid-Output") { // from class:
                                                             // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.5
            {
                // 设置建造成本：100铜矿
                requirements(Category.liquid, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 不能被加速器加速
                this.canOverdrive = false;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化液体导入方块 ============
        Liquid_Import = new Liquid_Import("Liquid-Import") { // from class:
                                                             // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.6
            {
                // 设置建造成本：100铜矿
                requirements(Category.liquid, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 不能被加速器加速
                this.canOverdrive = false;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化液体传输站（液体坦克） ============
        liquidTank_X = new LiquidTransferStation("liquid-tank-tankx") { // from class:
                                                                        // CoreUnloader_X42.Blocks.CoreUnloader_Blocks.7
            {
                // 设置建造成本：100铜矿
                requirements(Category.liquid, ItemStack.with(new Object[] { Items.copper, 100 }));
                // 方块大小：3x3
                this.size = 3;
                // 液体容量：10000单位
                this.liquidCapacity = 10000.0f;
                // 方块生命值：5000（耐久）
                this.health = 5000;
                // 不能被加速器加速
                this.canOverdrive = false;
                // 不可重建
                this.rebuildable = false;
                // 支持电力
                this.hasPower = true;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化热量输出方块 ============
        heat_Output = new Heat_Output("heat-output") { // from class: CoreUnloader_X42.Blocks.CoreUnloader_Blocks.8
            {
                // 设置建造成本：25铍矿
                requirements(Category.crafting, ItemStack.with(new Object[] { Items.beryllium, 25 }));
                // 方块大小：1x1
                this.size = 1;
                // 设置渲染器（默认 + 热量输出）
                this.drawer = new DrawMulti(new DrawBlock[] { new DrawDefault(), new DrawHeatOutput() });
                // 区域旋转设置
                this.regionRotated1 = 1;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化热量导入方块 ============
        heat_Import = new Heat_Import("heat-import") { // from class: CoreUnloader_X42.Blocks.CoreUnloader_Blocks.9
            {
                // 设置建造成本：25铍矿
                requirements(Category.crafting, ItemStack.with(new Object[] { Items.beryllium, 25 }));
                // 方块大小：1x1
                this.size = 1;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 初始化热量中心方块 ============
        heat_Centrum = new Heat_Centrum("heat-centrum") { // from class: CoreUnloader_X42.Blocks.CoreUnloader_Blocks.10
            {
                // 设置建造成本：25铍矿
                requirements(Category.crafting, ItemStack.with(new Object[] { Items.beryllium, 25 }));
                // 方块大小：3x3（中等方块）
                this.size = 3;
                // 环境要求：无特殊要求
                this.envRequired = 0;
                this.envDisabled = 0;
                this.envEnabled = -1;
                // 建造成本倍数：0.1倍（建造成本减少90%）
                this.buildCostMultiplier = 0.1f;
            }
        };

        // ============ 注册科技树事件 ============
        Events.on(EventType.ContentInitEvent.class, new Cons() { // from class:
                                                                 // CoreUnloader_X42.Blocks.CoreUnloader_Blocks$$ExternalSyntheticLambda2
            public final void get(Object obj) {
                // 在游戏内容初始化完成时，建立科技树节点关系
                CoreUnloader_Blocks.lambda$load$2((EventType.ContentInitEvent) obj);
            }
        });
    }

    /**
     * 科技树节点创建方法（在游戏内容初始化时调用）
     * 
     * 建立所有自定义方块在科技树中的位置和解锁关系
     */
    static /* synthetic */ void lambda$load$2(EventType.ContentInitEvent e) {
        // ============ 创建主科技树链 ============
        // 机械钻头 -> 核心导入
        new TechTree.TechNode(Blocks.mechanicalDrill.techNode, coreItems_Import,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 核心导入 -> 核心输出
        new TechTree.TechNode(coreItems_Import.techNode, coreItems_Outpu,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 核心输出 -> 核心输出导入（可调数量）
        new TechTree.TechNode(coreItems_Outpu.techNode, coreItems_Output_Import,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 核心输出导入 -> 液体传输站
        new TechTree.TechNode(coreItems_Output_Import.techNode, liquidTank_X,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 液体传输站 -> 液体导入
        new TechTree.TechNode(liquidTank_X.techNode, Liquid_Import,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 液体传输站 -> 电力节点增强版
        new TechTree.TechNode(liquidTank_X.techNode, powerNodeMKM,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));
        // 液体导入 -> 液体输出
        new TechTree.TechNode(Liquid_Import.techNode, Liquid_Output,
                ItemStack.with(new Object[] { Items.copper, 100, Items.lead, 100 }));

        // ============ 创建热量相关科技树链 ============
        // 核心堡垒（Bastion）-> 热量中心
        new TechTree.TechNode(Blocks.coreBastion.techNode, heat_Centrum,
                ItemStack.with(new Object[] { Items.beryllium, 100 }));
        // 热量中心 -> 热量导入
        new TechTree.TechNode(heat_Centrum.techNode, heat_Import,
                ItemStack.with(new Object[] { Items.beryllium, 100 }));
        // 热量导入 -> 热量输出
        new TechTree.TechNode(heat_Import.techNode, heat_Output, ItemStack.with(new Object[] { Items.beryllium, 100 }));

        // ============ 全局物品/液体缓存初始化 ============
        // 获取游戏中所有物品
        item_Seq.add(Vars.content.items());
        // 获取游戏中所有液体
        liquid_Seq.add(Vars.content.liquids());
        // 获取游戏中所有方块
        block_Seq.add(Vars.content.blocks());

        // ============ 禁用核心方块的非可建造物品焚化 ============
        Iterator it = block_Seq.iterator();
        while (it.hasNext()) {
            CoreBlock coreBlock = (Block) it.next();
            if (coreBlock instanceof CoreBlock) {
                CoreBlock coreBlock2 = coreBlock;
                // 让核心不焚化无法建造的物品（允许堆积）
                coreBlock2.incinerateNonBuildable = false;
            }
        }

        // ============ 创建模组科技树根节点 ============
        // 创建一个新的科技树根节点，用于本模组的科技
        TechTree.TechNode node = new TechTree.TechNode((TechTree.TechNode) null, coreItems_Import, ItemStack.empty);
        // 设置根节点显示名称（从国际化文本获取）
        node.name = Core.bundle.get("coreunloader");
        // 此根节点无需解锁（初始可用）
        node.requiresUnlock = false;
        // 将根节点添加到科技树总根节点列表
        TechTree.roots.add(node);

        // ============ 创建简化科技树（无解锁成本） ============
        // 这些节点是用于快速解锁的备用科技树
        // 核心导入 -> 核心输出（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, coreItems_Outpu, ItemStack.empty);
        // 核心导入 -> 核心输出导入（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, coreItems_Output_Import, ItemStack.empty);
        // 核心导入 -> 液体传输站（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, liquidTank_X, ItemStack.empty);
        // 液体传输站 -> 电力节点（无成本）
        new TechTree.TechNode(liquidTank_X.techNode, powerNodeMKM, ItemStack.empty);
        // 核心导入 -> 液体导入（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, Liquid_Import, ItemStack.empty);
        // 核心导入 -> 液体输出（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, Liquid_Output, ItemStack.empty);
        // 核心导入 -> 热量中心（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, heat_Centrum, ItemStack.empty);
        // 核心导入 -> 热量导入（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, heat_Import, ItemStack.empty);
        // 核心导入 -> 热量输出（无成本）
        new TechTree.TechNode(coreItems_Import.techNode, heat_Output, ItemStack.empty);
    }
}
