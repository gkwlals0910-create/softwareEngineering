// 캐릭터 생성(직업 -> 이름 -> 성별 -> 주사위 스탯)을 맡는 Scene 클래스, 프롤로그까지 담당
public class CharacterCreateScene {

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN  = "\u001B[32m";
    private static final String GRAY   = "\u001B[90m";

    private final InputHelper input;

    public CharacterCreateScene(InputHelper input) {
        this.input = input;
    }

    public GameCharacter start() {
        // 1. 프롤로그 3줄 출력
        printPrologue();

        // 2. 직업 선택 (번호로 반환)
        int jobChoice = selectJob();

        // 3. 이름 입력
        String name = input.readNonEmptyString("  > 모험가의 이름을 입력하세요: ");

        // 4. 성별 선택
        String gender = selectGender();

        // 5. 백엔드 DiceSystem을 호출해 초기 스탯(STR, DEX, INT, LUK) 결정
        int[] stats = rollStats();
        int str = stats[0];
        int dex = stats[1];
        int intelligence = stats[2];
        int luk = stats[3];

        // 6. 선택한 직업에 맞는 하위 클래스 객체 생성
        GameCharacter character = createJobInstance(jobChoice, name, gender, str, dex, intelligence, luk);

        // 7. 생성 완료 안내 (직업 보너스가 반영된 최종 스탯은 character의 getter로 확인)
        System.out.println();
        System.out.println(GREEN + BOLD + "  ★ 캐릭터 생성이 완료되었습니다!" + RESET);
        System.out.printf("  [%s] %s (%s) | HP %d/%d | MP %d/%d%n",
                character.getJob(), character.getName(), character.getGender(),
                character.getHp(), character.getMaxHp(),
                character.getMp(), character.getMaxMp());
        System.out.printf("  최종 스탯 : STR %d | DEX %d | INT %d | LUK %d%n%n",
                character.getStr(), character.getDex(), character.getInt(), character.getLuk());

        return character;
    }

    // [1단계] 프롤로그 3줄 출력
    private void printPrologue() {
        System.out.println(GRAY + "────────────────────── [ PROLOGUE ] ──────────────────────" + RESET);
        System.out.println("  지도에도 없는 이름 없는 던전, 들어간 자 중 돌아온 이는 없다.");
        System.out.println("  몇 달 전 정찰을 떠났던 선배 역시 이곳에서 소식이 끊겼다.");
        System.out.println(YELLOW + "  남겨진 단서를 쫓아, 당신은 어둠 속으로 발을 들인다." + RESET);
        System.out.println(GRAY + "──────────────────────────────────────────────────────────" + RESET);
        System.out.println();
    }

    // [2단계] 직업 선택
    private int selectJob() {
        System.out.println(CYAN + BOLD + "  [1/3] 직업을 선택하세요." + RESET);
        // TODO : 추후 직업별 스킬 및 보너스 기능이 확정되면 설명 추가 예정
        System.out.println("  1. 전사   (추후 설명 추가 예정)");
        System.out.println("  2. 마법사 (추후 설명 추가 예정)");
        System.out.println("  3. 사냥꾼 (추후 설명 추가 예정)");

        int choice = input.readInt("  > 선택 (1~3): ", 1, 3);
        System.out.println();
        return choice;
    }

    // [3단계] 성별 선택
    private String selectGender() {
        System.out.println();
        System.out.println(CYAN + BOLD + "  [2/3] 성별을 선택하세요." + RESET);
        System.out.println("  1. 남   2. 여");

        int choice = input.readInt("  > 선택 (1~2): ", 1, 2);
        System.out.println();

        return (choice == 1) ? "남" : "여";
    }

    // [4단계] 백엔드 DiceSystem으로 초기 스탯 굴리기 (굴림 연출 + 순차 공개, 재굴림 2회)
    private int[] rollStats() {
        System.out.println(CYAN + BOLD + "  [3/3] 운명의 주사위를 굴려 초기 스탯을 결정합니다." + RESET);
        int rerollLeft = 2;

        while (true) {
            // 1. 굴러가는 연출
            System.out.println();
            System.out.print("  🎲 주사위가 굴러가는 중");
            for (int i = 0; i < 3; i++) {
                sleep(250);
                System.out.print(".");
            }
            System.out.println("\n");

            // 2. 백엔드 DiceSystem 호출 (배열 순서: STR, DEX, INT, LUK)
            int[] stats = DiceSystem.rollInitialStats();
            String[] labels = { "STR (힘)  ", "DEX (민첩)", "INT (지능)", "LUK (행운)" };

            // 3. 스탯 순차 공개 (15 이상 높은 수치는 ★ 강조)
            System.out.println("  🎲 주사위 결과 (직업 보너스 적용 전):");
            for (int i = 0; i < stats.length; i++) {
                sleep(300);
                String highlight = (stats[i] >= 15) ? (GREEN + BOLD + " ★" + RESET) : "";
                System.out.printf("     %s : %s%2d%s%s%n", labels[i], YELLOW + BOLD, stats[i], RESET, highlight);
            }
            System.out.println();

            // 4. 재굴림 기회 소진 시 자동 확정
            if (rerollLeft == 0) {
                System.out.println(GRAY + "  (남은 재굴림 횟수가 없어 현재 스탯으로 확정됩니다.)" + RESET);
                return stats;
            }

            // 5. 확정 또는 다시 굴리기 선택
            System.out.printf("  1. 이 스탯으로 확정   2. 다시 굴리기 (남은 횟수: %d회)%n", rerollLeft);
            int choice = input.readInt("  > 선택 (1~2): ", 1, 2);

            if (choice == 1) {
                return stats;
            }
            rerollLeft--;
        }
    }

    // 선택한 번호에 따라 GameCharacter의 하위 클래스 인스턴스 생성
    private GameCharacter createJobInstance(int jobChoice, String name, String gender,
                                            int str, int dex, int intelligence, int luk) {
        switch (jobChoice) {
            case 1: return new Warrior(name, gender, str, dex, intelligence, luk);
            case 2: return new Mage(name, gender, str, dex, intelligence, luk);
            case 3: return new Hunter(name, gender, str, dex, intelligence, luk);
            default: throw new IllegalArgumentException("잘못된 직업 번호입니다.");
        }
    }

    // 연출용 딜레이 명령어 Thread
    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
