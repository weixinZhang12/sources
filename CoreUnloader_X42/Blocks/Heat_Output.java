package CoreUnloader_X42.Blocks;

import CoreUnloader_X42.Blocks.Heat_Centrum;
import CoreUnloader_X42.Blocks.Heat_Output;
import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.func.Floatp;
import arc.func.Func;
import arc.func.Prov;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.Label;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import arc.util.Eachable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.blocks.heat.HeatConsumer;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * Heat_Output - 热量输出方块
 * 
 * 这是一个热量输出方块，可以告罡热量中心自己需要输出多少热量。
 * 可配置（通过按键、按赿明百分比）。
 * 
 * 特性：
 * - 可旋转（攟一正方向数值）
 * - 有一个数字鉴分方块接收热量中心输出
 * - 接居有一个数字鉴方块接收不能输出热量（成束机 oop
 */
public class Heat_Output extends Block {
    public DrawBlock drawer;
    public float visualMaxHeat;

    public Heat_Output(String name) {
        super(name);
        this.visualMaxHeat = 100.0f;
        this.drawer = new DrawDefault();
        this.rotate = true;
        this.solid = true;
        this.update = true;
        this.rotateDraw = false;
        this.size = 1;
        this.configurable = true;
        config(Float.class, new Cons2() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda4
            public final void get(Object obj, Object obj2) {
                ((Heat_Output.Heat_Output_Build) obj).heat_Output_Quantity = ((Float) obj2).floatValue();
            }
        });
        configClear(new Cons() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda5
            public final void get(Object obj) {
                ((Heat_Output.Heat_Output_Build) obj).heat_Output_Quantity = 0.0f;
            }
        });
    }

    public void setBars() {
        super.setBars();
        addBar("heat" + this.name, new Func() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda0
            public final Object get(Object obj) {
                return Heat_Output.lambda$setBars$5((Heat_Output.Heat_Output_Build) obj);
            }
        });
    }

    static /* synthetic */ Bar lambda$setBars$5(final Heat_Output_Build entity) {
        return new Bar(new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda1
            public final Object get() {
                return Core.bundle.format("bar.heatamount", new Object[]{Integer.valueOf((int) entity.heat)});
            }
        }, new Prov() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda2
            public final Object get() {
                return Pal.lightOrange;
            }
        }, new Floatp() { // from class: CoreUnloader_X42.Blocks.Heat_Output$$ExternalSyntheticLambda3
            public final float get() {
                return entity.heat;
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

    public class Heat_Output_Build extends Building implements HeatBlock, HeatConsumer {
        public float heat = 0.0f;
        public float heat_Output_Quantity = 0.0f;
        public float[] sideHeat = new float[4];
        public String heat_Output_Quantity_String = "";
        float time_1 = 0.0f;

        public Heat_Output_Build() {
        }

        public void draw() {
            Heat_Output.this.drawer.draw(this);
        }

        public void drawLight() {
            super.drawLight();
            Heat_Output.this.drawer.drawLight(this);
        }

        public void buildConfiguration(Table table) {
            this.heat_Output_Quantity_String = "";
            final Label label = new Label(this.heat_Output_Quantity + "", Styles.outlineLabel);
            ButtonGroup<TextButton> buttonGrou = new ButtonGroup<>();
            buttonGrou.setMinCheckCount(0);
            Table table_2 = new Table();
            int i = 0;
            String[] string = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"};
            for (String s : string) {
                final TextButton button = table_2.button(s, Styles.flatBordert, new Runnable() { // from class: CoreUnloader_X42.Blocks.Heat_Output$Heat_Output_Build$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        Heat_Output.Heat_Output_Build.lambda$buildConfiguration$0();
                    }
                }).group(buttonGrou).get();
                button.changed(new Runnable() { // from class: CoreUnloader_X42.Blocks.Heat_Output$Heat_Output_Build$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m10x2b6bf4fd(button, label);
                    }
                });
                i++;
                if (i % 3 == 0) {
                    table_2.row();
                }
            }
            table_2.button("Del", Styles.flatBordert, new Runnable() { // from class: CoreUnloader_X42.Blocks.Heat_Output$Heat_Output_Build$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    Heat_Output.Heat_Output_Build.lambda$buildConfiguration$2();
                }
            }).group(buttonGrou).get().changed(new Runnable() { // from class: CoreUnloader_X42.Blocks.Heat_Output$Heat_Output_Build$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m11x7e149f7f(label);
                }
            });
            table.add(label);
            table.row();
            table.add(table_2);
        }

        static /* synthetic */ void lambda$buildConfiguration$0() {
        }

        /* JADX INFO: renamed from: lambda$buildConfiguration$1$CoreUnloader_X42-Blocks-Heat_Output$Heat_Output_Build, reason: not valid java name */
        /* synthetic */ void m10x2b6bf4fd(TextButton button, Label label) {
            String str = this.heat_Output_Quantity_String + ((Object) button.getText());
            this.heat_Output_Quantity_String = str;
            if (str.length() >= 5) {
                this.heat_Output_Quantity_String = "1000";
            }
            float f = Float.parseFloat(this.heat_Output_Quantity_String);
            this.heat_Output_Quantity = f;
            if (f > 1000.0f) {
                this.heat_Output_Quantity_String = "1000";
                this.heat_Output_Quantity = 1000.0f;
            }
            configure(Float.valueOf(this.heat_Output_Quantity));
            label.setText(this.heat_Output_Quantity + "");
        }

        static /* synthetic */ void lambda$buildConfiguration$2() {
        }

        /* JADX INFO: renamed from: lambda$buildConfiguration$3$CoreUnloader_X42-Blocks-Heat_Output$Heat_Output_Build, reason: not valid java name */
        /* synthetic */ void m11x7e149f7f(Label label) {
            this.heat_Output_Quantity_String = "";
            this.heat_Output_Quantity = 0.0f;
            configure(Float.valueOf(0.0f));
            label.setText(this.heat_Output_Quantity + "");
        }

        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) {
                deselect();
                configure(Float.valueOf(this.heat_Output_Quantity));
                return false;
            }
            return true;
        }

        public float[] sideHeat() {
            return this.sideHeat;
        }

        public float heatRequirement() {
            return Heat_Output.this.visualMaxHeat;
        }

        public void updateTile() {
            if (!this.enabled) {
                this.heat = 0.0f;
                return;
            }
            if (this.heat_Output_Quantity > 0.0f) {
                float f = this.time_1 + 1.0f;
                this.time_1 = f;
                if (f >= 600.0f) {
                    Heat_Centrum.Heat_Centrum_Build building = (Heat_Centrum.Heat_Centrum_Build) BL.heatCentrum_Building[team().id];
                    if (building != null && this.heat_Output_Quantity < building.heat) {
                        building.handle_Heat(-this.heat_Output_Quantity);
                        this.heat = this.heat_Output_Quantity;
                    } else {
                        this.heat = 0.0f;
                    }
                    this.time_1 = 0.0f;
                    return;
                }
                return;
            }
            this.heat = 0.0f;
            this.time_1 = 0.0f;
        }

        public float warmup() {
            return this.heat;
        }

        public float heat() {
            return this.heat;
        }

        public float heatFrac() {
            return this.heat / Heat_Output.this.visualMaxHeat;
        }

        public Object config() {
            return Float.valueOf(this.heat_Output_Quantity);
        }

        public void write(Writes write) {
            super.write(write);
            write.f(this.heat_Output_Quantity);
        }

        public void read(Reads read, byte revision) {
            super.read(read, revision);
            this.heat_Output_Quantity = read.f();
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
