# 탐식의 문지기 (The Glutton's Gate) — 작업 명세서

- 과목: 소프트웨어공학 기말 팀 프로젝트
- 팀원: 이유정(2024245146), 하지민(2022240345)
- 작성 기준: 2026년 12월 8일 전달된 최종 소스 `TRPG.zip`
- GitHub: https://github.com/gkwlals0910-create/softwareEngineering
- 개발 환경: Java, Eclipse, 콘솔(CLI), Git/GitHub

## 1. 프로젝트 목표 및 구현 범위

텍스트 기반 턴제 RPG에 TRPG의 주사위 판정과 스토리 선택을 결합한다. 플레이어는 직업을 선택하고 던전을 탐험하여 식재료를 획득한 후 문지기를 만족시킬 요리를 완성한다. 수업에서 배운 상속, 캡슐화, 오버라이딩, 다형성 및 추상 클래스 구조를 활용하고, 화면 입출력과 게임 규칙 계산을 분리한다.

## 2. 역할 및 작업 분담

| 담당자 | 역할 | 작업 내용 | 주요 파일 |
| --- | --- | --- | --- |
| 이유정 | Backend / Core Logic | 캐릭터 기본 능력치, HP/MP, 공격·회복, 직업별 스탯과 스킬 | `GameCharacter.java`, `Warrior.java`, `Mage.java`, `Hunter.java` |
| 이유정 | Backend / Core Logic | 초기 능력치 및 행동 판정 주사위, 스탯 보정 | `DiceSystem.java` |
| 이유정 | Backend / Core Logic | 몬스터 능력치·보상, 턴제 전투, 명중·치명타·피해·승패 판정 | `Monster.java`, `CombatSystem.java` |
| 하지민 | Frontend / CLI & Flow | 타이틀, 입력 검증, 캐릭터 생성 화면, 전체 실행 흐름 | `Main.java`, `TitleScene.java`, `InputHelper.java`, `CharacterCreateScene.java` |
| 하지민 | Frontend / CLI & Flow | 스토리 장면, 탐험, 전투 출력, 재료·조리 점수와 엔딩 | `StoryNode.java`, `GateIntroNode.java`, `ExplorationNode.java`, `FireRoomNode.java`, `SporeForestNode.java`, `CookingNode.java`, `GameState.java` |
| 공동 | 통합 | 백엔드 API와 프론트엔드 호출 연결, 기능 범위 조정, 코드 검토 및 발표 준비 | 프로젝트 전체 |

※ 역할은 기능 담당 기준이며, 협업 과정에서 서로의 파일을 일부 수정할 수 있다. 개인별 실제 커밋 기록은 GitHub에서 확인한다.

## 3. 작업 항목 및 진행 상태

| 단계 | 작업 | 구현 상태 |
| --- | --- | --- |
| 1 | 프로젝트 기획, 역할 분담 및 저장소 구축 | 완료 |
| 2 | 수업 `GameCharacter` 구조를 기반으로 능력치와 생성자, Getter/Setter 구현 | 완료 |
| 3 | 전사·마법사·사냥꾼 상속 및 전용 스킬 재정의 | 완료 |
| 4 | 초기 스탯 및 d20 행동 판정 구현 | 완료 |
| 5 | 몬스터와 턴제 전투, 공격·반격 및 승패 계산 구현 | 완료 |
| 6 | 입력 및 콘솔 UI, 스토리 노드, 재료 획득 및 조리 엔딩 구현 | 완료 |
| 7 | 상태이상 기능 제거 및 전투 구조 간소화, 프론트엔드 호출 연동 | 완료(최종 ZIP 기준) |
| 8 | 전체 소스 컴파일 및 주요 백엔드 기능 점검 | 확인 완료(아래 검증 범위 참조) |
| 9 | 실제 게임 시연, 최종 GitHub 반영 확인 및 발표·제출 | 최종 확인 필요 |

## 4. 기능 명세

### 4.1 캐릭터 및 직업

공통 캐릭터는 이름, 성별, HP, MP, STR, DEX, INT, LUK를 관리한다. `private` 필드와 Getter/Setter를 이용하며 HP와 MP는 0 이상, 각 최대치 이하로 유지한다. 직업 클래스는 `GameCharacter`를 상속한다.

