package com.mori.itemcounter;

import com.mori.itemcounter.hud.HudPosition;
import net.minecraftforge.common.ForgeConfigSpec;

/** config/moris_item_counter-client.tomlへ保存する、クライアント専用の設定。 */
public final class ItemCounterConfig {
    /** 設定項目の定義をまとめ、Forgeによる読み込み・保存に使用する。 */
    public static final ForgeConfigSpec SPEC;

    /** HUDを表示するかどうか。キー操作で変更し、再起動後も維持する。 */
    public static final ForgeConfigSpec.BooleanValue HUD_VISIBLE;

    /** HUDを配置する画面の隅。位置変更キーで変更し、再起動後も維持する。 */
    public static final ForgeConfigSpec.EnumValue<HudPosition> HUD_POSITION;

    static {
        // クラスの初期化時に設定項目を定義する。初期状態ではHUDを表示する。
        var builder = new ForgeConfigSpec.Builder();
        HUD_VISIBLE = builder.comment("アイテムカウンターのHUDを表示するかどうか。ゲーム内の表示切替キーでも変更できます。")
                .define("hudVisible", true);

        HUD_POSITION = builder.comment("HUDの表示位置。TOP_LEFT: 左上、TOP_RIGHT: 右上、BOTTOM_LEFT: 左下、BOTTOM_RIGHT: 右下。")
                .defineEnum("hudPosition", HudPosition.TOP_LEFT);

        // 定義した項目を、Modの初期化時に登録する設定仕様として確定する。
        SPEC = builder.build();
    }

    /** 静的な設定項目だけを扱うため、インスタンスの生成を禁止する。 */
    private ItemCounterConfig() {}
}
