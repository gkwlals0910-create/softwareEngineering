// 전사: 기본 STR +2, 높은 물리 공격력과 강타 스킬.
public class Warrior extends GameCharacter
{
    // 기존 TRPG 생성자는 프론트엔드에서 그대로 사용할 수 있다.
    public Warrior(String name, String gender, int str, int dex,
                   int intelligence, int luk)
    {
        super(name, gender, str + 2, dex, intelligence, luk);
    }

    @Override
    public String getJob() { return "전사"; }

    @Override
    public int getAttack() { return getStr() + 2; }

    @Override
    public int getDefense() { return super.getDefense() + 2; }

    @Override
    public String getSkillName() { return "강타"; }

    @Override
    public int getSkillMpCost() { return 5; }

    // 강타: 힘 기반 공격력의 두 배에서 대상 방어력을 뺀다.
    @Override
    public int useSkill(GameCharacter target)
    {
        if (!canAttack(target)) { return 0; }
        return applySkill(target, getAttack() * 2 - target.getDefense());
    }
}
