package osero.controller.Ctest;

import java.util.Scanner;

public class TestOsero {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		View v = new View();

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
		 P.put(osero, v, x, y, stone);
			stone= -stone;
			v.view(osero);
		}
	}
}

