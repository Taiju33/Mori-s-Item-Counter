package com.mori.itemcounter;

import com.mojang.blaze3d.platform.InputConstants;
import com.mori.itemcounter.hud.ItemCounterHud;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

/**
 * Modの初期化、キー割り当て、HUDの登録を行うクライアント側の起点。
 * mods.tomlのclientSideOnly設定により、専用サーバーでは読み込まれない。
 */
@Mod(ItemCounterClient.MOD_ID)
public final class ItemCounterClient {
    /** Modの識別子。リソースやHUDの識別子にも同じ名前空間を使用する。 */
    public static final String MOD_ID = "moris_item_counter";

    /** 表示切替用のキー。キー登録イベントが発生するまでは未初期化。 */
    private KeyMapping toggleKey;

    /** 表示位置を四隅で順番に切り替えるキー。 */
    private KeyMapping positionKey;

    /** 設定ファイルと、各機能を呼び出すイベントの処理を登録する。 */
    public ItemCounterClient(FMLJavaModLoadingContext context) {
        // 表示状態をクライアント用の設定ファイルへ保存できるようにする。
        context.registerConfig(ModConfig.Type.CLIENT, ItemCounterConfig.SPEC);

        // キー登録、HUD登録、毎ティックのキー入力確認をそれぞれのイベントに接続する。
        RegisterKeyMappingsEvent.BUS.addListener(this::registerKeys);
        AddGuiOverlayLayersEvent.BUS.addListener(this::registerHud);
        TickEvent.ClientTickEvent.Post.BUS.addListener(this::onClientTick);
    }

    /** 操作設定にMod専用のカテゴリと表示切替キーを追加する。 */
    private void registerKeys(RegisterKeyMappingsEvent event) {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        // 初期キーはI。IN_GAMEにより、メニューやチャット入力中の操作と区別する。
        // キーの説明は翻訳キーから取得し、割り当て自体はMinecraftの操作設定で変更できる。
        toggleKey = new KeyMapping("key.moris_item_counter.toggle", KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, category, 0);
        event.register(toggleKey);

        positionKey = new KeyMapping("key.moris_item_counter.position", KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category, 0);
        event.register(positionKey);
    }

    /** 通常のHUDと一緒に描画するカウンター用のレイヤーを追加する。 */
    private void registerHud(AddGuiOverlayLayersEvent event) {
        // 就寝時の暗転より前の描画グループへ、Mod固有の識別子で登録する。
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
                Identifier.fromNamespaceAndPath(MOD_ID, "counter"), new ItemCounterHud());
    }

    /** クライアントの各ティック終了時に、表示・位置切替キーの押下を処理する。 */
    private void onClientTick(TickEvent.ClientTickEvent.Post event) {
        // 起動途中など、キー登録がまだ終わっていない場合は処理しない。
        if (toggleKey == null || positionKey == null) {
            return;
        }
        var minecraft = Minecraft.getInstance();

        // 押下を1回ずつ消費する。無効な場面の入力も消費し、後から誤って切り替わるのを防ぐ。
        while (toggleKey.consumeClick()) {
            // ワールド内のプレイヤーが存在し、画面を開いていない場合だけ切り替える。
            if (minecraft.player != null && minecraft.screen == null) {
                boolean visible = !ItemCounterConfig.HUD_VISIBLE.get();
                ItemCounterConfig.HUD_VISIBLE.set(visible);

                // 次回起動時にも同じ表示状態になるよう、変更を設定ファイルへ保存する。
                ItemCounterConfig.SPEC.save();

                // 現在の言語に合わせた切替結果を、ホットバー上のメッセージとして表示する。
                minecraft.player.displayClientMessage(Component.translatable(visible
                        ? "message.moris_item_counter.enabled"
                        : "message.moris_item_counter.disabled"), true);
            }
        }

        while (positionKey.consumeClick()) {
            if (minecraft.player != null && minecraft.screen == null) {
                var position = ItemCounterConfig.HUD_POSITION.get().next();
                ItemCounterConfig.HUD_POSITION.set(position);
                ItemCounterConfig.SPEC.save();
                minecraft.player.displayClientMessage(Component.translatable(
                        "message.moris_item_counter.position", Component.translatable(position.translationKey())), true);
            }
        }
    }
}
