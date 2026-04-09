package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.CoreUnloader_Import;
import CoreUnloader_X42.Blocks.CoreUnloader_Output;
import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.layout.Table;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.ItemSelection;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * CoreUnloader_Output - 核心卸载器：浄周术方一夾。
 * 
 * 这是核心物品输出檀节点（提取核心物品）。
 * 你选择要输出哪一类物品，成成每帧就燕率输出一个。
 * 
 * 特性：
 * - 物品容量为50（一次自吹6个物品）
 * - 不保存配置（办平方帆时配置会丢失）
 * - 自动查找易絶方块客、破、突算
 */
public class CoreUnloader_Output extends Block {
    public static TextureRegion center;

    public CoreUnloader_Output(String name) {
        super(name);
        this.update = true;
        this.solid = true;
        this.health = 500;
        this.hasItems = true;
        this.configurable = true;
        this.saveConfig = false;
        this.itemCapacity = 50;
        this.noUpdateDisabled = true;
        this.unloadable = false;
        config(Item.class, new Cons2() { // from class:
                                         // CoreUnloader_X42.Blocks.CoreUnloader_Output$$ExternalSyntheticLambda0
            public final void get(Object obj, Object obj2) {
                ((CoreUnloader_Output.CoreUnloader_OutputBuild) obj).selectedItem = (Item) obj2;
            }
        });
        configClear(new Cons() { // from class:
                                 // CoreUnloader_X42.Blocks.CoreUnloader_Output$$ExternalSyntheticLambda1
            public final void get(Object obj) {
                ((CoreUnloader_Output.CoreUnloader_OutputBuild) obj).selectedItem = null;
            }
        });
    }

    public void load() {
        super.load();
        center = Core.atlas.find(this.name + "-center");
    }

    static /* synthetic */ Bar lambda$setBars$2(Building entity) {
        Color color = Pal.health;
        entity.getClass();
        return new Bar("stat.health", color, new CoreUnloader_Import$$ExternalSyntheticLambda1(entity))
                .blink(Color.white);
    }

    public void setBars() {
        addBar("health", new Func() { // from class:
                                      // CoreUnloader_X42.Blocks.CoreUnloader_Output$$ExternalSyntheticLambda2
            public final Object get(Object obj) {
                return CoreUnloader_Output.lambda$setBars$2((Building) obj);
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

    public class CoreUnloader_OutputBuild extends Building {
        Building core_X;
        public Building dumpingTo;
        public Item selectedItem = null;

        public CoreUnloader_OutputBuild() {
        }

        public void updateTile() {
            if (this.selectedItem != null) {
                CoreBlock.CoreBuild coreBuildCore = this.team.core();
                this.core_X = coreBuildCore;
                if (coreBuildCore != null && ((Building) coreBuildCore).items.get(this.selectedItem) > 0) {
                    this.dumpingTo = this.core_X;
                    put(this.selectedItem);
                }
            }
        }

        public void draw() {
            super.draw();
            Item item = this.selectedItem;
            Draw.color(item == null ? Color.clear : item.color);
            Draw.rect(CoreUnloader_Output.center, this.x, this.y);
            Draw.color();
        }

        public void buildConfiguration(Table table) {
            ItemSelection.buildTable(table, CoreUnloader_Blocks.item_Seq, new Prov() { // from class:
                                                                                       // CoreUnloader_X42.Blocks.CoreUnloader_Output$CoreUnloader_OutputBuild$$ExternalSyntheticLambda0
                public final Object get() {
                    return this.f$0.m0x1a2b8d37();
                }
            }, new Cons() { // from class:
                            // CoreUnloader_X42.Blocks.CoreUnloader_Output$CoreUnloader_OutputBuild$$ExternalSyntheticLambda1
                public final void get(Object obj) {
                    this.f$0.configure((Item) obj);
                }
            });
        }

        /*
         * JADX INFO: renamed from: lambda$buildConfiguration$0$CoreUnloader_X42-Blocks-
         * CoreUnloader_Output$CoreUnloader_OutputBuild, reason: not valid java name
         */
        /* synthetic */ Item m0x1a2b8d37() {
            return this.selectedItem;
        }

        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) {
                deselect();
                configure(null);
                return false;
            }
            return true;
        }

        public boolean canDump(Building to, Item item) {
            return ((to.block instanceof StorageBlock) || to == this.dumpingTo) ? false : true;
        }

        public Item config() {
            return this.selectedItem;
        }

        public byte version() {
            return (byte) 1;
        }

        public void write(Writes write) {
            super.write(write);
            Item item = this.selectedItem;
            write.s(item == null ? (short) -1 : item.id);
        }

        public void read(Reads read, byte revision) {
            super.read(read, revision);
            int id = revision == 1 ? read.s() : read.b();
            this.selectedItem = id == -1 ? null : (Item) Vars.content.items().get(id);
        }

        public boolean acceptItem(Building source, Item item) {
            return false;
        }

        public boolean acceptLiquid(Building source, Liquid liquid) {
            return false;
        }

        public boolean put(Item item) {
            int dump = this.cdump;
            for (int i = 0; i < this.proximity.size; i++) {
                incrementDump(this.proximity.size);
                Building other = (Building) this.proximity.get((i + dump) % this.proximity.size);
                if (other.team == this.team && !(other instanceof CoreUnloader_Import.CoreUnloader_ImportBuild)
                        && other.acceptItem(this, item) && canDump(other, item)) {
                    for (int j = 0; j < 50 && other.acceptItem(this, item); j++) {
                        other.handleItem(this, item);
                        this.core_X.items.remove(this.selectedItem, 1);
                        this.core_X.itemTaken(this.selectedItem);
                    }
                }
            }
            return false;
        }
    }
}
