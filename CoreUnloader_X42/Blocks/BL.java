package CoreUnloader_X42.Blocks;

import mindustry.gen.Building;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * BL - 核心数据管理类
 * 
 * 这是一个全局数据容器类，用于存储各个团队的关键方块实例和位置信息。
 * 通过静态数组来管理液体传输站和热量中心，支持最多20个不同的团队。
 * 
 * 主要功能：
 * - 保存液体传输站的位置和建筑实例
 * - 保存热量中心的位置和建筑实例
 * - 提供全局访问接口供其他类使用
 */
public class BL {
    /**
     * 液体传输站的位置数组
     * 数组索引对应团队ID（0-19），值为该团队液体传输站的方块位置
     * 用于快速定位特定团队的液体传输站
     */
    public static int[] liquidTransferStation_Pos = new int[20];

    /**
     * 液体传输站的建筑实例数组
     * 数组索引对应团队ID（0-19），值为该团队液体传输站的Building实例
     * 通过这个引用可以直接调用传输站的方法
     */
    public static Building[] liquidTransferStation_Building = new Building[20];

    /**
     * 热量中心的位置数组
     * 数组索引对应团队ID（0-19），值为该团队热量中心的方块位置
     * 用于快速定位特定团队的热量中心
     */
    public static int[] heatCentrum_Pos = new int[20];

    /**
     * 热量中心的建筑实例数组
     * 数组索引对应团队ID（0-19），值为该团队热量中心的Building实例
     * 通过这个引用可以直接调用热量中心的方法
     */
    public static Building[] heatCentrum_Building = new Building[20];
}
