// 수업 GameCharacter.java의 기본 구조에 TRPG 기능을 추가한 클래스.
public class GameCharacter
{
    private String name;
    private int healthPoint;

    // 캐릭터별 능력치 및 MP 정보. 공통 필드를 부모 클래스에서 관리한다.
    private String gender;
    private int str;
    private int dex;
    private int intelligence;
    private int luk;
    private int mp;
    private final int maxHp;

    /* Constructors: 수업 코드의 생성자 3종을 유지한다. */
    public GameCharacter()
    {
        this("No name yet", 100);
    }

    public GameCharacter(String characterName)
    {
        this(characterName, 100);
    }

    public GameCharacter(String characterName, int initialHp)
    {
        this(characterName, "미지정", 10, 10, 10, 10, initialHp);
    }

    // 기존 TRPG 직업 생성자에서 사용하던 매개변수 구조를 유지한다.
    protected GameCharacter(String name, String gender, int str, int dex,
                            int intelligence, int luk)
    {
        this(name, gender, str, dex, intelligence, luk, 100);
    }

    private GameCharacter(String name, String gender, int str, int dex,
                          int intelligence, int luk, int initialHp)
    {
        this.maxHp = Math.max(100, initialHp);
        setName(name);
        setGender(gender);
        setStr(str);
        setDex(dex);
        setInt(intelligence);
        setLuk(luk);
        setHp(initialHp);
        setMp(getMaxMp());
    }

    /* 캐릭터의 현재 상태를 한 번에 출력한다. */
    public void printStatus()
    {
        System.out.println();
        System.out.println("==================== STATUS ====================");
        System.out.printf(" Name : %-12s Job : %-8s Gender : %s%n",
                name, getJob(), gender);
        System.out.println("--------------------------------------------------");
        System.out.printf(" HP   : %3d / %-3d    MP : %3d / %-3d%n",
                getHp(), getMaxHp(), getMp(), getMaxMp());
        System.out.printf(" STR  : %-3d            DEX: %-3d%n", str, dex);
        System.out.printf(" INT  : %-3d            LUK: %-3d%n", intelligence, luk);
        System.out.println("==================================================");
    }

    // 하위 직업 클래스에서 오버라이딩할 메서드
    public String getJob() { return "모험가"; }

    /* Getter / Setter: 기존 프론트엔드와의 연결을 유지한다. */
    public String getName() { return name; }
    public String getGender() { return gender; }
    public int getStr() { return str; }
    public int getDex() { return dex; }
    public int getInt() { return intelligence; }
    public int getLuk() { return luk; }
    public int getHp() { return healthPoint; }
    public int getMp() { return mp; }
    public int getMaxHp() { return maxHp; }
    public int getMaxMp() { return 30 + 2 * intelligence; }

    // HP와 healthPoint는 별도의 변수가 아니라 같은 값을 가리킨다.
    public int getHealthPoint() { return getHp(); }
    public void setHealthPoint(int hp) { setHp(hp); }

    public void setName(String name) { this.name = name; }
    public void setGender(String gender) { this.gender = gender; }
    public void setStr(int str) { this.str = Math.max(0, str); }
    public void setDex(int dex) { this.dex = Math.max(0, dex); }
    public void setLuk(int luk) { this.luk = Math.max(0, luk); }

    public void setInt(int intelligence)
    {
        this.intelligence = Math.max(0, intelligence);
        setMp(mp);
    }

    // HP는 0과 최대 HP 사이로 제한한다.
    public void setHp(int hp)
    {
        healthPoint = Math.max(0, Math.min(hp, getMaxHp()));
    }

    public void heal(int amount)
    {
        if (amount > 0) setHp(getHp() + amount);
    }

    // MP 역시 음수나 최대치를 초과하지 않도록 제한한다.
    public void setMp(int mp)
    {
        this.mp = Math.max(0, Math.min(mp, getMaxMp()));
    }

    public boolean isAlive() { return healthPoint > 0; }

    /* Combat: 기본 공격력, 방어력과 스킬의 공통 처리 규칙이다. */
    public int getAttack() { return getStr(); }
    public int getDefense() { return getDex() / 2; }
    // 전투 명중 판정에 사용하는 주 능력치. 마법사와 사냥꾼은 재정의한다.
    public int getPrimaryStat() { return getStr(); }

    // 일반 공격: 대상 방어력만큼 피해를 줄인다. MP 소모 없음.
    // 반환값은 대상이 실제로 잃은 HP이다.
    public int attack(GameCharacter target)
    {
        if (!canAttack(target))
        {
            return 0;
        }
        return target.takeDamage(Math.max(1, getAttack() - target.getDefense()));
    }

    public int takeDamage(int damage)
    {
        int before = getHp();
        setHp(before - Math.max(0, damage));
        return before - getHp();
    }

    public String getSkillName() { return "없음"; }
    public int getSkillMpCost() { return 0; }

    // 기본 캐릭터는 전용 스킬이 없고, 직업에서 오버라이딩한다.
    public int useSkill(GameCharacter target) { return 0; }

    protected boolean canAttack(GameCharacter target)
    {
        return isAlive() && target != null && target != this && target.isAlive();
    }

    // 공통 스킬 처리: 사용 가능할 때에만 MP를 차감하고 피해를 적용한다.
    protected int applySkill(GameCharacter target, int damage)
    {
        if (!canAttack(target) || getMp() < getSkillMpCost())
        {
            return 0;
        }
        setMp(getMp() - getSkillMpCost());
        return target.takeDamage(Math.max(1, damage));
    }
}
