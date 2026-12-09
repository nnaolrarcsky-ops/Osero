package osero.controller.Ctest;

import java.util.InputMismatchException;
import java.util.Scanner;

import osero.model.Mtest.ShouldNotOpenOsero;

public class ShouldNotOpenOseroMain {

	public static void main(String[] args) {
		// TODO 自動生成されたメソッド・スタブ
		ShouldNotOpenOsero osero = new ShouldNotOpenOsero();
		int passCounter = 0;
		int stone = 1;
		
		Scanner sc = new Scanner(System.in);
		
		while(passCounter < 2) {
			osero.view();
			if(!osero.checkPass(stone)) {
				System.out.println("現在は" + stone + "の番です\n");
				
				try {
				System.out.print("配置する駒の位置を入力してください\n(1~8の数値を入力 0入力で終了)\nx: ");
				int x = sc.nextInt();
				if (x == 0) {//xに0を入れたら終了7
					System.out.println("終了します");
					passCounter = 255;
					break;
				}
				System.out.print("y: ");
				int y = sc.nextInt();
				if (y == 0) {//yに0を入れたら終了
					System.out.println("終了します");
					passCounter = 255;
					break;
				}
				if(osero.checkPutableArea(stone)[x - 1][y - 1]) {
					osero.put(x, y, stone);
					osero.setBoard(osero.reverse(x, y, stone));
					stone *= -1;
				}else {
					System.out.println("ここには配置できません");
				}
				}catch(ArrayIndexOutOfBoundsException e) {
					System.out.println("入力値が範囲外です 1~8の範囲で入力してください");
				}catch(InputMismatchException e) {
					System.out.println("整数以外が入力されました 整数を入力してください");
					sc.nextLine();
				}
			}else {
				System.out.println("パスされました");
				stone *= -1;
			}
			System.out.println();
		}
		System.out.println("ゲーム終了");
		
		sc.close();
	}

}
