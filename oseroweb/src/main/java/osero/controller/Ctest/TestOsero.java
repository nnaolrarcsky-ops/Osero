package osero.controller.Ctest;

import java.util.Scanner;

import osero.model.Mtest.View;
import osero.model.Mtest.checkPass;
import osero.model.Mtest.checkSandwiched;
import osero.model.Mtest.put;

public class TestOsero {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		View v = new View();
		put P = new put();
		checkSandwiched c = new checkSandwiched();
		checkPass cp = new checkPass();
		
		int[][] osero = new int[8][8];
		osero[1][1] = -1;
		osero[1][4] = 1;
		osero[4][3] = 1;
		osero[4][4] = -1;	
		v.view(osero);

		int stone = 1;
		
		for (;;) {
			if (cp.checkPass(osero, stone)) {
				System.out.println(stone + "は置ける場所がないためパスします");
				stone = -stone;
				continue;
			}
			System.out.println("現在は" + stone + "の番です\n");
			boolean carea[][] = c.checkSandwiched(osero, stone);
			System.out.println("【置ける場所（true）】");
			for (int i = 0; i < carea.length; i++) {
				for (int j = 0; j < carea[i].length; j++) {
					System.out.print((carea[i][j] ? "○" : "・") + " "); // 見やすく表示
				}
				System.out.println();
			}

			System.out.print("配置する駒の位置を入力してください\n(1~8の数値を入力 0入力で終了)\nx: ");
			
			

		int[][] osero = new int[8][8];

		v.view(osero);

		// putを実装したい
		/*
		 * スキャナーを使用し、座標を入力する
		 * 
		 * put()を使用して任意の場所に駒をおきたい
		 * 
		 */
		put P = new put();
		int stone = 1;
		
		for (;;) {
			System.out.println("現在は" + stone + "の番です\n");

			System.out.print("配置する駒の位置を入力してください\n(1~8の数値を入力 0入力で終了)\nx: ");
			int x = sc.nextInt();
			if (x == 0) {//xに0を入れたら終了7
				System.out.println("終了します");
				break;
			}
			System.out.print("y: ");
			int y = sc.nextInt();
			if (y == 0) {//yに0を入れたら終了
				System.out.println("終了します");
				break;
			}
			
			for (int i = 0; i < carea.length; i++) {
			    for (int j = 0; j < carea[i].length; j++) {
			        System.out.print(carea[i][j] + " ");
			    }
			    System.out.println(); 
			}
			
			
		 P.put(osero, v, x, y, stone);
			stone= -stone;
			v.view(osero);
		}
	}
}

