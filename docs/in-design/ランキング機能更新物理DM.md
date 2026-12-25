PlantUMLで作成

@startuml
skinparam linetype ortho

entity "usersテーブル" as User {
  user_id integer (PK)
  password character varying
  nickname character varying
  cp1_win    integer
  cp1_plays  integer
  cp2_win    integer
  cp2_plays  integer
  cp3_win    integer
  cp3_plays  integer
  cp4_win    integer
  cp4_plays  integer
  cp5_win    integer
  cp5_plays  integer
  cp6_win    integer
  cp6_plays  integer
  cp7_win    integer
  cp7_plays  integer
  cp8_win    integer
  cp8_plays  integer
  cp9_win    integer
  cp9_plays  integer
  cp10_win    integer
  cp10_plays  integer
  cp11_win    integer
  cp11_plays  integer
  cp12_win    integer
  cp12_plays  integer
  online_win integer
  online_plays integer
}

entity "movelogテーブル" as Game {
move_id  integer (PK)
game_id  integer
user_id  integer
x  integer
y  integer
moves    integer

}

' 1人のユーザーは、複数の対局に参加する
User ||--o{ Game : "対局する >"


@enduml