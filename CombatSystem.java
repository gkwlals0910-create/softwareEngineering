import java.util.Random;

// 한 번의 전투를 관리한다. 입력과 출력은 팀원의 CombatScene에서 담당한다.
// 기존 attack(), useSkill()은 그대로 사용하므로 직접 호출 시의 동작도 유지된다.
public class CombatSystem
{
    public enum Action { ATTACK, SKILL }
    public enum Outcome { ONGOING, VICTORY, DEFEAT }

    private final GameCharacter player;
    private final Monster monster;
    private final Random testRandom;
    private final EffectState playerEffect = new EffectState();
    private final EffectState monsterEffect = new EffectState();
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
    public StatusEffect getPlayerStatus() { return playerEffect.effect; }
    public StatusEffect getMonsterStatus() { return monsterEffect.effect; }
    public int getPlayerStatusTurns() { return playerEffect.remaining; }
    public int getMonsterStatusTurns() { return monsterEffect.remaining; }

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
        int playerStatusDamage = playerEffect.tick(player);
        int monsterStatusDamage = 0;
        ActionResult playerAction = null;
        ActionResult monsterAction = null;
        updateOutcome();

        if (!isFinished())
        {
            playerAction = resolveAction(player, monster, action, monsterEffect);
            updateOutcome();
        }
        // 플레이어에게 쓰러진 몬스터는 반격하지 않는다.
        if (!isFinished())
        {
            monsterStatusDamage = monsterEffect.tick(monster);
            updateOutcome();
        }
        if (!isFinished())
        {
            monsterAction = resolveAction(monster, player, Action.ATTACK, playerEffect);
            updateOutcome();
        }

