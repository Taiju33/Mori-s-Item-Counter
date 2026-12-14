package com.mori.itemcounter.hud;

import com.mori.itemcounter.ItemCounterConfig;
import com.mori.itemcounter.service.ItemCountService;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeLayer;

/** 選択された画面の隅に、アイテム名・総所持数・スタック換算数の3行を描画する。 */
public final class ItemCounterHud implements ForgeLayer {
    /** 画面の端からパネルまでの余白。単位はGUI座標。 */
    private static final int MARGIN = 6;

    /** パネル内の余白。 */
    private static final int PADDING = 5;

    /** アイコンと、その右側の文字との間隔に確保する横幅。 */
    private static final int ICON_SPACE = 22;

    /** 描画のたびに手持ちアイテムと所持数を確認し、表示内容を更新する。 */
    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        // ワールド外、HUD非表示設定、メニュー表示中、観戦中、死亡中などは描画しない。
        if (player == null || minecraft.level == null || minecraft.options.hideGui
                || minecraft.screen != null || player.isSpectator() || !player.isAlive()
                || !ItemCounterConfig.HUD_VISIBLE.get()) {
            return;
        }

        // 集計の基準はメインハンド。オフハンドにアイテムがあっても、素手なら非表示にする。
        var heldItem = player.getMainHandItem();
        if (heldItem.isEmpty()) {
            return;
        }
        // 古い結果を使い回さず、毎フレーム最新のインベントリを集計する。
        var count = ItemCountService.count(player.getInventory(), heldItem);

        // アイテム名はカスタム名も反映する。総数とスタック数の文言は言語設定に合わせる。
        Component[] lines = {
                heldItem.getHoverName(),
                Component.translatable("hud.moris_item_counter.total", count.total()),
                Component.translatable("hud.moris_item_counter.stacks", count.fullStacks(), count.remainder())
        };
        var font = minecraft.font;

        // 各行の高さと最も長い行の幅を求め、表示内容に合わせてパネルの大きさを決める。
        int lineHeight = font.lineHeight + 2;
        int textWidth = 0;
        for (var line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }

        // 画面幅から余白とアイコンの領域を引き、文字が画面外へはみ出さないよう制限する。
        int availableWidth = Math.max(1, graphics.guiWidth() - MARGIN * 2 - PADDING * 2 - ICON_SPACE);
        textWidth = Math.min(textWidth, availableWidth);
        int width = PADDING * 2 + ICON_SPACE + textWidth;
        int height = PADDING * 2 + lineHeight * lines.length - 2;

        // 現在の画面とパネルの大きさから、選択された隅への配置を毎回計算する。
        var position = ItemCounterConfig.HUD_POSITION.get();
        int x = position.x(graphics.guiWidth(), width, MARGIN);
        int y = position.y(graphics.guiHeight(), height, MARGIN);

        // 半透明の背景と左端のアクセント線を描画する。色はアルファ値を含むARGB形式。
        graphics.fill(x, y, x + width, y + height, 0xB0101820);
        graphics.fill(x, y, x + 2, y + height, 0xFF78D99B);

        // 16×16のアイコンを、パネルの高さに対して中央へ配置する。
        graphics.renderItem(heldItem, x + PADDING, y + (height - 16) / 2);

        // 長い文字列は表示幅で切り詰め、言語の表示順序に従って描画する。総数の行だけ緑色にする。
        for (int i = 0; i < lines.length; i++) {
            graphics.drawString(font, Language.getInstance().getVisualOrder(font.substrByWidth(lines[i], textWidth)),
                    x + PADDING + ICON_SPACE, y + PADDING + i * lineHeight,
                    i == 1 ? 0xFF9DE6B5 : 0xFFFFFFFF);
        }
    }
}
