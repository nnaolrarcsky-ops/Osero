package osero.model.Mtest;

public class View {
	public void view(int[][] osero) {
	System.out.print("+-+-+-+-+-+-+-+-+\n");
	for (int i = 0; i < osero.length; i++) {	
		for (int j = 0; j < osero[i].length; j++) {
			if(j==0) {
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
