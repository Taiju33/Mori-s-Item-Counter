package com.mori.itemcounter.service;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 実際のMinecraftのアイテムとインベントリを使い、ゲーム画面なしで集計を検証する。 */
public final class ItemCountServiceChecks {
    /** verifyItemCounterタスクから呼び出し、各ケースで集計結果と期待値を照合する。 */
    public static void main(String[] args) {
        // アイテムの生成に必要なバージョン情報と、ゲーム内の登録情報を初期化する。
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();

        // 集計ではプレイヤー本人を参照しないため、プレイヤーなしのインベントリで検証する。
        var inventory = new Inventory(null, new EntityEquipment());

        // 手持ちの64個を二重加算せず、ちょうど1スタックとして数えることを確認する。
        var held = new ItemStack(Items.STONE, 64);
        inventory.setItem(0, held);
        expect(inventory, held, 64, 1, 0);

        // ホットバーの別枠と通常収納の石を合算し、異なるアイテムである土は除外する。
        inventory.setItem(8, new ItemStack(Items.STONE, 64));
        inventory.setItem(9, new ItemStack(Items.STONE, 2));
        inventory.setItem(10, new ItemStack(Items.DIRT, 30));
        expect(inventory, held, 130, 2, 2);

        // オフハンド用の40番スロットにある同種アイテムも集計対象になることを確認する。
        inventory.setItem(40, new ItemStack(Items.STONE, 5));
        expect(inventory, held, 135, 2, 7);

        // カスタム名を付けた石も、名前の違いで除外されず同じ種類として数える。
        var renamed = new ItemStack(Items.STONE, 3);
        renamed.set(DataComponents.CUSTOM_NAME, Component.literal("Named stone"));
        inventory.setItem(35, renamed);
        expect(inventory, held, 138, 2, 10);

        // 収納内容を変更して再集計したとき、以前の個数が残らないことを確認する。
        inventory.setItem(9, ItemStack.EMPTY);
        expect(inventory, held, 136, 2, 8);

        // インベントリに石が残っていても、素手を基準にすると集計結果はゼロになる。
        expect(inventory, ItemStack.EMPTY, 0, 0, 0);

        // 最大16個のアイテムは、17個で1スタックと余り1個になることを確認する。
        inventory.clearContent();
        var pearls = new ItemStack(Items.ENDER_PEARL, 16);
        inventory.setItem(0, pearls);
        inventory.setItem(35, new ItemStack(Items.ENDER_PEARL, 1));
        expect(inventory, pearls, 17, 1, 1);

        // スタック不可の装備品を手持ちと頭の装備欄に置き、耐久値が違っても合算する。
        // 最大スタック数が1なので、2個は2スタック・余り0個になる。
        inventory.clearContent();
        var helmet = new ItemStack(Items.DIAMOND_HELMET);
        inventory.setItem(0, helmet);
        var damagedHelmet = new ItemStack(Items.DIAMOND_HELMET);
        damagedHelmet.setDamageValue(15);
        inventory.setItem(39, damagedHelmet);
        expect(inventory, helmet, 2, 2, 0);

        // 集計基準のアイテムが空でなくても、空のインベントリなら総数はゼロになる。
        inventory.clearContent();
        expect(inventory, helmet, 0, 0, 0);

        // 通常収納36枠とオフハンドを満杯にし、合計37スタックまで漏れなく集計する。
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            inventory.setItem(slot, new ItemStack(Items.STONE, 64));
        }
        inventory.setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.STONE, 64));
        expect(inventory, inventory.getItem(0), 2368, 37, 0);

        // 途中で例外が発生しなければ、すべての検証を通過したことを実行ログへ出力する。
        System.out.println("PASS: inventory totals, offhand, equipment, variants, live changes, empty hand, 16/64/1 stack sizes");
    }

    /** 総数・満スタック数・余りを照合し、不一致なら例外で検証タスクを失敗させる。 */
    private static void expect(Inventory inventory, ItemStack held, int total, int stacks, int remainder) {
        var actual = ItemCountService.count(inventory, held);
        if (actual.total() != total || actual.fullStacks() != stacks || actual.remainder() != remainder) {
            throw new AssertionError("Expected " + total + "/" + stacks + "/" + remainder + ", got " + actual);
        }
    }
}
