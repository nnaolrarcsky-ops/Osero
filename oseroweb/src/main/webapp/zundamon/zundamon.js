(() => {
    // 1. ベースディレクトリ（/zundamon）の自動解決
    const currentScript = document.currentScript;
    const baseDir = currentScript
        ? currentScript.src.substring(0, currentScript.src.lastIndexOf("/"))
        : "./zundamon";

    document.addEventListener("DOMContentLoaded", () => {
        // 2. CPU対戦モード判定（交互対戦 cpu=0 の場合は何も表示しない）
        const cpuInput = document.querySelector('.cell-form input[name="cpu"]') || document.querySelector('input[name="cpu"]');
        const cpuLevel = cpuInput ? parseInt(cpuInput.value, 10) : 0;
        if (!cpuLevel || cpuLevel === 0) {
            return;
        }

        // 3. localStorage から音声設定（ミュート・音量）を復元
        let isVoiceOn = localStorage.getItem("zundaVoice") !== "false";
        let savedVol = parseFloat(localStorage.getItem("zundaVolume"));
        if (isNaN(savedVol) || savedVol < 0 || savedVol > 1) {
            savedVol = 0.7;
        }

        // 4. 左カラム（対戦タブと簡易ランキングの間）に立ち絵ウィンドウを挿入
        const sideLeft = document.querySelector(".side-left-column");
        const miniRanking = sideLeft ? sideLeft.querySelector(".mini-ranking") : null;

        if (sideLeft) {
            const charBox = document.createElement("div");
            charBox.id = "zundamon-char-box";
            charBox.innerHTML = `
                <div class="zunda-char-header">
                    <span>ずんだもん（CPU Lv.${cpuLevel}）</span>
                </div>
                <div class="zunda-char-main">
                    <img id="zunda-img" src="${baseDir}/img/normal.png" alt="ずんだもん">
                    <div class="zunda-audio-controls">
                        <button type="button" id="zunda-mute-btn" class="${isVoiceOn ? "" : "muted"}">
                            ${isVoiceOn ? "🔊 ボイスON" : "🔇 ミュート"}
                        </button>
                        <div class="zunda-vol-row">
                            <span>音量</span>
                            <input type="range" id="zunda-volume" min="0" max="100" value="${Math.round(savedVol * 100)}">
                        </div>
                    </div>
                </div>
                <div class="zunda-credits">
                    VOICEVOX:ずんだもん<br>
                    立ち絵：坂本アヒル
                </div>
            `;

            if (miniRanking) {
                sideLeft.insertBefore(charBox, miniRanking);
            } else {
                sideLeft.appendChild(charBox);
            }
        }

        // 5. 中央盤面（.board-with-coords）の直下にセリフ吹き出しを挿入
        const boardWrapper = document.querySelector(".board-with-coords");
        if (boardWrapper) {
            const speechBox = document.createElement("div");
            speechBox.id = "zundamon-speech-box";
            speechBox.innerHTML = `
                <span class="zunda-name-badge">ずんだもん</span>
                <p id="zunda-speech-text">対局よろしくなのだ！</p>
            `;
            boardWrapper.insertAdjacentElement("afterend", speechBox);
        }

        // 6. 戦況解析ロジック
        const resultTextEl = document.getElementById("result-text");
        const resultStr = resultTextEl ? resultTextEl.innerText.trim() : "";
        const logBox = document.getElementById("log-box");
        const logText = logBox ? logBox.innerText : "";

        // プレイヤーの手番色（1=黒先手, -1=白後手）
        const playerTurnInput = document.querySelector('#resign-dialog input[name="playerTurn"]');
        const isPlayerBlack = playerTurnInput ? (playerTurnInput.value === "1") : true;

        // 最終着手マスの座標取得
        const cpuLastStone = document.querySelector(".stone.cpu-last-placed");
        const playerLastStone = document.querySelector(".stone.last-placed:not(.cpu-last-placed)");

        const isCornerCell = (stoneEl) => {
            if (!stoneEl) return false;
            const td = stoneEl.closest("td");
            if (!td) return false;
            const x = parseInt(td.dataset.x, 10);
            const y = parseInt(td.dataset.y, 10);
            return (x === 0 || x === 7) && (y === 0 || y === 7);
        };

        // 盤面上の現在の石数をカウント
        const allStones = document.querySelectorAll(".board .stone").length;

        let emotion = "normal";
        let message = "ふむふむ、どこに打とうかなのだ？";
        let voiceFile = "turn.wav";

        // 優先度1〜3：終局判定
        if (resultStr !== "") {
            const blackWin = resultStr.includes("黒") && resultStr.includes("勝利");
            const whiteWin = resultStr.includes("白") && resultStr.includes("勝利");
            const cpuWon = (isPlayerBlack && whiteWin) || (!isPlayerBlack && blackWin);

            if (cpuWon) {
                emotion = "happy";
                message = "やったー！ぼくの勝ちなのだ！ずんだ餅を食べるのだ！";
                voiceFile = "win.wav";
            } else if (blackWin || whiteWin) {
                emotion = "shock";
                message = "負けたのだ…悔しいのだ！次は絶対に負けないのだ！";
                voiceFile = "lose.wav";
            } else {
                emotion = "think";
                message = "引き分けなのだ！なかなかいい勝負だったのだ！";
                voiceFile = "draw.wav";
            }
        }
        // 優先度4：パス発生（直近のログにパスが含まれる場合）
        else if (logBox && logBox.lastElementChild && logBox.lastElementChild.classList.contains("pass")) {
            emotion = "think";
            message = "置ける場所がないのだ…パスするのだ！";
            voiceFile = "pass.wav";
        }
        // 優先度5〜6：四隅（角）の奪取判定
        else if (isCornerCell(cpuLastStone)) {
            emotion = "happy";
            message = "角はもらったのだ！勝利はいただきなのだ！";
            voiceFile = "corner_get.wav";
        } else if (isCornerCell(playerLastStone)) {
            emotion = "shock";
            message = "うわっ！角を取られたのだ…ピンチなのだ！";
            voiceFile = "corner_lost.wav";
        }
        // 優先度7：対局開始直後（初期4石、またはCPU先手1手目直後の5石）
        else if (allStones <= 5) {
            emotion = "normal";
            message = "ぼくに勝てるかな？対局よろしくなのだ！";
            voiceFile = "start.wav";
        }
        // 優先度8：通常の打ち合い中
        else {
            emotion = "normal";
            message = "そこに来るのだな！ぼくの番なのだ！";
            voiceFile = "turn.wav";
        }

        // 7. 立ち絵（エラー時は normal.png へフォールバック）とセリフの反映
        const imgEl = document.getElementById("zunda-img");
        if (imgEl) {
            imgEl.onerror = () => {
                if (!imgEl.src.endsWith("/normal.png")) {
                    imgEl.src = `${baseDir}/img/normal.png`;
                } else {
                    imgEl.style.visibility = "hidden";
                }
            };
            imgEl.src = `${baseDir}/img/${emotion}.png`;
        }

        const speechTextEl = document.getElementById("zunda-speech-text");
        if (speechTextEl) {
            speechTextEl.textContent = message;
        }

        // 8. 音声再生＆コントロールイベント登録
        let currentAudio = null;
        if (isVoiceOn && savedVol > 0) {
            currentAudio = new Audio(`${baseDir}/voice/${voiceFile}`);
            currentAudio.volume = savedVol;
            currentAudio.play().catch(() => {
                // 自動再生ブロックやファイル未配置時は静かに無視
            });
        }

        const muteBtn = document.getElementById("zunda-mute-btn");
        const volSlider = document.getElementById("zunda-volume");

        if (muteBtn) {
            muteBtn.addEventListener("click", () => {
                isVoiceOn = !isVoiceOn;
                localStorage.setItem("zundaVoice", String(isVoiceOn));
                muteBtn.textContent = isVoiceOn ? "🔊 ボイスON" : "🔇 ミュート";
                muteBtn.classList.toggle("muted", !isVoiceOn);

                if (!isVoiceOn && currentAudio) {
                    currentAudio.pause();
                } else if (isVoiceOn && currentAudio) {
                    currentAudio.volume = savedVol;
                    currentAudio.play().catch(() => {});
                }
            });
        }

        if (volSlider) {
            volSlider.addEventListener("input", (e) => {
                savedVol = parseInt(e.target.value, 10) / 100;
                localStorage.setItem("zundaVolume", String(savedVol));
                if (currentAudio) {
                    currentAudio.volume = savedVol;
                }
            });
        }
    });
})();
