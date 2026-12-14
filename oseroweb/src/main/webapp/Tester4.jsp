<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PlayOsero Tester4（勝利・パス表示・投了フロー確認）</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
<style>
/* 画面上部に固定するテスト用操作バー */
.test-control-bar {
	position: fixed;
	top: 12px;
	left: 12px;
	background-color: rgba(255, 255, 255, 0.95);
	border: 2px solid #2b547e;
	border-radius: 8px;
	padding: 10px 14px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
	z-index: 100;
	display: flex;
	flex-direction: column;
	gap: 8px;
	max-width: 340px;
}

.test-control-title {
	font-size: 12px;
	font-weight: bold;
	color: #2b547e;
}

.test-control-buttons {
	display: flex;
	gap: 6px;
	flex-wrap: wrap;
}

.test-mini-btn {
	padding: 6px 10px;
	font-size: 12px;
	font-weight: bold;
	border: 1px solid #1d3c5c;
	border-radius: 4px;
	background-color: #2b547e;
	color: #ffffff;
	cursor: pointer;
}

.test-mini-btn:hover {
	background-color: #1f4063;
}

.test-mini-btn.white-btn {
	background-color: #ffffff;
	color: #1a2634;
}

.test-mini-btn.white-btn:hover {
	background-color: #f0f4f8;
}

.test-mini-btn.pass-btn {
	background-color: #2e8b57;
	border-color: #1b362d;
}

