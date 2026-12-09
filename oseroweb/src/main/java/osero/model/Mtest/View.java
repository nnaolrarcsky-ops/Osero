package osero.model.Mtest;

public class View {
	public void view(int[][] osero) {
	System.out.print("+-+-+-+-+-+-+-+-+\n");
	for (int j = 0; j < osero.length; j++) {	
		for (int i = 0; i < osero.length; i++) {
			if(i==0) {
				System.out.print("|");
			}
			System.out.print(osero[i][j] + "|");
			
		}
		System.out.print("\n");
		System.out.print("+-+-+-+-+-+-+-+-+\n");
	
	}
	System.out.print("\n");System.out.print("\n");
	}
	
}
