// Act 3. 최후의 조리.
// 획득한 식재료와 조리 판정으로 최종 점수를 결정한다.
public class CookingNode extends StoryNode
{
    private final GameState gameState;

    public CookingNode(InputHelper input, GameState gameState)
    {
        super("ACT 3. 최후의 조리", input);
        if (gameState == null) throw new IllegalArgumentException("gameState must not be null");
        this.gameState = gameState;
    }

    @Override
    public StoryNode play(GameCharacter player)
    {
        printStory(player);
        int choice = input.readInt("  > 조리 방식: ", 1, 2);
        pause(500);
        int target = choice == 1 ? 10 : 15;
        int successScore = choice == 1 ? 15 : 30;
        int failureScore = choice == 1 ? 0 : -15;

        int dice = DiceSystem.rollD20();
        int lukModifier = DiceSystem.getModifier(player.getLuk());
        int recipeModifier = gameState.getCookingModifier();
        int total = dice + lukModifier + recipeModifier;
        boolean success = DiceSystem.isSuccess(total, target);

        System.out.printf("%n  [조리 판정] d20(%d) + LUK 보정(%+d) + 수첩(%+d) = %d / 목표 %d%n",
                dice, lukModifier, recipeModifier, total, target);

        pause(400);
        pause(700);
        int score = success ? successScore : failureScore;
        gameState.addCookingScore(score);
        System.out.println(success ? "  요리가 성공적으로 완성되었다!" : "  조리가 아쉽게 실패했다.");
        System.out.printf("  [조리 점수] %+d점%n", score);
        pause(900);

        printEnding();
        return null;
    }

    @Override
    public void printStory(GameCharacter player)
    {
        System.out.println();
        System.out.println("---------------- [ " + title + " ] ----------------");
        System.out.println("  두 가지 식재료를 챙겨 문지기 앞의 가마솥으로 돌아왔다.");
        System.out.println("  문지기는 말없이 당신의 손끝과 냄비 안을 내려다본다.");
        pause(500);
        System.out.println();
        for (String ingredient : gameState.getIngredients()) {
            System.out.println("  - " + ingredient);
        }
        System.out.println("  현재 식재료 점수: " + gameState.getFoodScore() + "점");
        System.out.println("  1. 약한 불로 천천히 끓인다 (목표 10, 성공 +15점)");
        System.out.println("  2. 강한 불로 풍미를 끌어올린다 (목표 15, 성공 +30점 / 실패 -15점)");
    }

    @Override
    public StoryNode handleChoice(GameCharacter player, int choice)
    {
        return play(player);
    }

    private void printEnding()
    {
        int score = gameState.getTotalScore();
        System.out.println();
        System.out.println("---------------- [ ACT 4. 문지기의 시식 ] ----------------");
        System.out.println("  문지기가 완성된 요리를 천천히 한 입 삼킨다.");
        pause(700);
        System.out.printf("  [최종 점수] 식재료 %d점 + 조리 %d점 = 총 %d점%n",
                gameState.getFoodScore(), gameState.getCookingScore(), score);
        System.out.println();

        if (score >= 70)
        {
            System.out.println("  [TRUE ENDING - 완벽한 공물]");
            System.out.println("  문지기의 돌 같은 얼굴에 희미한 미소가 번진다.");
            System.out.println("  거구가 길을 비키자 철문이 활짝 열린다.");
        }
        else if (score >= 40)
        {
            System.out.println("  [NORMAL ENDING - 허락된 통행]");
            System.out.println("  문지기가 조용히 고개를 끄덕인다.");
            System.out.println("  철문이 반쯤 열리고, 당신은 그 틈으로 빠져나간다.");
        }
        else
        {
            System.out.println("  [BAD ENDING - 채워지지 않은 허기]");
            System.out.println("  문지기의 움직임이 멈춘다. \"...모자라다.\"");
            System.out.println("  그릇이 산산조각 나고 거구가 천천히 일어선다.");
        }
    }
}
