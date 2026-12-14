package com.mori.itemcounter.hud;

/** 画面サイズとパネル幅を変え、四隅への配置と位置切替の一巡を検証する。 */
public final class HudPositionChecks {
    public static void main(String[] args) {
        // 通常サイズ・GUI拡大時・横長画面で、短い名前から画面幅いっぱいの名前まで確認する。
        for (int[] screen : new int[][] {{960, 540}, {320, 180}, {1280, 360}}) {
            for (int panelWidth : new int[] {80, 200, screen[0] - 12}) {
                int panelHeight = 41;
                int margin = 6;
                expect(HudPosition.TOP_LEFT, screen, panelWidth, panelHeight, margin, 6, 6);
                expect(HudPosition.TOP_RIGHT, screen, panelWidth, panelHeight, margin,
                        screen[0] - panelWidth - margin, 6);
                expect(HudPosition.BOTTOM_LEFT, screen, panelWidth, panelHeight, margin,
                        6, screen[1] - panelHeight - margin);
                expect(HudPosition.BOTTOM_RIGHT, screen, panelWidth, panelHeight, margin,
                        screen[0] - panelWidth - margin, screen[1] - panelHeight - margin);
            }
        }

        // 画面よりパネルが大きい場合も、負の座標にならないことを確認する。
        for (var position : HudPosition.values()) {
            expect(position, new int[] {20, 20}, 80, 41, 6, 6, 6);
        }

        var position = HudPosition.TOP_LEFT;
        for (var expected : new HudPosition[] {
                HudPosition.TOP_RIGHT, HudPosition.BOTTOM_LEFT, HudPosition.BOTTOM_RIGHT, HudPosition.TOP_LEFT}) {
            position = position.next();
            if (position != expected) {
                throw new AssertionError("Expected next position " + expected + ", got " + position);
            }
        }
        System.out.println("PASS: four HUD corners, resized screens, changing panel widths, small screens, position cycling");
    }

    private static void expect(HudPosition position, int[] screen, int panelWidth, int panelHeight,
                               int margin, int expectedX, int expectedY) {
        int x = position.x(screen[0], panelWidth, margin);
        int y = position.y(screen[1], panelHeight, margin);
        if (x != expectedX || y != expectedY) {
            throw new AssertionError(position + " at " + screen[0] + "x" + screen[1]
                    + ": expected " + expectedX + "," + expectedY + ", got " + x + "," + y);
        }
    }
}
