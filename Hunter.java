// 사냥꾼: 기본 DEX +2, 민첩 기반 공격과 관통 사격 스킬.
public class Hunter extends GameCharacter
{
    public Hunter(String name, String gender, int str, int dex,
                  int intelligence, int luk)
    {
        super(name, gender, str, dex + 2, intelligence, luk);
    }

    @Override
    public String getJob() { return "사냥꾼"; }

    @Override
    public int getPrimaryStat() { return getDex(); }

    @Override
    public int getAttack() { return getDex() + 1; }

    @Override
    public String getSkillName() { return "관통 사격"; }

    @Override
    public int getSkillMpCost() { return 4; }

    // 관통 사격: 대상 방어력의 절반만 적용한다.
    @Override
    public int useSkill(GameCharacter target)
    {
        if (!canAttack(target)) { return 0; }
        return applySkill(target, getAttack() + 5 - target.getDefense() / 2);
    }
}