        TurnResult result = new TurnResult(currentTurn, true, "", playerAction,
            monsterAction, playerStatusDamage, monsterStatusDamage, this);
        if (!isFinished()) { turnNumber++; }
        return result;
    }

    private TurnResult rejected(String message)
    {
        // 잘못된 선택은 HP, MP, 상태이상 시간, 턴 번호를 바꾸지 않는다.
        return new TurnResult(turnNumber, false, message, null, null, 0, 0, this);
    }

    private ActionResult resolveAction(GameCharacter attacker, GameCharacter target,
                                       Action action, EffectState targetEffect)
    {
        int dice = roll(20);
        // 전투 명중은 직업의 주 능력치를 사용한다.
        // 전사: STR, 마법사: INT, 사냥꾼: DEX
        int modifier = DiceSystem.getModifier(attacker.getPrimaryStat());
        int difficulty = 6 + DiceSystem.getModifier(target.getDex());
        int total = DiceSystem.getCheckTotal(dice, modifier);
        boolean hit = DiceSystem.isSuccess(total, difficulty);
        String actionName = action == Action.SKILL ? attacker.getSkillName() : "일반 공격";
        int beforeMp = attacker.getMp();
        int damage = 0;
        boolean critical = false;
        StatusEffect appliedEffect = StatusEffect.NONE;

        if (hit)
        {
            // 실제 HP/MP 변경은 기존 v2 메서드에 맡긴다.
            damage = action == Action.SKILL ? attacker.useSkill(target) : attacker.attack(target);
            // LUK 수치만큼의 확률(최대 30%)로 피해량 2배. 실제 감소 HP를 반환한다.
            critical = damage > 0 && roll(100) <= Math.min(30, attacker.getLuk());
            if (critical && target.isAlive()) { damage += target.takeDamage(damage); }

            if (damage > 0 && target.isAlive())
            {
                StatusEffect effect = StatusEffect.NONE;
                if (attacker instanceof Monster)
                {
                    effect = ((Monster) attacker).getAttackEffect();
                }
                else if (attacker instanceof Hunter && action == Action.SKILL)
                {
                    effect = StatusEffect.BLEED;
                }
                // 적용 가능한 공격이 명중하면 30% 확률로 상태이상을 부여한다.
                if (effect != StatusEffect.NONE && roll(100) <= 30)
                {
                    targetEffect.apply(effect);
                    appliedEffect = effect;
                }
            }
        }
        else if (action == Action.SKILL)
        {
            // 시도한 스킬은 빗나가더라도 MP를 소비한다.
            attacker.setMp(beforeMp - attacker.getSkillMpCost());
        }

        return new ActionResult(actionName, dice, modifier, total, difficulty, hit,
            critical, damage, beforeMp - attacker.getMp(), appliedEffect);
    }

    // 상태이상은 캐릭터 원본을 변경하지 않고 전투 내부에서 관리한다.
    // 한 캐릭터에 하나만 적용하며 재적용 시 지속 시간을 초기화한다.
    private static class EffectState
    {
        private StatusEffect effect = StatusEffect.NONE;
        private int remaining = 0;

        private void apply(StatusEffect newEffect)
        {
            effect = newEffect;
            remaining = newEffect.getDuration();
        }

        // 각 캐릭터 자신의 행동 직전에 피해를 받고 지속 횟수가 감소한다.
        private int tick(GameCharacter character)
        {
            if (remaining == 0 || !character.isAlive()) { return 0; }
            int damage = character.takeDamage(effect.getDamage());
            remaining--;
            if (remaining == 0) { effect = StatusEffect.NONE; }
            return damage;
        }
    }

    // 개별 행동의 결과: UI가 주사위 로그, 명중, 치명타, 피해량을 출력할 수 있다.
    public static final class ActionResult
    {
        private final String actionName;
        private final int dice, modifier, total, difficulty, damage, mpSpent;
        private final boolean hit, critical;
        private final StatusEffect appliedEffect;

        private ActionResult(String actionName, int dice, int modifier, int total,
                             int difficulty, boolean hit, boolean critical, int damage,
                             int mpSpent, StatusEffect appliedEffect)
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
            this.appliedEffect = appliedEffect;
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
        public StatusEffect getAppliedEffect() { return appliedEffect; }
    }

    // 한 턴의 결과. 반격이 없거나 상태이상으로 행동하지 못하면 해당 행동은 null이다.
    // HP/MP 및 상태이상은 턴 종료 시점의 스냅샷이다.
    public static final class TurnResult
    {
        private final int turnNumber, playerStatusDamage, monsterStatusDamage;
        private final int playerHp, playerMp, monsterHp, playerStatusTurns, monsterStatusTurns;
        private final boolean accepted;
        private final String message;
        private final ActionResult playerAction, monsterAction;
        private final Outcome outcome;
        private final StatusEffect playerStatus, monsterStatus;

        private TurnResult(int turnNumber, boolean accepted, String message,
                           ActionResult playerAction, ActionResult monsterAction,
                           int playerStatusDamage, int monsterStatusDamage, CombatSystem combat)
        {
            this.turnNumber = turnNumber;
            this.accepted = accepted;
            this.message = message;
            this.playerAction = playerAction;
            this.monsterAction = monsterAction;
            this.playerStatusDamage = playerStatusDamage;
            this.monsterStatusDamage = monsterStatusDamage;
            playerHp = combat.player.getHp();
            playerMp = combat.player.getMp();
            monsterHp = combat.monster.getHp();
            outcome = combat.outcome;
            playerStatus = combat.getPlayerStatus();
            monsterStatus = combat.getMonsterStatus();
            playerStatusTurns = combat.getPlayerStatusTurns();
            monsterStatusTurns = combat.getMonsterStatusTurns();
        }

        public int getTurnNumber() { return turnNumber; }
        public boolean isAccepted() { return accepted; }
        public String getMessage() { return message; }
        public ActionResult getPlayerAction() { return playerAction; }
        public ActionResult getMonsterAction() { return monsterAction; }
        public int getPlayerStatusDamage() { return playerStatusDamage; }
        public int getMonsterStatusDamage() { return monsterStatusDamage; }
        public int getPlayerHp() { return playerHp; }
        public int getPlayerMp() { return playerMp; }
        public int getMonsterHp() { return monsterHp; }
        public Outcome getOutcome() { return outcome; }
        public StatusEffect getPlayerStatus() { return playerStatus; }
        public StatusEffect getMonsterStatus() { return monsterStatus; }
        public int getPlayerStatusTurns() { return playerStatusTurns; }
        public int getMonsterStatusTurns() { return monsterStatusTurns; }
    }
}
