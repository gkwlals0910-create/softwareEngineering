public class GateIntroNode extends StoryNode {

    // 기존 프롤로그와 동일한 ANSI 컬러 상수 (공용 상수 클래스가 있다면 교체)
    private static final String RESET  = "\u001B[0m";
    private static final String GRAY   = "\u001B[90m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String GREEN  = "\u001B[32m";
    private final GameState gameState;

    public GateIntroNode(InputHelper input) {
        this(input, new GameState());
    }

    public GateIntroNode(InputHelper input, GameState gameState) {
        super("ACT 1. 탐식의 문 앞", input);
        this.gameState = gameState;
    }

    @Override
    public StoryNode play(GameCharacter player) {
        printStory(player);
        // InputHelper의 실제 정수 입력 메서드명에 맞게 수정 
        int choice = input.readInt("  선택 >> ", 1, 3);
        return handleChoice(player, choice);
    }

    @Override
    public void printStory(GameCharacter player) {
        System.out.println();
        System.out.println(GRAY + "------------------- [ " + title + " ] -------------------" + RESET);
        System.out.println(RED + "  쾅!" + RESET);
        pause(450);
        System.out.println("  던전 안으로 발을 들이자마자, 등 뒤의 입구 문이 저절로 굳게 닫혔다.");
        System.out.println("  아무리 밀어보아도 꿈쩍하지 않는다. 이제 돌아갈 길은 없다.");
        pause(350);
        System.out.println();
        System.out.println("  어둠 너머 정면에는 또 다른 육중한 철문이 가로막고 있다.");
        System.out.println("  그 앞, 이끼 낀 석상처럼 미동도 없는 거구가 문을 등지고 앉아 있다.");
        pause(350);
        System.out.println();
        System.out.println("  바로 옆 벽에 기대어 있는 백골이 눈에 들어온다.");
        System.out.println("  눈에 익은 익숙한 무기, 선배의 것이다.. 백골의 손아귀에는 구겨진 메모가 쥐어져 있다.");
        pause(350);
        System.out.println();
        System.out.println(GRAY + "  [남겨진 메모]" + RESET);
        System.out.println(YELLOW + "  \"문이 한 번 닫히면 나갈 수 없다. 정면돌파를 시도했지만 내 무기로는 흠집조차 내지 못했다.");
        System.out.println("   그나마 알아낸 건 발치의 빈 그릇을 채워야 문이 열린다는 것뿐.");
        System.out.println("   (이후 글씨는 검게 말라붙은 자국에 번져 읽을 수 없다.)\"" + RESET);
        System.out.println();
        System.out.println("  메모에서 눈을 떼고 고개를 들자,");
        System.out.println("  돌이 갈리는 듯한 낮은 울림과 함께 석상의 눈꺼풀이 천천히 열린다.");
        System.out.println("  거대한 시선이 당신과 발치의 빈 그릇을 번갈아 내려다본다.");
        System.out.println();
        System.out.println(YELLOW + "  탐식의 문지기: \"...채워라.\"" + RESET);
        pause(500);
        System.out.println("  문지기의 발치에 선배의 것으로 보이는 가방이 보인다.");
        System.out.println(GRAY + "----------------------------------------------------------" + RESET);
        System.out.println("  1. 문지기를 자극하지 않고, 조용히 식재료를 찾으러 발길을 돌린다.");
        System.out.println("  2. 문지기 발치에 떨어진 배낭을 몰래 챙겨본다.");
        System.out.println("  3. 문지기를 공격한다.");
        System.out.println(GRAY + "----------------------------------------------------------" + RESET);
    }

    @Override
    public StoryNode handleChoice(GameCharacter player, int choice) {
        System.out.println();
        pause(450);

        if (choice == 1) {
            System.out.println("  당신은 숨을 죽인 채 천천히 뒤로 물러섰다.");
            System.out.println("  문지기는 아무런 반응 없이 다시 눈을 감는다.");
            System.out.println(GREEN + "  [마음을 가다듬고 여정을 준비했다. 체력이 소량 회복되었다.]" + RESET);
            player.heal(10);
            pause(650);

        } 
        else if (choice == 2) {
            System.out.println("  문지기의 시선을 피해, 발치에 놓인 낡은 배낭으로 조심스레 손을 뻗었다...");
            pause(700);
            int roll = DiceSystem.rollD20();
            int dexModifier = DiceSystem.getModifier(player.getDex());
            int total = DiceSystem.getCheckTotal(roll, dexModifier);
            System.out.println(GRAY + "  [민첩 판정: d20(" + roll + ") + DEX 보정(" +
                    String.format("%+d", dexModifier) + ") = " + total + " / 기준: 12]" + RESET);
            pause(700);

            if (total >= 12) {
                System.out.println("  들키지 않고 배낭을 끌어오는 데 성공했다!");
                System.out.println("  안에는 던전 식재료의 특성을 정리해 둔 낡은 수첩이 들어 있었다.");
                System.out.println(GREEN + "  [선배의 조리 수첩 획득! 최종 요리 판정에 보너스를 얻는다.]" + RESET);
                System.out.println(GRAY + "  [수첩의 조리법이 이후 장면에 기록됩니다.]" + RESET);
                gameState.obtainRecipeBook();
                pause(800);
            } 
            else {
                System.out.println("  배낭을 잡는 순간, 돌이 긁히는 굉음과 함께 거대한 팔이 휘둘러졌다.");
                System.out.println(RED + "  [묵직한 충격과 함께 벽으로 내동댕이쳐졌다. 체력이 감소했다.]" + RESET);
                System.out.println("  문지기는 다시 석상처럼 굳어 버렸다. 빈손으로 물러날 수밖에 없다.");
                player.takeDamage(15);
                pause(800);
            }

        }
        else if (choice == 3) {
            System.out.println("  당신은 무기를 고쳐 쥐고 문지기를 향해 힘껏 달려들었다!");
            System.out.println("  하지만 날아든 일격은 거대한 돌벽을 치는 듯한 둔탁한 소리만 낼 뿐, 흠집조차 나지 않는다.");
            System.out.println("  이윽고 문지기가 귀찮다는 듯 손등을 한 번 휘둘렀다.");
            System.out.println(RED + "  [압도적인 힘에 날아가 벽에 강하게 부딪혔다! 체력이 크게 감소했다.]" + RESET);
            System.out.println("  선배의 메모가 맞았다. 정면 승부는 불가능하다. 결국 식재료를 찾아 발길을 돌린다.");
            player.takeDamage(30);
            pause(800);

        } 
        else {
            System.out.println(RED + "  잘못된 입력입니다. 1~3 중에서 선택해주세요." + RESET);
            return play(player);
        }

        if (!player.isAlive()) {
            return gameOver(player, "  문지기의 일격에 시야가 흐려진다...");
        }
        pause(700);
        return new FireRoomNode(input, gameState);
    }
}
