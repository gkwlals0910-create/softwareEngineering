// 수업 GameCharacter의 상속 구조를 사용한 몬스터 클래스.
// 기존 GameCharacter.java를 수정하지 않고 몬스터 전용 능력치를 오버라이딩한다.
public class Monster extends GameCharacter
{
    public enum Type
    {
        CAVE_SLIME, GOBLIN_BUTCHER, VENOM_CENTIPEDE, FIRE_LIZARD
    }

    private final int monsterMaxHp;
    private final int attackPower;
    private final int defensePower;
    private final String ingredient;

    // 기본 몬스터: 민첩 10, 행운 5, 보상 없음.
    public Monster(String name, int hp, int attack, int defense)
    {
        this(name, hp, attack, defense, 10, 5, "");
    }

    // 스토리 노드에서 몬스터의 능력치와 보상을 지정한다.
    public Monster(String name, int hp, int attack, int defense, int dex,
                   int luk, String ingredient)
    {
        super(name, hp);
        if (hp <= 0 || attack < 0 || defense < 0 || ingredient == null)
        {
            throw new IllegalArgumentException("Invalid monster attributes");
        }
        monsterMaxHp = hp;
        attackPower = attack;
        defensePower = defense;
        this.ingredient = ingredient;
        setStr(attack);
        setDex(dex);
        setInt(0);
        setLuk(luk);
        setHp(hp);
        setMp(0);
    }

    // 초기 기획의 몬스터 4종 생성용 메서드.
    // 최종 스토리의 화염 멧돼지와 독버섯 괴물은 각 탐험 노드에서 직접 생성한다.
    public static Monster create(Type type)
    {
        if (type == null) { throw new IllegalArgumentException("type is required"); }
        switch (type)
        {
            case CAVE_SLIME:
                return new Monster("동굴 슬라임", 35, 8, 2, 7, 5,
                    "슬라임 젤리");
            case GOBLIN_BUTCHER:
                return new Monster("고블린 도축업자", 50, 12, 4, 10, 8,
                    "고블린 훈제육");
            case VENOM_CENTIPEDE:
                return new Monster("맹독 동굴 지네", 45, 10, 3, 13, 8,
                    "지네 꼬리살");
            case FIRE_LIZARD:
                return new Monster("화염 도마뱀", 60, 14, 5, 11, 10,
                    "화염 도마뱀 고기");
            default:
                throw new IllegalArgumentException("Unknown monster type");
        }
    }

    @Override
    public String getJob() { return "몬스터"; }

    @Override
    public int getMaxHp()
    {
        // 부모 생성자가 먼저 실행될 때에는 아직 monsterMaxHp가 0이다.
        return monsterMaxHp > 0 ? monsterMaxHp : super.getMaxHp();
    }

    @Override
    public int getMaxMp() { return 0; }

    @Override
    public int getAttack() { return attackPower; }

    @Override
    public int getDefense() { return defensePower; }

    public String getIngredient() { return ingredient; }
}
