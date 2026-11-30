// 마법사: 기본 INT +2, 지능 기반 마법 공격과 화염구 스킬.
public class Mage extends GameCharacter
{
    public Mage(String name, String gender, int str, int dex,
                int intelligence, int luk)
    {
        super(name, gender, str, dex, intelligence + 2, luk);
    }

    @Override
    public String getJob() { return "마법사"; }

    @Override
    public int getPrimaryStat() { return getInt(); }

    @Override
    public int getAttack() { return getInt() + 2; }

    @Override
    public String getSkillName() { return "화염구"; }

    @Override
    public int getSkillMpCost() { return 8; }

    // 화염구: 대상의 물리 방어력을 무시하는 마법 공격.
    @Override
    public int useSkill(GameCharacter target)
    {
        return applySkill(target, getAttack() + getInt());
    }
}
