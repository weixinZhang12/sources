package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.Heat_Centrum;
import CoreUnloader_X42.Blocks.Heat_Import;
import arc.Core;
import arc.func.Floatp;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.scene.ui.layout.Table;
import arc.struct.IntSet;
import arc.util.Eachable;
import java.util.Arrays;
import mindustry.Vars;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.blocks.heat.HeatConsumer;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * Heat_Import - 热量输入方块
 * 
 * 这是一个热量收集器，可接收来自周围二二二等热方块的热量。
 * 将受到的热量上报到營方热量中心。
 * 
 * 特性：
 * - 接收二二二热量（根据悠穷副中二二二的位置）
 * - 每600帧更新一次上报热量到热量中心
 * - 需要队量内的热量中心接受热量
 * - 接收热量是为了收寸热量源三寸、三输出源不配备斐璃
 */
public class Heat_Import extends Block {
    public DrawBlock drawer;
    public float visualMaxHeat;

    /**
     * 热量输入方块的构造函数
     * 初始化热量输入方块
     * 
     * @param name 方块的标识名称
     */
    public Heat_Import(String name) {
        super(name);
        // 设置可接受的最大热量
        this.visualMaxHeat = 10000.0f;
        // 设置纺教方向（默认）
        this.drawer = new DrawDefault();
        // 固体方块
        this.solid = true;
        // 启用每帧更新
        this.update = true;
        // 正方台大小（1x1）
        this.size = 1;
    }

    public void setBars() {
        super.setBars();
        addBar("heat" + this.name, new Func() { // from class: CoreUnloader_X42.Blocks.Heat_Import$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return this.f$0.m9lambda$setBars$3$CoreUnloader_X42BlocksHeat_Import((Heat_Import.Heat_Import_Build) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setBars$2$CoreUnloader_X42-Blocks-Heat_Import, reason: not valid java name */
    /* synthetic */ float m8lambda$setBars$2$CoreUnloader_X42BlocksHeat_Import(Heat_Import_Build entity) {
        return entity.heat / this.visualMaxHeat;
    }

    /* JADX INFO: renamed from: lambda$setBars$3$CoreUnloader_X42-Blocks-Heat_Import, reason: not valid java name */
    /* synthetic */ Bar m9lambda$setBars$3$CoreUnloader_X42BlocksHeat_Import(final Heat_Import_Build entity) {
        return new Bar(new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Import$$ExternalSyntheticLambda1
            public final Object get() {
                return Core.bundle.format("bar.heatamount", new Object[]{Integer.valueOf((int) entity.heat)});
            }
        }, new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Import$$ExternalSyntheticLambda2
            public final Object get() {
                return Pal.lightOrange;
            }
        }, new Floatp() { // from class: CoreUnloader_X42.Blocks.Heat_Import$$ExternalSyntheticLambda3
            public final float get() {
                return this.f$0.m8lambda$setBars$2$CoreUnloader_X42BlocksHeat_Import(entity);
            }
        });
    }

    public void load() {
        super.load();
        this.drawer.load(this);
    }

    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        this.drawer.drawPlan(this, plan, list);
    }

    public TextureRegion[] icons() {
        return this.drawer.finalIcons(this);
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

    public class Heat_Import_Build extends Building implements HeatBlock, HeatConsumer {
        public float heat = 0.0f;
        public float[] sideHeat = new float[4];
        public IntSet cameFrom = new IntSet();
        float time_1 = 0.0f;

        public Heat_Import_Build() {
        }

        public void draw() {
            Heat_Import.this.drawer.draw(this);
        }

        public void drawLight() {
            super.drawLight();
            Heat_Import.this.drawer.drawLight(this);
        }

        public float[] sideHeat() {
            return this.sideHeat;
        }

        public float heatRequirement() {
            return Heat_Import.this.visualMaxHeat;
        }

        public void updateTile() {
            Heat_Import heat_Import = Heat_Import.this;
            float fCalculateHeat = calculateHeat(this.sideHeat, this.cameFrom);
            this.heat = fCalculateHeat;
            heat_Import.visualMaxHeat = fCalculateHeat;
            float f = this.time_1 + 1.0f;
            this.time_1 = f;
            if (f >= 600.0f) {
                this.time_1 = 0.0f;
                Building building = BL.heatCentrum_Building[this.team.id];
                if (building instanceof Heat_Centrum.Heat_Centrum_Build) {
                    Heat_Centrum.Heat_Centrum_Build heat_Building = (Heat_Centrum.Heat_Centrum_Build) building;
                    if (heat_Building.accept_Heat()) {
                        heat_Building.handle_Heat(this.heat);
                    }
                }
            }
        }

        public float calculateHeat(float[] sideHeat, IntSet cameFrom) {
            Arrays.fill(sideHeat, 0.0f);
            float heat = 0.0f;
            Point2[] var4 = this.block.getEdges();
            for (Point2 edge : var4) {
                HeatBlock heatBlockNearby = nearby(edge.x, edge.y);
                if (heatBlockNearby != null && ((Building) heatBlockNearby).team == this.team && (heatBlockNearby instanceof HeatBlock)) {
                    HeatBlock heater = heatBlockNearby;
                    if (!((Building) heatBlockNearby).block.rotate || (relativeTo(heatBlockNearby) + 2) % 4 == ((Building) heatBlockNearby).rotation) {
                        float add = heater.heat() / ((Building) heatBlockNearby).block.size;
                        int var10001 = Mathf.mod(relativeTo(heatBlockNearby), 4);
                        sideHeat[var10001] = sideHeat[var10001] + add;
                        heat += add;
                    }
                }
            }
            return heat;
        }

        public float warmup() {
            return this.heat;
        }

        public float heat() {
            return 0.0f;
        }

        public float heatFrac() {
            return this.heat / Heat_Import.this.visualMaxHeat;
        }

        public void displayBars(Table table) {
            super.displayBars(table);
            Building building = BL.heatCentrum_Building[this.team.id];
            if (building instanceof Heat_Centrum.Heat_Centrum_Build) {
                boolean bool = true;
                for (Func<Building, Bar> building_Bar : building.block.listBars()) {
                    if (bool) {
                        bool = false;
                    } else {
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
}
