PlantUMLで作成

@startuml
skinparam linetype ortho

entity "ユーザー" as User {
  ユーザーID
  ユーザー名
  パスワード
}

entity "対戦形式別戦績" as Stats {
  対戦形式（CPU / オンライン / 交互）
  総対戦数
  勝利数
  敗北数
  引分数
  勝率 / ポイント
  順位
}

entity "対局履歴" as Game {
  対局ID
  対戦形式（CPU / オンライン / 交互）
  先手ユーザー
  後手ユーザー
  勝敗結果
  対局日時
}

' 1人のユーザーは、対戦形式ごとに3種類の戦績を持つ
User ||--|{ Stats : "形式別の戦績を持つ >"

' 1人のユーザーは、複数の対局に参加する
User ||--o{ Game : "対局する >"

' 対局の結果が戦績の更新につながる
Game }o--|| Stats : "集計・更新される >"

@enduml