| 직업 | 보너스 | 공격력 | 스킬 | MP 소모 | 스킬 피해 계산(치명타 전) |
| --- | --- | --- | --- | --- | --- |
| 전사 | STR +2 | STR +2 | 강타 | 5 | ATK × 2 - 대상 DEF |
| 마법사 | INT +2 | INT +2 | 화염구 | 8 | ATK + INT |
| 사냥꾼 | DEX +2 | DEX +1 | 관통 사격 | 4 | ATK + 5 - 대상 DEF / 2 |

일반 공격은 ATK - 대상 DEF를 기준으로 하며 최소 피해는 1이다. 실제 반환되는 피해는 대상이 잃은 HP만큼이다. 전사는 기본 방어력(DEX / 2)에 2를 추가한다.

### 4.2 주사위 판정

- 초기 STR, DEX, INT, LUK: 각 3d6(3~18), 직업 보너스는 객체 생성 시 추가한다. 최대 두 번 다시 굴릴 수 있다.
- 보정치: `Math.floorDiv(stat - 10, 2)`.
- 행동 판정: `d20 + 능력치 보정치 >= 목표치`이면 성공한다.
- 전투 명중: 공격자의 주 능력치(전사 STR, 마법사 INT, 사냥꾼 DEX, 몬스터 STR)에 따른 보정치를 더해 `6 + 대상 DEX 보정치`와 비교한다.

### 4.3 턴제 전투

1. 일반 공격(1) 또는 직업 스킬(2)을 입력받는다.
2. 선택과 MP를 검증한다. 잘못된 행동 또는 MP 부족은 턴을 소모하지 않는다.
3. 명중 여부를 계산한 뒤 피해와 치명타를 처리한다. 치명타 확률은 LUK를 기준으로 최대 30%이며 피해를 두 배로 적용하되 실제 HP 감소량을 반환한다. 스킬은 빗나가더라도 MP를 소모한다.
4. 몬스터가 생존하면 한 번 반격한다. 사망한 몬스터는 반격하지 않는다.
5. 플레이어 사망 시 패배, 몬스터 사망 시 승리, 양쪽 생존 시 다음 턴으로 넘어간다.

최종 스토리에서는 화염 멧돼지(HP 70, ATK 15, DEF 4), 독버섯 괴물(HP 65, ATK 14, DEF 4)이 등장한다. `Monster.create()`에 남아 있는 기존 4종 생성 기능은 현재 스토리 경로에서 직접 사용하지 않는다.

### 4.4 스토리 및 엔딩

`Main` → `TitleScene` → `CharacterCreateScene` → `GateIntroNode` → `FireRoomNode` → `SporeForestNode` → `CookingNode`.

- 문지기 장면: 회복, 조리 수첩 획득 시도, 공격 시도 등의 선택지를 처리한다.
- 화덕 방: 전투 승리 시 최상급 화염 등심 30점, 도망 성공 시 질긴 마른 고기 10점.
- 포자숲: 전투 승리 또는 분석 성공 시 황금 트러플 30점.
- 조리: d20 + LUK 보정치 + 수첩 보너스(획득 시 +3). 약한 불은 목표 10, 성공 +15점·실패 0점; 강한 불은 목표 15, 성공 +30점·실패 -15점.
- 총점 = 식재료 점수 + 조리 점수. 70점 이상 True Ending, 40~69점 Normal Ending, 39점 이하 Bad Ending. 탐험·전투 중 HP가 0이면 게임 오버.

## 5. 주요 API 및 클래스 간 인터페이스

