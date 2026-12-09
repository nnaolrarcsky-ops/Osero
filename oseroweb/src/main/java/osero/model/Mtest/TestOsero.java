package osero.model.Mtest;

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
		int turn = 1;

		for (;;) {

			System.out.println("現在は" + turn + "の番です\n");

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

			osero[x - 1][y - 1] = turn; // 現在の番の駒を座標に代入
			v.view(osero); // 盤面の再表示
			
			turn = - turn;
//			if (turn == 2) {
//				turn--;
//			} else if (turn == 1) {
//				turn++;
//			}
		}

	}

}
