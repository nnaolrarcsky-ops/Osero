PlantUMLで作成

@startuml
skinparam linetype ortho

entity "usersテーブル" as User {
  ユーザーID
  ニックネーム
  パスワード
  勝敗結果（CPU / オンライン / 交互）
  対戦数  （CPU / オンライン / 交互）
}

entity "ランキング表示する画面" as Stats {
  対戦形式（CPU / オンライン / 交互）
  総対戦数
  勝利数
  敗北数
  引分数
  勝率 / ポイント
  順位
}

entity "movelogテーブル" as Game {
差し手_id
ゲーム_id
ユーザー_id
置いた駒のX座標
置いた駒のY座標
何手目なのか判断する数字

}

' 1人のユーザーは、対戦形式ごとに3種類の戦績を持つ
User ||--|{ Stats : "情報を渡す >"

' 1人のユーザーは、複数の対局に参加する
User ||--o{ Game : "対局する >"


@enduml