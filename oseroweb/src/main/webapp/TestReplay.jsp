<%@page import="java.util.ArrayList"%>
<%@page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.lang.*" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PlayOsero(仮)</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
<script>
    // 現在の履歴を追加
    history.pushState(null, null, location.href);

    // 戻る操作を検知
    window.addEventListener('popstate', function () {

        // 現在の画面にとどまる
        history.pushState(null, null, location.href);

    });
</script>
	<%
	// サーブレットから渡されたデータを取得
	int[][] board = (int[][]) session.getAttribute("board");
	if(board == null){
		board = new int[8][8];
	}
	
	List<int[][]> boardHistory = (ArrayList<int[][]>)session.getAttribute("boardHistory");
	
	int move = (int)request.getAttribute("nextMove");
	
	//List<int[][]> boardHistry = (ArrayList<int[][]>)session.getAttribute("boardHistory");

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;
	
	Integer passObj = (Integer) request.getAttribute("pass");
	int pass = (passObj != null) ? passObj : 0;

	// パス時のコメント（変数名：passLog）
	String passLog = (String) request.getAttribute("passLog");

	// 置ける場所の判定配列
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");

	// 1つ前の相手の手番で置かれた石の座標（強調表示用）
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");

	// 終了判定文字列を取得
	String result = (String) request.getAttribute("result");
	
 	%>

	<div class="wireframe-wrapper">
		<%-- 左側：8x8 盤面 ＋ ボードの下部（左：投了ボタン、右：白ボックスのパスコメント） --%>
		<div class="left-column">
			<table class="board">
				<%
				for (int i = 0; i < 8; i++) {
				%>
				<tr>
					<%
					for (int j = 0; j < 8; j++) {
						boolean canPut = (board[i][j] == 0) && (putableArea == null || putableArea[i][j]);
						boolean showHint = (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/Osero"
							method="post" class="cell-form">
							<input type="hidden" name="x" value="<%=i%>">
							<input type="hidden" name="y" value="<%=j%>">
							<input type="hidden" name="turn" value="<%=stone%>">
							<input type="hidden" name="pass" value="<%=pass%>">

							<button type="submit" class="cell-btn" disabled="disabled">
								<%
								if (board[i][j] == 1) {
								%>
									<span class="stone black <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (board[i][j] == -1) {
								%>
									<span class="stone white <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (showHint) {
								%>
									<%-- 置ける場所：黄色系の半透明角丸四角 ＋ 中央に手番色のポッチ --%>
									<span class="putable-btn">
										<span class="putable-dot <%= (stone == 1) ? "black" : "white" %>"></span>
									</span>
								<%
								}
								%>
							</button>
						</form>
					</td>
					<%
					}
					%>
				</tr>
				<%
				}
				%>
			</table>

			<%-- ボード下部：左に投了ボタン、右に白ボックスのパスコメント --%>
			<div class="bottom-bar">
			<form action="${pageContext.request.contextPath }/GameReplay" method="get">
			<span>手番を選択</span>
			<select name="move">
			<%for(int i = 0; i < boardHistory.size(); i++){ %>
			<option value="<%=i %>" name="move" <%= (i == move + 1) ? "selected=\"selected\"" : ""%>><%=i %>手目</option>
			<%} %>
			</select>
			<button type="submit">送信</button>
			</form>
				<!-- <button type="button" id="resign-btn" class="resign-btn">投了 する</button> -->

				<div class="pass-message-area">
					<% if (passLog != null && !passLog.isEmpty()) { %>
						<div class="pass-box"><%= passLog %></div>
					<% } %>
				</div>
			</div>
		</div>

		<%-- 右側：右上（濃い青系ボックスの手番表示） --%>
		<div class="right-column">
			<div class="turn-display">
				<span class="turn-color"><%= (stone == 1) ? "黒" : "白" %></span> の手番です
			</div>
			<br>
			<textarea rows="20" cols="" readonly="readonly" style="resize: none">${textArea }</textarea>
		</div>
	</div>

	<%-- SCR-03：ゲーム終了時のポップアップ --%>
	<dialog id="mydialog">
		<div class="dialog-header">終　了</div>
		<div class="dialog-body">
			<p id="result-text" class="result-message"><%= (result != null) ? result : "" %></p>
			<button type="button" class="dialog-action-btn" onclick="location.href='${pageContext.request.contextPath}/Osero'">再戦　する</button>
		</div>
	</dialog>

	<%-- 投了確認のポップアップ（SCR-03準拠デザイン・JSP完結版） --%>
	<dialog id="resign-dialog">
		<div class="dialog-header">投　了</div>
		<div class="dialog-body">
			<p class="confirm-message">
				<span class="turn-badge"><%= (stone == 1) ? "黒" : "白" %></span> が投了しますか？<br>
				<span class="sub-note">（相手の勝利となります）</span>
			</p>
			<div class="dialog-buttons">
				<button type="button" id="confirm-resign-btn" class="dialog-action-btn btn-resign-confirm">投了　する</button>
				<button type="button" id="cancel-resign-btn" class="dialog-action-btn btn-cancel">キャンセル</button>
			</div>
		</div>
	</dialog>

	<script type="text/javascript" defer="defer">
	window.addEventListener("DOMContentLoaded", () => {
		// 1. ゲーム終了ポップアップの表示（サーブレットからresultが渡された場合）
		const resultDialog = document.getElementById("mydialog");
		const resultText = document.getElementById("result-text");
		const result = "${result}";
		if (result && result.trim() !== "") {
			resultDialog.showModal();
		}

		// 2. 投了ボタンと確認ポップアップの処理
		const resignBtn = document.getElementById("resign-btn");
		const resignDialog = document.getElementById("resign-dialog");
		const cancelResignBtn = document.getElementById("cancel-resign-btn");
		const confirmResignBtn = document.getElementById("confirm-resign-btn");

		// 「投了 する」ボタンを押したら確認ポップアップを開く
		if (resignBtn && resignDialog) {
			resignBtn.addEventListener("click", () => {
				resignDialog.showModal();
			});
		}

		// 「キャンセル」ボタンを押したら閉じる
		if (cancelResignBtn && resignDialog) {
			cancelResignBtn.addEventListener("click", () => {
				resignDialog.close();
			});
		}

		// 「投了　する」確定ボタンを押したら、サーブレットへPOSTせず終了ポップアップを表示
		if (confirmResignBtn && resignDialog && resultDialog) {
			confirmResignBtn.addEventListener("click", () => {
				resignDialog.close();
				const currentTurn = "<%= (stone == 1) ? "黒" : "白" %>";
				const winner = (currentTurn === "黒") ? "白" : "黒";
				resultText.innerHTML = winner + "　の勝利です<br><span class=\"sub-note\">（" + currentTurn + "が投了しました）</span>";
				resultDialog.showModal();
			});
		}

		// Escキーによる終了ポップアップの意図しない閉じを防止（背景操作ロック徹底）
		if (resultDialog) {
			resultDialog.addEventListener("cancel", (e) => {
				e.preventDefault();
			});
		}
	});
	</script>

</body>
</html>
