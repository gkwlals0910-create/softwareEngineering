// Act 2-1. 잿빛 화덕의 방.
// 탐험 선택, 민첩 기반 도망 판정, 화염 멧돼지 전투를 담당한다.
public class FireRoomNode extends ExplorationNode
{
    private static final int ESCAPE_TARGET = 12;
    private static final int ESCAPE_FAILURE_DAMAGE = 15;

    public FireRoomNode(InputHelper input, GameState gameState)
    {
        super("ACT 2-1. 잿빛 화덕의 방", input, gameState);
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
        return attemptEscape(player);
    }

    @Override
    public void printStory(GameCharacter player)
    {
        System.out.println();
        System.out.println("---------------- [ " + title + " ] ----------------");
        System.out.println("  숨이 턱 막히는 열기가 방 안을 가득 채우고 있다.");
        System.out.println("  바닥에는 그을린 선배의 망토 조각이 떨어져 있다.");
        System.out.println("  화덕 중앙에서 불타는 갈기를 세운 화염 멧돼지가 씩씩거린다.");
        pause(400);
        System.out.println();
        printExplorationStatus(player);
        System.out.println();
        System.out.println("  1. 정면으로 맞서 화염 멧돼지를 쓰러뜨린다.");
        System.out.println("  2. 멧돼지를 자극하지 않고 마른 고기만 챙겨 도망친다.");
    }

    @Override
    public StoryNode handleChoice(GameCharacter player, int choice)
    {
        if (choice == 1) return startCombat(player);
        if (choice == 2) return attemptEscape(player);
        return this;
    }

    private StoryNode attemptEscape(GameCharacter player)
    {
        int dice = DiceSystem.rollD20();
        int modifier = DiceSystem.getModifier(player.getDex());
        int total = dice + modifier;
        pause(500);
        System.out.printf("%n  [도망 판정] d20(%d) + DEX 보정(%+d) = %d / 목표 %d%n",
                dice, modifier, total, ESCAPE_TARGET);
        pause(700);

        if (DiceSystem.isSuccess(total, ESCAPE_TARGET))
        {
            System.out.println("  당신은 잿더미 사이를 빠져나오는 데 성공했다.");
            obtainIngredient("질긴 마른 고기", 10);
            pause(800);
            return nextScene(player);
        }
        System.out.println("  도망치려는 순간, 화염 멧돼지가 몸을 부딪쳐 왔다!");
        int damage = player.takeDamage(ESCAPE_FAILURE_DAMAGE);
        System.out.printf("  [피해] %d의 피해를 입었다. 현재 HP: %d/%d%n",
                damage, player.getHp(), player.getMaxHp());
        pause(800);

        if (!player.isAlive())
        {
            return gameOver(player, "  화염과 충격에 시야가 흐려진다...");
        }

        System.out.println("  결국 무기를 들어 화염 멧돼지와 맞서 싸운다.");
        pause(700);
        return startCombat(player);
    }

    private StoryNode startCombat(GameCharacter player)
    {
        // 몬스터의 HP, ATK, DEF, DEX, LUK, 식재료 이름을 지정한다.
        Monster monster = new Monster(
                "화염 멧돼지", 55, 13, 4, 10, 8, "최상급 화염 등심");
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
                System.out.printf("  화염 멧돼지의 반격: %s, 피해 %d%s%n",
                        counter.isHit() ? "명중" : "빗나감",
                        counter.getDamage(), counter.isCritical() ? " [치명타]" : "");
            }
            pause(700);
        }
        if (combat.isVictory())
        {
            System.out.println("  화염 멧돼지를 쓰러뜨렸다!");
            obtainIngredient("최상급 화염 등심", 30);
            pause(900);
            return nextScene(player);
        }

        return gameOver(player, "  화염과 충격에 시야가 흐려진다...");
    }

    private StoryNode nextScene(GameCharacter player)
    {
        System.out.println("  다음 탐험 구역으로 이동한다.");
        return new SporeForestNode(input, gameState);
    }
}
