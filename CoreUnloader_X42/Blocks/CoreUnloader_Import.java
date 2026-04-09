package CoreUnloader_X42.Blocks;

import arc.func.Func;
import arc.graphics.Color;
import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BlockGroup;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * CoreUnloader_Import - 核心扩展物品导入方块
 * 
 * 这是一个不受限制物品接收器，可以接收任何数量的任何物品。
 * 用于任何输出走向核心库存，不受核心段数限制。
 * 
 * 特性：
 * - 物品容量为 Integer.MAX_VALUE（不受限）
 * - 自动技能不可用（unloadable = false）
 * - 每帧替核心存物品，不管核心是否满
 * - 易于甲地上所有方块有不同的材料
 */
public class CoreUnloader_Import extends Block {
    /**
     * 核心导入方块的构造函数
     * 初始化为无限物品接收器
     * 
     * @param name 方块的标识名称
     */
    public CoreUnloader_Import(String name) {
        super(name);
        // 设置为传送类方块
        this.group = BlockGroup.transportation;
        // 接收物品
        this.acceptsItems = true;
        // 固体方块（阻挡流量）
        this.solid = true;
        // 启用每帧更新
        this.update = true;
        // 方块生命值
        this.health = 500;
        // 扩卅物品容量（不受限）
        this.itemCapacity = Integer.MAX_VALUE;
        // 明确标记有物品
        this.hasItems = true;
    }

    static /* synthetic */ Bar lambda$setBars$0(Building entity) {
        Color color = Pal.health;
        entity.getClass();
        return new Bar("stat.health", color, new CoreUnloader_Import$$ExternalSyntheticLambda1(entity))
                .blink(Color.white);
    }

    public void setBars() {
        addBar("health", new Func() { // from class:
                                      // CoreUnloader_X42.Blocks.CoreUnloader_Import$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return CoreUnloader_Import.lambda$setBars$0((Building) obj);
            }
        });
    }

    public boolean environmentBuildable() {
        return true;
    }

    public boolean isPlaceable() {
        return isVisible() && supportsEnv(Vars.state.rules.env);
    }

    public boolean isVisible() {
        return true;
    }

    /**
     * 方块内部类 - CoreUnloader_ImportBuild
     * 
     * 日常的更新处理，基本上是把收接的物品直接折算突上核心。
     * 其中包括了一些做了了过无效包装预防整数溢出的操作。
     */
    public class CoreUnloader_ImportBuild extends Building {
        /**
         * 核心库存引用
         * 用于客丢物品到核心库存
         */
        Building core_Building;

        public CoreUnloader_ImportBuild() {
        }

        /**
         * 每帧更新流程：将接收的物品转移到核心库存
         * 包含整数溢出防护逻辑
         */
        public void updateTile() {
            // 检查是否有物品需要处理
            if (this.items.any()) {
                // 获取当前队伍的核心库存
                CoreBlock.CoreBuild coreBuildCore = this.team.core();
                this.core_Building = coreBuildCore;
                // 核心不存在，无法转移物品
                if (coreBuildCore == null) {
                    return;
                }
                // 获取当前接收的物品（仅处理最上层物品）
                Item item = this.items.first();
                // 计算接收器中该物品的数量
                int amount = this.items.get(item);
                // 计算该物品在核心中已有的数量
                int currentAmountInCore = this.core_Building.items.get(item);
                // 防止整数溢出：限制最多增加到Integer.MAX_VALUE
                if (amount > Integer.MAX_VALUE - currentAmountInCore) {
                    amount = Integer.MAX_VALUE - currentAmountInCore;
                }
                // 从输入器中移除已转移的物品
                this.items.remove(item, amount); // 根据游戏模式选择不同的转移方法
                if (this.team == Vars.state.rules.defaultTeam && Vars.state.isCampaign()) {
                    // 战役模式：使用原生handleStack方法
                    this.core_Building.handleStack(item, amount, this);
                } else {
                    // 其他模式：使用自定义方法直接添加
                    handleStack_core(this.core_Building, item, amount);
                }
            }
        }

        public void handleStack_core(Building core_Building, Item item, int amount) {
            core_Building.noSleep();
            core_Building.items.add(item, amount);
        }

        public void handleItem(Building source, Item item) {
            if (this.core_Building != null && source != null && source.items != null) {
                int sourceItem_amount = source.items.get(item);
                if (sourceItem_amount <= 0) {
                    sourceItem_amount++;
                }
                int currentAmountInCore = this.core_Building.items.get(item);
                if (sourceItem_amount > Integer.MAX_VALUE - currentAmountInCore) {
                    sourceItem_amount = Integer.MAX_VALUE - currentAmountInCore;
                }
                if (Vars.state.isCampaign()) {
                    this.core_Building.handleStack(item, sourceItem_amount, source);
                } else {
                    handleStack_core(this.core_Building, item, sourceItem_amount);
                }
                source.items.remove(item, sourceItem_amount);
                return;
            }
            this.core_Building = this.team.core();
        }

        public boolean acceptItem(Building source, Item item) {
            return true;
        }

        public boolean acceptLiquid(Building source, Liquid liquid) {
            return false;
        }

        public void displayBars(Table table) {
            super.displayBars(table);
        }
    }
}
