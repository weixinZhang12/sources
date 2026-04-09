package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.LiquidTransferStation;
import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.func.Floatp;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.I18NBundle;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.core.UI;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.ItemSelection;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * LiquidTransferStation - 液体传输站
 * 
 * 这是整个液体咬君的中親，各个液体输入及输出方块都是通过它来传输液体的。
 * 每个团队最多一个液体传输站。
 * 
 * 特性：
 * - 支持配置（4个液体类型算氏）（配置为JSON字符串）
 * - 有大量的估门圆0.1䷗声贻（流量输出前有很大的滴丢）
 * - 接收攵毛股根攵毛肠遫海股群海肠根——符合介于Poetry 那个管身佋此输出檀节点的旧子
 * - 可选配置符合海号的四个液体需求
 */
public class LiquidTransferStation extends Block {
    public TextureRegion bottomRegion;
    public TextureRegion liquidRegion;
    public TextureRegion topRegion;

    public LiquidTransferStation(String name) {
        super(name);
        this.noUpdateDisabled = true;
        this.update = true;
        this.solid = true;
        this.hasLiquids = true;
        this.hasPower = true;
        this.outputsPower = true;
        this.consumesPower = true;
        this.outputsLiquid = false;
        this.configurable = true;
        this.saveConfig = true;
        this.displayFlow = false;
        consumePowerBuffered(1000000.0f);
        config(String.class, new Cons2() { // from class:
                                           // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda7
            public final void get(Object obj, Object obj2) {
                ((LiquidTransferStation.LiquidTransferStation_Build) obj).liquidsId_And_liquidsQuantity_String = (String) obj2;
            }
        });
        configClear(new Cons() { // from class:
                                 // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda8
            public final void get(Object obj) {
                ((LiquidTransferStation.LiquidTransferStation_Build) obj).liquidsId_And_liquidsQuantity_String = "";
            }
        });
    }

    public void load() {
        super.load();
        this.liquidRegion = Core.atlas.find(this.name + "-liquid");
        this.topRegion = Core.atlas.find(this.name + "-top");
        this.bottomRegion = Core.atlas.find(this.name + "-bottom");
    }

    public TextureRegion[] icons() {
        return new TextureRegion[] { this.bottomRegion, this.topRegion };
    }

    public boolean canPlaceOn(Tile tile, Team team, int rotation) {
        return !(BL.liquidTransferStation_Building[team.id] instanceof LiquidTransferStation_Build);
    }

    static /* synthetic */ Bar lambda$setBars$2(Building entity) {
        Color color = Pal.health;
        entity.getClass();
        return new Bar("stat.health", color, new CoreUnloader_Import$$ExternalSyntheticLambda1(entity))
                .blink(Color.white);
    }

