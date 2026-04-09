package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.CoreUnloader_Import;
import CoreUnloader_X42.Blocks.CoreUnloader_Output_Import;
import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.Label;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.ItemSelection;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * CoreUnloader_Output_Import - 核心物品导出控制方块
 * 
 * 这是一个可鎫変物品数量的核心物品输出檀节点。
 * 你可以通过数字速认上「下一上」一次漂民檀节点置多少物品。
 * 当众次基地突视甲平上方一股，浄周术方一夾。
 * 
 * 特性：
 * - 不保存配置
 * - 超大物品容量（不受限）
 * - 平方和配置可以配置数量
 * - 一个团队最多一个（军事上不揺水）
 */
public class CoreUnloader_Output_Import extends Block {
    public static TextureRegion center;

    public CoreUnloader_Output_Import(String name) {
        super(name);
        this.update = true;
        this.solid = true;
        this.health = 500;
        this.hasItems = true;
        this.configurable = true;
        this.saveConfig = false;
        this.copyConfig = true;
        this.itemCapacity = Integer.MAX_VALUE;
        this.noUpdateDisabled = true;
        this.unloadable = false;
        config(Item.class, new Cons2() { // from class:
                                         // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$$ExternalSyntheticLambda0
            public final void get(Object obj, Object obj2) {
                ((CoreUnloader_Output_Import.CoreUnloader_Output_Import_Build) obj).selectedItem = (Item) obj2;
            }
        });
        configClear(new Cons() { // from class:
                                 // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$$ExternalSyntheticLambda1
            public final void get(Object obj) {
                ((CoreUnloader_Output_Import.CoreUnloader_Output_Import_Build) obj).selectedItem = null;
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
                                      // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$$ExternalSyntheticLambda2
            public final Object get(Object obj) {
                return CoreUnloader_Output_Import.lambda$setBars$2((Building) obj);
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

    public class CoreUnloader_Output_Import_Build extends Building {
        Building core_Building;
        public Building dumpingTo;
        public Item selectedItem = null;
        Seq<Item> items_Seq = new Seq<>(Vars.content.items());
        public String amount_x_String = "";
        public int amount_x = 1;

        public CoreUnloader_Output_Import_Build() {
        }

        public void updateTile() {
            if (this.items.any()) {
                CoreBlock.CoreBuild coreBuildCore = this.team.core();
                this.core_Building = coreBuildCore;
                if (coreBuildCore == null) {
                    return;
                }
                Item item = this.items.first();
                int amount = this.items.get(item);
                int currentAmountInCore = this.core_Building.items.get(item);
                if (amount > Integer.MAX_VALUE - currentAmountInCore) {
                    amount = Integer.MAX_VALUE - currentAmountInCore;
                }
                this.items.remove(item, amount);
                if (this.team == Vars.state.rules.defaultTeam && Vars.state.isCampaign()) {
                    this.core_Building.handleStack(item, amount, this);
                } else {
                    handleStack_core(this.core_Building, item, amount);
                }
            }
            if (this.core_Building == null) {
                CoreBlock.CoreBuild coreBuildCore2 = this.team.core();
                this.core_Building = coreBuildCore2;
                if (coreBuildCore2 == null) {
                    return;
                }
            }
            if (this.selectedItem != null) {
                if (this.core_Building.items.get(this.selectedItem) >= 1) {
                    this.dumpingTo = this.core_Building;
                    if (put_X(this.selectedItem)) {
                        this.core_Building.items.remove(this.selectedItem, 1);
                        this.core_Building.itemTaken(this.selectedItem);
                        return;
                    }
                    return;
                }
                return;
            }
            put_X2(this.core_Building);
        }

        public void draw() {
            super.draw();
            Item item = this.selectedItem;
            if (item != null) {
                Draw.color(item.color);
                Draw.rect(CoreUnloader_Output_Import.center, this.x, this.y);
                Draw.color();
            }
        }

        public void buildConfiguration(Table table) {
            ItemSelection.buildTable(table, CoreUnloader_Blocks.item_Seq, new Prov() { // from class:
                                                                                       // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda0
                public final Object get() {
                    return this.f$0.m2xac514e04();
                }
            }, new Cons() { // from class:
                            // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda1
                public final void get(Object obj) {
                    this.f$0.configure((Item) obj);
                }
            });
            table.row();
            this.amount_x_String = "";
            final Label label = new Label(this.amount_x + "", Styles.outlineLabel);
            ButtonGroup<TextButton> buttonGrou = new ButtonGroup<>();
            buttonGrou.setMinCheckCount(0);
            Table table_2 = new Table();
            int i = 0;
            String[] string = { "1", "2", "3", "4", "5", "6", "7", "8", "9", "0" };
            for (String s : string) {
                final TextButton button = table_2.button(s, Styles.flatBordert, new Runnable() { // from class:
                                                                                                 // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        CoreUnloader_Output_Import.CoreUnloader_Output_Import_Build.lambda$buildConfiguration$1();
                    }
                }).group(buttonGrou).get();
                button.changed(new Runnable() { // from class:
                                                // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m3x1c2a2906(button, label);
                    }
                });
                i++;
                if (i % 3 == 0) {
                    table_2.row();
                }
            }
            table_2.button("Del", Styles.flatBordert, new Runnable() { // from class:
                                                                       // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    CoreUnloader_Output_Import.CoreUnloader_Output_Import_Build.lambda$buildConfiguration$3();
                }
            }).group(buttonGrou).get().changed(new Runnable() { // from class:
                                                                // CoreUnloader_X42.Blocks.CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m4x8c030408(label);
                }
            });
            table.add(label);
            table.row();
            table.add(table_2);
        }

        /*
         * JADX INFO: renamed from: lambda$buildConfiguration$0$CoreUnloader_X42-Blocks-
         * CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build, reason: not
         * valid java name
         */
        /* synthetic */ Item m2xac514e04() {
            return this.selectedItem;
        }

        static /* synthetic */ void lambda$buildConfiguration$1() {
        }

        /*
         * JADX INFO: renamed from: lambda$buildConfiguration$2$CoreUnloader_X42-Blocks-
         * CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build, reason: not
         * valid java name
         */
        /* synthetic */ void m3x1c2a2906(TextButton button, Label label) {
            String str = this.amount_x_String + ((Object) button.getText());
            this.amount_x_String = str;
            if (str.length() >= 9) {
                this.amount_x_String = "999999999";
            }
            int i = Integer.parseInt(this.amount_x_String);
            this.amount_x = i;
            if (i > 999999999) {
                this.amount_x_String = "999999999";
                this.amount_x = 999999999;
            }
            configure(Integer.valueOf(this.amount_x));
            label.setText(this.amount_x + "");
        }

        static /* synthetic */ void lambda$buildConfiguration$3() {
        }

        /*
         * JADX INFO: renamed from: lambda$buildConfiguration$4$CoreUnloader_X42-Blocks-
         * CoreUnloader_Output_Import$CoreUnloader_Output_Import_Build, reason: not
         * valid java name
         */
        /* synthetic */ void m4x8c030408(Label label) {
            this.amount_x_String = "";
            this.amount_x = 0;
            configure(0);
            label.setText(this.amount_x + "");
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
            write.i(this.amount_x);
        }

        public void read(Reads read, byte revision) {
            super.read(read, revision);
            int id = revision == 1 ? read.s() : read.b();
            this.selectedItem = id == -1 ? null : (Item) Vars.content.items().get(id);
            this.amount_x = revision == 1 ? read.i() : 1;
        }

        public boolean acceptItem(Building source, Item item) {
            return true;
        }

        public void handleItem(Building source, Item item) {
            CoreBlock.CoreBuild coreBuildCore = this.team.core();
            this.core_Building = coreBuildCore;
            if (coreBuildCore != null) {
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
            }
        }

        public void handleStack_core(Building core_Building, Item item, int amount) {
            core_Building.noSleep();
            core_Building.items.add(item, amount);
        }

        public boolean acceptLiquid(Building source, Liquid liquid) {
            return false;
        }

        public boolean put_X(Item item) {
            int dump = this.cdump;
            for (int i = 0; i < this.proximity.size; i++) {
                incrementDump(this.proximity.size);
                Building other = (Building) this.proximity.get((i + dump) % this.proximity.size);
                if (other.team == this.team && !(other instanceof CoreUnloader_Import.CoreUnloader_ImportBuild)
                        && other.acceptItem(this, item) && canDump(other, item)) {
                    other.handleItem(this, item);
                    return true;
                }
            }
            return false;
        }

        public void put_X2(Building core_Building) {
            int dump = this.cdump;
            this.dumpingTo = core_Building;
            for (int i = 0; i < this.proximity.size; i++) {
                incrementDump(this.proximity.size);
                Building other = (Building) this.proximity.get((i + dump) % this.proximity.size);
                for (Item item : this.items_Seq) {
                    if (other.items != null) {
                        if (item != null && core_Building.items.get(item) >= this.amount_x && other.team == this.team
                                && other.acceptItem(this, item) && canDump(other, item)
                                && !(other instanceof CoreUnloader_Import.CoreUnloader_ImportBuild)
                                && !(other instanceof CoreUnloader_Output_Import_Build)) {
                            int i2 = core_Building.items.get(item);
                            int i3 = this.amount_x;
                            if (i2 > i3) {
                                other.handleStack(item, i3, core_Building);
                                core_Building.items.remove(item, this.amount_x);
                                itemTaken_Core(item, this.amount_x, core_Building);
                            }
                        }
                    }
                }
            }
        }

        public void itemTaken_Core(Item item, int amount, Building core_Building) {
            if (Vars.state.isCampaign() && this.team == Vars.state.rules.defaultTeam) {
                Vars.state.rules.sector.info.handleCoreItem(item, -amount);
            }
        }
    }
}
