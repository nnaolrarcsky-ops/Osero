package osero.controller.Ctest;

import java.util.Scanner;

import osero.model.CuiOsero;

public class TestOsero {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);

		int[][] osero = new int[8][8]; // 2次元配列を生成し、盤面の骨組みを作る
		osero[3][4] = -1; // 駒の初期位置の設定
		osero[3][3] = 1;
		osero[4][3] = -1;
		osero[4][4] = 1;

		CuiOsero game = new CuiOsero(osero);
		int stone = -1; // 手番
		int passCount = 0; // ゲーム終了を確認するための数値(連続でパスが2回発生)
		game.view(); // 盤面の表示
		int x, y;

		// ゲーム全体のループ
		for (;;) {
			stone = -stone;
			if (game.checkPass(stone)) { // パスの判別
				System.out.println(stone + "は置ける場所がないためパスします");
				passCount++;
				if (passCount >= 2) {
					System.out.println("両者とも置ける場所がないため、ゲームを終了します！");
					break;
				}
				continue;
			}
			passCount = 0; // パスしなかったらリセット

			boolean carea[][] = game.checkPutableArea(stone);
			System.out.println("【置ける場所（true）】");
			System.out.println(" １ ２ ３ ４ ５ ６ ７ ８");
			for (int i = 0; i < carea.length; i++) {
				for (int j = 0; j < carea[i].length; j++) {
					if (j == 0) {
						System.out.print(i + 1);
					}
					System.out.print((carea[j][i] ? "○" : "・") + " "); // 見やすく表示
				}
				System.out.println(); // 改行
			}
			System.out.println("現在は" + stone + "の番です\n");

			// 入力チェック用のループを追加（手番が変わらないようにする）
			while (true) {
				System.out.print("配置する駒の位置を入力してください\n(1~8の数値を入力 0入力で終了)\nx: ");
				x = sc.nextInt();
				if (x == 0) {
					System.out.println("リタイア。終了します");
					sc.close();
					return;
				}
				System.out.print("y: ");
				y = sc.nextInt();
				if (y == 0) {
					System.out.println("リタイア。終了します");
					sc.close();
					return;
				}
				if (x < 1 || x > 8 || y < 1 || y > 8) {
					System.out.println("※1〜8の数字を入力してください。\n");
					continue; // whileの先頭に戻る
				}
				// 置ける場所かどうかのチェック
				if (!carea[x - 1][y - 1]) {
					System.out.println("※そこには置けません。○の場所を選んでください。\n");
					continue; // whileの先頭に戻る
				}
				break; // 正しい入力なら while ループを抜ける
			}

			game.put(x, y, stone);
			game.reverse(x, y, stone);
			game.view();
		} // ← ここでゲーム全体の for ループが終わり

		// --- 勝敗判定（mainメソッドの内側） ---
		int countBlack = 0; // 1 の数
		int countWhite = 0; // -1 の数

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				if (osero[i][j] == 1) {
					countBlack++;
				} else if (osero[i][j] == -1) {
					countWhite++;
				}
			}
		}

		System.out.println("=== 最終結果 ===");
		System.out.println(" 1 の駒: " + countBlack + "枚");
		System.out.println("-1 の駒: " + countWhite + "枚");

		if (countBlack > countWhite) {
			System.out.println("1 の勝ちです！");
		} else if (countWhite > countBlack) {
			System.out.println("-1 の勝ちです！");
		} else {
			System.out.println("引き分けです！");
		}
		sc.close();
	} // ← ここで main メソッドが終わり
} // ← ここで TestOsero クラスが終わり