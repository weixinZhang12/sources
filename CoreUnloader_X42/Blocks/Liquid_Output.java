package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.LiquidTransferStation;
import CoreUnloader_X42.Blocks.Liquid_Import;
import CoreUnloader_X42.Blocks.Liquid_Output;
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
import java.util.Iterator;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.ItemSelection;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */
public class Liquid_Output extends Block {
    public static TextureRegion center;

    public Liquid_Output(String name) {
        super(name);
        this.update = true;
        this.solid = true;
        this.hasLiquids = true;
        this.liquidCapacity = 100.0f;
        this.configurable = true;
        this.outputsLiquid = true;
        this.saveConfig = false;
        this.noUpdateDisabled = true;
        this.displayFlow = false;
        this.health = 500;
        this.placeableLiquid = true;
        config(Liquid.class, new Cons2() { // from class: CoreUnloader_X42.Blocks.Liquid_Output$$ExternalSyntheticLambda1
            public final void get(Object obj, Object obj2) {
                ((Liquid_Output.Liquid_OutputBuild) obj).source = (Liquid) obj2;
            }
        });
        configClear(new Cons() { // from class: CoreUnloader_X42.Blocks.Liquid_Output$$ExternalSyntheticLambda2
            public final void get(Object obj) {
                ((Liquid_Output.Liquid_OutputBuild) obj).source = null;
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
        return new Bar("stat.health", color, new CoreUnloader_Import$$ExternalSyntheticLambda1(entity)).blink(Color.white);
    }

    public void setBars() {
        addBar("health", new Func() { // from class: CoreUnloader_X42.Blocks.Liquid_Output$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return Liquid_Output.lambda$setBars$2((Building) obj);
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

    public class Liquid_OutputBuild extends Building {
        public Liquid source = null;

        public Liquid_OutputBuild() {
        }

        public void updateTile() {
            if (this.source == null) {
                this.liquids.clear();
            } else if ((BL.liquidTransferStation_Building[this.team.id] instanceof LiquidTransferStation.LiquidTransferStation_Build) && BL.liquidTransferStation_Building[this.team.id].liquids.get(this.source) > 0.0f) {
                dumpLiquid_2(this.source);
            }
        }

        public void draw() {
            super.draw();
            Liquid liquid = this.source;
            if (liquid == null) {
                Draw.rect("cross", this.x, this.y);
                return;
            }
            Draw.color(liquid.color);
            Draw.rect(Liquid_Output.center, this.x, this.y);
            Draw.color();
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

        public void buildConfiguration(Table table) {
            ItemSelection.buildTable(table, CoreUnloader_Blocks.liquid_Seq, new Prov() { // from class: CoreUnloader_X42.Blocks.Liquid_Output$Liquid_OutputBuild$$ExternalSyntheticLambda0
                public final Object get() {
                    return this.f$0.m17x7095df59();
                }
            }, new Cons() { // from class: CoreUnloader_X42.Blocks.Liquid_Output$Liquid_OutputBuild$$ExternalSyntheticLambda1
                public final void get(Object obj) {
                    this.f$0.configure((Liquid) obj);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$buildConfiguration$0$CoreUnloader_X42-Blocks-Liquid_Output$Liquid_OutputBuild, reason: not valid java name */
        /* synthetic */ Liquid m17x7095df59() {
            return this.source;
        }

        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) {
                deselect();
                configure(null);
                return false;
            }
            return true;
        }

        public Liquid config() {
            return this.source;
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

        public boolean acceptLiquid(Building source, Liquid liquid) {
            return false;
        }

        public boolean acceptItem(Building source, Item item) {
            return false;
        }

        public void dumpLiquid_2(Liquid liquid) {
            int dumpIndex = this.cdump;
            if (!Vars.net.client() && Vars.state.isCampaign() && this.team == Vars.state.rules.defaultTeam) {
                liquid.unlock();
            }
            for (int i = 0; i < this.proximity.size; i++) {
                incrementDump(this.proximity.size);
                Building other = ((Building) this.proximity.get((i + dumpIndex) % this.proximity.size)).getLiquidDestination(this, liquid);
                if (isValidDestination(other, liquid)) {
                    float availableCapacity = getAvailableCapacity(other, liquid);
                    Building liquidTransferStation = BL.liquidTransferStation_Building[this.team.id];
                    if (availableCapacity != 0.0f && (liquidTransferStation instanceof LiquidTransferStation.LiquidTransferStation_Build)) {
                        float transferStationLiquidAmount = liquidTransferStation.liquids.get(liquid);
                        float amountToTransfer = Math.min(availableCapacity, transferStationLiquidAmount);
                        other.handleLiquid(this, liquid, amountToTransfer);
                        liquidTransferStation.liquids.remove(liquid, amountToTransfer);
                    }
                }
            }
        }

        private boolean isValidDestination(Building other, Liquid liquid) {
            return other != null && other.team == this.team && other.liquids != null && other.acceptLiquid(this, liquid) && canDumpLiquid(other, liquid) && !(other instanceof Liquid_Import.Liquid_ImportBuild);
        }

        private float getAvailableCapacity(Building other, Liquid liquid) {
            return other.block.liquidCapacity - other.liquids.get(liquid);
        }
    }
}
