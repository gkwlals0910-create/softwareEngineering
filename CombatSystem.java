import java.util.Random;

// 한 번의 전투를 관리한다. 입력과 출력은 스토리 노드에서 담당한다.
// attack()과 직업별로 재정의한 useSkill()을 호출한다.
public class CombatSystem
{
    public enum Action { ATTACK, SKILL }
    // 진행 중, 승리, 패배의 세 가지 전투 상태를 구분한다.
    public enum Outcome { ONGOING, VICTORY, DEFEAT }

    private final GameCharacter player;
    private final Monster monster;
    private final Random testRandom;
    private int turnNumber = 1;
    private Outcome outcome = Outcome.ONGOING;

    public CombatSystem(GameCharacter player, Monster monster)
    {
        this(player, monster, null);
    }

    // 테스트에서만 난수 결과를 고정할 수 있도록 만든 생성자.
    CombatSystem(GameCharacter player, Monster monster, Random testRandom)
    {
        if (player == null || monster == null || player == monster)
        {
            throw new IllegalArgumentException("Invalid combatants");
        }
        this.player = player;
        this.monster = monster;
        this.testRandom = testRandom;
        updateOutcome();
    }

    public GameCharacter getPlayer() { return player; }
    public Monster getMonster() { return monster; }
    // 전투 진행 중에는 다음 실행할 턴 번호를 반환한다.
    public int getTurnNumber() { return turnNumber; }
    public Outcome getOutcome() { return outcome; }
    public boolean isFinished() { return outcome != Outcome.ONGOING; }
    public boolean isVictory() { return outcome == Outcome.VICTORY; }

    // 승리 후에만 보상 이름을 반환한다. 인벤토리 추가는 호출 측에서 한 번만 수행한다.
    public String getRewardIngredient()
    {
        return isVictory() ? monster.getIngredient() : "";
    }

    private int roll(int sides)
    {
        return testRandom == null ? DiceSystem.roll(sides) : testRandom.nextInt(sides) + 1;
    }

    private void updateOutcome()
    {
        if (outcome != Outcome.ONGOING) { return; }
        if (!player.isAlive()) { outcome = Outcome.DEFEAT; }
        else if (!monster.isAlive()) { outcome = Outcome.VICTORY; }
    }

    // 숫자 선택지와 연결할 때 사용: 1 일반 공격, 2 직업 스킬.
    public TurnResult playTurn(int choice)
    {
        if (choice == 1) { return playTurn(Action.ATTACK); }
        if (choice == 2) { return playTurn(Action.SKILL); }
        return playTurn((Action) null);
    }

    // 플레이어 행동 한 번 + 생존한 몬스터의 반격 한 번이 한 턴이다.
    // 검증에 실패한 행동은 반환값으로 거절 사유를 전달하며 턴을 소비하지 않는다.
    public TurnResult playTurn(Action action)
    {
        updateOutcome();
        if (isFinished()) { return rejected("이미 종료된 전투입니다."); }
        if (action == null) { return rejected("잘못된 전투 선택입니다."); }
        if (action == Action.SKILL)
        {
            if ("없음".equals(player.getSkillName())) { return rejected("사용할 스킬이 없습니다."); }
            if (player.getMp() < player.getSkillMpCost()) { return rejected("MP가 부족합니다."); }
        }

        int currentTurn = turnNumber;
        // 플레이어가 먼저 공격하고, 몬스터가 살아 있을 때만 반격한다.
        ActionResult playerAction = resolveAction(player, monster, action);
        updateOutcome();
        ActionResult monsterAction = null;
        if (!isFinished())
        {
            monsterAction = resolveAction(monster, player, Action.ATTACK);
            updateOutcome();
        }

        TurnResult result = new TurnResult(currentTurn, true, "", playerAction,
            monsterAction, this);
        if (!isFinished()) { turnNumber++; }
        return result;
    }

    private TurnResult rejected(String message)
    {
        // 잘못된 선택은 HP, MP, 턴 번호를 바꾸지 않는다.
        return new TurnResult(turnNumber, false, message, null, null, this);
    }