| 클래스 | API | 역할 및 반환값 |
| --- | --- | --- |
| `GameCharacter` | `getHp()`, `getMp()`, `getMaxHp()`, `getMaxMp()` | 현재 및 최대 자원 조회 (`int`) |
| `GameCharacter` | `setHp(int)`, `setMp(int)`, `heal(int)` | 허용 범위 내에서 자원 변경 (`void`) |
| `GameCharacter` | `getPrimaryStat()`, `getAttack()`, `getDefense()` | 주 능력치·공격력·방어력 조회 (`int`) |
| `GameCharacter` | `attack(GameCharacter)`, `useSkill(GameCharacter)` | 일반 공격 또는 직업별 스킬, 실제 HP 감소량 (`int`) |
| `GameCharacter` | `isAlive()` | 생존 여부 (`boolean`) |
| `DiceSystem` | `rollInitialStats()` | STR, DEX, INT, LUK 순서의 배열 (`int[]`) |
| `DiceSystem` | `rollD20()`, `getModifier(int)`, `getCheckTotal(int, int)` | 주사위·보정치·합계 (`int`) |
| `DiceSystem` | `isSuccess(int, int)` | 목표치 이상 여부 (`boolean`) |
| `CombatSystem` | `playTurn(int)` | 선택값 1/2를 받아 한 턴의 결과 (`TurnResult`) |
| `TurnResult` | `isAccepted()`, `getMessage()` | 행동 승인 여부 및 거절 사유 |
| `TurnResult` | `getPlayerAction()`, `getMonsterAction()`, `getOutcome()` | 공격·반격 및 전투 결과 (반격이 없으면 `null`) |
| `ActionResult` | `isHit()`, `isCritical()`, `getDamage()` | 명중·치명타 여부 및 실제 피해량 |
| `CombatSystem` | `isFinished()`, `isVictory()` | 전투 종료·승리 여부 (`boolean`) |
| `StoryNode` | `play(GameCharacter)` | 장면 실행 후 다음 장면 (`StoryNode`, 종료 시 `null`) |
| `GameState` | `addIngredient(String, int)`, `addCookingScore(int)` | 재료 및 점수 누적 (`void`) |
| `GameState` | `getTotalScore()`, `getCookingModifier()` | 최종 점수 및 수첩 보정치 (`int`) |

`FireRoomNode`와 `SporeForestNode`는 사용자 선택을 `CombatSystem.playTurn(choice)`에 전달하고 반환된 `TurnResult`를 이용해 결과를 출력한다. 각 장면은 동일한 `GameState` 객체를 전달받아 재료와 점수를 유지한다. 여기서 인터페이스는 클래스 간 호출 규약(API)을 뜻하며, Java의 `interface` 키워드를 사용했다는 의미는 아니다.

## 6. 수업 개념 적용 및 변경 사항

- 상속: `Warrior`, `Mage`, `Hunter`, `Monster` → `GameCharacter`; 탐험 노드는 `ExplorationNode` → `StoryNode` 구조를 활용한다.
- 오버라이딩 및 다형성: 동일한 `GameCharacter` 타입의 `useSkill()` 호출에 직업별 공격 공식이 실행된다.
- 캡슐화: 능력치 및 HP/MP를 private 필드와 공개 메서드로 관리한다.
- 추상 클래스: `StoryNode`의 공통 메서드를 구체적인 장면 클래스가 구현한다.
- 범위 조정: 출혈, 중독, 화상 등의 `StatusEffect`를 제거했다. 랜덤 이벤트 풀 중심의 초기 기획 대신 두 개의 탐험 장면과 조리 엔딩에 집중했다. 별도 GUI나 복잡한 장비 시스템은 구현 범위에 포함하지 않는다.

## 7. 실행 및 검증

JDK 설치 후 소스 파일이 들어 있는 폴더에서 실행한다.

```bash
javac -encoding UTF-8 *.java
java Main
```

Eclipse에서는 모든 Java 파일을 프로젝트의 `src` 폴더에 넣고 `Main.java`를 Java Application으로 실행한다.

최종 전달 ZIP을 기준으로 확인한 항목:

| 점검 항목 | 확인 결과 |
| --- | --- |
| Java 소스 전체 컴파일(JDK 21) | 성공 |
| `Main` 타이틀 실행 및 종료 메뉴 | 정상 종료 |
| 초기 스탯 범위 및 보정치, 목표치 판정 | 통과 |
| 세 직업의 스킬 피해 및 MP 소모 | 통과 |
| 몬스터 사망 후 반격 생략 | 통과 |
| MP 부족 시 턴 유지, 몬스터 반격 및 다음 턴 진행 | 통과 |
| 재료·조리 점수 및 수첩 보너스 | 통과 |
| 전체 플레이 시연 및 GitHub 최종 버전 일치 여부 | 제출 전 팀에서 확인 |

## 8. 버전 관리 및 최종 제출

기능별 변경 사항을 GitHub에 커밋하고, 팀원과 최종 소스를 공유한다. 실제 작성자 및 커밋 날짜는 저장소의 Commits 기록을 기준으로 확인한다.

최종 산출물: 프로젝트 제안서(README.md 등), 작업 명세서(본 파일), Java 소스 코드, 최종 발표 자료. LearnUS 제출 기한과 파일 형식은 해당 과목 공지 및 제출함을 기준으로 확인한다.