.test-mini-btn.pass-btn:hover {
	background-color: #236b43;
}
</style>
</head>
<body>
	<%
	// 1. 初期盤面の構築
	int[][] board = new int[8][8];
	board[3][3] = -1; // 白
	board[3][4] = 1;  // 黒
	board[4][3] = 1;  // 黒
	board[4][4] = -1; // 白

	boolean[][] putableArea = new boolean[8][8];
	putableArea[2][3] = true;
	putableArea[3][2] = true;
	putableArea[4][5] = true;
	putableArea[5][4] = true;

	// URLパラメータ (?turn=white) で手番を切り替え
	String turnParam = request.getParameter("turn");
	int stone = "white".equals(turnParam) ? -1 : 1; // 1:黒, -1:白
	String nextTurnParam = (stone == 1) ? "white" : "black";
	String currentTurnLabel = (stone == 1) ? "黒" : "白";

	Integer lastX = 3;
	Integer lastY = 3;
	String passLog = "";
	String result = "";
	%>

	<%-- テスト用コントロールパネル --%>
	<div class="test-control-bar">
		<div class="test-control-title">▼ ポップアップ・パス表示テスト</div>
		<div class="test-control-buttons">
			<button type="button" id="btn-test-black-win" class="test-mini-btn">黒勝利</button>
			<button type="button" id="btn-test-white-win" class="test-mini-btn white-btn">白勝利</button>
			<button type="button" id="btn-test-draw" class="test-mini-btn">引き分け</button>
			<button type="button" id="btn-switch-turn" class="test-mini-btn" style="background-color: #5c7692;">
				手番切替（現在：<%= currentTurnLabel %>）
			</button>
		</div>
		<div class="test-control-buttons">
			<button type="button" id="btn-test-pass-black" class="test-mini-btn pass-btn">黒パス表示</button>
			<button type="button" id="btn-test-pass-white" class="test-mini-btn pass-btn">白パス表示</button>
			<button type="button" id="btn-test-pass-clear" class="test-mini-btn" style="background-color: #7c90a6;">パス消去</button>
		</div>
	</div>

	<div class="wireframe-wrapper">
		<%-- 左側：8x8 盤面 ＋ ボードの下部 --%>
		<div class="left-column">
			<table class="board">
				<%
				for (int i = 0; i < 8; i++) {
				%>
				<tr>
					<%
					for (int j = 0; j < 8; j++) {
						boolean canPut = (board[i][j] == 0) && putableArea[i][j];
						boolean showHint = (board[i][j] == 0) && putableArea[i][j];
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/Tester4.jsp"
							method="get" class="cell-form">
							<input type="hidden" name="turn" value="<%= (stone == 1) ? "black" : "white" %>">
							<button type="submit" class="cell-btn" <%= (!canPut) ? "disabled" : "" %>>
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
				<button type="button" id="resign-btn" class="resign-btn">投了 する</button>

				<div id="pass-message-area" class="pass-message-area">
					<% if (passLog != null && !passLog.isEmpty()) { %>
						<div class="pass-box"><%= passLog %></div>
					<% } %>
				</div>
			</div>
		</div>

		<%-- 右側：右上（濃い青系ボックスの手番表示） --%>
		<div class="right-column">
			<div class="turn-display">
				<span class="turn-color"><%= currentTurnLabel %></span> の手番です
			</div>
		</div>
	</div>

	<%-- SCR-03：ゲーム終了時のポップアップ --%>
	<dialog id="mydialog">
		<div class="dialog-header">終　了</div>
		<div class="dialog-body">
			<p id="result-text" class="result-message"><%= result %></p>
			<button type="button" id="btn-restart" class="dialog-action-btn">再戦　する</button>
		</div>
	</dialog>

	<%-- 投了確認のポップアップ --%>
	<dialog id="resign-dialog">
		<div class="dialog-header">投　了</div>
		<div class="dialog-body">
			<p class="confirm-message">
				<span class="turn-badge"><%= currentTurnLabel %></span> が投了しますか？<br>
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
		const resultDialog = document.getElementById("mydialog");
		const resultText = document.getElementById("result-text");
		const resignBtn = document.getElementById("resign-btn");
		const resignDialog = document.getElementById("resign-dialog");
		const cancelResignBtn = document.getElementById("cancel-resign-btn");
		const confirmResignBtn = document.getElementById("confirm-resign-btn");
		const passMessageArea = document.getElementById("pass-message-area");

		// 【手番切替ボタン】Tester4.jsp のパラメータを切り替えてリロード
		document.getElementById("btn-switch-turn").addEventListener("click", () => {
			window.location.href = "${pageContext.request.contextPath}/Tester4.jsp?turn=<%= nextTurnParam %>";
		});

		// 【再戦ボタン】Tester4.jsp の初期状態（黒番）へリセット
		document.getElementById("btn-restart").addEventListener("click", () => {
			window.location.href = "${pageContext.request.contextPath}/Tester4.jsp?turn=black";
		});

		// 【テスト用】黒勝利ダイアログ表示
		document.getElementById("btn-test-black-win").addEventListener("click", () => {
			resultText.innerHTML = '黒　の勝利です<br><span class="score-text">黒：33 － 白：4</span>';
			resultDialog.showModal();
		});

		// 【テスト用】白勝利ダイアログ表示
		document.getElementById("btn-test-white-win").addEventListener("click", () => {
			resultText.innerHTML = '白　の勝利です<br><span class="score-text">黒：4 － 白：33</span>';
			resultDialog.showModal();
		});

		// 【テスト用】引き分けダイアログ表示
		document.getElementById("btn-test-draw").addEventListener("click", () => {
			resultText.innerHTML = '引き分けです<br><span class="score-text">黒：32 － 白：32</span>';
			resultDialog.showModal();
		});

		// 【テスト用】黒パス表示（盤面右下の白ボックスに挿入）
		document.getElementById("btn-test-pass-black").addEventListener("click", () => {
			passMessageArea.innerHTML = '<div class="pass-box">黒 の置ける場所がなかったため、パスしました</div>';
		});

		// 【テスト用】白パス表示（盤面右下の白ボックスに挿入）
		document.getElementById("btn-test-pass-white").addEventListener("click", () => {
			passMessageArea.innerHTML = '<div class="pass-box">白 の置ける場所がなかったため、パスしました</div>';
		});

		// 【テスト用】パス表示消去
		document.getElementById("btn-test-pass-clear").addEventListener("click", () => {
			passMessageArea.innerHTML = '';
		});

		// 盤面下の「投了 する」ボタン → 確認ダイアログを開く
		if (resignBtn && resignDialog) {
			resignBtn.addEventListener("click", () => {
				resignDialog.showModal();
			});
		}

		// 確認ダイアログの「キャンセル」 → 閉じて元の画面に戻る
		if (cancelResignBtn && resignDialog) {
			cancelResignBtn.addEventListener("click", () => {
				resignDialog.close();
			});
		}

		// 確認ダイアログの「投了　する」確定 → 終了ダイアログへ切り替え
		if (confirmResignBtn && resignDialog && resultDialog) {
			confirmResignBtn.addEventListener("click", () => {
				resignDialog.close();
				const currentTurn = "<%= currentTurnLabel %>";
				const winner = (currentTurn === "黒") ? "白" : "黒";
				resultText.innerHTML = winner + '　の勝利です<br><span class="score-text">黒：2 － 白：2</span><br><span class="sub-note">（' + currentTurn + 'が投了しました）</span>';
				resultDialog.showModal();
			});
		}

		// Escキーによる終了ダイアログの意図しない閉じを防止
		if (resultDialog) {
			resultDialog.addEventListener("cancel", (e) => {
				e.preventDefault();
			});
		}
	});
	</script>

</body>
</html>
