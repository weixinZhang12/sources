package CoreUnloader_X42;

import CoreUnloader_X42.Blocks.CoreUnloader_Blocks;
import mindustry.mod.Mod;

/* JADX INFO: loaded from: C:\Users\DreamYa\Desktop\Loader\classes.dex */

/**
 * CoreUnloaderMain_X42 - Mindustry核心卸载器模组主类
 * 
 * 这是整个模组的入口点，继承自Mindustry的Mod类。
 * 负责加载所有自定义方块内容和事件监听器。
 * 
 * @author xuandyx (xuandyx@qq.com / xuandyx47@gmail.com)
 */
public class CoreUnloaderMain_X42 extends Mod {
    // 模组作者的联系方式
    private static final String xuandyx = "xuandyx@qq.com / xuandyx47@gmail.com";

    /**
     * 加载模组内容
     * 这个方法在游戏启动时被调用，用于初始化所有自定义方块
     * 包括液体导入/导出、热量处理和核心物品转运等功能
     */
    public void loadContent() {
        // 创建方块加载器实例
        CoreUnloader_Blocks blockLoader = new CoreUnloader_Blocks();
        
        // 加载所有自定义方块
        blockLoader.load();
        
        // 加载游戏事件监听器（世界加载、方块构建等）
        blockLoader.loadEvents();
    }
}