    private ActionResult resolveAction(GameCharacter attacker, GameCharacter target,
                                       Action action)
    {
        int dice = roll(20);
        // 공격자의 주 능력치(전사 STR, 마법사 INT, 사냥꾼 DEX)를 명중 보정에 사용한다.
        int modifier = DiceSystem.getModifier(attacker.getPrimaryStat());
        // 대상의 DEX 보정치가 높을수록 명중에 필요한 목표치가 높아진다.
        int difficulty = 6 + DiceSystem.getModifier(target.getDex());
        int total = DiceSystem.getCheckTotal(dice, modifier);
        boolean hit = DiceSystem.isSuccess(total, difficulty);
        String actionName = action == Action.SKILL ? attacker.getSkillName() : "일반 공격";
        int beforeMp = attacker.getMp();
        int damage = 0;
        boolean critical = false;

        if (hit)
        {
            // 실제 HP/MP 변경은 GameCharacter와 직업 클래스에 맡긴다.
            damage = action == Action.SKILL ? attacker.useSkill(target) : attacker.attack(target);
            // LUK 수치만큼의 확률(최대 30%)로 피해량 2배. 실제 감소 HP를 반환한다.
            critical = damage > 0 && roll(100) <= Math.min(30, attacker.getLuk());
            if (critical && target.isAlive()) { damage += target.takeDamage(damage); }

        }
        else if (action == Action.SKILL)
        {
            // 시도한 스킬은 빗나가더라도 MP를 소비한다.
            attacker.setMp(beforeMp - attacker.getSkillMpCost());
        }

        return new ActionResult(actionName, dice, modifier, total, difficulty, hit,
            critical, damage, beforeMp - attacker.getMp());
    }

    // 개별 행동의 결과: UI가 주사위 로그, 명중, 치명타, 피해량을 출력할 수 있다.
    public static final class ActionResult
    {
        private final String actionName;
        private final int dice, modifier, total, difficulty, damage, mpSpent;
        private final boolean hit, critical;

        private ActionResult(String actionName, int dice, int modifier, int total,
                             int difficulty, boolean hit, boolean critical, int damage,
                             int mpSpent)
        {
            this.actionName = actionName;
            this.dice = dice;
            this.modifier = modifier;
            this.total = total;
            this.difficulty = difficulty;
            this.hit = hit;
            this.critical = critical;
            this.damage = damage;
            this.mpSpent = mpSpent;
        }

        public String getActionName() { return actionName; }
        public int getDice() { return dice; }
        public int getModifier() { return modifier; }
        public int getTotal() { return total; }
        public int getDifficulty() { return difficulty; }
        public boolean isHit() { return hit; }
        public boolean isCritical() { return critical; }
        public int getDamage() { return damage; }
        public int getMpSpent() { return mpSpent; }
    }

    // 한 턴의 결과. 몬스터가 쓰러져 반격하지 않으면 monsterAction은 null이다.
    // HP/MP는 턴 종료 시점의 값으로 저장한다.
    public static final class TurnResult
    {
        private final int turnNumber;
        private final int playerHp, playerMp, monsterHp;
        private final boolean accepted;
        private final String message;
        private final ActionResult playerAction, monsterAction;
        private final Outcome outcome;

        private TurnResult(int turnNumber, boolean accepted, String message,
                           ActionResult playerAction, ActionResult monsterAction,
                           CombatSystem combat)
        {
            this.turnNumber = turnNumber;
            this.accepted = accepted;
            this.message = message;
            this.playerAction = playerAction;
            this.monsterAction = monsterAction;
            playerHp = combat.player.getHp();
            playerMp = combat.player.getMp();
            monsterHp = combat.monster.getHp();
            outcome = combat.outcome;
        }

        public int getTurnNumber() { return turnNumber; }
        public boolean isAccepted() { return accepted; }
        public String getMessage() { return message; }
        public ActionResult getPlayerAction() { return playerAction; }
        public ActionResult getMonsterAction() { return monsterAction; }
        public int getPlayerHp() { return playerHp; }
        public int getPlayerMp() { return playerMp; }
        public int getMonsterHp() { return monsterHp; }
        public Outcome getOutcome() { return outcome; }
    }
}