    public void setBars() {
        addBar("health", new Func() { // from class:
                                      // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return LiquidTransferStation.lambda$setBars$2((Building) obj);
            }
        });
        final boolean buffered = this.consPower.buffered;
        final float capacity = this.consPower.capacity;
        addBar("power", new Func() { // from class:
                                     // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda1
            public final Object get(Object obj) {
                return this.f$0.m15lambda$setBars$6$CoreUnloader_X42BlocksLiquidTransferStation(buffered, capacity,
                        (Building) obj);
            }
        });
        if (this.hasLiquids) {
            Seq<Liquid> liquids = Vars.content.liquids();
            for (final Liquid l : liquids) {
                final Func<Building, Liquid> current = new Func() { // from class:
                                                                    // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda2
                    public final Object get(Object obj) {
                        return LiquidTransferStation.lambda$setBars$7(l, (Building) obj);
                    }
                };
                addBar("liquid" + l.name, new Func() { // from class:
                                                       // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda3
                    public final Object get(Object obj) {
                        return this.f$0.m13lambda$setBars$11$CoreUnloader_X42BlocksLiquidTransferStation(l, current,
                                (Building) obj);
                    }
                });
            }
        }
    }

    /*
     * JADX INFO: renamed from:
     * lambda$setBars$6$CoreUnloader_X42-Blocks-LiquidTransferStation, reason: not
     * valid java name
     */
    /* synthetic */ Bar m15lambda$setBars$6$CoreUnloader_X42BlocksLiquidTransferStation(final boolean buffered,
            final float capacity, final Building entity) {
        return new Bar(new Prov() { // from class:
                                    // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda4
            public final Object get() {
                return LiquidTransferStation.lambda$setBars$3(buffered, entity, capacity);
            }
        }, new Prov() { // from class:
                        // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda5
            public final Object get() {
                return Pal.powerBar;
            }
        }, new Floatp() { // from class:
                          // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda6
            public final float get() {
                return this.f$0.m14lambda$setBars$5$CoreUnloader_X42BlocksLiquidTransferStation(entity);
            }
        });
    }

    static /* synthetic */ CharSequence lambda$setBars$3(boolean buffered, Building entity, float capacity) {
        if (!buffered) {
            return Core.bundle.get("bar.power");
        }
        I18NBundle i18NBundle = Core.bundle;
        Object[] objArr = new Object[1];
        objArr[0] = Float.isNaN(entity.power.status * capacity) ? "<ERROR>"
                : UI.formatAmount((int) (entity.power.status * capacity));
        return i18NBundle.format("bar.poweramount", objArr);
    }

    /*
     * JADX INFO: renamed from:
     * lambda$setBars$5$CoreUnloader_X42-Blocks-LiquidTransferStation, reason: not
     * valid java name
     */
    /* synthetic */ float m14lambda$setBars$5$CoreUnloader_X42BlocksLiquidTransferStation(Building entity) {
        if (!Mathf.zero(this.consPower.requestedPower(entity))
                || entity.power.graph.getPowerProduced() + entity.power.graph.getBatteryStored() <= 0.0f) {
            return entity.power.status;
        }
        return 1.0f;
    }

    static /* synthetic */ Liquid lambda$setBars$7(Liquid l, Building entity) {
        return l;
    }

    /*
     * JADX INFO: renamed from:
     * lambda$setBars$10$CoreUnloader_X42-Blocks-LiquidTransferStation, reason: not
     * valid java name
     */
    /* synthetic */ float m12lambda$setBars$10$CoreUnloader_X42BlocksLiquidTransferStation(Building entity,
            Func current) {
        if (entity == null || entity.liquids == null) {
            return 0.0f;
        }
        return entity.liquids.get((Liquid) current.get(entity)) / this.liquidCapacity;
    }

    /*
     * JADX INFO: renamed from:
     * lambda$setBars$11$CoreUnloader_X42-Blocks-LiquidTransferStation, reason: not
     * valid java name
     */
    /* synthetic */ Bar m13lambda$setBars$11$CoreUnloader_X42BlocksLiquidTransferStation(final Liquid l,
            final Func current, final Building entity) {
        return new Bar(new Prov() { // from class:
                                    // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda9
            public final Object get() {
                return l.localizedName;
            }
        }, new Prov() { // from class:
                        // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda10
            public final Object get() {
                return ((Liquid) current.get(entity)).barColor();
            }
        }, new Floatp() { // from class:
                          // CoreUnloader_X42.Blocks.LiquidTransferStation$$ExternalSyntheticLambda11
            public final float get() {
                return this.f$0.m12lambda$setBars$10$CoreUnloader_X42BlocksLiquidTransferStation(entity, current);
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

    public class LiquidTransferStation_Build extends Building {
        public Liquid source = null;
        public String liquidsId_And_liquidsQuantity_String = "";
        StringBuilder stringBuilder = new StringBuilder();
        private int tiem_1 = 0;

        public LiquidTransferStation_Build() {
        }

        public void created() {
            super.created();
        }

        public void buildConfiguration(Table table) {
            ItemSelection.buildTable(table, CoreUnloader_Blocks.liquid_Seq, new Prov() { // from class:
                                                                                         // CoreUnloader_X42.Blocks.LiquidTransferStation$LiquidTransferStation_Build$$ExternalSyntheticLambda0
                public final Object get() {
                    return this.f$0.m16x47db1e36();
                }
            }, new Cons() { // from class:
                            // CoreUnloader_X42.Blocks.LiquidTransferStation$LiquidTransferStation_Build$$ExternalSyntheticLambda1
                public final void get(Object obj) {
                    this.f$0.configure_2((Liquid) obj);
                }
            });
        }

        /*
         * JADX INFO: renamed from: lambda$buildConfiguration$0$CoreUnloader_X42-Blocks-
         * LiquidTransferStation$LiquidTransferStation_Build, reason: not valid java
         * name
         */
        /* synthetic */ Liquid m16x47db1e36() {
            return this.source;
        }

        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) {
                deselect();
                configure(null);
                BL.liquidTransferStation_Building[this.team.id] = this;
                BL.liquidTransferStation_Pos[this.team.id] = pos();
                return false;
            }
            return true;
        }

        public void configure(Object value) {
        }

        public void configure_2(Object value) {
            this.source = (Liquid) value;
        }

        public Object config() {
            return null;
        }

        public byte version() {
            return (byte) 1;
        }

        public void write(Writes write) {
            super.write(write);
            Liquid liquid = this.source;
            write.s(liquid == null ? (short) -1 : liquid.id);
        }

        public void read(Reads read, byte revision) {
            super.read(read, revision);
            int id = revision == 1 ? read.s() : read.b();
            this.source = id == -1 ? null : Vars.content.liquid(id);
        }

        public void draw() {
            float rotation = LiquidTransferStation.this.rotate ? rotdeg() : 0.0f;
            Draw.rect(LiquidTransferStation.this.bottomRegion, this.x, this.y, rotation);
            if (this.source != null) {
                Vars.ui.showLabel(this.source.localizedName + "\n" + ((int) this.liquids.get(this.source)), 1445364,
                        0.01f, this.x, 17.0f + this.y);
                if (this.liquids.get(this.source) >= 1.0f) {
                    Drawf.liquid(LiquidTransferStation.this.liquidRegion, this.x, this.y,
                            (this.liquids.get(this.source) / LiquidTransferStation.this.liquidCapacity) + 0.4f,
                            this.source.color);
                }
            }
            Draw.rect(LiquidTransferStation.this.topRegion, this.x, this.y, rotation);
        }

        public void updateTile() {
            if (Vars.net.active()) {
                if (Vars.net.server()) {
                    int i = this.tiem_1 + 1;
                    this.tiem_1 = i;
                    if (i > 600) {
                        this.liquidsId_And_liquidsQuantity_String = "";
                        this.stringBuilder = new StringBuilder();
                        for (Liquid l : CoreUnloader_Blocks.liquid_Seq) {
                            this.stringBuilder.append((int) l.id).append(",").append((int) this.liquids.get(l))
                                    .append(",");
                            this.liquidsId_And_liquidsQuantity_String = this.stringBuilder.toString();
                        }
                        Call.tileConfig(Vars.player, this, this.liquidsId_And_liquidsQuantity_String);
                        this.tiem_1 = 0;
                        return;
                    }
                    return;
                }
                if (Vars.net.client() && !this.liquidsId_And_liquidsQuantity_String.isEmpty()) {
                    String[] s = this.liquidsId_And_liquidsQuantity_String.split(",");
                    this.liquids.clear();
                    int length = s.length;
                    for (int j = 0; j < length; j += 2) {
                        int id = Integer.parseInt(s[j]);
                        int amount = Integer.parseInt(s[j + 1]);
                        this.liquids.add(Vars.content.liquid(id), amount);
                    }
                    this.liquidsId_And_liquidsQuantity_String = "";
                }
            }
        }

        public void handleLiquid(Building source, Liquid liquid, float amount) {
            this.liquids.add(liquid, amount);
        }

        public boolean acceptLiquid(Building source, Liquid liquid) {
            return this.liquids.get(liquid) < LiquidTransferStation.this.liquidCapacity;
        }

        public void placed() {
            BL.liquidTransferStation_Pos[this.team.id] = pos();
            BL.liquidTransferStation_Building[this.team.id] = this;
        }

        public void onDestroyed() {
            super.onDestroyed();
            BL.liquidTransferStation_Pos[this.team.id] = 0;
            BL.liquidTransferStation_Building[this.team.id] = null;
        }

        public void displayBars(Table table) {
            super.displayBars(table);
        }
    }
}
