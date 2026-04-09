package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.Heat_Centrum;
import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.func.Floatp;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Liquids;
import mindustry.entities.units.BuildPlan;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.liquid.LiquidBlock;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * Heat_Centrum - 热量中心/热聖沙
 * 
 * 这是整个热量传输网络的中子方块。
 * 更动似于一个热量罐子（其实上是），一个团队最多只能
 * 有一个热量中心。
 * 
 * 特性：
 * - 接收来自热量输入等方块的热量
 * - 接供特欺玩法所需的热量罐子
 * - 有最大热量上限：10000、可管理的热量
 * - 一个团队最多一个（会棄掉旺、中、底三个位置）
 */
public class Heat_Centrum extends Block {
    public DrawBlock drawer;
    public float visualMaxHeat;

    /**
     * 热量中心的构造函数
     * 初始化热量中心的基本属性
     * 
     * @param name 方块的标识名称
     */
    public Heat_Centrum(String name) {
        super(name);
        // 可接受的最大热量
        this.visualMaxHeat = 10000.0f;
        // 设置纺教方向（默认）
        this.drawer = new DrawDefault();
        // 固体方块
        this.solid = true;
        // 启用每帧更新
        this.update = true;
        // 正方台大5x5（为1）
        this.size = 1;
        config(Float.class, new Cons2() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda1
            public final void get(Object obj, Object obj2) {
                ((Heat_Centrum.Heat_Centrum_Build) obj).heat = ((Float) obj2).floatValue();
            }
        });
        configClear(new Cons() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda2
            public final void get(Object obj) {
                ((Heat_Centrum.Heat_Centrum_Build) obj).heat = 0.0f;
            }
        });
    }

    public void setBars() {
        super.setBars();
        addBar("heat", new Func() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return this.f$0.m7lambda$setBars$5$CoreUnloader_X42BlocksHeat_Centrum((Heat_Centrum.Heat_Centrum_Build) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setBars$4$CoreUnloader_X42-Blocks-Heat_Centrum, reason: not valid java name */
    /* synthetic */ float m6lambda$setBars$4$CoreUnloader_X42BlocksHeat_Centrum(Heat_Centrum_Build entity) {
        return entity.heat / this.visualMaxHeat;
    }

    /* JADX INFO: renamed from: lambda$setBars$5$CoreUnloader_X42-Blocks-Heat_Centrum, reason: not valid java name */
    /* synthetic */ Bar m7lambda$setBars$5$CoreUnloader_X42BlocksHeat_Centrum(final Heat_Centrum_Build entity) {
        return new Bar(new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda3
            public final Object get() {
                return Core.bundle.format("bar.heatamount", new Object[]{Integer.valueOf((int) entity.heat)});
            }
        }, new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda4
            public final Object get() {
                return Pal.lightOrange;
            }
        }, new Floatp() { // from class: CoreUnloader_X42.Blocks.Heat_Centrum$$ExternalSyntheticLambda5
            public final float get() {
                return this.f$0.m6lambda$setBars$4$CoreUnloader_X42BlocksHeat_Centrum(entity);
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

    public boolean canPlaceOn(Tile tile, Team team, int rotation) {
        return !(BL.heatCentrum_Building[team.id] instanceof Heat_Centrum_Build);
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

    public class Heat_Centrum_Build extends Building {
        public float heat = 0.0f;
        int time_1 = 0;

        public Heat_Centrum_Build() {
        }

        public void created() {
            super.created();
        }

        public void draw() {
            LiquidBlock.drawTiledFrames(this.block.size, this.x, this.y, 1.0f, Liquids.slag, this.heat / Heat_Centrum.this.visualMaxHeat);
            Heat_Centrum.this.drawer.draw(this);
        }

        public void drawLight() {
            super.drawLight();
            Heat_Centrum.this.drawer.drawLight(this);
        }

        public void updateTile() {
            if (Vars.net.server()) {
                int i = this.time_1 + 1;
                this.time_1 = i;
                if (i >= 600) {
                    configure(Float.valueOf(this.heat));
                    this.time_1 = 0;
                }
            }
        }

        public void configure(Object value) {
            Call.tileConfig(Vars.player, this, value);
        }

        public float warmup() {
            return this.heat;
        }

        public void placed() {
            BL.heatCentrum_Pos[this.team.id] = pos();
            BL.heatCentrum_Building[this.team.id] = this;
        }

        public void onDestroyed() {
            super.onDestroyed();
            BL.heatCentrum_Pos[this.team.id] = 0;
            BL.heatCentrum_Building[this.team.id] = null;
        }

        public boolean accept_Heat() {
            if (this.heat < Heat_Centrum.this.visualMaxHeat) {
                return true;
            }
            return false;
        }

        public void handle_Heat(float h) {
            this.heat += h;
        }

        public void write(Writes write) {
            super.write(write);
            write.f(this.heat);
        }

        public void read(Reads read, byte revision) {
            super.read(read, revision);
            this.heat = read.f();
        }
    }
}
