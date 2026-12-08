// Act 2-2. 속삭이는 포자숲.
// 독버섯 괴물과의 전투 및 은신 채집을 담당한다.
public class SporeForestNode extends ExplorationNode
{
    private static final int SNEAK_TARGET = 12;
    private static final int SPORE_DAMAGE = 15;

    public SporeForestNode(InputHelper input, GameState gameState)
    {
        super("ACT 2-2. 속삭이는 포자숲", input, gameState);
    }

    @Override
    public StoryNode play(GameCharacter player)
    {
        printStory(player);
        int choice = input.readInt("  > 선택: ", 1, 2);
        if (choice == 1)
        {
            pause(500);
            return startCombat(player);
        }
        return attemptSneak(player);
    }

    @Override
    public void printStory(GameCharacter player)
    {
        System.out.println();
        System.out.println("---------------- [ " + title + " ] ----------------");
        System.out.println("  보랏빛 안개가 자욱한 숲에서 이상한 속삭임이 들려온다.");
        System.out.println("  거대한 독버섯 괴물이 잠든 발치에서 황금빛 트러플이 빛난다.");
        pause(400);
        System.out.println();
        printExplorationStatus(player);
        System.out.println();
        System.out.println("  1. 독버섯 괴물과 전투한다.");
        System.out.println("  2. 포자의 흐름을 분석해 괴물 몰래 황금 트러플을 훔친다.");
    }

    @Override
    public StoryNode handleChoice(GameCharacter player, int choice)
    {
        if (choice == 1) return startCombat(player);
        if (choice == 2) return attemptSneak(player);
        return this;
    }

    private StoryNode attemptSneak(GameCharacter player)
    {
        int dice = DiceSystem.rollD20();
        int modifier = DiceSystem.getModifier(player.getInt());
        int total = dice + modifier;
        pause(500);
        System.out.printf("%n  [포자 분석 판정] d20(%d) + INT 보정(%+d) = %d / 목표 %d%n",
                dice, modifier, total, SNEAK_TARGET);
        pause(700);

        if (DiceSystem.isSuccess(total, SNEAK_TARGET))
        {
            System.out.println("  포자의 흐름을 읽고 안전한 순간에 트러플을 뽑아냈다.");
            obtainIngredient("황금 트러플", 30);
            pause(800);
            return nextScene();
        }
        System.out.println("  트러플을 건드리는 순간, 주변의 포자가 터져 나왔다!");
        int damage = player.takeDamage(SPORE_DAMAGE);
        System.out.printf("  [포자 피해] %d의 피해를 입었다. 현재 HP: %d/%d%n",
                damage, player.getHp(), player.getMaxHp());
        pause(800);

        if (!player.isAlive())
        {
            return gameOver(player, "  보랏빛 포자 속에서 의식이 점점 흐려진다...");
        }

        System.out.println("  독버섯 괴물이 깨어났다. 이제 싸울 수밖에 없다.");
        pause(700);
        return startCombat(player);
    }

    private StoryNode startCombat(GameCharacter player)
    {
        // 몬스터의 HP, ATK, DEF, DEX, LUK, 식재료 이름을 지정한다.
        Monster monster = new Monster(
                "독버섯 괴물", 65, 14, 4, 9, 10, "황금 트러플");
        CombatSystem combat = new CombatSystem(player, monster);
        while (!combat.isFinished())
        {
            System.out.println();
            System.out.printf("  [전투] %s HP %d/%d | %s HP %d/%d%n",
                    player.getName(), player.getHp(), player.getMaxHp(),
                    monster.getName(), monster.getHp(), monster.getMaxHp());
            System.out.printf("  MP %d/%d%n", player.getMp(), player.getMaxMp());
            pause(250);
            System.out.println("  1. 일반 공격");
            System.out.println("  2. " + player.getSkillName() + " (MP " + player.getSkillMpCost() + ")");
            int choice = input.readInt("  > 행동: ", 1, 2);
            pause(350);
            // 한 턴의 계산은 백엔드에 맡기고, 결과만 출력한다.
            CombatSystem.TurnResult result = combat.playTurn(choice);

            if (!result.isAccepted())
            {
                System.out.println("  [!] " + result.getMessage());
                continue;
            }
            CombatSystem.ActionResult action = result.getPlayerAction();
            if (action != null)
            {
                System.out.printf("  %s: %s, 피해 %d%s%n",
                        action.getActionName(),
                        action.isHit() ? "명중" : "빗나감",
                        action.getDamage(), action.isCritical() ? " [치명타]" : "");
            }
            CombatSystem.ActionResult counter = result.getMonsterAction();
            if (counter != null)
            {
                System.out.printf("  독버섯 괴물의 반격: %s, 피해 %d%s%n",
                        counter.isHit() ? "명중" : "빗나감",
                        counter.getDamage(), counter.isCritical() ? " [치명타]" : "");
            }
            pause(700);
        }
        if (combat.isVictory())
        {
            System.out.println("  독버섯 괴물을 쓰러뜨렸다!");
            obtainIngredient("황금 트러플", 30);
            pause(900);
            return nextScene();
        }

        return gameOver(player, "  보랏빛 포자 속에서 의식이 점점 흐려진다...");
    }

    private StoryNode nextScene()
    {
        System.out.println("  두 번째 식재료를 챙겨 최후의 조리 장소로 향한다.");
        return new CookingNode(input, gameState);
    }
}
