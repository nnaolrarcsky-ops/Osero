/*
 * オセロとは最低限どんな機能を持つかを定めたインターフェース
 * 各クラスはこれを継承したほうが統一性がある
 */

package osero.model;

public interface Osero {
	
	//指定座標{x,y}が黒白空のどれか確かめるメソッド
    public int showAreaStatus(int x, int y);

    //指定座標{x,y}に指定した石を置くメソッド
    public void put(int x, int y, int stone);

    //置石{x,y}で挟んだ石{int [][]}を返した後の盤面処理メソッド
    public int[][] reverse(int x, int y, int stone);

    //置石{x,y}からどの方向に挟めているかT/Fで返すメソッド
    public boolean[][] checkSandwiched(int x, int y, int stone);

    //手番(stone)がどこにも置けずにパスになるかT/Fで返すメソッド
    public boolean checkPass(int stone);

    //手番（stone）が「石を置けるマス」の一覧をT/F で返す。
    public boolean[][] checkPutableArea(int stone);

    //*現在不使用 
    //CUI/デバッグ用のコンソール画面に盤面を表示するメソッド
    public void view();

}
