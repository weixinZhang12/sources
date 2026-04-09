package CoreUnloader_X42.OverrideClass;

import CoreUnloader_X42.Blocks.BL;
import CoreUnloader_X42.Blocks.LiquidTransferStation;
import arc.func.Cons;
import arc.math.geom.Point2;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.world.blocks.power.PowerNode;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * PowerNodeMKM - 五十二方塗檀节点（不是Ｉ）
 * 
 * 这是一个改造的电力节点，填软了原生的连接限制。
 * 例如可以与液体传输站直接连接传输炭強ウ。
 * 
 * 改动：
 * - 不受最大连接数限制（特殊方块可塊连椞）
 * - 不受连接距离限制（特殊方块可一手袋连第一个山村）
 * - 可与液体传输站连接
 */
public class PowerNodeMKM extends PowerNode {
    /**
     * PowerNodeMKM的构造函数
     * 
     * @param name 节点的标识名称
     */
    public PowerNodeMKM(String name) {
        super(name);
    }

    /**
     * 递归棄位：判断两个节点是否可以连接。
     *
     * 自定义逻辑：
     * 1. 如果目标是液体传输站，一定可以连接
     * 2. 部鐱两节点之间的最大5倍距离（PowerNode的laserRange*8）
     * 3. 不受最大连接数限制（特殊处理液体传输站）
     *
     * @param source     源节点
     * @param target     目标节点
     * @param checkLimit 是否棄断最大5连连邙（通常等于是否是人听指段）
     * @return 是否可连接
     */
    @Override
    public boolean linkValid(Building source, Building target, boolean checkLimit) {
        // 特殊情况：如果目标是液体传输站，总是允许连接
        if (target instanceof LiquidTransferStation.LiquidTransferStation_Build) {
            return true;
        }

        // 基础验证：不能连接自己，不能连接null，不能连接非电力方块
        if (source == target || target == null) {
            return false;
        }

        if (!target.block.hasPower || !target.block.connectedPower) {
            return false;
        }

        // 必须是同一团队
        if (source.team != target.team) {
            return false;
        }

        // 距离检查：检查两个节点是否在连接范围内
        float maxRange = this.laserRange * 8.0f; // 8倍激光范围
        boolean sourceToTarget = overlaps(source, target, maxRange);

        // 如果源节点到目标节点的距离有效，或者目标节点到源节点的距离有效
        if (sourceToTarget) {
            // 距离检查通过
        } else if (target.block instanceof PowerNode) {
            PowerNode targetNode = (PowerNode) target.block;
            float targetRange = targetNode.laserRange * 8.0f;
            if (!overlaps(target, source, targetRange)) {
                return false; // 距离检查失败
            }
        } else {
            return false; // 距离检查失败
        }

        // 如果不需要检查连接限制，直接返回true
        if (!checkLimit) {
            return true;
        }

        // 检查连接数限制（仅对PowerNode类型）
        if (!(target.block instanceof PowerNode)) {
            return true;
        }

        PowerNode targetNode = (PowerNode) target.block;
        int currentLinks = target.power.links.size;
        int maxAllowed = targetNode.maxNodes;

        // 如果已达到最大连接数
        if (currentLinks >= maxAllowed) {
            // 检查是否已经连接到这个源节点
            return target.power.links.contains(source.pos());
        }

        return true;
    }

    public class PowerNodeMKMBuild extends PowerNode.PowerNodeBuild {
        public PowerNodeMKMBuild() {
            super(PowerNodeMKM.this);
        }

        public void placed() {
            super.placed();
            Building building = BL.liquidTransferStation_Building[this.team.id];
            if (building instanceof LiquidTransferStation.LiquidTransferStation_Build) {
                PowerNodeMKM.graphs.add(building.power.graph);
                tempBuilds.add(building);
                configureAny(Integer.valueOf(building.pos()));
            }
        }

        public boolean onConfigureBuildTapped(Building other) {
            if (PowerNodeMKM.this.linkValid(this, other)) {
                configure(Integer.valueOf(other.pos()));
                return false;
            }
            if (this == other) {
                if (other.power.links.size == 0) {
                    final Seq<Point2> points = new Seq<>();
                    PowerNodeMKM.this.getPotentialLinks(this.tile, this.team, new Cons() { // from class:
                                                                                           // CoreUnloader_X42.OverrideClass.PowerNodeMKM$PowerNodeMKMBuild$$ExternalSyntheticLambda0
                        public final void get(Object obj) {
                            this.f$0.m19x2ecd8eee(points, (Building) obj);
                        }
                    });
                    Building building = BL.liquidTransferStation_Building[this.team.id];
                    if (building instanceof LiquidTransferStation.LiquidTransferStation_Build) {
                        points.add(new Point2(building.tileX() - this.tile.x, building.tileY() - this.tile.y));
                    }
                    configure(points.toArray(Point2.class));
                } else {
                    configure(new Point2[0]);
                }
                deselect();
                return false;
            }
            return true;
        }

        /*
         * JADX INFO: renamed from:
         * lambda$onConfigureBuildTapped$0$CoreUnloader_X42-OverrideClass-
         * PowerNodeMKM$PowerNodeMKMBuild, reason: not valid java name
         */
        /* synthetic */ void m19x2ecd8eee(Seq points, Building link) {
            if (!PowerNode.insulated(this, link) && points.size < PowerNodeMKM.this.maxNodes) {
                points.add(new Point2(link.tileX() - this.tile.x, link.tileY() - this.tile.y));
            }
        }
    }
}
