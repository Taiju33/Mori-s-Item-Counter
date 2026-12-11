package com.mori.itemcounter.service;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * 指定したインベントリから、手持ちと同じアイテムの総数を集計する。
 * メインハンドのアイテムもインベントリ内に含まれるため、別途加算しない。
 */
public final class ItemCountService {
    /** 静的な集計処理だけを提供するため、インスタンスの生成を禁止する。 */
    private ItemCountService() {}

    /**
     * アイテムの種類が同じであれば、名前・耐久値・エンチャントの違いを区別せず合算する。
     *
     * @param inventory 集計するインベントリ。通常はプレイヤーのインベントリを渡す。
     * @param heldItem 集計の基準となるメインハンドのアイテム。
     * @return 総所持数と、手持ちアイテムの最大スタック数をまとめた集計結果。
     */
    public static ItemCount count(Container inventory, ItemStack heldItem) {
        // 素手なら集計を省略する。スタック計算でゼロ除算しないよう最大数は1とする。
        if (heldItem.isEmpty()) {
            return new ItemCount(0, 1);
        }
        int total = 0;

        // プレイヤーのインベントリなら、ホットバー・通常収納・オフハンド・装備欄を走査する。
        // 各スロットのアイテムだけを数え、シュルカーボックスやバンドルの中身は調べない。
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);

            // 空スロットと別の種類を除外し、一致したスタックの個数だけを加算する。
            if (!stack.isEmpty() && stack.is(heldItem.getItem())) {
                total += stack.getCount();
            }
        }

        // 最大スタック数は手持ちから取得するため、64個・16個・スタック不可に対応できる。
        // 念のため下限を1にして、後の割り算と余り計算を安全に行う。
        return new ItemCount(total, Math.max(1, heldItem.getMaxStackSize()));
    }

    /**
     * 総所持数を満スタックと余りに換算するための、不変の集計結果。
     * 実際に使用しているスロット数ではなく、アイテムをまとめた場合の換算数を表す。
     *
     * @param total 総所持数。
     * @param maxStackSize 手持ちアイテムの1スタックあたりの最大個数。
     */
    public record ItemCount(int total, int maxStackSize) {
        /** 負の総数や、ゼロ以下の最大スタック数を持つ不正な結果を拒否する。 */
        public ItemCount {
            if (total < 0 || maxStackSize < 1) {
                throw new IllegalArgumentException("Invalid item count or stack size");
            }
        }

        /** 整数の割り算で満スタック数を求める。例: 130個 ÷ 64個 = 2スタック。 */
        public int fullStacks() {
            return total / maxStackSize;
        }

        /** 満スタックにまとめた後の余りを求める。例: 130個 % 64個 = 2個。 */
        public int remainder() {
            return total % maxStackSize;
        }
    }
}
