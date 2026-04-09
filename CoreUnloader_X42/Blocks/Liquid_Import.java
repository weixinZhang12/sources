package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.LiquidTransferStation;
import arc.func.Func;
import arc.graphics.Color;
import arc.scene.ui.layout.Table;
import java.util.Iterator;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * Liquid_Import - 液体导入方块
 * 
 * 这是一个液体输入集线器，可以从周围方块接收液体。
 * 它作为液体传输网络的入口点，将液体转发到液体传输站进行管理。
 * 
 * 特性：
 * - 可以接收来自其他方块的任何液体
 * - 显示用户界面上的液体等级条
 * - 与液体传输站通信以管理液体
 * - 易于放置和建造
 */
public class Liquid_Import extends Block {
    /**
     * 液体导入方块的构造函数
     * 初始化方块的基本属性，使其能够处理液体
     * 
     * @param name 方块的标识名称
     */
    public Liquid_Import(String name) {
        super(name);
        // 启用液体处理功能
        this.hasLiquids = true;
        // 使其成为固体方块（阻挡流量）
        this.solid = true;
        // 启用每帧更新处理
        this.update = true;
        // 设置液体容量为10000单位
        this.liquidCapacity = 10000.0f;
        // 允许在该方块上放置液体（初始化）
        this.placeableLiquid = true;
        // 方块的生命值
        this.health = 500;
        // 不显示液体流动动画
        this.displayFlow = false;
    }

    static /* synthetic */ Bar lambda$setBars$0(Building entity) {
        Color color = Pal.health;
        entity.getClass();
        return new Bar("stat.health", color, new CoreUnloader_Import$$ExternalSyntheticLambda1(entity)).blink(Color.white);
    }

    public void setBars() {
        addBar("health", new Func() { // from class: CoreUnloader_X42.Blocks.Liquid_Import$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return Liquid_Import.lambda$setBars$0((Building) obj);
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

    public class Liquid_ImportBuild extends Building {
        public Liquid_ImportBuild() {
        }

        public boolean acceptLiquid(Building source, Liquid liquid) {
            Building building = BL.liquidTransferStation_Building[this.team.id];
            if (building instanceof LiquidTransferStation.LiquidTransferStation_Build) {
                return building.acceptLiquid(this, liquid);
            }
            return false;
        }

        public void handleLiquid(Building source, Liquid liquid, float amount) {
            Building building = BL.liquidTransferStation_Building[this.team.id];
            if ((building instanceof LiquidTransferStation.LiquidTransferStation_Build) && building.acceptLiquid(this, liquid)) {
                building.handleLiquid(this, liquid, amount);
            }
        }

        public void displayBars(Table table) {
            super.displayBars(table);
            Building building = BL.liquidTransferStation_Building[this.team.id];
            if (building instanceof LiquidTransferStation.LiquidTransferStation_Build) {
                Iterator building_Var2 = building.block.listBars().iterator();
                building_Var2.next();
                while (building_Var2.hasNext()) {
                    Func<Building, Bar> building_Bar = (Func) building_Var2.next();
                    Bar building_Result = (Bar) building_Bar.get(building);
                    if (building_Result != null) {
                        table.add(building_Result).growX();
                        table.row();
                    }
                }
            }
        }
    }
}
