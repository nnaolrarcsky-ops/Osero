package osero.controller.Ctest;

import java.util.Scanner;

import osero.model.Mtest.View;
import osero.model.Mtest.checkPass;
import osero.model.Mtest.checkPutableArea;
import osero.model.Mtest.put;
import osero.model.Mtest.reverse;

public class TestOsero {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		View v = new View();
		put P = new put();
		checkPutableArea c = new checkPutableArea();
		checkPass cp = new checkPass();
		reverse R = new reverse();
		int[][] osero = new int[8][8];//2次元配列を生成し、盤面の骨組みを作る
		osero[3][4] = -1;//駒の初期位置の設定
		osero[3][3] = 1;
		osero[4][3] = -1;
		osero[4][4] = 1;
		int stone = 1; //手番
		v.view(osero);//盤面の表示

		for (;;) {
			if (cp.checkPass(osero, stone)) {//checkPass.javaにてパスの判別をしている 
				System.out.println(stone + "は置ける場所がないためパスします");
				stone = -stone;
				continue;
			}
			boolean carea[][] = c.checkPutableArea(osero, stone);//checkPutableArea.javaの処理を実施
			System.out.println("【置ける場所（true）】");
			for (int i = 0; i < carea.length; i++) {
				for (int j = 0; j < carea[i].length; j++) {
					System.out.print((carea[i][j] ? "○" : "・") + " "); // 見やすく表示
				}
				System.out.println();//改行
			}
			System.out.println("現在は" + stone + "の番です\n");
			System.out.print("配置する駒の位置を入力してください\n(1~8の数値を入力 0入力で終了)\nx: ");
			int x = sc.nextInt();
			if (x == 0) {//xに0を入れたら終了
				System.out.println("終了します");
				break;
			}
			System.out.print("y: ");
			int y = sc.nextInt();
			if (y == 0) {//yに0を入れたら終了
				System.out.println("終了します");
				break;
			}
			P.put(osero, v, x, y, stone);
			R.reverse(osero, x, y, stone);
			stone = -stone;
			v.view(osero);

		}
	}
}
